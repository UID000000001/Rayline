# 折光归序 · Rayline 统一设计规范（Design System v1.0）

> 本文档是 **折光归序（Rayline）** 双端（Windows 桌面端 Tauri 2 + React / Vanilla CSS；Android 移动端 Jetpack Compose Material 3）的唯一权威视觉与布局契约。
> 任何新建或修改前端/移动端界面，**必须先阅读本规范与对应 Token 文件**，严格禁止随意硬编码间距、圆角、字号与组件尺寸。

---

## 1. 产品定位与视觉方向（Design Direction）

- **产品定位**：纯本地离线高密度媒体整理工具（**R1 Utility — 工具型效率工作台**）。核心任务是在成千上万张混杂图片、壁纸、截图、表情包、二次元插画与视频中快速筛选、识别、归类、跨目录转移与精分。
- **核心视觉原则（One Focal Point, Quiet Chrome）**：
  1. **内容为主角，界面退居其后**：用户的照片、插画与视频本身色彩极其丰富，因此应用外壳必须采用**中性无色偏基底**（暗色使用中性石墨黑 `#111214` 而非偏冷蓝的 Tailwind Slate；亮色使用中性纸白 `#F6F7F9`），确保图片原色不被界面偏色干扰。
  2. **功能驱动，零营销包装**：工具界面内严禁出现 SaaS 落地页式 Hero 宣传横幅、空洞口号、装饰性光晕与无意义卡片套卡片（Russian-doll cards）。
  3. **每屏仅一个核心焦点**：每个视图仅保留一个主操作按钮（Primary CTA），其余工具操作降级为中性次级控件或渐进披露。

---

## 2. 六大官方设计规范选型与融合结论

| 官方设计体系 | 吸收的核心规则 | 适用位置 |
|---|---|---|
| **Microsoft Fluent 2** | 4px 基础间距步进、12 列栅格结构、桌面响应式 5 策略（Reposition / Resize / Reflow / Show-Hide / Re-architect）、以留白和邻近度替代多余边框 | **Windows 桌面端主架构** |
| **Google Material Design 3** | 规范布局（Feed 网格 / Supporting Pane / List-Detail）、Window Size Classes 断点、4dp/8dp 节律、48dp 最小触控目标、Monet 动态取色 | **Android 端主架构 + 双端断点** |
| **IBM Carbon** | 严格阶梯式间距 Token、`Stack` 父级控间距原则（子元素不自带外边距）、断点切换时在既定刻度上降阶而不发明新数值 | **Token 纪律与布局组件** |
| **Atlassian Design System** | 三档语义间距区间（Small `0–8px` 控件内部 / Medium `12–24px` 卡片与区块 / Large `32–80px` 页面大区隔）与光学微调原则 | **信息层级与留白分配** |
| **Apple HIG** | 从左上到右下的阅读层级、严格对齐与缩进表达从属关系、渐进披露（Progressive Disclosure）、控件区与内容区清晰分离、媒体优先的安静外壳 | **视觉层级与工具栏收敛** |
| **Ant Design** | 1440px 桌面基准画布、左右结构（定宽侧栏 + 自适应工作区）、固定 Gutter 栅格思维 | **桌面壳层比例参考** |

> **避免冲突原则**：统一使用一套 **4px / 4dp 基底、8px / 8dp 主节律** 的 Rayline Cross-Platform Design Tokens；桌面端遵循 Fluent 2 中性平面美学与键盘优先交互，移动端遵循 Material 3 触控安全区与手势规范，两者共享同一套间距、字号、圆角和语义色体系。

---

## 3. 十大开源设计技能筛选与互补组合（零冲突方案）

