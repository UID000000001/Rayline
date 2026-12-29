import React, { useEffect, useState } from "react";
import {
  Check,
  Copy,
  Cpu,
  Download,
  ExternalLink,
  FolderCog,
  FolderInput,
  FolderOpen,
  FolderPlus,
  Image as ImageIcon,
  KeyRound,
  Lock,
  Plus,
  RefreshCw,
  RotateCcw,
  Shield,
  Sparkles,
  Trash2,
  Upload,
} from "lucide-react";
import {
  api,
  buildThumbUrl,
  openExternalLink,
  pickFileDialog,
  pickImageDialog,
} from "../api";
import {
  ACCENT_PRESETS,
  AUTHOR_URL,
  ISSUES_URL,
  LEGAL_TEXTS,
  RELEASES_URL,
  REPO_URL,
  formatBytes,
  type AiCapabilitiesStatus,
  type AiModelInfo,
  type CategoryFolderStatus,
  type CategoryTarget,
  type ConflictPolicy,
  type OperationRecord,
  type PublicSettings,
  type SettingsPatch,
  type TrashEntry,
  type UpdateCheckResult,
  type VlmTestResult,
} from "../types";
import { RaylineLogo } from "./RaylineLogo";

export const CategoriesView: React.FC<{
  categories: CategoryTarget[];
  statuses: Record<string, CategoryFolderStatus>;
  defaultCategoryRoot: string;
  hasCustomDefaultRoot: boolean;
  disguisePrivateNames: boolean;
  onAdd: () => void;
  onEdit: (cat: CategoryTarget) => void;
  onQuickRebind: (cat: CategoryTarget) => void;
  onDelete: (id: string) => void;
  onReveal: (path: string) => void;
  onDiscoverFolders: () => void;
  onImportSubfolders: () => void;
  onCleanEmptyDefaults: (ids: string[]) => void;
  onPickDefaultRoot: () => void;
  onResetDefaultRoot: () => void;
  onRefreshStatuses: () => void;
}> = ({
  categories,
  statuses,
  defaultCategoryRoot,
  hasCustomDefaultRoot,
  disguisePrivateNames,
  onAdd,
  onEdit,
  onQuickRebind,
  onDelete,
  onReveal,
  onDiscoverFolders,
  onImportSubfolders,
  onCleanEmptyDefaults,
  onPickDefaultRoot,
  onResetDefaultRoot,
  onRefreshStatuses,
}) => {
  const [confirmClean, setConfirmClean] = useState(false);

  const emptyDefaultIds = categories
    .filter((c) => {
      const st = statuses[c.id];
      return st ? st.isDefaultPreset && (!st.exists || st.mediaCount === 0) : false;
    })
    .map((c) => c.id);

  return (
    <div className="page-wrap">
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <span>分类目标</span>
            <span className="section-count">{categories.length} 个已配置</span>
          </div>
          <div className="section-actions">
            <button className="btn" onClick={onDiscoverFolders} title="自动发现系统与磁盘中已有的媒体文件夹并批量勾选导入">
              <FolderPlus size={14} /> 导入已有目录
            </button>
            <button className="btn" onClick={onImportSubfolders} title="选择一个总目录，一键批量导入其所有子文件夹为分类目标">
              <FolderInput size={14} /> 导入子目录
            </button>
            {emptyDefaultIds.length > 0 && (
              <button
                className="btn btn-warning"
                onClick={() => setConfirmClean(true)}
                title="仅从分类列表移除未使用的空默认分类，绝不删除磁盘文件"
              >
                <Trash2 size={14} /> 清理空默认 ({emptyDefaultIds.length})
              </button>
            )}
            <button className="btn btn-icon" onClick={onRefreshStatuses} title="刷新各目录文件数与状态">
              <RefreshCw size={14} />
            </button>
            <button className="btn btn-primary" onClick={onAdd}>
              <Plus size={14} /> 新建 / 绑定分类
            </button>
          </div>
        </div>

        {confirmClean && emptyDefaultIds.length > 0 && (
          <div className="inline-banner">
            <span>
              将从分类列表移除 <strong>{emptyDefaultIds.length}</strong> 个未使用的空默认预设分类（<strong>绝不删除</strong>硬盘上任何文件或目录）。
            </span>
            <div className="section-actions">
              <button className="btn btn-sm" onClick={() => setConfirmClean(false)}>取消</button>
              <button
                className="btn btn-sm btn-primary"
                onClick={() => {
                  onCleanEmptyDefaults(emptyDefaultIds);
                  setConfirmClean(false);
                }}
              >
                确认清理
              </button>
            </div>
          </div>
        )}

        <div className="default-root-bar">
          <div className="list-row-body">
            <div className="list-row-title">
              <FolderCog size={14} />
              <span>新建分类默认总目录</span>
              <span className="status-tag status-tag--muted">
                {hasCustomDefaultRoot ? "已自定义" : "系统默认"}
              </span>
            </div>
            <div className="folder-tile-path" title={defaultCategoryRoot}>
              {defaultCategoryRoot}
            </div>
          </div>
          <div className="section-actions">
            <button className="btn btn-sm" onClick={onPickDefaultRoot}>更改总目录</button>
            {hasCustomDefaultRoot && (
              <button className="btn btn-sm btn-ghost" onClick={onResetDefaultRoot}>恢复默认</button>
            )}
          </div>
        </div>

        <div className="surface-list">
          {categories.map((cat) => {
            const st = statuses[cat.id];
            const statusClass = !st
              ? ""
              : st.exists && st.mediaCount > 0
                ? "status-tag--success"
                : st.exists
                  ? "status-tag--warning"
                  : "status-tag--muted";
            const statusLabel = !st
              ? null
              : st.exists && st.mediaCount > 0
                ? `已有 · ${st.mediaCount} 项`
                : st.exists
                  ? "空目录"
                  : "未创建";

            const dirArrow: Record<string, string> = {
              UP: "↑ W",
              RIGHT: "→ D",
              LEFT: "← A",
              DOWN: "↓ S",
            };

            return (
              <div key={cat.id} className="list-row">
                <div className="list-row-main">
                  <span className="cat-icon-box">
                    <span className="cat-swatch" style={{ background: cat.colorHex }} />
                  </span>
                  <div className="list-row-body">
                    <div className="list-row-title">
                      <span>{disguisePrivateNames && cat.isPrivate ? cat.disguisedName : cat.name}</span>
                      {statusLabel && (
                        <span className={`status-tag ${statusClass}`}>{statusLabel}</span>
                      )}
                      {cat.createNoMedia && <span className="meta-chip">.nomedia</span>}
                      {cat.isPrivate && <span className="meta-chip">私密</span>}
                    </div>
                    <div className="folder-tile-path" title={cat.targetPath}>
                      {cat.targetPath}
                    </div>
                  </div>
                </div>
                <div className="cat-key-col" aria-label="快捷键绑定">
                  {cat.hotkey && (
                    <kbd className="kbd-key" title={`精分数字快捷键 ${cat.hotkey}`}>
                      {cat.hotkey}
                    </kbd>
                  )}
                  {cat.gestureDirection && (
                    <kbd className="kbd-key" title={`四向快划方向 ${cat.gestureDirection}`}>
                      {dirArrow[cat.gestureDirection] ?? cat.gestureDirection}
                    </kbd>
                  )}
                </div>
                <div className="list-row-actions">
                  <button
                    className="btn btn-sm"
                    onClick={() => onQuickRebind(cat)}
                    title="换绑到电脑上原本已有的文件夹（旧目录有文件时自动提示是否一并迁移）"
                  >
                    <FolderInput size={13} /> 换目录
                  </button>
                  <button className="btn btn-sm btn-icon" onClick={() => onReveal(cat.targetPath)} title="在资源管理器中打开">
                    <FolderOpen size={13} />
                  </button>
                  <button className="btn btn-sm" onClick={() => onEdit(cat)}>编辑</button>
                  <button className="btn btn-sm btn-icon btn-danger" onClick={() => onDelete(cat.id)} title="删除分类">
                    <Trash2 size={13} />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
};

export const AiEngineView: React.FC<{
  settings: PublicSettings;
  aiStatus: AiCapabilitiesStatus;
  models: AiModelInfo[];
  onUpdateSettings: (patch: SettingsPatch) => Promise<void>;
  onRefreshAi: () => Promise<void>;
  onRevealModelsDir: () => void;
  onShowToast: (msg: string) => void;
}> = ({
  settings,
  aiStatus,
  models,
  onUpdateSettings,
  onRefreshAi,
  onRevealModelsDir,
  onShowToast,
}) => {
  const [downloadingId, setDownloadingId] = useState<string | null>(null);
  const [importingCustom, setImportingCustom] = useState(false);

  const [vlmProvider, setVlmProvider] = useState(settings.vlmProvider || "OLLAMA");
  const [vlmBaseUrl, setVlmBaseUrl] = useState(settings.vlmBaseUrl || "http://127.0.0.1:11434");
  const [vlmModel, setVlmModel] = useState(settings.vlmModel || "qwen2.5vl:7b");
  const [vlmApiKey, setVlmApiKey] = useState("");
  const [testingVlm, setTestingVlm] = useState(false);
  const [vlmTestResult, setVlmTestResult] = useState<VlmTestResult | null>(null);

  useEffect(() => {
    setVlmProvider(settings.vlmProvider || "OLLAMA");
    setVlmBaseUrl(settings.vlmBaseUrl || "http://127.0.0.1:11434");
    setVlmModel(settings.vlmModel || "qwen2.5vl:7b");
  }, [settings.vlmProvider, settings.vlmBaseUrl, settings.vlmModel]);

  const isLocalhost = /^https?:\/\/(127\.0\.0\.1|localhost|\[::1\])(?::\d+)?/i.test(vlmBaseUrl.trim());

  const handleDownloadModel = async (m: AiModelInfo) => {
    setDownloadingId(m.id);
    try {
      await api.downloadAiModel(m.id, settings.aiHfMirror);
      await onRefreshAi();
      onShowToast(`已下载并通过 SHA-256 校验：${m.name}`);
    } catch (err) {
      onShowToast(`模型下载失败：${String(err)}`);
    } finally {
      setDownloadingId(null);
    }
  };

  const handleDeleteModel = async (m: AiModelInfo) => {
    try {
      await api.deleteAiModel(m.id);
      await onRefreshAi();
      onShowToast(`已移除扩展模型：${m.name}`);
    } catch (err) {
      onShowToast(`删除失败：${String(err)}`);
    }
  };

  const handleImportCustomOnnx = async () => {
    const onnxPath = await pickFileDialog("选择自定义 ONNX 模型文件 (.onnx)", "ONNX 模型", ["onnx"]);
    if (!onnxPath) return;
    const labelsPath = await pickFileDialog(
      "可选：选择对应标签文件 (.txt / .csv / .json)，点击取消可跳过",
      "标签文件",
      ["txt", "csv", "json"]
    );
    setImportingCustom(true);
    try {
      const info = await api.importCustomOnnxModel(onnxPath, labelsPath);
      await onRefreshAi();
      onShowToast(`已导入自定义 ONNX 模型：${info.name}`);
    } catch (err) {
      onShowToast(`导入失败：${String(err)}`);
    } finally {
      setImportingCustom(false);
    }
  };

  const handleTestVlm = async () => {
    setTestingVlm(true);
    setVlmTestResult(null);
    try {
      const res = await api.fetchVlmModels(vlmProvider, vlmBaseUrl.trim(), vlmApiKey.trim());
      setVlmTestResult(res);
      if (res.ok && res.models.length > 0 && !res.models.includes(vlmModel)) {
        setVlmModel(res.models[0]);
      }
    } catch (err) {
      setVlmTestResult({ ok: false, message: String(err), models: [] });
    } finally {
      setTestingVlm(false);
    }
  };

  const handleSaveVlm = async () => {
    const patch: SettingsPatch = {
      vlmProvider,
      vlmBaseUrl: vlmBaseUrl.trim(),
      vlmModel: vlmModel.trim(),
    };
    if (vlmApiKey.trim()) {
      patch.vlmApiKey = vlmApiKey.trim();
    }
    await onUpdateSettings(patch);
    setVlmApiKey("");
    await onRefreshAi();
    onShowToast("本机视觉大模型配置已保存");
  };

  const renderStatusTag = (ready: boolean, okText: string, offText: string) => (
    <span className={`status-tag ${ready ? "status-tag--success" : "status-tag--muted"}`}>
      {ready ? okText : offText}
    </span>
  );

  return (
    <div className="page-wrap">
      {/* Section 1: 4-Layer Engine Capabilities (Flat Canvas -> 2x2 Grid, no outer box) */}
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <Cpu size={16} />
            <span>四层离线视觉与 AI 引擎</span>
          </div>
          <div className="section-actions">
            <button className="btn btn-sm" onClick={onRevealModelsDir}>
              <FolderOpen size={13} /> 打开模型目录
            </button>
            <button className="btn btn-sm" onClick={() => void onRefreshAi()}>
              <RefreshCw size={13} /> 刷新状态
            </button>
          </div>
        </div>

        <div className="engine-grid">
          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title">
                <span className="layer-num">00</span>
                <span>本地像素视觉特征</span>
              </span>
              {renderStatusTag(aiStatus.visualEngineReady, "毫秒级就绪", "不可用")}
            </div>
            <div className="engine-card-desc">
              零模型依赖的纯像素统计：色相/饱和度分布、边缘线条密度、水平文字行峰值与肤色占比；始终保留，可在工作区一键触发。
            </div>
          </div>

          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title">
                <span className="layer-num">01</span>
                <span>Windows 原生离线 OCR</span>
              </span>
              {renderStatusTag(aiStatus.windowsOcrAvailable, "原生可用", "非 Windows")}
            </div>
            <div className="engine-card-desc">
              调用 Windows 10/11 系统内置 WinRT OCR 识别中英文截图与表情包文字，零额外体积。
            </div>
            <div className="engine-card-controls">
              <label className="topbar-check">
                <input
                  type="checkbox"
                  className="toggle-switch"
                  checked={settings.aiUseWindowsOcr}
                  onChange={(e) => void onUpdateSettings({ aiUseWindowsOcr: e.target.checked })}
                />
                本地 AI 识别时启用 Windows 原生 OCR
              </label>
            </div>
          </div>

          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title">
                <span className="layer-num">02</span>
                <span>纯 Rust ONNX 神经网络</span>
              </span>
              {renderStatusTag(
                aiStatus.builtinFaceReady || aiStatus.builtinClassifierReady,
                `内置 ${(aiStatus.builtinFaceReady ? 1 : 0) + (aiStatus.builtinClassifierReady ? 1 : 0)}/2 · 扩展 ${(aiStatus.animeExtReady ? 1 : 0) + (aiStatus.ratingExtReady ? 1 : 0) + aiStatus.customOnnxCount}`,
                "待加载"
              )}
            </div>
            <div className="engine-card-desc">
              随包内置 YuNet 人脸检测与 MobileNetV2 1000 类图像标签，零外部 DLL；支持按需下载扩展模型与自定义导入。
            </div>
            <div className="engine-card-controls">
              <label className="topbar-check">
                <input
                  type="checkbox"
                  className="toggle-switch"
                  checked={settings.aiUseOnnxBuiltin}
                  onChange={(e) => void onUpdateSettings({ aiUseOnnxBuiltin: e.target.checked })}
                />
                启用内置 ONNX
              </label>
              <label className="topbar-check">
                <input
                  type="checkbox"
                  className="toggle-switch"
                  checked={settings.aiUseExtensionModels}
                  onChange={(e) => void onUpdateSettings({ aiUseExtensionModels: e.target.checked })}
                />
                启用扩展/自定义 ONNX
              </label>
            </div>
          </div>

          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title">
                <span className="layer-num">04</span>
                <span>本机视觉大模型 API</span>
              </span>
              {renderStatusTag(settings.vlmEnabled, `已启用 · ${settings.vlmModel || "未选"}`, "按需开启")}
            </div>
            <div className="engine-card-desc">
              对接本机 Ollama / LM Studio（如 Qwen2.5-VL、MiniCPM-V），结合你的真实分类列表输出归类建议与摘要。
            </div>
            <div className="engine-card-controls">
              <label className="topbar-check">
                <input
                  type="checkbox"
                  className="toggle-switch"
                  checked={settings.vlmEnabled}
                  onChange={(e) => void onUpdateSettings({ vlmEnabled: e.target.checked })}
                />
                本地 AI 识别时叠加视觉大模型
              </label>
            </div>
          </div>
        </div>
      </section>

      {/* Section 2: ONNX Model Catalog (Single-layer surface-list) */}
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <Sparkles size={16} />
            <span>ONNX 模型库与可选扩展包</span>
            <span className="section-count">SHA-256 严格校验</span>
          </div>
          <div className="section-actions">
            <label className="topbar-check">
              <input
                type="checkbox"
                checked={settings.aiHfMirror}
                onChange={(e) => void onUpdateSettings({ aiHfMirror: e.target.checked })}
              />
              国内镜像 (hf-mirror.com)
            </label>
            <button className="btn btn-sm" disabled={importingCustom} onClick={() => void handleImportCustomOnnx()}>
              <Upload size={13} /> {importingCustom ? "导入中…" : "导入自定义 .onnx"}
            </button>
          </div>
        </div>

        <div className="surface-list">
          {models.map((m) => (
            <div key={m.id} className="list-row">
              <div className="list-row-body">
                <div className="list-row-title">
                  <span>{m.name}</span>
                  <span className="meta-chip">
                    {m.category === "BUILTIN" ? "内置" : m.category === "CUSTOM" ? "自定义" : "扩展包"}
                  </span>
                  <span className="meta-chip">{m.sizeMb.toFixed(m.sizeMb < 1 ? 2 : 1)} MB</span>
                  {renderStatusTag(m.installed, "已就绪", "未下载")}
                </div>
                <div className="list-row-sub">{m.description}</div>
                <div className="folder-tile-path">
                  {m.filename}{m.activePath ? ` · ${m.activePath}` : ""}
                </div>
              </div>
              <div className="list-row-actions">
                {!m.installed && m.downloadUrlHf && (
                  <button
                    className="btn btn-sm"
                    disabled={downloadingId !== null}
                    onClick={() => void handleDownloadModel(m)}
                  >
                    <Download size={13} />
                    {downloadingId === m.id ? "下载校验中…" : "下载模型"}
                  </button>
                )}
                {m.installed && !m.builtin && (
                  <button className="btn btn-sm btn-danger" onClick={() => void handleDeleteModel(m)} title="删除已下载模型">
                    <Trash2 size={13} /> 删除
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Section 3: Local Vision LLM Configuration */}
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <span>本机视觉大模型接口配置</span>
          </div>
          <div className="section-actions">
            <button
              className="btn btn-sm"
              onClick={() => {
                setVlmProvider("OLLAMA");
                setVlmBaseUrl("http://127.0.0.1:11434");
                setVlmModel("qwen2.5vl:7b");
              }}
            >
              预设：Ollama 本机
            </button>
            <button
              className="btn btn-sm"
              onClick={() => {
                setVlmProvider("OPENAI_COMPAT");
                setVlmBaseUrl("http://127.0.0.1:1234/v1");
                setVlmModel("qwen2.5-vl-7b-instruct");
              }}
            >
              预设：LM Studio 本机
            </button>
          </div>
        </div>

        <div className="surface-panel">
          <div className="form-grid-3">
            <div className="field-group">
              <label className="field-label">协议类型</label>
              <select
                className="select"
                value={vlmProvider}
                onChange={(e) => setVlmProvider(e.target.value)}
              >
                <option value="OLLAMA">Ollama 原生 (/api/chat)</option>
                <option value="OPENAI_COMPAT">OpenAI 兼容 (/chat/completions)</option>
              </select>
            </div>

            <div className="field-group">
              <label className="field-label">服务地址 Base URL</label>
              <input
                className="input"
                value={vlmBaseUrl}
                onChange={(e) => setVlmBaseUrl(e.target.value)}
                placeholder="http://127.0.0.1:11434"
              />
            </div>

            <div className="field-group">
              <label className="field-label">视觉模型名称</label>
              <input
                className="input"
                list="vlm-discovered-models"
                value={vlmModel}
                onChange={(e) => setVlmModel(e.target.value)}
                placeholder="例如 qwen2.5vl:7b / minicpm-v"
              />
              {vlmTestResult && vlmTestResult.models.length > 0 && (
                <datalist id="vlm-discovered-models">
                  {vlmTestResult.models.map((m) => (
                    <option key={m} value={m} />
                  ))}
                </datalist>
              )}
            </div>
          </div>

          <div className="form-row-end">
            <div className="field-group">
              <label className="field-label">
                API Key（本机 Ollama / LM Studio 留空即可{settings.hasVlmApiKey ? " · 已保存密钥" : ""}）
              </label>
              <input
                className="input"
                type="password"
                value={vlmApiKey}
                onChange={(e) => setVlmApiKey(e.target.value)}
                placeholder={settings.hasVlmApiKey ? "留空保持现有密钥不变，输入新值可覆盖" : "可选：仅当服务需要鉴权时填写"}
              />
            </div>
            <div className="section-actions">
              <button className="btn" disabled={testingVlm} onClick={() => void handleTestVlm()}>
                <RefreshCw size={14} /> {testingVlm ? "连接中…" : "拉取模型 & 测试连接"}
              </button>
              <button className="btn btn-primary" onClick={() => void handleSaveVlm()}>
                保存配置
              </button>
            </div>
          </div>

          <div className="section-header" style={{ fontSize: "var(--text-xs)" }}>
            <span style={{ color: isLocalhost ? "var(--success)" : "var(--warning)", fontWeight: 600 }}>
              {isLocalhost
                ? "✓ 本机回环地址（127.0.0.1 / localhost），缩略图仅在本机推理，不上传外网。"
                : "⚠ 非本机地址：启用后缩略图将发送至该地址，请注意隐私边界。"}
            </span>
            {vlmTestResult && (
              <span style={{ color: vlmTestResult.ok ? "var(--success)" : "var(--danger)", fontWeight: 600 }}>
                {vlmTestResult.ok ? "✓ " : "✕ "}
                {vlmTestResult.message}
              </span>
            )}
          </div>

          {vlmTestResult && vlmTestResult.models.length > 0 && (
            <div className="section-actions">
              <span className="section-count">已发现本机模型：</span>
              {vlmTestResult.models.slice(0, 12).map((m) => (
                <button
                  key={m}
                  className={`chip ${vlmModel === m ? "active" : ""}`}
                  onClick={() => setVlmModel(m)}
                >
                  {m}
                </button>
              ))}
            </div>
          )}
        </div>
      </section>
    </div>
  );
};

export const TrashView: React.FC<{
  entries: TrashEntry[];
  mediaBaseUrl: string;
  mediaToken: string;
  discreetMode: boolean;
  onRestore: (ids: string[]) => void;
  onEmpty: (ids: string[]) => void;
}> = ({ entries, mediaBaseUrl, mediaToken, discreetMode, onRestore, onEmpty }) => (
  <div className="page-wrap">
    <section className="page-section">
      <div className="section-header">
        <div className="section-title">
          <span>待删除回收站</span>
          <span className="section-count">{entries.length} 项暂存</span>
        </div>
        <div className="section-actions">
          <button className="btn" disabled={entries.length === 0} onClick={() => onRestore([])}>
            <RotateCcw size={14} /> 全部原路还原
          </button>
          <button className="btn btn-danger" disabled={entries.length === 0} onClick={() => onEmpty([])}>
            <Trash2 size={14} /> 永久清空回收站
          </button>
        </div>
      </div>

      {entries.length === 0 ? (
        <div className="drop-hint">回收站为空，标记删除的文件会先安全暂存在 .Rayline_Trash 中。</div>
      ) : (
        <div className="surface-list">
          {entries.map((entry) => (
            <div key={entry.id} className="list-row">
              <div className="list-row-main">
                <img
                  src={buildThumbUrl(mediaBaseUrl, mediaToken, entry.trashPath)}
                  alt={entry.fileName}
                  className={discreetMode ? "discreet-blur" : ""}
                  style={{ width: 52, height: 40, objectFit: "cover", borderRadius: "var(--radius-sm)", background: "#0d0e11", flexShrink: 0 }}
                />
                <div className="list-row-body">
                  <div className="list-row-title">{entry.fileName}</div>
                  <div className="folder-tile-path">
                    原位置：{entry.originalPath} · {formatBytes(entry.sizeBytes)}
                  </div>
                </div>
              </div>
              <div className="list-row-actions">
                <button className="btn btn-sm" onClick={() => onRestore([entry.id])}>还原</button>
                <button className="btn btn-sm btn-danger" onClick={() => onEmpty([entry.id])}>彻底删除</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </section>
  </div>
);

export const HistoryView: React.FC<{
  records: OperationRecord[];
  onUndoBatch: (batchId: string) => void;
}> = ({ records, onUndoBatch }) => {
  const grouped = React.useMemo(() => {
    const map = new Map<string, OperationRecord[]>();
    for (const r of records) {
      const list = map.get(r.batchId) ?? [];
      list.push(r);
      map.set(r.batchId, list);
    }
    return Array.from(map.entries());
  }, [records]);

  return (
    <div className="page-wrap">
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <span>操作历史与整批撤销</span>
            <span className="section-count">{grouped.length} 个批次</span>
          </div>
        </div>

        {grouped.length === 0 ? (
          <div className="drop-hint">暂无文件整理记录。</div>
        ) : (
          <div className="surface-list">
            {grouped.map(([batchId, ops]) => {
              const first = ops[0];
              const allUndone = ops.every((o) => o.undone);
              return (
                <div key={batchId} className="list-row" style={{ opacity: allUndone ? 0.55 : 1 }}>
                  <div className="list-row-body">
                    <div className="list-row-title">
                      <span>{first.label}</span>
                      <span className="meta-chip">{ops.length} 项</span>
                      {allUndone && <span className="status-tag status-tag--muted">已撤销</span>}
                    </div>
                    <div className="list-row-sub tabular">
                      {new Date(first.timestampMs).toLocaleString()} · 示例：{first.sourcePath.split(/[\\/]/).pop()}
                    </div>
                  </div>
                  <div className="list-row-actions">
                    <button
                      className="btn btn-sm"
                      disabled={allUndone}
                      onClick={() => onUndoBatch(batchId)}
                    >
                      <RotateCcw size={13} /> 整批撤销
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </section>
    </div>
  );
};

export const PrivacyView: React.FC<{
  settings: PublicSettings;
  onUpdateSettings: (patch: Partial<PublicSettings>) => void;
  onSetPin: (pin: string) => Promise<void>;
  onClearPin: () => Promise<void>;
  onSetSecurityQuestion: (q: string, a: string) => Promise<void>;
  onGenerateRecoveryCode: () => Promise<string>;
}> = ({
  settings,
  onUpdateSettings,
  onSetPin,
  onClearPin,
  onSetSecurityQuestion,
  onGenerateRecoveryCode,
}) => {
  const [pinInput, setPinInput] = useState("");
  const [qText, setQText] = useState(settings.securityQuestion || "");
  const [aText, setAText] = useState("");
  const [latestCode, setLatestCode] = useState<string | null>(null);
  const [copied, setCopied] = useState(false);

  return (
    <div className="page-wrap">
      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <Shield size={16} />
            <span>隐私防护与文件安全策略</span>
          </div>
        </div>

        <div className="surface-panel">
          <div className="setting-row">
            <div className="list-row-body">
              <div className="list-row-title">防社死模糊遮罩（老板键 B）</div>
              <div className="list-row-sub">
                开启后所有缩略图与大图自动高斯模糊，精分模式按住空格或鼠标可临时预览
              </div>
            </div>
            <input
              type="checkbox"
              className="toggle-switch"
              checked={settings.discreetMode}
              onChange={(e) => onUpdateSettings({ discreetMode: e.target.checked })}
            />
          </div>

          <div className="setting-row">
            <div className="list-row-body">
              <div className="list-row-title">敏感分类名称伪装</div>
              <div className="list-row-sub">
                将标为私密的分类名称替换为伪装名（如「私密收藏」→「系统归档」）
              </div>
            </div>
            <input
              type="checkbox"
              className="toggle-switch"
              checked={settings.disguisePrivateNames}
              onChange={(e) => onUpdateSettings({ disguisePrivateNames: e.target.checked })}
            />
          </div>

          <div className="setting-row">
            <div className="list-row-body">
              <div className="list-row-title">默认同名文件冲突策略</div>
              <div className="list-row-sub">目标目录已存在同名文件时的默认处理方式</div>
            </div>
            <select
              className="select"
              value={settings.conflictPolicy}
              onChange={(e) => onUpdateSettings({ conflictPolicy: e.target.value as ConflictPolicy })}
            >
              <option value="AUTO_RENAME">自动重命名（推荐）</option>
              <option value="SKIP">跳过</option>
              <option value="OVERWRITE">覆盖</option>
            </select>
          </div>
        </div>
      </section>

      <section className="page-section">
        <div className="section-header">
          <div className="section-title">
            <Lock size={16} />
            <span>4 位隐私密码与双重找回</span>
          </div>
          <span className={`status-tag ${settings.hasPin ? "status-tag--success" : "status-tag--muted"}`}>
            {settings.hasPin ? "已开启密码保护" : "未设置密码"}
          </span>
        </div>

        <div className="surface-panel">
          <div className="section-actions">
            <input
              className="input"
              type="password"
              maxLength={4}
              value={pinInput}
              onChange={(e) => setPinInput(e.target.value.replace(/\D/g, ""))}
              placeholder={settings.hasPin ? "输入新 4 位密码以修改" : "设置 4 位数字密码"}
              style={{ width: 220 }}
            />
            <button
              className="btn btn-primary"
              disabled={pinInput.length !== 4}
              onClick={async () => {
                await onSetPin(pinInput);
                setPinInput("");
              }}
            >
              {settings.hasPin ? "修改密码" : "设置密码"}
            </button>
            {settings.hasPin && (
              <button className="btn btn-danger" onClick={() => void onClearPin()}>
                清除密码
              </button>
            )}
          </div>

          {settings.hasPin && (
            <div className="setting-row">
              <div className="list-row-body">
                <div className="list-row-title">启动折光归序时要求验证密码</div>
                <div className="list-row-sub">每次打开电脑版客户端先输入 4 位密码才能进入</div>
              </div>
              <input
                type="checkbox"
                className="toggle-switch"
                checked={settings.appLockOnLaunch}
                onChange={(e) => onUpdateSettings({ appLockOnLaunch: e.target.checked })}
              />
            </div>
          )}
        </div>

        <div className="form-grid-2">
          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title" style={{ display: "inline-flex", alignItems: "center", gap: "var(--space-1-5)" }}>
                <KeyRound size={14} /> 找回方式一：密保问题
              </span>
              {settings.hasSecurityQuestion && <span className="status-tag status-tag--success">已设置</span>}
            </div>
            <input
              className="input"
              value={qText}
              onChange={(e) => setQText(e.target.value)}
              placeholder="例如：我最喜欢的动漫角色？"
            />
            <input
              className="input"
              value={aText}
              onChange={(e) => setAText(e.target.value)}
              placeholder="密保答案（加盐 SHA-256 哈希存储）"
            />
            <button
              className="btn"
              disabled={qText.trim().length < 2 || !aText.trim()}
              onClick={async () => {
                await onSetSecurityQuestion(qText, aText);
                setAText("");
              }}
            >
              保存密保问题
            </button>
          </div>

          <div className="engine-card">
            <div className="engine-card-head">
              <span className="engine-card-title" style={{ display: "inline-flex", alignItems: "center", gap: "var(--space-1-5)" }}>
                <Shield size={14} /> 找回方式二：12 位备用恢复码
              </span>
              {settings.hasRecoveryCode && <span className="status-tag status-tag--success">已生成</span>}
            </div>
            <div className="engine-card-desc">
              可与密保同时开启，忘密码时完成任一验证即可无损重置密码。
            </div>
            {latestCode && (
              <div
                style={{
                  display: "flex",
                  alignItems: "center",
                  justifyContent: "space-between",
                  padding: "var(--space-2) var(--space-3)",
                  borderRadius: "var(--radius-sm)",
                  background: "var(--accent-soft)",
                  fontFamily: "var(--font-mono)",
                  fontWeight: 700,
                  fontSize: "var(--text-base)",
                }}
              >
                <span>{latestCode}</span>
                <button
                  className="btn btn-sm btn-icon"
                  onClick={() => {
                    void navigator.clipboard.writeText(latestCode);
                    setCopied(true);
                    setTimeout(() => setCopied(false), 1800);
                  }}
                >
                  {copied ? <Check size={14} /> : <Copy size={14} />}
                </button>
              </div>
            )}
            <button
              className="btn"
              onClick={async () => {
                const c = await onGenerateRecoveryCode();
                setLatestCode(c);
              }}
            >
              {settings.hasRecoveryCode ? "重新生成 12 位恢复码" : "生成 12 位恢复码"}
            </button>
          </div>
        </div>
      </section>
    </div>
  );
};

export const AppearanceView: React.FC<{
  settings: PublicSettings;
  onUpdateSettings: (patch: Partial<PublicSettings>) => void;
  onPickBackground: (path: string) => Promise<void>;
  onClearBackground: () => Promise<void>;
}> = ({ settings, onUpdateSettings, onPickBackground, onClearBackground }) => (
  <div className="page-wrap">
    <section className="page-section">
      <div className="section-header">
        <div className="section-title">浅色 / 深色模式</div>
      </div>
      <div className="surface-panel">
        <div className="section-actions">
          {[
            ["DARK", "深色模式（中性石墨）"],
            ["LIGHT", "浅色模式（中性纸白）"],
            ["SYSTEM", "跟随系统"],
            ["AUTO_BG", "随背景明暗自动优化"],
          ].map(([mode, label]) => (
            <button
              key={mode}
              className={`btn ${settings.themeMode === mode ? "btn-primary" : ""}`}
              onClick={() => onUpdateSettings({ themeMode: mode })}
            >
              {label}
            </button>
          ))}
        </div>
      </div>
    </section>

    <section className="page-section">
      <div className="section-header">
        <div className="section-title">自定义背景图与智能取色</div>
        <div className="section-actions">
          <button
            className="btn btn-primary"
            onClick={async () => {
              const picked = await pickImageDialog("选择自定义背景图片");
              if (picked) await onPickBackground(picked);
            }}
          >
            <ImageIcon size={14} /> 选择背景图片
          </button>
          {settings.hasBgImage && (
            <button className="btn btn-danger" onClick={() => void onClearBackground()}>
              恢复纯色
            </button>
          )}
        </div>
      </div>

      <div className="surface-panel">
        {settings.bgExtractedPalette.length > 0 && (
          <div className="field-group">
            <label className="field-label">
              从背景自动提取的和谐主题色（推荐{settings.bgIsDarkRecommended ? "深色" : "浅色"}字色模式）
            </label>
            <div className="section-actions">
              {settings.bgExtractedPalette.map((hex) => (
                <button
                  key={hex}
                  className={`swatch-dot ${settings.accentHex.toUpperCase() === hex.toUpperCase() ? "active" : ""}`}
                  style={{ background: hex }}
                  onClick={() => onUpdateSettings({ accentHex: hex })}
                  title={hex}
                />
              ))}
            </div>
          </div>
        )}

        {settings.hasBgImage && (
          <div className="form-grid-3">
            <div className="field-group">
              <label className="field-label tabular">防反差遮罩强度：{Math.round(settings.bgScrimAlpha * 100)}%</label>
              <input
                type="range"
                min={0.1}
                max={0.85}
                step={0.02}
                value={settings.bgScrimAlpha}
                onChange={(e) => onUpdateSettings({ bgScrimAlpha: parseFloat(e.target.value) })}
              />
            </div>
            <div className="field-group">
              <label className="field-label tabular">背景模糊度：{Math.round(settings.bgBlurPx)} px</label>
              <input
                type="range"
                min={0}
                max={28}
                step={1}
                value={settings.bgBlurPx}
                onChange={(e) => onUpdateSettings({ bgBlurPx: parseFloat(e.target.value) })}
              />
            </div>
            <div className="field-group">
              <label className="field-label tabular">卡片不透明度：{Math.round(settings.cardOpacity * 100)}%</label>
              <input
                type="range"
                min={0.55}
                max={0.98}
                step={0.02}
                value={settings.cardOpacity}
                onChange={(e) => onUpdateSettings({ cardOpacity: parseFloat(e.target.value) })}
              />
            </div>
          </div>
        )}

        <div className="field-group">
          <label className="field-label">精选预设主题色</label>
          <div className="section-actions">
            {ACCENT_PRESETS.map((p) => (
              <button
                key={p.hex}
                className={`swatch-dot ${settings.accentHex.toUpperCase() === p.hex.toUpperCase() ? "active" : ""}`}
                style={{ background: p.hex }}
                onClick={() => onUpdateSettings({ accentHex: p.hex })}
                title={p.name}
              />
            ))}
          </div>
        </div>
      </div>
    </section>
  </div>
);

export const AboutView: React.FC<{
  version: string;
  settings: PublicSettings;
  checkingUpdate: boolean;
  updateResult: UpdateCheckResult | null;
  onCheckUpdate: () => void;
}> = ({ version, settings, checkingUpdate, updateResult, onCheckUpdate }) => {
  const [legalTab, setLegalTab] = useState<"agreement" | "privacy" | "disclaimer">("agreement");

  return (
    <div className="page-wrap">
      <div className="surface-panel">
        <div className="section-header">
          <div className="list-row-main">
            <RaylineLogo size={56} radius={12} />
            <div className="list-row-body">
              <div className="utility-title">折光归序 · Rayline 电脑版</div>
              <div className="list-row-sub tabular" style={{ color: "var(--accent)", fontWeight: 600 }}>
                版本 v{version} · {settings.isPortableMode ? "免安装便携模式" : "标准安装模式"}
              </div>
              <div className="folder-tile-path">本地数据目录：{settings.dataDir}</div>
            </div>
          </div>
          <div className="section-actions">
            <button className="btn btn-primary" disabled={checkingUpdate} onClick={onCheckUpdate}>
              <RefreshCw size={14} /> {checkingUpdate ? "检测中…" : "检查新版本"}
            </button>
            <button className="btn" onClick={() => void openExternalLink(RELEASES_URL)}>
              发布历史 <ExternalLink size={14} />
            </button>
          </div>
        </div>
      </div>

      {updateResult && (
        <div className="surface-panel">
          {updateResult.status === "UPDATE_AVAILABLE" ? (
            <div className="page-section">
              <div className="section-title" style={{ color: "var(--accent)" }}>
                发现新版本 {updateResult.latestTag}（当前 v{updateResult.currentVersion}）
              </div>
              <pre style={{ whiteSpace: "pre-wrap", fontFamily: "inherit", fontSize: "var(--text-xs)", color: "var(--text-muted)", maxHeight: 160, overflowY: "auto" }}>
                {updateResult.releaseNotes}
              </pre>
              <div className="section-actions">
                {updateResult.windowsInstallerUrl && (
                  <button className="btn btn-primary" onClick={() => void openExternalLink(updateResult.windowsInstallerUrl!)}>
                    <Download size={14} /> 下载 Windows 安装包 ({updateResult.windowsInstallerName})
                  </button>
                )}
                {updateResult.windowsPortableUrl && (
                  <button className="btn" onClick={() => void openExternalLink(updateResult.windowsPortableUrl!)}>
                    <Download size={14} /> 下载便携免安装版 ({updateResult.windowsPortableName})
                  </button>
                )}
                {updateResult.releasePageUrl && (
                  <button className="btn" onClick={() => void openExternalLink(updateResult.releasePageUrl!)}>
                    前往 Release 页面 <ExternalLink size={14} />
                  </button>
                )}
              </div>
            </div>
          ) : updateResult.status === "UP_TO_DATE" ? (
            <div style={{ color: "var(--success)", fontWeight: 600 }}>
              ✓ 当前已是最新版本（v{updateResult.currentVersion}，最新标签 {updateResult.latestTag}）
            </div>
          ) : (
            <div style={{ color: "var(--danger)", fontWeight: 600 }}>{updateResult.errorMessage}</div>
          )}
        </div>
      )}

      <section className="page-section">
        <div className="section-header">
          <div className="section-title">开源仓库与作者信息</div>
        </div>
        <div className="section-actions">
          <button className="btn" onClick={() => void openExternalLink(REPO_URL)}>
            GitHub 项目仓库 (UID000000001/Rayline) <ExternalLink size={14} />
          </button>
          <button className="btn" onClick={() => void openExternalLink(AUTHOR_URL)}>
            作者主页 (UID000000001) <ExternalLink size={14} />
          </button>
          <button className="btn" onClick={() => void openExternalLink(ISSUES_URL)}>
            问题反馈 (Issues) <ExternalLink size={14} />
          </button>
        </div>
      </section>

      <section className="page-section">
        <div className="section-header">
          <div className="section-title">用户协议、隐私政策与免责声明</div>
          <div className="section-actions">
            {[
              ["agreement", "用户协议"],
              ["privacy", "隐私政策"],
              ["disclaimer", "重要免责声明"],
            ].map(([k, lbl]) => (
              <button
                key={k}
                className={`chip ${legalTab === k ? "active" : ""}`}
                onClick={() => setLegalTab(k as typeof legalTab)}
              >
                {lbl}
              </button>
            ))}
          </div>
        </div>
        <div className="surface-panel">
          <pre
            style={{
              whiteSpace: "pre-wrap",
              fontFamily: "inherit",
              fontSize: "var(--text-xs)",
              lineHeight: "var(--leading-relaxed)",
              color: "var(--text-muted)",
            }}
          >
            {LEGAL_TEXTS[legalTab]}
          </pre>
        </div>
      </section>
    </div>
  );
};
