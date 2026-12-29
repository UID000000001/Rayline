package com.mediasieve.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Unified Rayline Cross-Platform Design Tokens (Android Compose mirror of docs/DESIGN_SYSTEM.md).
 * Strictly aligned to the 4dp base / 8dp primary rhythm (Material Design 3 + Fluent 2 + Carbon).
 * Always reference these tokens instead of introducing ad-hoc dp literals.
 */
object RaylineSpace {
    val s0 = 0.dp
    val s1 = 4.dp      // Tight icon-to-label gap
    val s1_5 = 6.dp    // Optical icon alignment only
    val s2 = 8.dp      // Sibling controls, compact gaps
    val s3 = 12.dp     // List item padding, grid gutters, form spacing
    val s4 = 16.dp     // Standard card padding, Compact screen margin
    val s5 = 20.dp     // Modal / dialog padding, Medium margin
    val s6 = 24.dp     // Major section separation, Expanded screen margin
    val s8 = 32.dp     // Large breathing space / empty states
    val s10 = 40.dp    // Major page group separation
    val s12 = 48.dp    // Minimum Android accessibility touch target
}

object RaylineRadius {
    val xs = 4.dp
    val sm = 6.dp
    val md = 8.dp
    val lg = 12.dp
    val full = 999.dp

    val chip = RoundedCornerShape(sm)
    val card = RoundedCornerShape(md)
    val sheet = RoundedCornerShape(lg)
    val pill = RoundedCornerShape(full)
}

object RaylineSize {
    val touchTargetMin = 48.dp
    val controlSm = 32.dp
    val controlMd = 40.dp
    val controlLg = 48.dp
    val iconSm = 16.dp
    val iconMd = 20.dp
    val iconLg = 24.dp
    val compactBreakpoint = 600.dp
    val expandedBreakpoint = 840.dp
}