| 开源仓库 | 角色定位 | 采用决策 | 原因 |
|---|---|---|---|
| `LeoStehlik/no-slop-ui` | 工具型工作台反 AI 模板规范 & 审查清单 | **核心采用** | 与 Rayline 高密度文件整理台定位 100% 匹配，直接禁用内部 Hero、卡片套卡片、药丸泛滥与弹性悬停 |
| `pbakaus/impeccable` | 既有应用迭代打磨词库（`critique`/`audit`/`polish`/`distill`/`adapt`）与确定性检测 | **核心采用** | 最擅长对已有产品界面进行专业设计师级审查与定向收敛 |
| `emilkowalski/skills` | 动效工程与交互细节（`emil-design-eng` / `improve-animations`） | **核心采用** | 专攻动效克制、正确缓动曲线、可打断性与发丝级边界打磨，与布局规范零重叠 |
| `agshinrajabov/no-slop-design` | R1–R4 表达等级、跨平台 Token（CSS + Compose）、多宽度截图验收 | **选择性吸收** | 采纳其 **R1 Utility** 定级、CSS+Compose 双端 Token 同步与多宽度渲染审查流程；不引入其 R3/R4 营销机构流程 |
| `prathameshagrawal/design-anti-slop` | 视觉 / 结构 / 概念三层审查框架（V1–V9, S1–S9, C1–C7） | **吸收审查框架** | 将三层审计维度并入统一审查清单，避免重复安装 |
| `anthropics/skills` (`frontend-design`) | "单点大胆、其余克制" 美学心法与截图自检 | **吸收核心理念** | 已完全融入上述组合，不重复安装 |
| `Leonxlnx/taste-skill` | 营销落地页 / 作品集 / 艺术指导海报 | **跳过安装** | 偏海报式营销表达，与 R1 桌面整理工具定位冲突 |
| `Nutlope/hallmark` | 50 套营销静态页主题库 + 重构前后接线防丢检查 | **跳过安装（仅借用防丢校验）** | 主题轮盘与 Rayline 固定 Token / 自定义壁纸取色系统冲突 |
| `nextlevelbuilder/ui-ux-pro-max-skill` | 80 风格 / 194 行业检索库 + 紧凑文本弹性规则 | **跳过安装（仅吸收文本防截断规则）** | 外部风格检索库易引入玻璃拟态/Bento 模板，与已锁定规范冲突 |
| `flohoeller/affectui` | React 19 AI Agent 对话/追踪组件库（shadcn） | **跳过安装** | 面向 Agent Trace / 聊天产品且依赖 shadcn，与 Rayline 离线媒体工具及零框架 Vanilla CSS 架构不匹配 |

最终沉淀为单一无冲突的项目级技能：**`.agents/skills/rayline-design-craft/SKILL.md`** 与强制规则 **`.agents/rules/design-system-guardrails.md`**。

---

## 4. 统一 Design Tokens（唯一合法数值表）

### 4.1 间距刻度（Spacing Scale — 4px / 4dp 基底）
> 严禁使用 `5px`、`7px`、`9px`、`11px`、`13px`、`14px`、`18px`、`22px`、`26px` 等刻度外魔法数字。

| Token (CSS) | Token (Compose) | 数值 | 语义档位（Atlassian） | 典型用途 |
|---|---|---|---|---|
| `--space-0` | `RaylineSpace.s0` | `0px / 0dp` | — | 无间距 |
| `--space-1` | `RaylineSpace.s1` | `4px / 4dp` | Small | 紧凑图标与标签间距、行内微间距 |
| `--space-1-5` | `RaylineSpace.s1_5` | `6px / 6dp` | Small（光学对齐） | 仅用于 Fluent 图标视觉居中与紧凑按钮图文距 |
| `--space-2` | `RaylineSpace.s2` | `8px / 8dp` | Small | 同组按钮/芯片间距、表单标签与输入框间距、卡片内紧邻元素 |
| `--space-3` | `RaylineSpace.s3` | `12px / 12dp` | Medium | 列表行内边距、网格 Gutter、侧栏分组内边距、表单字段间距 |
| `--space-4` | `RaylineSpace.s4` | `16px / 16dp` | Medium | 标准卡片内边距、移动端页边距、主区块内元素间距 |
| `--space-5` | `RaylineSpace.s5` | `20px / 20dp` | Medium | 弹窗内边距、中等视口页边距 |
| `--space-6` | `RaylineSpace.s6` | `24px / 24dp` | Medium | 桌面端页边距、主区块之间的垂直留白 |
| `--space-8` | `RaylineSpace.s8` | `32px / 32dp` | Large | 大分区隔、空状态上下呼吸留白 |
| `--space-10` | `RaylineSpace.s10` | `40px / 40dp` | Large | 独立大模块间留白 |
| `--space-12` | `RaylineSpace.s12` | `48px / 48dp` | Large | 空状态容器内边距 / 移动端安全触控基准 |

