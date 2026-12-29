import React, { useMemo, useState } from "react";
import { FolderOpen, KeyRound, Lock, Pin, ShieldCheck, X } from "lucide-react";
import { api, pickFolderDialog } from "../api";
import {
  ACCENT_PRESETS,
  CURRENT_CONSENT_VERSION,
  LEGAL_TEXTS,
  normalizePathClient,
  type CategoryTarget,
  type ConflictPolicy,
  type DiscoveredFolder,
  type PinnedFolder,
  type PublicSettings,
  type RecentFolder,
} from "../types";
import { RaylineLogo } from "./RaylineLogo";

interface CrossFolderModalProps {
  selectedCount: number;
  pinnedFolders: PinnedFolder[];
  recentFolders: RecentFolder[];
  defaultPolicy: ConflictPolicy;
  onConfirm: (destFolder: string, copyMode: boolean, policy: ConflictPolicy) => void;
  onClose: () => void;
}

export const CrossFolderModal: React.FC<CrossFolderModalProps> = ({
  selectedCount,
  pinnedFolders,
  recentFolders,
  defaultPolicy,
  onConfirm,
  onClose,
}) => {
  const [destFolder, setDestFolder] = useState(pinnedFolders[0]?.path ?? recentFolders[0]?.path ?? "");
  const [copyMode, setCopyMode] = useState(false);
  const [policy, setPolicy] = useState<ConflictPolicy>(defaultPolicy);

  const browse = async () => {
    const picked = await pickFolderDialog("选择目标文件夹（跨文件夹移动或复制）");
    if (picked) setDestFolder(picked);
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <span className="tabular">跨文件夹移动 / 复制（已选 {selectedCount} 项）</span>
          <button className="btn btn-icon btn-ghost" onClick={onClose} aria-label="关闭"><X size={16} /></button>
        </div>
        <div className="modal-body">
          <div className="modal-grid-2">
            <button
              className={`btn btn-lg ${!copyMode ? "btn-active" : ""}`}
              onClick={() => setCopyMode(false)}
            >
              移动文件（剪切至目标目录）
            </button>
            <button
              className={`btn btn-lg ${copyMode ? "btn-active" : ""}`}
              onClick={() => setCopyMode(true)}
            >
              复制副本（保留原文件）
            </button>
          </div>

          <div className="field-group">
            <label className="field-label">目标文件夹路径</label>
            <div className="modal-input-row">
              <input
                className="input"
                value={destFolder}
                onChange={(e) => setDestFolder(e.target.value)}
                placeholder="例如：D:\Pictures\QQ图片"
              />
              <button className="btn" onClick={() => void browse()}>
                <FolderOpen size={15} /> 浏览…
              </button>
            </div>
          </div>

          {(pinnedFolders.length > 0 || recentFolders.length > 0) && (
            <div className="field-group">
              <label className="field-label">快捷目标目录（已固定 / 最近使用）</label>
              <div className="section-actions">
                {pinnedFolders.map((p) => (
                  <button
                    key={p.path}
                    className={`chip ${destFolder === p.path ? "active" : ""}`}
                    onClick={() => setDestFolder(p.path)}
                  >
                    <Pin size={12} /> {p.displayName}
                  </button>
                ))}
                {recentFolders.slice(0, 5).map((r) => (
                  <button
                    key={r.path}
                    className={`chip ${destFolder === r.path ? "active" : ""}`}
                    onClick={() => setDestFolder(r.path)}
                  >
                    {r.displayName}
                  </button>
                ))}
              </div>
            </div>
          )}

          <div className="field-group">
            <label className="field-label">同名文件冲突策略</label>
            <select
              className="select"
              value={policy}
              onChange={(e) => setPolicy(e.target.value as ConflictPolicy)}
            >
              <option value="AUTO_RENAME">自动重命名（推荐，安全不覆盖）</option>
              <option value="SKIP">跳过同名文件</option>
              <option value="OVERWRITE">覆盖同名文件（谨慎）</option>
            </select>
          </div>

          <div className="modal-note">
            将完整保留文件原始修改时间（mtime），操作完成后支持整批一键撤销。
          </div>
        </div>
        <div className="modal-footer">
          <button className="btn" onClick={onClose}>取消</button>
          <button
            className="btn btn-primary"
            disabled={!destFolder.trim()}
            onClick={() => onConfirm(destFolder.trim(), copyMode, policy)}
          >
            {copyMode ? "确认复制" : "确认移动"}
          </button>
        </div>
      </div>
    </div>
  );
};

