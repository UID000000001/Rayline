import React, { useEffect, useRef, useState } from "react";
import {
  ArrowLeft,
  ChevronLeft,
  ChevronRight,
  Compass,
  Eye,
  EyeOff,
  FolderInput,
  FolderOpen,
  Maximize2,
  RotateCcw,
  Trash2,
  Volume2,
  VolumeX,
  X,
} from "lucide-react";
import { buildMediaUrl } from "../api";
import {
  BUCKET_META,
  formatBytes,
  formatDuration,
  type CategoryTarget,
  type MediaItem,
} from "../types";

interface TriageViewProps {
  items: MediaItem[];
  startIndex: number;
  categories: CategoryTarget[];
  mediaBaseUrl: string;
  mediaToken: string;
  discreetMode: boolean;
  disguisePrivateNames: boolean;
  fourWayMode: boolean;
  onToggleDiscreet: () => void;
  onToggleFourWay: () => void;
  onCategorize: (path: string, categoryId: string) => Promise<void>;
  onTrash: (path: string) => Promise<void>;
  onOpenCrossFolder: (paths: string[]) => void;
  onRevealFile: (path: string) => void;
  onUndoLast: () => void;
  onClose: () => void;
}

export const TriageView: React.FC<TriageViewProps> = ({
  items,
  startIndex,
  categories,
  mediaBaseUrl,
  mediaToken,
  discreetMode,
  disguisePrivateNames,
  fourWayMode,
  onToggleDiscreet,
  onToggleFourWay,
  onCategorize,
  onTrash,
  onOpenCrossFolder,
  onRevealFile,
  onUndoLast,
  onClose,
}) => {
  const [index, setIndex] = useState(Math.min(startIndex, Math.max(0, items.length - 1)));
  const [scale, setScale] = useState(1);
  const [pan, setPan] = useState({ x: 0, y: 0 });
  const [dragging, setDragging] = useState(false);
  const [peeking, setPeeking] = useState(false);
  const [muted, setMuted] = useState(true);
  const [playbackRate, setPlaybackRate] = useState(1);
  const dragOrigin = useRef({ x: 0, y: 0, px: 0, py: 0 });
  const videoRef = useRef<HTMLVideoElement | null>(null);

  const safeIndex = Math.min(index, Math.max(0, items.length - 1));
  const current = items[safeIndex];

  // Reset zoom/pan when switching file
  useEffect(() => {
    setScale(1);
    setPan({ x: 0, y: 0 });
    setPeeking(false);
  }, [current?.path]);

  // Preload next 3 images for instant switching
  useEffect(() => {
    for (let offset = 1; offset <= 3; offset++) {
      const next = items[safeIndex + offset];
      if (next && next.mediaType !== "VIDEO") {
        const img = new Image();
        img.src = buildMediaUrl(mediaBaseUrl, mediaToken, next.path);
      }
    }
  }, [safeIndex, items, mediaBaseUrl, mediaToken]);

  useEffect(() => {
    if (videoRef.current) {
      videoRef.current.playbackRate = playbackRate;
    }
  }, [playbackRate, current?.path]);

  const catForDirection = (dir: string) =>
    categories.find((c) => c.gestureDirection === dir);

  const displayName = (c: CategoryTarget) =>
    disguisePrivateNames && c.isPrivate ? c.disguisedName : c.name;

  // Desktop keyboard triage shortcuts
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      if (!current) {
        if (e.key === "Escape") onClose();
        return;
      }

      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "z") {
        e.preventDefault();
        onUndoLast();
        return;
      }

      if (e.key === "Escape") {
        e.preventDefault();
        onClose();
        return;
      }

      if (e.key.toLowerCase() === "b") {
        e.preventDefault();
        onToggleDiscreet();
        return;
      }

      if (e.key.toLowerCase() === "f") {
        e.preventDefault();
        setScale((s) => (s > 1.05 ? 1 : 2));
        setPan({ x: 0, y: 0 });
        return;
      }

      if (e.key.toLowerCase() === "m") {
        e.preventDefault();
        onOpenCrossFolder([current.path]);
        return;
      }

      if (e.key === "Delete" || e.key === "Backspace") {
        e.preventDefault();
        void onTrash(current.path);
        return;
      }

      if (e.key === " ") {
        e.preventDefault();
        if (discreetMode) {
          setPeeking(true);
        } else if (videoRef.current) {
          if (videoRef.current.paused) void videoRef.current.play();
          else videoRef.current.pause();
        }
        return;
      }

      // Hotkeys 1..9 and 0 map directly to categories
      if (/^[0-9]$/.test(e.key) && !e.ctrlKey && !e.altKey) {
        const target = categories.find((c) => c.hotkey === e.key);
        if (target) {
          e.preventDefault();
          void onCategorize(current.path, target.id);
          return;
        }
      }

      // Arrow keys: 4-way classify when fourWayMode ON, else navigate prev/next
      if (fourWayMode) {
        if (e.key === "ArrowUp" || e.key.toLowerCase() === "w") {
          const c = catForDirection("UP");
          if (c) {
            e.preventDefault();
            void onCategorize(current.path, c.id);
          }
          return;
        }
        if (e.key === "ArrowRight" || e.key.toLowerCase() === "d") {
          const c = catForDirection("RIGHT");
          if (c) {
            e.preventDefault();
            void onCategorize(current.path, c.id);
          }
          return;
        }
        if (e.key === "ArrowLeft" || e.key.toLowerCase() === "a") {
          const c = catForDirection("LEFT");
          if (c) {
            e.preventDefault();
            void onCategorize(current.path, c.id);
          }
          return;
        }
        if (e.key === "ArrowDown" || e.key.toLowerCase() === "s") {
          e.preventDefault();
          const c = catForDirection("DOWN");
          if (c) void onCategorize(current.path, c.id);
          else void onTrash(current.path);
          return;
        }
      } else {
        if (e.key === "ArrowLeft" || e.key.toLowerCase() === "a") {
          e.preventDefault();
          setIndex((i) => Math.max(0, i - 1));
          return;
        }
        if (e.key === "ArrowRight" || e.key.toLowerCase() === "d") {
          e.preventDefault();
          setIndex((i) => Math.min(items.length - 1, i + 1));
          return;
        }
      }
    };

    const onKeyUp = (e: KeyboardEvent) => {
      if (e.key === " " && discreetMode) {
        setPeeking(false);
      }
    };

    window.addEventListener("keydown", onKeyDown);
    window.addEventListener("keyup", onKeyUp);
    return () => {
      window.removeEventListener("keydown", onKeyDown);
      window.removeEventListener("keyup", onKeyUp);
    };
  }, [current, categories, items.length, fourWayMode, discreetMode]);

  const handleWheel = (e: React.WheelEvent) => {
    if (!current || current.mediaType === "VIDEO") return;
    e.preventDefault();
    const factor = e.deltaY < 0 ? 1.16 : 0.86;
    setScale((prev) => {
      const next = Math.min(5, Math.max(1, prev * factor));
      if (next <= 1.01) setPan({ x: 0, y: 0 });
      return next;
    });
  };

  const handlePointerDown = (e: React.PointerEvent) => {
    if (discreetMode) {
      setPeeking(true);
    }
    if (scale <= 1.02) return;
    setDragging(true);
    dragOrigin.current = { x: e.clientX, y: e.clientY, px: pan.x, py: pan.y };
  };

  const handlePointerMove = (e: React.PointerEvent) => {
    if (!dragging) return;
    const dx = e.clientX - dragOrigin.current.x;
    const dy = e.clientY - dragOrigin.current.y;
    setPan({ x: dragOrigin.current.px + dx, y: dragOrigin.current.py + dy });
  };

  const handlePointerUp = () => {
    setDragging(false);
    if (discreetMode) setPeeking(false);
  };

  const seekVideo = (deltaSec: number) => {
    const v = videoRef.current;
    if (!v) return;
    v.currentTime = Math.max(0, Math.min(v.duration || 0, v.currentTime + deltaSec));
  };

  if (!current) {
    return (
      <div className="triage-overlay triage-empty">
        <div className="triage-empty-title">当前筛选列表已全部整理完成！</div>
        <button className="btn btn-primary" onClick={onClose}>
          <ArrowLeft size={16} /> 返回文件网格
        </button>
      </div>
    );
  }

  const mediaUrl = buildMediaUrl(mediaBaseUrl, mediaToken, current.path);
  const shouldBlur = discreetMode && !peeking;
  const bucketInfo = BUCKET_META[current.bucket];

  return (
    <div className="triage-overlay">
      {/* Top HUD */}
      <div className="triage-topbar">
        <div className="triage-meta-group">
          <button className="btn btn-sm" onClick={onClose} title="返回网格 (Esc)">
            <ArrowLeft size={14} /> 返回
          </button>
          <span className="triage-counter">
            {safeIndex + 1} / {items.length}
          </span>
          <span className="triage-bucket-badge">
            <span className="bucket-dot" style={{ background: bucketInfo.color }} />
            {bucketInfo.label}
          </span>
          <span className="triage-filename" title={current.name}>
            {current.name}
          </span>
          <span className="triage-specs">
            {current.width > 0 ? `${current.width}×${current.height} · ` : ""}
            {formatBytes(current.sizeBytes)}
            {current.durationMs > 0 ? ` · ${formatDuration(current.durationMs)}` : ""}
          </span>
        </div>

        <div className="triage-actions-group">
          <button
            className={`btn btn-sm ${fourWayMode ? "btn-active" : ""}`}
            onClick={onToggleFourWay}
            title="开启后，方向键 / WASD 直接四向分类"
          >
            <Compass size={14} /> 四向键：{fourWayMode ? "开" : "关"}
          </button>
          <button
            className={`btn btn-sm ${discreetMode ? "btn-danger" : ""}`}
            onClick={onToggleDiscreet}
            title="一键防社死模糊 (快捷键 B，按住空格或鼠标临时预览)"
          >
            {discreetMode ? <EyeOff size={14} /> : <Eye size={14} />}
            {discreetMode ? "模糊中 (按住预览)" : "防社死 (B)"}
          </button>
          <button className="btn btn-sm" onClick={() => onOpenCrossFolder([current.path])} title="跨文件夹移动/复制 (M)">
            <FolderInput size={14} /> 跨目录 (M)
          </button>
          <button className="btn btn-sm btn-icon" onClick={() => onRevealFile(current.path)} title="在资源管理器中定位" aria-label="在资源管理器中定位">
            <FolderOpen size={14} />
          </button>
          <button className="btn btn-sm" onClick={onUndoLast} title="撤销上一步 (Ctrl+Z)">
            <RotateCcw size={14} /> 撤销
          </button>
          <button className="btn btn-sm btn-icon btn-ghost" onClick={onClose} title="关闭 (Esc)" aria-label="关闭">
            <X size={16} />
          </button>
        </div>
      </div>

      {/* Optional Fused Visual & Local AI Readout Strip */}
      {(current.visual.analyzed || current.visual.aiAnalyzed) && (
        <div className="triage-ai-strip">
          {current.visual.vlmSuggestedCategory && (() => {
            const matchedCat = categories.find(
              (c) =>
                c.name === current.visual.vlmSuggestedCategory ||
                c.disguisedName === current.visual.vlmSuggestedCategory
            );
            return matchedCat ? (
              <button
                className="btn btn-sm btn-primary"
                onClick={() => void onCategorize(current.path, matchedCat.id)}
                title="一键按 AI 建议归入该分类"
              >
                AI 建议：{displayName(matchedCat)}（点击归类）
              </button>
            ) : (
              <span className="status-tag status-tag--muted">
                AI 建议：{current.visual.vlmSuggestedCategory}
              </span>
            );
          })()}

          {Boolean(current.visual.faceCount && current.visual.faceCount > 0) && (
            <span className="status-tag status-tag--success">
              人脸 ×{current.visual.faceCount}
            </span>
          )}

          {Boolean(current.visual.ocrCharCount && current.visual.ocrCharCount > 0) && (
            <span
              className="triage-tag"
              title={current.visual.ocrSnippet || undefined}
            >
              OCR {current.visual.ocrCharCount} 字
            </span>
          )}

          {current.visual.hasSensitiveHint && (
            <span className="status-tag status-tag--warning">
              疑似敏感提示
            </span>
          )}

          {current.visual.tags.slice(0, 4).map((tag) => (
            <span key={tag} className="triage-tag">
              {tag}
            </span>
          ))}

          {current.visual.vlmSummary && (
            <span className="list-row-sub" style={{ maxWidth: 320 }}>
              摘要：{current.visual.vlmSummary}
            </span>
          )}

          {current.visual.enginesUsed && current.visual.enginesUsed.length > 0 && (
            <span style={{ marginLeft: "auto", color: "var(--text-subtle)", fontSize: "var(--text-2xs)" }}>
              引擎：{current.visual.enginesUsed.join(" + ")}
            </span>
          )}
        </div>
      )}

      {/* Main Viewer Stage */}
      <div
        className="triage-stage"
        onWheel={handleWheel}
        onPointerDown={handlePointerDown}
        onPointerMove={handlePointerMove}
        onPointerUp={handlePointerUp}
        onPointerLeave={handlePointerUp}
        onDoubleClick={() => {
          setScale((s) => (s > 1.05 ? 1 : 2));
          setPan({ x: 0, y: 0 });
        }}
      >
        {/* Previous / Next floating buttons */}
        <button
          className="btn btn-icon triage-nav-btn triage-nav-btn--prev"
          disabled={safeIndex <= 0}
          onClick={(e) => {
            e.stopPropagation();
            setIndex((i) => Math.max(0, i - 1));
          }}
          title="上一张 (←)"
          aria-label="上一张"
        >
          <ChevronLeft size={20} />
        </button>

        <button
          className="btn btn-icon triage-nav-btn triage-nav-btn--next"
          disabled={safeIndex >= items.length - 1}
          onClick={(e) => {
            e.stopPropagation();
            setIndex((i) => Math.min(items.length - 1, i + 1));
          }}
          title="下一张 (→)"
          aria-label="下一张"
        >
          <ChevronRight size={20} />
        </button>

        {/* Four-way direction hints when active */}
        {fourWayMode && (
          <>
            <div className="triage-dir-hint triage-dir-hint--up">
              <kbd className="kbd-badge">↑ W</kbd>
              <span>{catForDirection("UP") ? displayName(catForDirection("UP")!) : "未绑定"}</span>
            </div>
            <div className="triage-dir-hint triage-dir-hint--left">
              <kbd className="kbd-badge">← A</kbd>
              <span>{catForDirection("LEFT") ? displayName(catForDirection("LEFT")!) : "未绑定"}</span>
            </div>
            <div className="triage-dir-hint triage-dir-hint--right">
              <kbd className="kbd-badge">→ D</kbd>
              <span>{catForDirection("RIGHT") ? displayName(catForDirection("RIGHT")!) : "未绑定"}</span>
            </div>
            <div className="triage-dir-hint triage-dir-hint--down">
              <kbd className="kbd-badge">↓ S</kbd>
              <span>{catForDirection("DOWN") ? displayName(catForDirection("DOWN")!) : "移入回收站"}</span>
            </div>
          </>
        )}

        {/* Media Display Container (pan is outside scale -> 1:1 follow!) */}
        {current.mediaType === "VIDEO" ? (
          <div className="triage-video-wrap">
            <video
              ref={videoRef}
              key={current.path}
              src={mediaUrl}
              controls
              autoPlay
              loop
              muted={muted}
              className={`triage-video ${shouldBlur ? "discreet-blur" : ""}`}
            />
            <div className="triage-video-controls">
              <button className="btn btn-sm" onClick={() => seekVideo(-10)}>-10s</button>
              <button className="btn btn-sm" onClick={() => seekVideo(10)}>+10s</button>
              <button className="btn btn-sm" onClick={() => seekVideo(30)}>+30s</button>
              <button className="btn btn-sm" onClick={() => setMuted((m) => !m)}>
                {muted ? <VolumeX size={14} /> : <Volume2 size={14} />}
                {muted ? "静音" : "有声"}
              </button>
              <button
                className="btn btn-sm tabular"
                onClick={() => setPlaybackRate((r) => (r === 1 ? 1.5 : r === 1.5 ? 2 : 1))}
              >
                {playbackRate}x 倍速
              </button>
            </div>
          </div>
        ) : (
          <div
            className="triage-stage-img-wrap"
            style={{ transform: `translate3d(${pan.x}px, ${pan.y}px, 0)` }}
          >
            <img
              src={mediaUrl}
              alt={current.name}
              draggable={false}
              className={`triage-stage-img ${shouldBlur ? "discreet-blur" : ""}`}
              style={{
                transform: `scale(${scale})`,
                transition: dragging ? "none" : "transform 110ms var(--ease-out), filter var(--duration-normal) var(--ease-out)",
              }}
            />
          </div>
        )}

        {/* Zoom readout badge */}
        {scale > 1.02 && current.mediaType !== "VIDEO" && (
          <button
            className="btn btn-sm triage-zoom-badge tabular"
            onClick={() => {
              setScale(1);
              setPan({ x: 0, y: 0 });
            }}
          >
            <Maximize2 size={13} /> {Math.round(scale * 100)}% · 双击还原
          </button>
        )}
      </div>

      {/* Bottom Category Quick Dock */}
      <div className="triage-dock">
        <div className="triage-cat-row">
          {categories.map((cat) => (
            <button
              key={cat.id}
              className="cat-slot-btn"
              onClick={() => void onCategorize(current.path, cat.id)}
              title={`移至 ${cat.targetPath}${cat.hotkey ? ` (快捷键 ${cat.hotkey})` : ""}`}
            >
              <span className="cat-swatch" style={{ background: cat.colorHex }} />
              <span>{displayName(cat)}</span>
              {cat.hotkey && <kbd className="kbd-badge">{cat.hotkey}</kbd>}
            </button>
          ))}
          <button
            className="cat-slot-btn cat-slot-btn--danger"
            onClick={() => void onTrash(current.path)}
            title="移入待删除回收站 (Delete)"
          >
            <Trash2 size={14} />
            <span>回收站</span>
            <kbd className="kbd-badge">Del</kbd>
          </button>
        </div>
        <div className="triage-hint-bar">
          快捷键：数字键 1–9/0 一键分类 · ←/→ 切图（或开启四向键分类）· 滚轮缩放 · Del 回收站 · M 跨目录 · B 防社死 · Ctrl+Z 撤销
        </div>
      </div>
    </div>
  );
};