### 4.2 字号与排版层级（Typography Scale）
> 所有数字计数、分辨率、文件体积、时长、快捷键均必须启用 `font-variant-numeric: tabular-nums`。

| Token (CSS) | 数值 / 行高 | 字重 | 用途 |
|---|---|---|---|
| `--text-2xs` | `11px / 16px` | `500–600` | 微型辅助标签、快捷键 `<kbd>`、视频时长角标 |
| `--text-xs` | `12px / 16px` | `500–600` | 次要元信息（路径、分辨率、大小）、侧栏分组标题、筛选芯片 |
| `--text-sm` | `13px / 20px` | `500–600` | 工具栏按钮、导航项、输入框、正文紧凑态 |
| `--text-base` | `14px / 20px` | `400–600` | 页面正文、列表主标题、设置项主文案 |
| `--text-md` | `16px / 24px` | `600–700` | 顶栏页面标题、分区标题、弹窗标题 |
| `--text-lg` | `20px / 28px` | `700` | 页面级主标题（带 `-0.015em` 字距收紧） |

### 4.3 圆角刻度（Radius Scale）
> 禁止随处 `rounded-2xl` / 气泡胶囊泛滥；严格区分控件、容器与状态点。

| Token (CSS) | Token (Compose) | 数值 | 用途 |
|---|---|---|---|
| `--radius-xs` | `RaylineRadius.xs` | `4px / 4dp` | 快捷键 `<kbd>`、颜色色块、微角标 |
| `--radius-sm` | `RaylineRadius.sm` | `6px / 6dp` | 按钮、输入框、下拉框、导航项、状态徽章 |
| `--radius-md` | `RaylineRadius.md` | `8px / 8dp` | 媒体缩略图卡片、目录卡片、列表项容器 |
| `--radius-lg` | `RaylineRadius.lg` | `12px / 12dp` | 弹窗、悬浮批量操作栏、大容器分组 |
| `--radius-full` | `RaylineRadius.full` | `9999px` | 圆形复选指示器、纯状态圆点、滚动条滑块 |

### 4.4 组件标准尺寸（Control Sizes）
| Token (CSS) | 数值 | 用途 |
|---|---|---|
| `--control-sm` | `28px` | 行内轻量辅助按钮、筛选芯片 |
| `--control-md` | `32px` | 标准桌面按钮、输入框、下拉框、图标按钮（`32×32`） |
| `--control-lg` | `40px` | 核心强调 CTA、弹窗主操作按钮 |
| `--touch-min` | `44px`（Web 窄屏）/ `48dp`（Android） | 移动端与触控最小点击热区 |
| `--sidebar-width` | `240px` | 桌面端固定左侧导航栏宽度 |
| `--topbar-height` | `56px` | 桌面端标准顶栏高度（窄屏允许自然换行至 `auto`） |
| `--content-max` | `1040px` | 表单/设置/管理类页面最大可读宽度（媒体网格保持全宽） |

### 4.5 色彩与表面层级（Neutral Surface + Semantic Roles）
- **暗色模式（默认，中性石墨无蓝偏）**：
  - 画布 `--bg-canvas: #111214`
  - 一级面板 `--bg-surface: #181A1F`
  - 二级控件/列表项 `--bg-subtle: #1F2229`
  - 悬停态 `--bg-hover: #272B34`
  - 发丝边框 `--border-subtle: rgba(255, 255, 255, 0.08)` / 强边框 `--border-strong: rgba(255, 255, 255, 0.16)`
  - 正文 `--text-primary: #F3F4F6` / 次文 `--text-secondary: #9CA3AF` / 弱文 `--text-tertiary: #6B7280`
