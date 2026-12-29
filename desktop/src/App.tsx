import React, { useEffect, useMemo, useState } from "react";
import {
  Check,
  CheckSquare,
  ChevronRight,
  Clock,
  Cpu,
  Download,
  Eye,
  EyeOff,
  Film,
  FolderInput,
  FolderOpen,
  FolderPlus,
  History,
  Home,
  Image as ImageIcon,
  Info,
  Layers,
  Menu,
  Moon,
  Palette,
  Pin,
  PinOff,
  Play,
  RefreshCw,
  RotateCcw,
  Search,
  Shield,
  Sparkles,
  Sun,
  Trash2,
  X,
} from "lucide-react";
import {
  api,
  buildBgUrl,
  buildThumbUrl,
  pickFolderDialog,
} from "./api";
import {
  BatchImportFoldersModal,
  CategoryEditorModal,
  CrossFolderModal,
  LegalConsentModal,
  PinLockOverlay,
  RebindMigrationModal,
} from "./components/Modals";
import { RaylineLogo } from "./components/RaylineLogo";
import {
  AboutView,
  AiEngineView,
  AppearanceView,
  CategoriesView,
  HistoryView,
  PrivacyView,
  TrashView,
} from "./components/SideViews";
import { TriageView } from "./components/TriageView";
import {
  BUCKET_META,
  CURRENT_CONSENT_VERSION,
  DEFAULT_FILTER,
  filterAndSortItems,
  formatBytes,
  formatDuration,
  normalizePathClient,
  type AiFeatureFilter,
  type AiModelInfo,
  type AppBootstrap,
  type CategoryFolderStatus,
  type CategoryTarget,
  type ConflictPolicy,
  type DiscoveredFolder,
  type FilterState,
  type MediaItem,
  type OperationRecord,
  type SettingsPatch,
  type SmartBucket,
  type TrashEntry,
  type UpdateCheckResult,
} from "./types";

type ActiveTab =
  | "HOME"
  | "WORKSPACE"
  | "CATEGORIES"
  | "AI"
  | "TRASH"
  | "HISTORY"
  | "APPEARANCE"
  | "PRIVACY"
  | "ABOUT";