interface CategoryEditorModalProps {
  initial: CategoryTarget | null;
  defaultCategoryRoot: string;
  onSave: (cat: CategoryTarget) => void;
  onRebindWithMigration?: (cat: CategoryTarget, newPath: string, migrate: boolean) => void;
  onClose: () => void;
}

export const CategoryEditorModal: React.FC<CategoryEditorModalProps> = ({
  initial,
  defaultCategoryRoot,
  onSave,
  onRebindWithMigration,
  onClose,
}) => {
  const cleanRoot = defaultCategoryRoot.replace(/[\\/]+$/, "");
  const sep = cleanRoot.includes("\\") ? "\\" : "/";
  const [name, setName] = useState(initial?.name ?? "");
  const [disguisedName, setDisguisedName] = useState(initial?.disguisedName ?? "系统归档");
  const [targetPath, setTargetPath] = useState(
    initial?.targetPath ?? (cleanRoot ? `${cleanRoot}${sep}新分类` : "")
  );
  const [pickedExisting, setPickedExisting] = useState(Boolean(initial));
  const [colorHex, setColorHex] = useState(initial?.colorHex ?? "#0EA5E9");
  const [createNoMedia, setCreateNoMedia] = useState(initial?.createNoMedia ?? false);
  const [isPrivate, setIsPrivate] = useState(initial?.isPrivate ?? false);
  const [hotkey, setHotkey] = useState(initial?.hotkey ?? "");
  const [gestureDirection, setGestureDirection] = useState(initial?.gestureDirection ?? "");
  const [migrationPrompt, setMigrationPrompt] = useState<{ count: number; built: CategoryTarget } | null>(null);

  const browse = async () => {
    const picked = await pickFolderDialog("选择已有文件夹作为分类目标");
    if (!picked) return;
    setTargetPath(picked);
    setPickedExisting(true);
    if (!initial && (!name.trim() || name === "新分类")) {
      const folderName = picked.split(/[\\/]/).filter(Boolean).pop() || "";
      if (folderName) setName(folderName);
    }
  };

  const handleSubmit = async () => {
    const built: CategoryTarget = {
      id: initial?.id ?? "",
      name: name.trim(),
      disguisedName: disguisedName.trim() || "系统归档",
      targetPath: targetPath.trim(),
      colorHex,
      iconKey: initial?.iconKey ?? "folder",
      createNoMedia,
      isPrivate,
      sortOrder: initial?.sortOrder ?? 99,
      hotkey: hotkey || null,
      gestureDirection: gestureDirection || null,
    };
    if (
      initial &&
      onRebindWithMigration &&
      normalizePathClient(initial.targetPath) !== normalizePathClient(built.targetPath)
    ) {
      const oldCount = await api.countFolderMedia(initial.targetPath);
      if (oldCount > 0) {
        setMigrationPrompt({ count: oldCount, built });
        return;
      }
    }
    onSave(built);
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <span>{initial ? `编辑分类「${initial.name}」` : "新建 / 绑定已有文件夹为分类目标"}</span>
          <button className="btn btn-icon btn-ghost" onClick={onClose} aria-label="关闭"><X size={16} /></button>
        </div>
        <div className="modal-body">
          {migrationPrompt ? (
            <div className="page-section">
              <div className="section-title tabular">
                旧目标目录里已有 {migrationPrompt.count} 个媒体文件
              </div>
              <div className="modal-note">
                原目录 <code>{initial?.targetPath}</code> 中已有 <strong>{migrationPrompt.count}</strong> 个图片/视频。
                更换目标到 <code>{migrationPrompt.built.targetPath}</code> 时，是否顺便把它们一并迁移过去？（支持随时整批撤销）
              </div>
              <div className="modal-footer" style={{ padding: 0, borderTop: "none" }}>
                <button
                  className="btn"
                  onClick={() => {
                    onSave(migrationPrompt.built);
                    setMigrationPrompt(null);
                  }}
                >
                  仅更换后续目标
                </button>
                <button
                  className="btn btn-primary"
                  onClick={() => {
                    if (initial && onRebindWithMigration) {
                      onRebindWithMigration(
                        { ...migrationPrompt.built, targetPath: initial.targetPath },
                        migrationPrompt.built.targetPath,
                        true
                      );
                    }
                    setMigrationPrompt(null);
                  }}
                >
                  一并迁移 ({migrationPrompt.count} 项)
                </button>
              </div>
            </div>
          ) : (
            <>
              <div className="field-group">
                <label className="field-label">目标文件夹路径（可直接绑定电脑上原本已有的文件夹）</label>
                <div className="modal-input-row">
                  <input
                    className="input"
                    value={targetPath}
                    onChange={(e) => {
                      setTargetPath(e.target.value);
                      setPickedExisting(true);
                    }}
                    placeholder="点击右侧按钮选择已有文件夹，或输入路径"
                  />
                  <button className="btn" onClick={() => void browse()}>
                    <FolderOpen size={15} /> 选择已有目录…
                  </button>
                </div>
              </div>

              <div className="field-group">
                <label className="field-label">分类名称</label>
                <input
                  className="input"
                  value={name}
                  onChange={(e) => {
                    const v = e.target.value;
                    setName(v);
                    if (!initial && !pickedExisting && cleanRoot) {
                      setTargetPath(`${cleanRoot}${sep}${v.trim() || "新分类"}`);
                    }
                  }}
                  placeholder="先选上方已有目录可自动填入，或手动输入（如：壁纸、二次元）"
                />
              </div>

              <div className="modal-grid-2">
                <div className="field-group">
                  <label className="field-label">精分数字快捷键 (0–9)</label>
                  <select className="select" value={hotkey} onChange={(e) => setHotkey(e.target.value)}>
                    <option value="">不绑定</option>
                    {["1", "2", "3", "4", "5", "6", "7", "8", "9", "0"].map((k) => (
                      <option key={k} value={k}>按键 {k}</option>
                    ))}
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">四向快划/方向键绑定</label>
                  <select
                    className="select"
                    value={gestureDirection}
                    onChange={(e) => setGestureDirection(e.target.value)}
                  >
                    <option value="">不绑定</option>
                    <option value="UP">↑ 上 (W)</option>
                    <option value="RIGHT">→ 右 (D)</option>
                    <option value="LEFT">← 左 (A)</option>
                    <option value="DOWN">↓ 下 (S)</option>
                  </select>
                </div>
              </div>

              <div className="field-group">
                <label className="field-label">标签配色</label>
                <div className="section-actions">
                  {[...ACCENT_PRESETS, { name: "樱粉", hex: "#EC4899" }, { name: "靛蓝", hex: "#6366F1" }].map((c) => (
                    <button
                      key={c.hex}
                      type="button"
                      className={`swatch-dot ${colorHex === c.hex ? "active" : ""}`}
                      style={{ background: c.hex }}
                      onClick={() => setColorHex(c.hex)}
                      title={c.name}
                    />
                  ))}
                </div>
              </div>

              <label className="modal-check-row">
                <input
                  type="checkbox"
                  checked={createNoMedia}
                  onChange={(e) => setCreateNoMedia(e.target.checked)}
                />
                <span>自动写入 <code>.nomedia</code> 隐藏标记（同步到移动设备时防相册扫描）</span>
              </label>

              <label className="modal-check-row">
                <input
                  type="checkbox"
                  checked={isPrivate}
                  onChange={(e) => setIsPrivate(e.target.checked)}
                />
                <span>标记为私密分类（开启伪装名时自动隐藏真实名称）</span>
              </label>

              {isPrivate && (
                <div className="field-group">
                  <label className="field-label">伪装显示名称</label>
                  <input
                    className="input"
                    value={disguisedName}
                    onChange={(e) => setDisguisedName(e.target.value)}
                  />
                </div>
              )}
            </>
          )}
        </div>
        {!migrationPrompt && (
          <div className="modal-footer">
            <button className="btn" onClick={onClose}>取消</button>
            <button
              className="btn btn-primary"
              disabled={!name.trim() || !targetPath.trim()}
              onClick={() => void handleSubmit()}
            >
              保存分类
            </button>
          </div>
        )}
      </div>
    </div>
  );
};

