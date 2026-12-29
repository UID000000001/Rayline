package com.mediasieve.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.R

/**
 * Shared Rayline Android Design System Primitives.
 * Mirrors Desktop v2 High-Craft visual language (Fluent 2 + Material Design 3 + 4dp/8dp tokens):
 * - Single-layer hairline-bordered surfaces (zero Russian-doll card nesting)
 * - Grouped list containers with inset hairline dividers
 * - Quiet eyebrow section headers with tabular counts
 * - Tonal icon tiles (38dp rounded-8dp)
 * - Restrained status badges & monospace technical chips
 */

@Composable
fun raylineHairlineColor(): Color {
    val visual = LocalAppVisualContext.current
    val colors = MaterialTheme.colorScheme
    return if (visual.isDark) {
        Color.White.copy(alpha = 0.09f)
    } else {
        colors.outlineVariant.copy(alpha = 0.72f)
    }
}

@Composable
fun raylineSubtleDividerColor(): Color {
    val visual = LocalAppVisualContext.current
    val colors = MaterialTheme.colorScheme
    return if (visual.isDark) {
        Color.White.copy(alpha = 0.06f)
    } else {
        colors.outlineVariant.copy(alpha = 0.55f)
    }
}

@Composable
fun RaylineTopBarDivider() {
    HorizontalDivider(
        thickness = 0.75.dp,
        color = raylineHairlineColor()
    )
}

@Composable
fun RaylineSectionHeader(
    title: String,
    countText: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = RaylineSpace.s1, vertical = RaylineSpace.s1),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                letterSpacing = 0.2.sp
            )
            if (!countText.isNullOrBlank()) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = colors.onSurfaceVariant.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clip(RaylineRadius.chip)
                        .background(colors.surfaceVariant.copy(alpha = 0.85f))
                        .padding(horizontal = RaylineSpace.s1_5, vertical = 1.dp)
                )
            }
        }
        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = trailing
            )
        }
    }
}

/**
 * Single-layer hairline-bordered card container.
 * Uses crisp 0.85dp hairline border instead of muddy drop shadows.
 */
@Composable
fun RaylineSurfaceCard(
    modifier: Modifier = Modifier,
    shape: Shape = RaylineRadius.sheet,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = raylineHairlineColor(),
    contentPadding: Dp = RaylineSpace.s4,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.85.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3),
            content = content
        )
    }
}

/**
 * Unified grouped list panel (Apple HIG Inset Grouped / Desktop .surface-list).
 * Renders multiple rows inside one hairline-bordered container separated by inset dividers.
 */
@Composable
fun RaylineGroupedSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RaylineRadius.sheet,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = raylineHairlineColor(),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = containerColor,
        border = BorderStroke(0.85.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            content = content
        )
    }
}

@Composable
fun RaylineListDivider(startIndent: Dp = RaylineSpace.s4) {
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.75.dp,
        color = raylineSubtleDividerColor()
    )
}

/**
 * 38dp tonal icon tile matching Desktop's 36x36 .folder-tile-icon.
 */
@Composable
fun RaylineTonalIconBox(
    icon: ImageVector,
    tint: Color,
    containerColor: Color = tint.copy(alpha = 0.13f),
    borderColor: Color = tint.copy(alpha = 0.24f),
    size: Dp = 38.dp,
    iconSize: Dp = 19.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RaylineRadius.card)
            .background(containerColor)
            .border(0.75.dp, borderColor, RaylineRadius.card),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun RaylineStatusTag(
    text: String,
    tint: Color,
    modifier: Modifier = Modifier,
    showDot: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(RaylineRadius.chip)
            .background(tint.copy(alpha = 0.13f))
            .padding(horizontal = RaylineSpace.s1_5, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1)
    ) {
        if (showDot) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(tint)
            )
        }
        Text(
            text = text,
            color = tint,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun RaylineMonoChip(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Text(
        text = text,
        color = colors.onSurfaceVariant,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        fontFamily = FontFamily.Monospace,
        modifier = modifier
            .clip(RaylineRadius.chip)
            .border(0.75.dp, raylineHairlineColor(), RaylineRadius.chip)
            .padding(horizontal = RaylineSpace.s1_5, vertical = 1.dp)
    )
}

/**
 * Full-screen opaque privacy curtain rendered immediately when leaving to Recents
 * while FLAG_SECURE screen protection is enabled (protects OEM ROM task switchers).
 */
@Composable
fun RaylinePrivacyCurtain() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_rayline_logo),
                contentDescription = "折光归序 Rayline",
                modifier = Modifier
                    .size(56.dp)
                    .clip(RaylineRadius.sheet)
            )
            Spacer(modifier = Modifier.height(RaylineSpace.s1))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "折光归序 · 隐私保护中",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
            }
            Text(
                text = "已隐藏后台多任务预览画面",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
    }
}