export const App: React.FC = () => {
  const [boot, setBoot] = useState<AppBootstrap | null>(null);
  const [activeTab, setActiveTab] = useState<ActiveTab>("HOME");
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [locked, setLocked] = useState(false);

  // Workspace state
  const [currentFolder, setCurrentFolder] = useState<string>("");
  const [includeSubfolders, setIncludeSubfolders] = useState(false);
  const [items, setItems] = useState<MediaItem[]>([]);
  const [scanning, setScanning] = useState(false);
  const [analyzingVisual, setAnalyzingVisual] = useState(false);
  const [analyzingAi, setAnalyzingAi] = useState(false);
  const [filter, setFilter] = useState<FilterState>(DEFAULT_FILTER);
  const [selectedPaths, setSelectedPaths] = useState<Set<string>>(new Set());
  const [lastClickedIdx, setLastClickedIdx] = useState<number | null>(null);
  const [gridCols, setGridCols] = useState(5);

  // Overlays & modals
  const [triageIndex, setTriageIndex] = useState<number | null>(null);
  const [crossFolderPaths, setCrossFolderPaths] = useState<string[] | null>(null);
  const [editingCategory, setEditingCategory] = useState<{ open: boolean; cat: CategoryTarget | null }>({
    open: false,
    cat: null,
  });
  const [batchImportModal, setBatchImportModal] = useState<{
    title: string;
    subtitle: string;
    candidates: DiscoveredFolder[];
  } | null>(null);
  const [rebindModal, setRebindModal] = useState<{
    cat: CategoryTarget;
    newPath: string;
    fileCount: number;
  } | null>(null);

  // Secondary view states
  const [categoryStatuses, setCategoryStatuses] = useState<Record<string, CategoryFolderStatus>>({});
  const [aiModels, setAiModels] = useState<AiModelInfo[]>([]);
  const [trashEntries, setTrashEntries] = useState<TrashEntry[]>([]);
  const [historyRecords, setHistoryRecords] = useState<OperationRecord[]>([]);
  const [checkingUpdate, setCheckingUpdate] = useState(false);
  const [updateResult, setUpdateResult] = useState<UpdateCheckResult | null>(null);
  const [bgVersion, setBgVersion] = useState(1);

  // Toast with optional batch undo
  const [toast, setToast] = useState<{ text: string; batchId?: string } | null>(null);
  const [lastBatchId, setLastBatchId] = useState<string | null>(null);

  const navigateTo = (tab: ActiveTab) => {
    setActiveTab(tab);
    setMobileNavOpen(false);
  };

  const showToast = (text: string, batchId?: string) => {
    setToast({ text, batchId });
    if (batchId) setLastBatchId(batchId);
  };

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), 4800);
    return () => clearTimeout(timer);
  }, [toast]);

  const refreshCategoryStatuses = async () => {
    try {
      setCategoryStatuses(await api.inspectCategoryStatuses());
    } catch {
      // Non-fatal
    }
  };

  const refreshAiData = async () => {
    try {
      const [status, models] = await Promise.all([api.getAiStatus(), api.listAiModels()]);
      setAiModels(models);
      setBoot((prev) => (prev ? { ...prev, aiStatus: status } : prev));
    } catch {
      // Non-fatal
    }
  };

  const reloadBootstrap = async (initial = false) => {
    const data = await api.bootstrap();
    setBoot(data);
    if (initial && data.settings.hasPin && data.settings.appLockOnLaunch) {
      setLocked(true);
    }
    void refreshCategoryStatuses();
  };

  useEffect(() => {
    void reloadBootstrap(true);
    void refreshAiData();
  }, []);

  // Apply dynamic theme CSS variables (Dark / Light / System / Auto-BG + Monet Accent)
  const settings = boot?.settings;
  const resolvedDark = useMemo(() => {
    if (!settings) return true;
    if (settings.themeMode === "LIGHT") return false;
    if (settings.themeMode === "DARK") return true;
    if (settings.themeMode === "AUTO_BG" && settings.hasBgImage) {
      return settings.bgIsDarkRecommended;
    }
    return window.matchMedia?.("(prefers-color-scheme: dark)").matches ?? true;
  }, [settings]);

  useEffect(() => {
    if (!settings) return;
    const root = document.documentElement;
    root.setAttribute("data-theme", resolvedDark ? "dark" : "light");
    root.setAttribute("data-wallpaper", settings.hasBgImage ? "true" : "false");
    root.style.setProperty("--accent", settings.accentHex);
    root.style.setProperty("--accent-soft", `${settings.accentHex}26`);
    root.style.setProperty("--accent-border", `${settings.accentHex}61`);
    if (settings.hasBgImage) {
      const a = settings.cardOpacity;
      root.style.setProperty(
        "--surface",
        resolvedDark ? `rgba(24, 26, 31, ${a})` : `rgba(255, 255, 255, ${a})`
      );
      root.style.setProperty(
        "--surface-2",
        resolvedDark ? `rgba(31, 34, 41, ${Math.min(0.96, a + 0.04)})` : `rgba(238, 241, 245, ${Math.min(0.96, a + 0.04)})`
      );
    } else {
      root.style.removeProperty("--surface");
      root.style.removeProperty("--surface-2");
    }
  }, [settings, resolvedDark]);

  // Global desktop shortcuts when in Workspace Grid (Boss Key B, Ctrl+A Select/Deselect, Ctrl+Z Undo)
  const filteredItems = useMemo(() => filterAndSortItems(items, filter), [items, filter]);

  const boundCategoryPaths = useMemo(
    () => new Set((boot?.categories ?? []).map((c) => normalizePathClient(c.targetPath))),
    [boot?.categories]
  );

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (triageIndex !== null || locked || crossFolderPaths || editingCategory.open || batchImportModal || rebindModal) return;
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;

      if (e.key.toLowerCase() === "b" && !e.ctrlKey && !e.metaKey && settings) {
        e.preventDefault();
        void handleUpdateSettings({ discreetMode: !settings.discreetMode });
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "a" && activeTab === "WORKSPACE") {
        e.preventDefault();
        toggleSelectAll();
      } else if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z" && lastBatchId) {
        e.preventDefault();
        void handleUndoBatch(lastBatchId);
      } else if (e.key === "Delete" && activeTab === "WORKSPACE" && selectedPaths.size > 0) {
        e.preventDefault();
        void handleTrash(Array.from(selectedPaths));
      }
    };
    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [triageIndex, locked, crossFolderPaths, editingCategory.open, batchImportModal, rebindModal, settings, activeTab, filteredItems, selectedPaths, lastBatchId]);

  const openFolder = async (folderPath: string, sub = includeSubfolders) => {
    setCurrentFolder(folderPath);
    setIncludeSubfolders(sub);
    setActiveTab("WORKSPACE");
    setFilter(DEFAULT_FILTER);
    setSelectedPaths(new Set());
    setScanning(true);
    try {
      const scanned = await api.scanFolder(folderPath, sub);
      setItems(scanned);
      await reloadBootstrap(false);
    } catch (err) {
      showToast(`扫描失败：${String(err)}`);
    } finally {
      setScanning(false);
    }
  };

  const browseAndOpenFolder = async (alsoPin = false) => {
    const picked = await pickFolderDialog("选择包含混杂图片和视频的本地文件夹");
    if (!picked) return;
    if (alsoPin) {
      await api.pinFolder(picked, includeSubfolders);
    }
    await openFolder(picked, includeSubfolders);
  };

  const handleUpdateSettings = async (patch: SettingsPatch) => {
    const updated = await api.updateSettings(patch);
    setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
  };

  const handleVisualAnalyze = async () => {
    const targets = filteredItems.filter((i) => i.mediaType !== "VIDEO" && !i.visual.analyzed).map((i) => i.path);
    if (targets.length === 0) {
      showToast("当前列表图片均已完成离线视觉特征分析");
      return;
    }
    setAnalyzingVisual(true);
    try {
      const map = await api.analyzeVisualBatch(targets.slice(0, 200));
      const count = Object.keys(map).length;
      setItems((prev) =>
        prev.map((item) => {
          const hit = map[item.path];
          if (!hit) return item;
          return { ...item, visual: hit[0], bucket: hit[1] };
        })
      );
      showToast(`离线视觉特征分析完成：更新 ${count} 张图片特征与智能分桶`);
    } catch (err) {
      showToast(`视觉分析失败：${String(err)}`);
    } finally {
      setAnalyzingVisual(false);
    }
  };

  const handleAiAnalyze = async () => {
    const targets = filteredItems.filter((i) => i.mediaType !== "VIDEO" && !i.visual.aiAnalyzed).map((i) => i.path);
    if (targets.length === 0) {
      showToast("当前列表图片均已完成本地 AI 模型识别");
      return;
    }
    setAnalyzingAi(true);
    try {
      const useVlm = Boolean(settings?.vlmEnabled);
      const batchSize = useVlm ? 40 : 120;
      const map = await api.analyzeAiBatch(targets.slice(0, batchSize), useVlm);
      const entries = Object.values(map);
      const enginesSet = new Set<string>();
      for (const [sig] of entries) {
        for (const e of sig.enginesUsed ?? []) enginesSet.add(e);
      }
      setItems((prev) =>
        prev.map((item) => {
          const hit = map[item.path];
          if (!hit) return item;
          return { ...item, visual: hit[0], bucket: hit[1] };
        })
      );
      const engStr = enginesSet.size > 0 ? `（${Array.from(enginesSet).join(" + ")}）` : "";
      showToast(`本地 AI 识别完成：更新 ${entries.length} 张图片${engStr}`);
    } catch (err) {
      showToast(`本地 AI 识别失败：${String(err)}`);
    } finally {
      setAnalyzingAi(false);
    }
  };

  const handlePromoteFolder = async (folderPath: string) => {
    try {
      const [, msg] = await api.promoteFolderToCategory(folderPath);
      await reloadBootstrap(false);
      showToast(msg);
    } catch (err) {
      showToast(`设为分类目标失败：${String(err)}`);
    }
  };

  const handleQuickRebind = async (cat: CategoryTarget) => {
    const picked = await pickFolderDialog(`为分类「${cat.name}」选择已有目标文件夹`);
    if (!picked) return;
    if (normalizePathClient(picked) === normalizePathClient(cat.targetPath)) {
      showToast("所选目录与当前目录相同");
      return;
    }
    const oldCount = await api.countFolderMedia(cat.targetPath);
    if (oldCount > 0) {
      setRebindModal({ cat, newPath: picked, fileCount: oldCount });
    } else {
      const [, msg] = await api.rebindCategoryFolder(cat.id, picked, false);
      await reloadBootstrap(false);
      showToast(msg);
    }
  };

  const handleDiscoverExistingFolders = async () => {
    try {
      const found = await api.discoverExistingMediaFolders();
      if (found.length === 0) {
        showToast("未在常见目录发现包含媒体的已有文件夹，可直接使用「批量导入子目录」");
        return;
      }
      setBatchImportModal({
        title: "导入电脑上已有的媒体文件夹",
        subtitle: `已自动发现 ${found.length} 个包含图片或视频的文件夹，勾选即可一键设为分类目标并自动分配快捷键`,
        candidates: found,
      });
    } catch (err) {
      showToast(`扫描已有目录失败：${String(err)}`);
    }
  };

  const handleImportSubfolders = async () => {
    const parent = await pickFolderDialog("选择存放多个已分类子文件夹的总目录");
    if (!parent) return;
    try {
      const children = await api.listChildSubfolders(parent);
      if (children.length === 0) {
        showToast("该目录下没有子文件夹");
        return;
      }
      setBatchImportModal({
        title: `批量导入子目录（${parent.split(/[\\/]/).pop() || parent}）`,
        subtitle: `发现 ${children.length} 个一级子文件夹，勾选要设为分类目标的文件夹`,
        candidates: children,
      });
    } catch (err) {
      showToast(`读取子目录失败：${String(err)}`);
    }
  };

  const handleCleanEmptyDefaults = async (ids: string[]) => {
    if (ids.length === 0) return;
    const [, msg] = await api.cleanEmptyDefaultCategories(ids);
    await reloadBootstrap(false);
    showToast(msg);
  };

  const handlePickDefaultRoot = async () => {
    const picked = await pickFolderDialog("选择新建分类的默认总目录");
    if (!picked) return;
    await handleUpdateSettings({ defaultCategoryRoot: picked });
    showToast(`已更新新建分类默认总目录为：${picked}`);
  };

  const handleResetDefaultRoot = async () => {
    await handleUpdateSettings({ defaultCategoryRoot: "" });
    await reloadBootstrap(false);
    showToast("已恢复系统默认分类总目录");
  };

  const removePathsFromWorkspace = (moved: string[]) => {
    if (moved.length === 0) return;
    const set = new Set(moved);
    setItems((prev) => prev.filter((i) => !set.has(i.path)));
    setSelectedPaths((prev) => {
      const next = new Set(prev);
      moved.forEach((p) => next.delete(p));
      return next;
    });
  };

  const handleCategorize = async (paths: string[], categoryId: string) => {
    if (paths.length === 0) return;
    const res = await api.categorizeFiles(paths, categoryId);
    removePathsFromWorkspace(res.movedPaths);
    showToast(res.message, res.succeeded > 0 ? res.batchId : undefined);
    await reloadBootstrap(false);
  };

  const handleCrossTransfer = async (
    paths: string[],
    destFolder: string,
    copyMode: boolean,
    policy: ConflictPolicy
  ) => {
    setCrossFolderPaths(null);
    const res = await api.transferFiles(paths, destFolder, copyMode, policy);
    if (!copyMode) removePathsFromWorkspace(res.movedPaths);
    showToast(res.message, res.succeeded > 0 ? res.batchId : undefined);
    await reloadBootstrap(false);
  };

  const handleTrash = async (paths: string[]) => {
    if (paths.length === 0) return;
    const res = await api.trashFiles(paths);
    removePathsFromWorkspace(res.movedPaths);
    showToast(res.message, res.succeeded > 0 ? res.batchId : undefined);
    await reloadBootstrap(false);
  };

  const handleUndoBatch = async (batchId: string) => {
    try {
      const msg = await api.undoBatch(batchId);
      showToast(msg);
      if (activeTab === "HISTORY") {
        setHistoryRecords(await api.listHistory());
      }
      if (currentFolder) {
        setItems(await api.scanFolder(currentFolder, includeSubfolders));
      }
      await reloadBootstrap(false);
    } catch (err) {
      showToast(String(err));
    }
  };

  const allFilteredSelected =
    filteredItems.length > 0 && filteredItems.every((i) => selectedPaths.has(i.path));

  const toggleSelectAll = () => {
    if (allFilteredSelected) {
      setSelectedPaths(new Set());
    } else {
      setSelectedPaths(new Set(filteredItems.map((i) => i.path)));
    }
  };

  const invertSelection = () => {
    const next = new Set<string>();
    filteredItems.forEach((i) => {
      if (!selectedPaths.has(i.path)) next.add(i.path);
    });
    setSelectedPaths(next);
  };

  const handleTileSelect = (idx: number, e: React.MouseEvent) => {
    e.stopPropagation();
    const target = filteredItems[idx];
    if (!target) return;
    setSelectedPaths((prev) => {
      const next = new Set(prev);
      if (e.shiftKey && lastClickedIdx !== null) {
        const [a, b] = [Math.min(lastClickedIdx, idx), Math.max(lastClickedIdx, idx)];
        for (let i = a; i <= b; i++) next.add(filteredItems[i].path);
      } else {
        if (next.has(target.path)) next.delete(target.path);
        else next.add(target.path);
      }
      return next;
    });
    setLastClickedIdx(idx);
  };

  const isCurrentPinned = boot?.pinnedFolders.some((p) => p.path === currentFolder) ?? false;

  const bucketCounts = useMemo(() => {
    const map: Record<string, number> = {};
    for (const i of items) {
      map[i.bucket] = (map[i.bucket] ?? 0) + 1;
    }
    return map;
  }, [items]);

  if (!boot || !settings) {
    return (
      <div style={{ width: "100%", height: "100%", display: "flex", alignItems: "center", justifyContent: "center", gap: 12 }}>
        <RaylineLogo size={38} radius={10} />
        <span style={{ fontWeight: 700, fontSize: 16 }}>正在启动 折光归序 · Rayline…</span>
      </div>
    );
  }

  const bgUrl = settings.hasBgImage ? buildBgUrl(boot.mediaBaseUrl, boot.mediaToken, bgVersion) : "";

  return (
    <>
      {/* Optional Custom Background Wallpaper & Adaptive Contrast Scrim */}
      {settings.hasBgImage && bgUrl && (
        <>
          <div
            className="bg-wallpaper-layer"
            style={{
              backgroundImage: `url("${bgUrl}")`,
              filter: `blur(${settings.bgBlurPx}px)`,
            }}
          />
          <div
            className="bg-scrim-layer"
            style={{
              background: resolvedDark
                ? `rgba(10, 14, 24, ${settings.bgScrimAlpha})`
                : `rgba(244, 247, 252, ${settings.bgScrimAlpha})`,
            }}
          />
        </>
      )}

      <div className="app-shell">
        {mobileNavOpen && (
          <div className="drawer-backdrop" onClick={() => setMobileNavOpen(false)} />
        )}

        {/* Left Navigation Rail (Fixed on >=1024px, Slide-over Drawer on <1024px) */}
        <aside className={`sidebar ${mobileNavOpen ? "drawer-open" : ""}`}>
          <div className="brand-header">
            <RaylineLogo size={32} radius={8} />
            <div style={{ minWidth: 0, flex: 1 }}>
              <div className="brand-title">折光归序 · Rayline</div>
              <div className="brand-sub">v{boot.version} · 本地离线整理</div>
            </div>
            <button
              className="btn btn-sm btn-icon btn-ghost mobile-menu-btn"
              onClick={() => setMobileNavOpen(false)}
              aria-label="关闭导航菜单"
            >
              <X size={16} />
            </button>
          </div>

          <button
            className="btn sidebar-open-btn"
            onClick={() => {
              setMobileNavOpen(false);
              void browseAndOpenFolder(false);
            }}
          >
            <FolderOpen size={15} /> 打开本地文件夹
          </button>

          <div className="sidebar-section">
            <button
              className={`nav-item ${activeTab === "HOME" ? "active" : ""}`}
              onClick={() => navigateTo("HOME")}
            >
              <Home size={15} />
              <span className="nav-text">主页与目录中心</span>
            </button>
            {currentFolder && !isCurrentPinned && (
              <button
                className={`nav-item ${activeTab === "WORKSPACE" ? "active" : ""}`}
                onClick={() => navigateTo("WORKSPACE")}
              >
                <Layers size={15} />
                <span className="nav-text">当前：{currentFolder.split(/[\\/]/).pop()}</span>
                <span className="nav-badge">{items.length}</span>
              </button>
            )}
          </div>

          {boot.pinnedFolders.length > 0 && (
            <div className="sidebar-section">
              <div className="sidebar-label">
                <span>已固定目录</span>
              </div>
              {boot.pinnedFolders.map((pf) => {
                const isActivePinned = activeTab === "WORKSPACE" && currentFolder === pf.path;
                return (
                  <button
                    key={pf.path}
                    className={`nav-item ${isActivePinned ? "active" : ""}`}
                    onClick={() => {
                      setMobileNavOpen(false);
                      void openFolder(pf.path, pf.includeSubfolders);
                    }}
                    title={pf.path}
                  >
                    <Pin size={14} />
                    <span className="nav-text">{pf.displayName}</span>
                    {isActivePinned && <span className="nav-badge">{items.length}</span>}
                  </button>
                );
              })}
            </div>
          )}

          <div className="sidebar-section">
            <div className="sidebar-label"><span>管理与引擎</span></div>
            <button
              className={`nav-item ${activeTab === "CATEGORIES" ? "active" : ""}`}
              onClick={() => {
                navigateTo("CATEGORIES");
                void refreshCategoryStatuses();
              }}
            >
              <FolderInput size={15} />
              <span className="nav-text">分类目标与快捷键</span>
              <span className="nav-badge">{boot.categories.length}</span>
            </button>
            <button
              className={`nav-item ${activeTab === "AI" ? "active" : ""}`}
              onClick={() => {
                navigateTo("AI");
                void refreshAiData();
              }}
            >
              <Cpu size={15} />
              <span className="nav-text">AI 与视觉引擎</span>
              <span className="nav-badge">
                {settings.vlmEnabled ? "VLM" : boot.aiStatus.builtinFaceReady || boot.aiStatus.builtinClassifierReady ? "ONNX" : "视觉"}
              </span>
            </button>
            <button
              className={`nav-item ${activeTab === "TRASH" ? "active" : ""}`}
              onClick={async () => {
                navigateTo("TRASH");
                setTrashEntries(await api.listTrash());
              }}
            >
              <Trash2 size={15} />
              <span className="nav-text">待删除回收站</span>
              {boot.trashCount > 0 && <span className="nav-badge">{boot.trashCount}</span>}
            </button>
            <button
              className={`nav-item ${activeTab === "HISTORY" ? "active" : ""}`}
              onClick={async () => {
                navigateTo("HISTORY");
                setHistoryRecords(await api.listHistory());
              }}
            >
              <History size={15} />
              <span className="nav-text">操作历史与撤销</span>
              {boot.historyCount > 0 && <span className="nav-badge">{boot.historyCount}</span>}
            </button>
            <button
              className={`nav-item ${activeTab === "APPEARANCE" ? "active" : ""}`}
              onClick={() => navigateTo("APPEARANCE")}
            >
              <Palette size={15} />
              <span className="nav-text">外观与背景取色</span>
            </button>
            <button
              className={`nav-item ${activeTab === "PRIVACY" ? "active" : ""}`}
              onClick={() => navigateTo("PRIVACY")}
            >
              <Shield size={15} />
              <span className="nav-text">隐私锁与防社死</span>
            </button>
            <button
              className={`nav-item ${activeTab === "ABOUT" ? "active" : ""}`}
              onClick={() => navigateTo("ABOUT")}
            >
              <Info size={15} />
              <span className="nav-text">关于 · 更新与声明</span>
            </button>
          </div>

          <div className="sidebar-footer">
            <button
              className="btn btn-sm"
              onClick={() => void handleUpdateSettings({ themeMode: resolvedDark ? "LIGHT" : "DARK" })}
              title="快速切换浅色 / 深色模式"
            >
              {resolvedDark ? <Sun size={14} /> : <Moon size={14} />}
              {resolvedDark ? "浅色" : "深色"}
            </button>
            <button
              className={`btn btn-sm ${settings.discreetMode ? "btn-danger" : ""}`}
              onClick={() => void handleUpdateSettings({ discreetMode: !settings.discreetMode })}
              title="一键防社死模糊 (快捷键 B)"
            >
              {settings.discreetMode ? <EyeOff size={14} /> : <Eye size={14} />}
              防社死
            </button>
          </div>
        </aside>

        {/* Main Workspace Pane */}
        <main className="main-pane">
          {/* Top Bar */}
          <header className="topbar">
            <div className="topbar-left">
              <button
                className="btn btn-icon mobile-menu-btn"
                onClick={() => setMobileNavOpen(true)}
                aria-label="打开导航菜单"
                title="打开导航菜单"
              >
                <Menu size={16} />
              </button>
              {activeTab === "WORKSPACE" && currentFolder ? (
                <div style={{ minWidth: 0 }}>
                  <div className="folder-heading">{currentFolder.split(/[\\/]/).pop() || currentFolder}</div>
                  <div className="folder-path-sub" title={currentFolder}>
                    {currentFolder} · 显示 {filteredItems.length} / {items.length} 项
                  </div>
                </div>
              ) : (
                <div className="folder-heading">
                  {activeTab === "HOME" && "目录中心"}
                  {activeTab === "CATEGORIES" && "分类目标与已有目录绑定"}
                  {activeTab === "AI" && "本地 AI 模型与视觉特征引擎"}
                  {activeTab === "TRASH" && "待删除回收站"}
                  {activeTab === "HISTORY" && "操作历史与整批撤销"}
                  {activeTab === "APPEARANCE" && "外观、深浅模式与自定义背景取色"}
                  {activeTab === "PRIVACY" && "隐私保护、密码锁与双重找回"}
                  {activeTab === "ABOUT" && "关于折光归序 · 更新与法律声明"}
                </div>
              )}
            </div>

            {activeTab === "WORKSPACE" && currentFolder && (
              <div className="topbar-right">
                <label className="topbar-check">
                  <input
                    type="checkbox"
                    checked={includeSubfolders}
                    onChange={(e) => void openFolder(currentFolder, e.target.checked)}
                  />
                  含子目录
                </label>
                <button
                  className={`btn btn-sm ${isCurrentPinned ? "btn-active" : ""}`}
                  onClick={async () => {
                    if (isCurrentPinned) await api.unpinFolder(currentFolder);
                    else await api.pinFolder(currentFolder, includeSubfolders);
                    await reloadBootstrap(false);
                    showToast(isCurrentPinned ? "已取消固定" : "已固定至左侧栏与主页");
                  }}
                >
                  {isCurrentPinned ? <PinOff size={13} /> : <Pin size={13} />}
                  {isCurrentPinned ? "取消固定" : "固定目录"}
                </button>
                <button
                  className={`btn btn-sm ${boundCategoryPaths.has(normalizePathClient(currentFolder)) ? "btn-active" : ""}`}
                  onClick={() => {
                    if (boundCategoryPaths.has(normalizePathClient(currentFolder))) {
                      navigateTo("CATEGORIES");
                      void refreshCategoryStatuses();
                    } else {
                      void handlePromoteFolder(currentFolder);
                    }
                  }}
                  title="把当前打开的文件夹直接设为分类目标，之后其他目录的文件可一键归类到这里"
                >
                  <FolderPlus size={13} />
                  {boundCategoryPaths.has(normalizePathClient(currentFolder)) ? "已是分类目标" : "设为分类目标"}
                </button>
                <button
                  className="btn btn-sm"
                  disabled={analyzingVisual || analyzingAi || items.length === 0}
                  onClick={() => void handleVisualAnalyze()}
                  title="零模型毫秒级像素特征分析（色彩饱和度、边缘纹理、文字行与肤色）"
                >
                  <Sparkles size={13} /> {analyzingVisual ? "分析中…" : "视觉分析"}
                </button>
                <button
                  className="btn btn-sm"
                  disabled={analyzingAi || analyzingVisual || items.length === 0}
                  onClick={() => void handleAiAnalyze()}
                  title="运行本地 AI 模型（YuNet 人脸 + MobileNetV2 + Windows OCR + 可选扩展模型/本机大模型）"
                >
                  <Cpu size={13} /> {analyzingAi ? "AI 识别中…" : "AI 识别"}
                </button>
                <button
                  className={`btn btn-sm ${allFilteredSelected ? "btn-active" : ""}`}
                  onClick={toggleSelectAll}
                  title="全选 / 取消全选 (Ctrl+A)"
                >
                  <CheckSquare size={13} /> {allFilteredSelected ? "取消全选" : "全选"}
                </button>
                <button
                  className="btn btn-sm btn-primary"
                  disabled={filteredItems.length === 0}
                  onClick={() => setTriageIndex(0)}
                >
                  <Play size={13} /> 极速精分
                </button>
                <button
                  className="btn btn-sm btn-icon"
                  onClick={() => void openFolder(currentFolder, includeSubfolders)}
                  title="重新扫描"
                  aria-label="重新扫描"
                >
                  <RefreshCw size={13} />
                </button>
              </div>
            )}
          </header>

          {/* Filter Strip (Workspace Only) */}
          {activeTab === "WORKSPACE" && (
            <div className="filter-strip">
              <div className="bucket-row">
                <button
                  className={`chip ${filter.bucket === "ALL" ? "active" : ""}`}
                  onClick={() => setFilter((f) => ({ ...f, bucket: "ALL" }))}
                >
                  全部 {items.length}
                </button>
                {(Object.keys(BUCKET_META) as SmartBucket[]).map((b) => {
                  const cnt = bucketCounts[b] ?? 0;
                  if (cnt === 0) return null;
                  return (
                    <button
                      key={b}
                      className={`chip ${filter.bucket === b ? "active" : ""}`}
                      onClick={() => setFilter((f) => ({ ...f, bucket: f.bucket === b ? "ALL" : b }))}
                    >
                      <span
                        className="bucket-dot"
                        style={{
                          background: filter.bucket === b ? "#ffffff" : BUCKET_META[b].color,
                        }}
                      />
                      {BUCKET_META[b].label} {cnt}
                    </button>
                  );
                })}
              </div>

              <div className="filter-controls">
                <div className="search-box">
                  <Search size={14} />
                  <input
                    className="input"
                    value={filter.searchQuery}
                    onChange={(e) => setFilter((f) => ({ ...f, searchQuery: e.target.value }))}
                    placeholder="搜索文件名 / OCR / AI 标签…"
                  />
                </div>
                <div className="filter-select-strip">
                  <select
                    className="select"
                    value={filter.mediaType}
                    onChange={(e) => setFilter((f) => ({ ...f, mediaType: e.target.value as FilterState["mediaType"] }))}
                  >
                    <option value="ALL">全部类型</option>
                    <option value="IMAGE">仅图片</option>
                    <option value="GIF">仅动图/GIF</option>
                    <option value="VIDEO">仅视频</option>
                  </select>
                  <select
                    className="select"
                    value={filter.orientation}
                    onChange={(e) => setFilter((f) => ({ ...f, orientation: e.target.value as FilterState["orientation"] }))}
                  >
                    <option value="ALL">全部方向</option>
                    <option value="LANDSCAPE">横图/横屏</option>
                    <option value="PORTRAIT">竖图/竖屏</option>
                    <option value="SQUARE">方形图</option>
                  </select>
                  <select
                    className="select"
                    value={filter.duration}
                    onChange={(e) => setFilter((f) => ({ ...f, duration: e.target.value as FilterState["duration"] }))}
                  >
                    <option value="ALL">视频时长</option>
                    <option value="SHORT">≤ 1 分钟短视频</option>
                    <option value="MEDIUM">1–15 分钟</option>
                    <option value="ANIME_EP">15–40 分钟番剧档</option>
                    <option value="LONG">&gt; 40 分钟长片</option>
                  </select>
                  <select
                    className="select"
                    value={filter.aiFilter}
                    onChange={(e) => setFilter((f) => ({ ...f, aiFilter: e.target.value as AiFeatureFilter }))}
                  >
                    <option value="ALL">AI / 视觉特征</option>
                    <option value="HAS_FACE">含人脸 (YuNet)</option>
                    <option value="HEAVY_TEXT">含多文字 / 截图 OCR</option>
                    <option value="ANIME_STYLE">二次元 / 插画画风</option>
                    <option value="SCENERY">风景 / 壁纸感</option>
                    <option value="SENSITIVE_HINT">疑似敏感提示</option>
                    <option value="VISUAL_ANIME">视觉特征·高二次元分</option>
                    <option value="VISUAL_SCREENSHOT">视觉特征·高截图分</option>
                    <option value="ANALYZED_ONLY">仅已分析图片</option>
                  </select>
                  <select
                    className="select"
                    value={filter.sortBy}
                    onChange={(e) => setFilter((f) => ({ ...f, sortBy: e.target.value as FilterState["sortBy"] }))}
                  >
                    <option value="DATE_DESC">最新修改优先</option>
                    <option value="DATE_ASC">最早修改优先</option>
                    <option value="SIZE_DESC">体积从大到小</option>
                    <option value="NAME_ASC">文件名 A–Z</option>
                  </select>
                  <label className="topbar-check">
                    <input
                      type="checkbox"
                      checked={filter.exifOnly}
                      onChange={(e) => setFilter((f) => ({ ...f, exifOnly: e.target.checked }))}
                    />
                    仅含相机 EXIF
                  </label>
                </div>
                <div className="cols-control">
                  <span>列数</span>
                  <input
                    type="range"
                    min={3}
                    max={7}
                    value={gridCols}
                    onChange={(e) => setGridCols(Number(e.target.value))}
                  />
                </div>
              </div>
            </div>
          )}

          {/* Main Scroll Body */}
          <div className="workspace-scroll">
            {activeTab === "HOME" && (
              <div className="page-wrap">
                {/* Task-first Utility Header with Compact Telemetry Strip */}
                <div className="utility-header">
                  <div className="utility-header-copy">
                    <h1 className="utility-title">选择要整理的本地文件夹</h1>
                    <div className="telemetry-strip">
                      <span className="telemetry-item">
                        已固定目录 <span className="telemetry-value">{boot.pinnedFolders.length}</span>
                      </span>
                      <span className="telemetry-sep" aria-hidden="true" />
                      <span className="telemetry-item">
                        分类目标 <span className="telemetry-value">{boot.categories.length}</span>
                      </span>
                      <span className="telemetry-sep" aria-hidden="true" />
                      <span className="telemetry-item">
                        离线引擎{" "}
                        <span className="telemetry-value">
                          {boot.aiStatus.builtinFaceReady || boot.aiStatus.builtinClassifierReady ? "视觉 + 内置 ONNX" : "本地视觉分桶"}
                        </span>
                      </span>
                    </div>
                  </div>
                  <div className="utility-actions">
                    <button className="btn btn-primary" onClick={() => void browseAndOpenFolder(false)}>
                      <FolderOpen size={15} /> 浏览并整理文件夹
                    </button>
                    <button className="btn" onClick={() => void browseAndOpenFolder(true)}>
                      <Pin size={14} /> 选择并固定
                    </button>
                  </div>
                </div>

                {boot.pinnedFolders.length > 0 && (
                  <section className="page-section">
                    <div className="section-header">
                      <div className="section-title">
                        <span>已固定目录</span>
                        <span className="section-count">{boot.pinnedFolders.length} 个</span>
                      </div>
                    </div>
                    <div className="folder-grid">
                      {boot.pinnedFolders.map((pf) => {
                        const isBound = boundCategoryPaths.has(normalizePathClient(pf.path));
                        return (
                          <div key={pf.path} className="folder-tile" onClick={() => void openFolder(pf.path, pf.includeSubfolders)}>
                            <div className="folder-tile-top">
                              <span className="folder-tile-icon folder-tile-icon--pinned">
                                <Pin size={16} />
                              </span>
                              <div className="folder-tile-info">
                                <div className="folder-tile-head">
                                  <span className="folder-tile-name">{pf.displayName}</span>
                                  <span className="folder-tile-count">已固定</span>
                                </div>
                                <div className="folder-tile-path" title={pf.path}>{pf.path}</div>
                              </div>
                            </div>
                            <div className="folder-tile-foot">
                              <button
                                className={`btn btn-sm ${isBound ? "btn-active" : ""}`}
                                onClick={(e) => {
                                  e.stopPropagation();
                                  if (isBound) {
                                    navigateTo("CATEGORIES");
                                    void refreshCategoryStatuses();
                                  } else {
                                    void handlePromoteFolder(pf.path);
                                  }
                                }}
                                title="将此已有目录一键设为分类目标"
                              >
                                <FolderPlus size={12} /> {isBound ? "已是分类目标" : "设为分类目标"}
                              </button>
                              <div className="folder-tile-foot-right">
                                <button
                                  className="btn btn-sm btn-ghost btn-icon"
                                  onClick={async (e) => {
                                    e.stopPropagation();
                                    await api.unpinFolder(pf.path);
                                    await reloadBootstrap(false);
                                  }}
                                  title="取消固定"
                                  aria-label="取消固定"
                                >
                                  <PinOff size={13} />
                                </button>
                                <span className="folder-tile-arrow" aria-hidden="true">
                                  <ChevronRight size={15} />
                                </span>
                              </div>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </section>
                )}

                {boot.recentFolders.length > 0 && (
                  <section className="page-section">
                    <div className="section-header">
                      <div className="section-title">
                        <span>最近整理</span>
                        <span className="section-count">{Math.min(6, boot.recentFolders.length)} 个</span>
                      </div>
                    </div>
                    <div className="folder-grid">
                      {boot.recentFolders.slice(0, 6).map((rf) => {
                        const isBound = boundCategoryPaths.has(normalizePathClient(rf.path));
                        return (
                          <div key={rf.path} className="folder-tile" onClick={() => void openFolder(rf.path, false)}>
                            <div className="folder-tile-top">
                              <span className="folder-tile-icon">
                                <Clock size={16} />
                              </span>
                              <div className="folder-tile-info">
                                <div className="folder-tile-head">
                                  <span className="folder-tile-name">{rf.displayName}</span>
                                  <span className="folder-tile-count">{rf.itemCount} 项</span>
                                </div>
                                <div className="folder-tile-path" title={rf.path}>{rf.path}</div>
                              </div>
                            </div>
                            <div className="folder-tile-foot">
                              <button
                                className={`btn btn-sm ${isBound ? "btn-active" : ""}`}
                                onClick={(e) => {
                                  e.stopPropagation();
                                  if (isBound) {
                                    navigateTo("CATEGORIES");
                                    void refreshCategoryStatuses();
                                  } else {
                                    void handlePromoteFolder(rf.path);
                                  }
                                }}
                                title="将此已有目录一键设为分类目标"
                              >
                                <FolderPlus size={12} /> {isBound ? "已是分类目标" : "设为分类目标"}
                              </button>
                              <span className="folder-tile-arrow" aria-hidden="true">
                                <ChevronRight size={15} />
                              </span>
                            </div>
                          </div>
                        );
                      })}
                    </div>
                  </section>
                )}

                <section className="page-section">
                  <div className="section-header">
                    <div className="section-title">
                      <span>系统常见媒体目录</span>
                      <span className="section-count">{boot.systemFolders.length} 个</span>
                    </div>
                  </div>
                  <div className="folder-grid">
                    {boot.systemFolders.map((sf) => {
                      const isBound = boundCategoryPaths.has(normalizePathClient(sf.path));
                      const lower = `${sf.displayName} ${sf.path}`.toLowerCase();
                      const FolderIcon = lower.includes("video") || lower.includes("视频")
                        ? Film
                        : lower.includes("picture") || lower.includes("图片")
                          ? ImageIcon
                          : lower.includes("download") || lower.includes("下载")
                            ? Download
                            : FolderOpen;
                      return (
                        <div key={sf.path} className="folder-tile" onClick={() => void openFolder(sf.path, false)}>
                          <div className="folder-tile-top">
                            <span className="folder-tile-icon">
                              <FolderIcon size={16} />
                            </span>
                            <div className="folder-tile-info">
                              <div className="folder-tile-head">
                                <span className="folder-tile-name">{sf.displayName}</span>
                                <span className="folder-tile-count">{sf.mediaCount.toLocaleString()} 项</span>
                              </div>
                              <div className="folder-tile-path" title={sf.path}>{sf.path}</div>
                            </div>
                          </div>
                          <div className="folder-tile-foot">
                            <button
                              className={`btn btn-sm ${isBound ? "btn-active" : ""}`}
                              onClick={(e) => {
                                e.stopPropagation();
                                if (isBound) {
                                  navigateTo("CATEGORIES");
                                  void refreshCategoryStatuses();
                                } else {
                                  void handlePromoteFolder(sf.path);
                                }
                              }}
                              title="将此已有目录一键设为分类目标"
                            >
                              <FolderPlus size={12} /> {isBound ? "已是分类目标" : "设为分类目标"}
                            </button>
                            <span className="folder-tile-arrow" aria-hidden="true">
                              <ChevronRight size={15} />
                            </span>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </section>
              </div>
            )}

            {activeTab === "WORKSPACE" && (
              <>
                {scanning ? (
                  <div className="drop-hint">正在高速并行扫描目录并解析图片尺寸、EXIF 与视频时长…</div>
                ) : filteredItems.length === 0 ? (
                  <div className="drop-hint">
                    <div>当前筛选条件下没有匹配文件</div>
                    <button className="btn" onClick={() => setFilter(DEFAULT_FILTER)}>重置所有筛选条件</button>
                  </div>
                ) : (
                  <div
                    className={`media-grid ${selectedPaths.size > 0 ? "selection-active" : ""}`}
                    style={{ "--grid-cols": gridCols } as React.CSSProperties}
                  >
                    {filteredItems.map((item, idx) => {
                      const selected = selectedPaths.has(item.path);
                      const bucketInfo = BUCKET_META[item.bucket];
                      return (
                        <div
                          key={item.path}
                          className={`media-card ${selected ? "selected" : ""}`}
                          onClick={(e) => {
                            if (e.ctrlKey || e.metaKey || e.shiftKey || selectedPaths.size > 0) {
                              handleTileSelect(idx, e);
                            } else {
                              setTriageIndex(idx);
                            }
                          }}
                          onDoubleClick={() => setTriageIndex(idx)}
                        >
                          <div className="media-thumb-box">
                            {item.mediaType === "VIDEO" ? (
                              <div className={`video-placeholder ${settings.discreetMode ? "discreet-blur" : ""}`}>
                                <span className="video-play-disc">
                                  <Play size={16} />
                                </span>
                                <span className="video-placeholder-ext">{item.ext.toUpperCase()}</span>
                              </div>
                            ) : (
                              <img
                                src={buildThumbUrl(boot.mediaBaseUrl, boot.mediaToken, item.path)}
                                alt={item.name}
                                loading="lazy"
                                className={`media-thumb-img ${settings.discreetMode ? "discreet-blur" : ""}`}
                              />
                            )}

                            <div className="thumb-overlay-top">
                              <span className="bucket-pill">
                                <span className="bucket-dot" style={{ background: bucketInfo.color }} />
                                {bucketInfo.label}
                              </span>
                              <div
                                className="select-circle"
                                onClick={(e) => handleTileSelect(idx, e)}
                                title="选择 / 取消选择（Shift 连选）"
                              >
                                {selected && <Check size={13} strokeWidth={3} />}
                              </div>
                            </div>

                            <div className="thumb-overlay-bottom">
                              {item.visual.hasSensitiveHint ? (
                                <span className="signal-pill signal-pill--danger">
                                  <span className="signal-dot" style={{ background: "var(--danger)" }} />
                                  敏感提示
                                </span>
                              ) : item.visual.vlmSuggestedCategory ? (
                                <span className="signal-pill signal-pill--accent">
                                  <span className="signal-dot" style={{ background: "var(--accent)" }} />
                                  AI→{item.visual.vlmSuggestedCategory}
                                </span>
                              ) : item.visual.faceCount && item.visual.faceCount > 0 ? (
                                <span className="signal-pill signal-pill--success">
                                  <span className="signal-dot" style={{ background: "var(--success)" }} />
                                  人脸 ×{item.visual.faceCount}
                                </span>
                              ) : item.visual.tags.length > 0 ? (
                                <span className="signal-pill">
                                  <span className="signal-dot" style={{ background: "var(--accent)" }} />
                                  {item.visual.tags[0]}
                                </span>
                              ) : (
                                <span />
                              )}
                              {item.mediaType === "VIDEO" && item.durationMs > 0 && (
                                <span className="signal-pill">{formatDuration(item.durationMs)}</span>
                              )}
                            </div>
                          </div>

                          <div className="media-meta">
                            <div className="media-name" title={item.name}>{item.name}</div>
                            <div className="media-sub">
                              <span>{item.width > 0 ? `${item.width}×${item.height}` : item.ext.toUpperCase()}</span>
                              <span>{formatBytes(item.sizeBytes)}</span>
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </>
            )}

            {activeTab === "CATEGORIES" && (
              <CategoriesView
                categories={boot.categories}
                statuses={categoryStatuses}
                defaultCategoryRoot={settings.defaultCategoryRoot}
                hasCustomDefaultRoot={settings.hasCustomDefaultRoot}
                disguisePrivateNames={settings.disguisePrivateNames}
                onAdd={() => setEditingCategory({ open: true, cat: null })}
                onEdit={(cat) => setEditingCategory({ open: true, cat })}
                onQuickRebind={(cat) => void handleQuickRebind(cat)}
                onDelete={async (id) => {
                  await api.deleteCategory(id);
                  await reloadBootstrap(false);
                  showToast("已删除分类目标");
                }}
                onReveal={(path) => void api.revealFile(path)}
                onDiscoverFolders={() => void handleDiscoverExistingFolders()}
                onImportSubfolders={() => void handleImportSubfolders()}
                onCleanEmptyDefaults={(ids) => void handleCleanEmptyDefaults(ids)}
                onPickDefaultRoot={() => void handlePickDefaultRoot()}
                onResetDefaultRoot={() => void handleResetDefaultRoot()}
                onRefreshStatuses={() => void refreshCategoryStatuses()}
              />
            )}

            {activeTab === "AI" && (
              <AiEngineView
                settings={settings}
                aiStatus={boot.aiStatus}
                models={aiModels}
                onUpdateSettings={handleUpdateSettings}
                onRefreshAi={refreshAiData}
                onRevealModelsDir={() => void api.revealFile(boot.aiStatus.modelsDir)}
                onShowToast={(msg) => showToast(msg)}
              />
            )}

            {activeTab === "TRASH" && (
              <TrashView
                entries={trashEntries}
                mediaBaseUrl={boot.mediaBaseUrl}
                mediaToken={boot.mediaToken}
                discreetMode={settings.discreetMode}
                onRestore={async (ids) => {
                  const msg = await api.restoreTrashItems(ids);
                  setTrashEntries(await api.listTrash());
                  await reloadBootstrap(false);
                  showToast(msg);
                }}
                onEmpty={async (ids) => {
                  const msg = await api.emptyTrash(ids);
                  setTrashEntries(await api.listTrash());
                  await reloadBootstrap(false);
                  showToast(msg);
                }}
              />
            )}

            {activeTab === "HISTORY" && (
              <HistoryView records={historyRecords} onUndoBatch={(id) => void handleUndoBatch(id)} />
            )}

            {activeTab === "APPEARANCE" && (
              <AppearanceView
                settings={settings}
                onUpdateSettings={(patch) => void handleUpdateSettings(patch)}
                onPickBackground={async (src) => {
                  const updated = await api.setCustomBackground(src);
                  setBgVersion((v) => v + 1);
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("已应用自定义背景并自动提取主题色");
                }}
                onClearBackground={async () => {
                  const updated = await api.clearCustomBackground();
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("已恢复纯色背景");
                }}
              />
            )}

            {activeTab === "PRIVACY" && (
              <PrivacyView
                settings={settings}
                onUpdateSettings={(patch) => void handleUpdateSettings(patch)}
                onSetPin={async (p) => {
                  const updated = await api.setPin(p);
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("4 位隐私密码已保存");
                }}
                onClearPin={async () => {
                  const updated = await api.clearPin();
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("已清除隐私密码");
                }}
                onSetSecurityQuestion={async (q, a) => {
                  const updated = await api.setSecurityQuestion(q, a);
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("密保问题已加密保存");
                }}
                onGenerateRecoveryCode={async () => {
                  const [code, updated] = await api.generateRecoveryCode();
                  setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
                  showToast("已生成 12 位备用恢复码，请妥善保存");
                  return code;
                }}
              />
            )}

            {activeTab === "ABOUT" && (
              <AboutView
                version={boot.version}
                settings={settings}
                checkingUpdate={checkingUpdate}
                updateResult={updateResult}
                onCheckUpdate={async () => {
                  setCheckingUpdate(true);
                  try {
                    setUpdateResult(await api.checkForUpdates());
                  } finally {
                    setCheckingUpdate(false);
                  }
                }}
              />
            )}
          </div>

          {/* Floating Batch Selection Action Bar */}
          {activeTab === "WORKSPACE" && selectedPaths.size > 0 && (
            <div className="batch-bar">
              <div className="batch-bar-left">
                <span className="batch-count">已选 {selectedPaths.size} 项</span>
                <button className="btn btn-sm" onClick={toggleSelectAll}>
                  {allFilteredSelected ? "全不选" : "全选当前"}
                </button>
                <button className="btn btn-sm" onClick={invertSelection}>反选</button>
              </div>
              <div className="batch-bar-right">
                {boot.categories.slice(0, 6).map((cat) => (
                  <button
                    key={cat.id}
                    className="btn btn-sm"
                    onClick={() => void handleCategorize(Array.from(selectedPaths), cat.id)}
                  >
                    <span className="bucket-dot" style={{ background: cat.colorHex }} />
                    {settings.disguisePrivateNames && cat.isPrivate ? cat.disguisedName : cat.name}
                  </button>
                ))}
                <button
                  className="btn btn-sm btn-primary"
                  onClick={() => setCrossFolderPaths(Array.from(selectedPaths))}
                >
                  <FolderInput size={13} /> 跨目录移动/复制
                </button>
                <button
                  className="btn btn-sm btn-danger"
                  onClick={() => void handleTrash(Array.from(selectedPaths))}
                >
                  <Trash2 size={13} /> 回收站
                </button>
              </div>
            </div>
          )}
        </main>
      </div>

      {/* Fullscreen Triage Mode Overlay */}
      {triageIndex !== null && (
        <TriageView
          items={filteredItems}
          startIndex={triageIndex}
          categories={boot.categories}
          mediaBaseUrl={boot.mediaBaseUrl}
          mediaToken={boot.mediaToken}
          discreetMode={settings.discreetMode}
          disguisePrivateNames={settings.disguisePrivateNames}
          fourWayMode={settings.fourWayMode}
          onToggleDiscreet={() => void handleUpdateSettings({ discreetMode: !settings.discreetMode })}
          onToggleFourWay={() => void handleUpdateSettings({ fourWayMode: !settings.fourWayMode })}
          onCategorize={(path, catId) => handleCategorize([path], catId)}
          onTrash={(path) => handleTrash([path])}
          onOpenCrossFolder={(paths) => setCrossFolderPaths(paths)}
          onRevealFile={(path) => void api.revealFile(path)}
          onUndoLast={() => lastBatchId && void handleUndoBatch(lastBatchId)}
          onClose={() => setTriageIndex(null)}
        />
      )}

      {/* Cross-Folder Transfer Modal */}
      {crossFolderPaths && (
        <CrossFolderModal
          selectedCount={crossFolderPaths.length}
          pinnedFolders={boot.pinnedFolders}
          recentFolders={boot.recentFolders}
          defaultPolicy={settings.conflictPolicy}
          onConfirm={(dest, copy, pol) => void handleCrossTransfer(crossFolderPaths, dest, copy, pol)}
          onClose={() => setCrossFolderPaths(null)}
        />
      )}

      {/* Category Editor Modal */}
      {editingCategory.open && (
        <CategoryEditorModal
          initial={editingCategory.cat}
          defaultCategoryRoot={settings.defaultCategoryRoot}
          onSave={async (cat) => {
            await api.saveCategory(cat);
            setEditingCategory({ open: false, cat: null });
            await reloadBootstrap(false);
            showToast(`已保存分类「${cat.name}」`);
          }}
          onRebindWithMigration={async (catWithOldPath, newPath, migrate) => {
            await api.saveCategory(catWithOldPath);
            const [, msg, batchId] = await api.rebindCategoryFolder(catWithOldPath.id, newPath, migrate);
            setEditingCategory({ open: false, cat: null });
            await reloadBootstrap(false);
            showToast(msg, batchId ?? undefined);
          }}
          onClose={() => setEditingCategory({ open: false, cat: null })}
        />
      )}

      {/* Batch Import Existing Folders Modal */}
      {batchImportModal && (
        <BatchImportFoldersModal
          title={batchImportModal.title}
          subtitle={batchImportModal.subtitle}
          candidates={batchImportModal.candidates}
          boundPaths={boundCategoryPaths}
          onImport={async (paths) => {
            const [, msg] = await api.importFoldersAsCategories(paths);
            await reloadBootstrap(false);
            showToast(msg);
          }}
          onClose={() => setBatchImportModal(null)}
        />
      )}

      {/* Quick Rebind Migration Prompt Modal */}
      {rebindModal && (
        <RebindMigrationModal
          categoryName={rebindModal.cat.name}
          oldPath={rebindModal.cat.targetPath}
          newPath={rebindModal.newPath}
          fileCount={rebindModal.fileCount}
          onDecide={async (migrate) => {
            const target = rebindModal;
            setRebindModal(null);
            const [, msg, batchId] = await api.rebindCategoryFolder(target.cat.id, target.newPath, migrate);
            await reloadBootstrap(false);
            showToast(msg, batchId ?? undefined);
          }}
          onClose={() => setRebindModal(null)}
        />
      )}

      {/* First-Launch Legal Consent Gate */}
      {settings.legalConsentVersion < CURRENT_CONSENT_VERSION && (
        <LegalConsentModal
          onAccept={async (v) => {
            const updated = await api.acceptLegalConsent(v);
            setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
          }}
        />
      )}

      {/* Launch PIN Lock & Dual Recovery Overlay */}
      {locked && settings.hasPin && settings.legalConsentVersion >= CURRENT_CONSENT_VERSION && (
        <PinLockOverlay
          settings={settings}
          onVerifyPin={(p) => api.verifyPin(p)}
          onRecoverQuestion={async (ans, np) => {
            const updated = await api.recoverViaQuestion(ans, np);
            setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
            showToast("已通过密保验证重置密码");
          }}
          onRecoverCode={async (code, np) => {
            const updated = await api.recoverViaCode(code, np);
            setBoot((prev) => (prev ? { ...prev, settings: updated } : prev));
            showToast("已通过恢复码重置密码");
          }}
          onUnlocked={() => setLocked(false)}
        />
      )}

      {/* Action Toast with Quick Undo */}
      {toast && (
        <div className="toast-banner">
          <span>{toast.text}</span>
          {toast.batchId && (
            <button
              className="btn btn-sm btn-primary"
              onClick={() => void handleUndoBatch(toast.batchId!)}
            >
              <RotateCcw size={12} /> 撤销
            </button>
          )}
        </div>
      )}
    </>
  );
};