interface BatchImportFoldersModalProps {
  title: string;
  subtitle: string;
  candidates: DiscoveredFolder[];
  boundPaths: Set<string>;
  onImport: (paths: string[]) => void;
  onClose: () => void;
}

export const BatchImportFoldersModal: React.FC<BatchImportFoldersModalProps> = ({
  title,
  subtitle,
  candidates,
  boundPaths,
  onImport,
  onClose,
}) => {
  const selectable = useMemo(
    () => candidates.filter((c) => !boundPaths.has(normalizePathClient(c.path))).map((c) => c.path),
    [candidates, boundPaths]
  );
  const [selected, setSelected] = useState<Set<string>>(() => new Set(selectable));

  const toggle = (p: string) => {
    setSelected((prev) => {
      const next = new Set(prev);
      if (next.has(p)) next.delete(p);
      else next.add(p);
      return next;
    });
  };

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div className="modal-card modal-card--lg" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <div>
            <div>{title}</div>
            <div className="modal-subtitle">{subtitle}</div>
          </div>
          <button className="btn btn-icon btn-ghost" onClick={onClose} aria-label="关闭"><X size={16} /></button>
        </div>
        <div className="modal-body">
          {candidates.length === 0 ? (
            <div className="drop-hint">未找到可导入的文件夹</div>
          ) : (
            <>
              <div className="section-header">
                <span className="batch-count">
                  已勾选 {selected.size} / {selectable.length} 个可导入目录（自动沿用原名并分配空闲快捷键）
                </span>
                <button
                  className="btn btn-sm"
                  disabled={selectable.length === 0}
                  onClick={() =>
                    setSelected(selected.size === selectable.length ? new Set() : new Set(selectable))
                  }
                >
                  {selected.size === selectable.length ? "全不选" : "全选"}
                </button>
              </div>
              <div className="modal-list-scroll">
                {candidates.map((item) => {
                  const isBound = boundPaths.has(normalizePathClient(item.path));
                  const checked = isBound || selected.has(item.path);
                  return (
                    <label
                      key={item.path}
                      className={`import-item ${isBound ? "import-item--bound" : checked ? "import-item--checked" : ""}`}
                    >
                      <input
                        type="checkbox"
                        checked={checked}
                        disabled={isBound}
                        onChange={() => !isBound && toggle(item.path)}
                      />
                      <div className="list-row-body">
                        <div className="list-row-title">
                          <span>{item.name}</span>
                          {isBound && <span className="status-tag status-tag--muted">已绑定</span>}
                          {item.hasNoMedia && <span className="meta-chip">.nomedia</span>}
                        </div>
                        <div className="folder-tile-path tabular">
                          {item.path} · {item.mediaCount} 个媒体{item.childDirCount > 0 ? ` · ${item.childDirCount} 个子目录` : ""}
                        </div>
                      </div>
                    </label>
                  );
                })}
              </div>
            </>
          )}
        </div>
        <div className="modal-footer">
          <button className="btn" onClick={onClose}>取消</button>
          <button
            className="btn btn-primary"
            disabled={selected.size === 0}
            onClick={() => {
              onImport(Array.from(selected));
              onClose();
            }}
          >
            一键批量导入 ({selected.size})
          </button>
        </div>
      </div>
    </div>
  );
};