- **浅色模式（中性冷灰纸白）**：
  - 画布 `--bg-canvas: #F6F7F9`
  - 一级面板 `--bg-surface: #FFFFFF`
  - 二级控件 `--bg-subtle: #EEF1F5`
  - 悬停态 `--bg-hover: #E5E9F0`
  - 边框 `--border-subtle: rgba(15, 23, 42, 0.09)` / `--border-strong: rgba(15, 23, 42, 0.18)`
  - 正文 `--text-primary: #111827` / 次文 `--text-secondary: #4B5563` / 弱文 `--text-tertiary: #6B7280`
- **毛玻璃（Backdrop Blur）边界规则**：
  - 默认纯色背景下**严禁**使用 `backdrop-filter: blur(...)`（避免无谓 GPU 开销与浑浊边界）。
  - 仅在用户主动启用自定义壁纸（`data-wallpaper="true"`）时开启克制的半透明表面与模糊。

### 4.6 动效规范（Emil Kowalski Motion Discipline）
- **禁止 `transition: all`**，必须显式列出过渡属性（`background-color`, `border-color`, `color`, `opacity`, `transform`）。
- **禁止网格卡片弹性跳动**（`translateY(-2px)` 等悬停跳动会破坏高密度图片网格的扫描稳定性）；改用边框提亮与克制阴影。
- **缓动与时长 Token**：
  - `--ease-out: cubic-bezier(0.22, 1, 0.36, 1)`（入场、抽屉展开、弹窗）
  - `--duration-fast: 120ms`（按钮悬停、按压缩放 `scale(0.98)`）
  - `--duration-normal: 180ms`（面板切换、抽屉滑入、模糊切换）
- **无障碍动效降级**：强制响应 `@media (prefers-reduced-motion: reduce)`，降级为瞬时切换。

---

## 5. 响应式断点与布局规则（Responsive Breakpoints）

| 断点等级 | 视口宽度 | 导航结构 | 页面边距 | 媒体网格列数上限 | 表单/卡片列数 |
|---|---|---|---|---|---|
| **Compact（窄屏/手机）** | `< 640px` | 侧栏收起为滑出抽屉 + 顶栏汉堡键 | `16px` (`--space-4`) | 最多 `2` 列 | 单列堆叠 |
| **Medium（平板/半屏）** | `640px – 1023px` | 侧栏收起为滑出抽屉 + 顶栏汉堡键 | `20px` (`--space-5`) | 最多 `3` 列 | 1–2 列自适应 |
| **Expanded（标准笔记本）** | `1024px – 1365px` | `240px` 固定侧栏 + 流式工作区 | `24px` (`--space-6`) | 最多 `4` 列（工具栏智能换行不裁切） | 2 列 |
| **Wide（桌面大屏）** | `≥ 1366px` | `240px` 固定侧栏 + 全宽网格 / `1040px` 表单区 | `24px` (`--space-6`) | `3–7` 列自由调节（默认 `5` 列） | 2–3 列 |

---

## 6. 每次新建或修改前端页面的强制执行流程

1. **先读规范**：修改任何 UI 前，必须阅读本文件与 `tokens.css` / `DesignTokens.kt`。
2. **严守 Token**：所有新增或修改的样式只允许使用定义好的 Token，禁止新增任意魔法像素值或内联硬编码样式。
3. **实机渲染截图**：构建并运行真实浏览器（Playwright / Chromium），至少在 **3 个宽度**（`1440×900` 桌面、`1024×768` 紧凑笔记本、`480×844` 窄屏/移动端）以及暗/亮双主题下截图。
4. **视觉与可用性审查**：逐图核查（1）对齐与基线一致（2）留白呼吸与信息层级（3）零文字异常换行/裁切/横向滚动条（4）键盘焦点与无障碍对比度（5）零 AI 模板痕迹。
5. **自动修正闭环**：若发现任何缺陷，立刻修复并重新渲染截图验证，直至零缺陷通过。
