package com.mediasieve.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.data.prefs.AppSettings
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineGroupedSurface
import com.mediasieve.app.ui.theme.RaylineListDivider
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSectionHeader
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RaylineStatusTag
import com.mediasieve.app.ui.theme.RaylineSurfaceCard
import com.mediasieve.app.ui.theme.RaylineTonalIconBox
import com.mediasieve.app.ui.theme.RaylineTopBarDivider
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.ThemeMode
import com.mediasieve.app.ui.theme.ThemePresets
import com.mediasieve.app.ui.theme.raylineHairlineColor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AppearanceScreen(
    settings: AppSettings,
    isImportingBackground: Boolean,
    onBack: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccentColor: (Long, Boolean) -> Unit,
    onPickBackgroundImage: () -> Unit,
    onClearBackground: () -> Unit,
    onSetScrimAlpha: (Float) -> Unit,
    onSetBlurDp: (Float) -> Unit,
    onSetCardOpacity: (Float) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()

    Scaffold(
        containerColor = visual.scaffoldContainerColor(),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = visual.topBarContainerColor()
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                        }
                    },
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("外观、深浅模式与自定义背景", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "浅/深色切换 · 壁纸智能取色 · 对比度调节",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                )
                RaylineTopBarDivider()
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s4)
        ) {
            // Live Preview Surface
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "实时视觉预览")
                    RaylineSurfaceCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                        ) {
                            RaylineTonalIconBox(
                                icon = if (visual.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                tint = colors.primary
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                                ) {
                                    Text(
                                        text = if (visual.isDark) "深色主题" else "浅色主题",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    RaylineStatusTag(
                                        text = if (visual.hasCustomBackground) "自定义壁纸" else "中性画布",
                                        tint = colors.primary
                                    )
                                }
                                Text(
                                    text = if (visual.hasCustomBackground) {
                                        val bgTone = if (settings.backgroundIsDark) "偏暗壁纸" else "偏亮壁纸"
                                        "已检测为 $bgTone，已自动协调遮罩与卡片通透度。"
                                    } else {
                                        "采用中性无色偏画布，确保照片与插画色彩还原准确。"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                            Box(
                                modifier = Modifier
                                    .clip(RaylineRadius.card)
                                    .background(colors.primary)
                                    .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s1_5)
                            ) {
                                Text("主操作", color = colors.onPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RaylineRadius.card)
                                    .background(colors.primaryContainer)
                                    .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s1_5)
                            ) {
                                Text("高亮容器", color = colors.onPrimaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RaylineRadius.card)
                                    .background(colors.surfaceVariant)
                                    .border(0.85.dp, hairline, RaylineRadius.card)
                                    .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s1_5)
                            ) {
                                Text("细描边层", color = colors.onSurface, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Section 1: Light / Dark / System / Auto-by-Background Mode
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "浅色 / 深色模式")
                    RaylineGroupedSurface {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            val selected = settings.themeMode == mode
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (selected) colors.primary.copy(alpha = 0.06f) else Color.Transparent)
                                    .clickable { onSelectThemeMode(mode) }
                                    .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selected,
                                    onClick = { onSelectThemeMode(mode) }
                                )
                                Spacer(modifier = Modifier.width(RaylineSpace.s1))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = mode.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            if (idx < ThemeMode.entries.lastIndex) {
                                RaylineListDivider(startIndent = 52.dp)
                            }
                        }
                    }
                }
            }

            // Section 2: Custom Background + Palette Extraction + Readability Sliders
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "自定义背景与智能取色")
                    RaylineSurfaceCard {
                        Text(
                            text = "选中任意图片作为背景后，会自动复制到应用内部安全保存（整理移动原图也不会失效），同时分析明暗度并提取主题色。",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Button(
                                enabled = !isImportingBackground,
                                onClick = onPickBackgroundImage,
                                shape = RaylineRadius.card,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isImportingBackground) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(RaylineSpace.s2))
                                    Text("提取主题色中…")
                                } else {
                                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                                    Text(if (visual.hasCustomBackground) "更换背景图片" else "选择背景图片")
                                }
                            }
                            if (visual.hasCustomBackground) {
                                OutlinedButton(
                                    onClick = onClearBackground,
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, RoseDanger.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseDanger)
                                ) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1))
                                    Text("恢复纯色")
                                }
                            }
                        }

                        if (visual.hasCustomBackground && settings.backgroundExtractedColors.isNotEmpty()) {
                            RaylineListDivider(startIndent = 0.dp)
                            Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "从背景提取的主题色（点选切换）",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurface
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2),
                                    verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                                ) {
                                    settings.backgroundExtractedColors.forEach { hex ->
                                        val isSelected = settings.useBackgroundAccent && settings.accentColorHex == hex
                                        ColorSwatchCircle(
                                            color = Color(hex),
                                            selected = isSelected,
                                            onClick = { onSelectAccentColor(hex, true) }
                                        )
                                    }
                                }
                            }
                        }

                        if (visual.hasCustomBackground) {
                            RaylineListDivider(startIndent = 0.dp)
                            SliderSettingRow(
                                label = "背景遮罩强度（${if (visual.isDark) "深色压暗" else "浅色柔光"}）",
                                valueText = "${(settings.backgroundScrimAlpha * 100).roundToInt()}%",
                                value = settings.backgroundScrimAlpha,
                                valueRange = 0f..0.85f,
                                onValueChange = onSetScrimAlpha
                            )
                            SliderSettingRow(
                                label = "背景模糊柔化（Android 12+ 高斯模糊）",
                                valueText = "${settings.backgroundBlurDp.roundToInt()} dp",
                                value = settings.backgroundBlurDp,
                                valueRange = 0f..24f,
                                onValueChange = onSetBlurDp
                            )
                            SliderSettingRow(
                                label = "卡片不透明度（通透感调节）",
                                valueText = "${(settings.cardOpacity * 100).roundToInt()}%",
                                value = settings.cardOpacity,
                                valueRange = 0.55f..1.0f,
                                onValueChange = onSetCardOpacity
                            )
                        }
                    }
                }
            }

            // Section 3: Curated Accent Presets
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(
                        title = "精选预设配色",
                        countText = "${ThemePresets.all.size} 款"
                    )
                    RaylineSurfaceCard {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            ThemePresets.all.forEach { preset ->
                                val selected = !settings.useBackgroundAccent && settings.accentColorHex == preset.colorHex
                                Row(
                                    modifier = Modifier
                                        .clip(RaylineRadius.card)
                                        .background(
                                            if (selected) colors.primary.copy(alpha = 0.12f)
                                            else colors.surfaceVariant.copy(alpha = 0.5f)
                                        )
                                        .border(
                                            width = if (selected) 1.25.dp else 0.85.dp,
                                            color = if (selected) colors.primary else hairline,
                                            shape = RaylineRadius.card
                                        )
                                        .clickable { onSelectAccentColor(preset.colorHex, false) }
                                        .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.colorHex))
                                    )
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.primary else colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(RaylineSpace.s6)) }
        }
    }
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val ringColor = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(color)
            .then(if (selected) Modifier.border(2.dp, ringColor, CircleShape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "已选中",
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = colors.onSurface)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = colors.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange
        )
    }
}