interface RebindMigrationModalProps {
  categoryName: string;
  oldPath: string;
  newPath: string;
  fileCount: number;
  onDecide: (migrate: boolean) => void;
  onClose: () => void;
}

export const RebindMigrationModal: React.FC<RebindMigrationModalProps> = ({
  categoryName,
  oldPath,
  newPath,
  fileCount,
  onDecide,
  onClose,
}) => (
  <div className="modal-backdrop" onClick={onClose}>
    <div className="modal-card modal-card--sm" onClick={(e) => e.stopPropagation()}>
      <div className="modal-header">
        <span className="tabular">旧目标目录已有 {fileCount} 个文件</span>
        <button className="btn btn-icon btn-ghost" onClick={onClose} aria-label="关闭"><X size={16} /></button>
      </div>
      <div className="modal-body">
        <div className="modal-note" style={{ color: "var(--text)" }}>
          分类「<strong>{categoryName}</strong>」的原目录 <code>{oldPath}</code> 中已有 <strong>{fileCount}</strong> 个媒体文件。
        </div>
        <div className="modal-note">
          更换到新目录 <code>{newPath}</code> 时，是否顺便把这 {fileCount} 个文件一并迁移过去？（支持随时在操作历史中整批撤销）
        </div>
      </div>
      <div className="modal-footer">
        <button className="btn" onClick={onClose}>取消</button>
        <button className="btn" onClick={() => onDecide(false)}>仅更换后续目标</button>
        <button className="btn btn-primary" onClick={() => onDecide(true)}>一并迁移 ({fileCount} 项)</button>
      </div>
    </div>
  </div>
);

