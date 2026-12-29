---
trigger: model_decision
description: Enforce Rayline Design System tokens, R1 Utility anti-slop rules, motion discipline, and mandatory multi-viewport screenshot verification on every UI creation or edit.
---

# Rayline Frontend & UI Design Guardrails

Whenever creating or modifying ANY UI file (`desktop/src/**`, `app/src/main/java/com/mediasieve/app/ui/**`):

1. **Read First**: Read `docs/DESIGN_SYSTEM.md` and the token contract (`desktop/src/styles/tokens.css` or `app/src/main/java/com/mediasieve/app/ui/theme/DesignTokens.kt`) BEFORE writing code.
2. **Strict Token Discipline**:
   - Spacing MUST come from the 4px/8px scale (`--space-*` / `RaylineSpace.*`). NEVER use arbitrary values (`5px`, `7px`, `9px`, `11px`, `13px`, `14px`, `18px`, `22px`, `26px`, `58px`).
   - Radii MUST come from `--radius-xs|sm|md|lg|full` / `RaylineRadius.*`.
   - Font sizes MUST come from `--text-2xs|xs|sm|base|md|lg`. Use `tabular-nums` for counts, file sizes, dimensions, durations, and hotkeys.
   - Control heights MUST come from `--control-sm|md|lg` (and `≥ 44px` on compact web / `≥ 48dp` on Android).
   - Avoid inline `style={{ ... }}` magic numbers; define semantic token-backed classes in CSS.
3. **Anti-Slop Bans (R1 Utility Tool)**:
   - NO SaaS marketing hero banners or slogan walls inside utility views.
   - NO Russian-doll cards-in-cards (use whitespace & flat section headers instead of nested bordered boxes).
   - NO unconditional `backdrop-filter: blur(...)` when no custom wallpaper is active (`[data-wallpaper="true"]` only).
   - NO `transition: all` and NO bouncy `translateY` hover jumps on dense grid cards.
   - NO purple-on-dark gradients, gradient headline text, or glowing colored borders.
   - NO pill soup (keep metadata structured with hairline separators, muted mono `<kbd>`, and restrained status dots).
4. **Motion & Accessibility**:
   - Transitions MUST specify explicit properties with `--ease-out` and `--duration-fast` / `--duration-normal`.
   - Provide visible `:focus-visible` rings on all interactive elements and honor `@media (prefers-reduced-motion: reduce)`.
5. **Mandatory Multi-Viewport Visual Verification**:
   - After modifying web/desktop UI, run a real headless browser render at Desktop (`1440×900`), Laptop (`1024×768`), and Compact/Mobile (`480×844`) widths (plus Dark & Light modes).
   - Inspect every screenshot for alignment, whitespace, visual hierarchy, truncation, and zero horizontal overflow. Auto-fix any defects and re-verify before reporting done.
