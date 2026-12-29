---
name: rayline-design-craft
description: Unified conflict-free UI design, anti-slop review, motion engineering, and multi-viewport visual QA skill for Rayline (Desktop Tauri/React + Android Compose). Read and follow before creating or modifying any frontend or mobile screen.
---

# Rayline Design Craft Skill

A unified, conflict-free design workflow tailored to **折光归序 · Rayline** (`R1 Utility` high-density offline media organizer), synthesizing:
- **Official Layout Systems**: Microsoft Fluent 2 (Windows Desktop) + Google Material Design 3 (Android Compose) + IBM Carbon / Atlassian 4px/8px Token Discipline + Apple HIG Media-First Hierarchy.
- **Complementary Open-Source Skills (Conflict-Free 4-Pillar Stack)**:
  1. `LeoStehlik/no-slop-ui` — R1 work-screen anti-slop guardrails & acceptance gate.
  2. `pbakaus/impeccable` — Iterative refinement vocabulary (`critique`, `audit`, `polish`, `distill`, `adapt`).
  3. `emilkowalski/skills` (`emil-design-eng`) — Motion restraint, explicit easing curves, tactile feedback, hairline borders.
  4. `agshinrajabov/no-slop-design` + `prathameshagrawal/design-anti-slop` — R1 Utility register, cross-platform CSS/Compose tokens, Visual/Structural/Conceptual 3-layer audit, and multi-viewport screenshot review.

---

## Phase 1: Design Before Code (Mandatory)

Before writing or editing ANY UI code:
1. Read `docs/DESIGN_SYSTEM.md` and the platform token file:
   - Desktop: `desktop/src/styles/tokens.css`
   - Android: `app/src/main/java/com/mediasieve/app/ui/theme/DesignTokens.kt`
2. State clearly in your plan:
   - **Primary user task** of the screen (what must be immediately scannable and actionable in `< 1s`?).
   - **Single primary focal CTA** (at most ONE `.btn-primary` / Filled primary action per viewport).
   - **Information hierarchy** (L1 Page/Task Title → L2 Section Header → L3 Content/Media → L4 Secondary Metadata).
   - **Responsive behavior** across `Wide (≥1366px)`, `Expanded (1024–1365px)`, `Medium (640–1023px)`, and `Compact (<640px)`.

---

## Phase 2: Build With Strict Token Discipline

### Hard Token Rules
- **Spacing**: Only `--space-0` through `--space-12` (`4px` base / `8px` rhythm; `--space-1-5` = `6px` ONLY for optical icon alignment). Parent containers own rhythm via `gap` (Carbon Stack rule); avoid ad-hoc margins on children.
- **Typography**: Only `--text-2xs` (`11px`), `--text-xs` (`12px`), `--text-sm` (`13px`), `--text-base` (`14px`), `--text-md` (`16px`), `--text-lg` (`20px`). Apply `font-variant-numeric: tabular-nums` to every count, dimension, file size, duration, and shortcut key.
- **Radii**: Only `--radius-xs` (`4px`), `--radius-sm` (`6px`), `--radius-md` (`8px`), `--radius-lg` (`12px`), `--radius-full` (`9999px`).
- **Control Heights**: `--control-sm` (`28px`), `--control-md` (`32px`), `--control-lg` (`40px`); compact touch targets `≥ 44px` (`48dp` Android).
- **Neutral Photo-Accurate Surfaces**: Keep default dark (`#111214` / `#181A1F`) and light (`#F6F7F9` / `#FFFFFF`) strictly neutral so photos/illustrations never suffer a blue/purple color cast.
- **Wallpaper-Scoped Blur**: Apply `backdrop-filter` ONLY when `[data-wallpaper="true"]` is active.

### Hard Anti-Slop Bans
- ❌ Marketing hero banners, slogans, or duplicated CTAs inside utility views.
- ❌ Cards nested inside cards (Russian-doll double borders). Group sections via whitespace (`--space-6` / `--space-8`) and crisp flat section headers.
- ❌ `transition: all` or bouncy `translateY` hover lifts on media grid cards or list rows.
- ❌ Pill soup (4+ floating bubbles on one row or bright neon chips covering photo thumbnails).
- ❌ Truncated Chinese/English labels caused by cramming 3+ competing controls into a rigid single-line header.
- ❌ Missing `:focus-visible` outlines or ignoring `prefers-reduced-motion`.

### Motion Craft (Emil Kowalski)
- Use explicit property transitions (`background-color`, `border-color`, `color`, `opacity`, `transform`).
- Curve: `--ease-out: cubic-bezier(0.22, 1, 0.36, 1)`.
- Durations: `--duration-fast: 120ms` (micro-feedback), `--duration-normal: 180ms` (drawers, modals, blur).
- Tactile press: buttons use `:active:not(:disabled) { transform: scale(0.98); }` — never on large cards.

---

## Phase 3: Render, Critique & Auto-Fix (Mandatory Gate)

After building (`npm run build` for Desktop), **never declare UI work finished by inspecting code alone**:

1. **Render Real Screenshots** in headless Chromium/Playwright across at least 3 widths + both themes:
   - Desktop Wide (`1440×900` — Dark & Light)
   - Compact Laptop (`1024×768`)
   - Mobile / Narrow Split (`480×844` — verify drawer navigation, reflowed controls, 2-col media grid, zero horizontal overflow)
2. **3-Layer Professional Designer Critique**:
   - **Visual**: Are surfaces quiet and photo-accurate? Any stray inline magic numbers, double borders, harsh contrast, or badge noise?
   - **Structural**: Does alignment hold along vertical rails? Are topbar controls & folder titles completely unclipped at `1024px` and `480px`? Is there clear breathing room between distinct groups?
   - **Conceptual & Functional**: Is the user's primary task front-and-center? Are all interactive wiring, shortcuts, empty/loading states, and undo flows preserved?
3. **Verdict & Auto-Fix**:
   - Issue an honest verdict: **PASS** (zero P0/P1 findings) or **REVISE** (fix every defect immediately and re-render screenshots until **PASS**).