interface PinLockOverlayProps {
  settings: PublicSettings;
  onVerifyPin: (pin: string) => Promise<boolean>;
  onRecoverQuestion: (answer: string, newPin: string) => Promise<void>;
  onRecoverCode: (code: string, newPin: string) => Promise<void>;
  onUnlocked: () => void;
}

export const PinLockOverlay: React.FC<PinLockOverlayProps> = ({
  settings,
  onVerifyPin,
  onRecoverQuestion,
  onRecoverCode,
  onUnlocked,
}) => {
  const [pin, setPin] = useState("");
  const [err, setErr] = useState("");
  const [mode, setMode] = useState<"PIN" | "QUESTION" | "CODE">("PIN");
  const [answer, setAnswer] = useState("");
  const [code, setCode] = useState("");
  const [newPin, setNewPin] = useState("");

  const submitPin = async () => {
    setErr("");
    if (pin.length !== 4) {
      setErr("请输入 4 位数字密码");
      return;
    }
    const ok = await onVerifyPin(pin);
    if (ok) onUnlocked();
    else {
      setErr("隐私密码错误，请重试");
      setPin("");
    }
  };

  const submitRecovery = async () => {
    setErr("");
    if (newPin.length !== 4 || !/^\d{4}$/.test(newPin)) {
      setErr("请设置新的 4 位纯数字密码");
      return;
    }
    try {
      if (mode === "QUESTION") {
        await onRecoverQuestion(answer, newPin);
      } else {
        await onRecoverCode(code, newPin);
      }
      onUnlocked();
    } catch (e) {
      setErr(String(e));
    }
  };

  return (
    <div className="modal-backdrop modal-backdrop--lock">
      <div className="modal-card modal-card--sm">
        <div className="modal-header">
          <span className="section-title">
            <Lock size={16} /> 折光归序隐私保护已锁定
          </span>
        </div>
        <div className="modal-body">
          {mode === "PIN" ? (
            <>
              <div className="pin-hero">
                <RaylineLogo size={52} radius={12} />
                <div className="modal-note">请输入 4 位数字隐私密码解锁</div>
              </div>
              <input
                className="input pin-input"
                type="password"
                maxLength={4}
                autoFocus
                value={pin}
                onChange={(e) => setPin(e.target.value.replace(/\D/g, ""))}
                onKeyDown={(e) => e.key === "Enter" && void submitPin()}
                placeholder="••••"
              />
              {err && <div className="modal-error">{err}</div>}
              <button className="btn btn-lg btn-primary" onClick={() => void submitPin()}>
                解锁进入
              </button>
              {(settings.hasSecurityQuestion || settings.hasRecoveryCode) && (
                <div className="section-actions" style={{ justifyContent: "center" }}>
                  {settings.hasSecurityQuestion && (
                    <button className="btn btn-sm" onClick={() => { setErr(""); setMode("QUESTION"); }}>
                      <KeyRound size={13} /> 密保找回
                    </button>
                  )}
                  {settings.hasRecoveryCode && (
                    <button className="btn btn-sm" onClick={() => { setErr(""); setMode("CODE"); }}>
                      <ShieldCheck size={13} /> 12位恢复码找回
                    </button>
                  )}
                </div>
              )}
            </>
          ) : (
            <>
              <div className="modal-note">
                验证成功后可直接重置为新的 4 位密码，本地配置与分类数据完整保留。
              </div>
              {mode === "QUESTION" ? (
                <div className="field-group">
                  <label className="field-label">密保问题：{settings.securityQuestion}</label>
                  <input
                    className="input"
                    value={answer}
                    onChange={(e) => setAnswer(e.target.value)}
                    placeholder="输入密保答案"
                  />
                </div>
              ) : (
                <div className="field-group">
                  <label className="field-label">12 位备用恢复码</label>
                  <input
                    className="input"
                    value={code}
                    onChange={(e) => setCode(e.target.value)}
                    placeholder="例如：XXXX-XXXX-XXXX"
                  />
                </div>
              )}
              <div className="field-group">
                <label className="field-label">设置新的 4 位数字密码</label>
                <input
                  className="input"
                  type="password"
                  maxLength={4}
                  value={newPin}
                  onChange={(e) => setNewPin(e.target.value.replace(/\D/g, ""))}
                  placeholder="新 4 位密码"
                />
              </div>
              {err && <div className="modal-error">{err}</div>}
              <div className="modal-grid-2">
                <button className="btn" onClick={() => { setErr(""); setMode("PIN"); }}>
                  返回输入密码
                </button>
                <button className="btn btn-primary" onClick={() => void submitRecovery()}>
                  验证并重置密码
                </button>
              </div>
            </>
          )}
        </div>
      </div>
    </div>
  );
};

interface LegalConsentModalProps {
  onAccept: (version: number) => void;
}

export const LegalConsentModal: React.FC<LegalConsentModalProps> = ({ onAccept }) => {
  const [tab, setTab] = useState<"summary" | "agreement" | "privacy" | "disclaimer">("summary");
  return (
    <div className="modal-backdrop modal-backdrop--consent">
      <div className="modal-card modal-card--lg">
        <div className="modal-header">
          <span className="section-title">
            <RaylineLogo size={24} radius={6} /> 欢迎使用 折光归序 · Rayline 电脑版
          </span>
        </div>
        <div className="modal-body">
          <div className="section-actions">
            {[
              ["summary", "核心提示"],
              ["agreement", "用户协议"],
              ["privacy", "隐私政策"],
              ["disclaimer", "免责声明"],
            ].map(([k, lbl]) => (
              <button
                key={k}
                className={`chip ${tab === k ? "active" : ""}`}
                onClick={() => setTab(k as typeof tab)}
              >
                {lbl}
              </button>
            ))}
          </div>
          <pre className="legal-pre">{LEGAL_TEXTS[tab]}</pre>
        </div>
        <div className="modal-footer">
          <button
            className="btn btn-primary"
            onClick={() => onAccept(CURRENT_CONSENT_VERSION)}
          >
            我已阅读并同意，开始使用
          </button>
        </div>
      </div>
    </div>
  );
};
