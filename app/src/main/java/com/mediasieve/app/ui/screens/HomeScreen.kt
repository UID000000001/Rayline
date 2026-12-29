package com.mediasieve.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.BuildConfig
import com.mediasieve.app.R
import com.mediasieve.app.data.db.PinnedFolderEntity
import com.mediasieve.app.data.db.RecentFolderEntity
import com.mediasieve.app.data.model.CategoryTarget
import com.mediasieve.app.data.model.FolderSummary
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.model.TrashEntry
import com.mediasieve.app.data.storage.CategoryFolderHelper
import com.mediasieve.app.data.storage.DirectoryEntry
import com.mediasieve.app.ui.components.FolderPickerDialog
import com.mediasieve.app.ui.theme.AmberAccent
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineGroupedSurface
import com.mediasieve.app.ui.theme.RaylineListDivider
import com.mediasieve.app.ui.theme.RaylineMonoChip
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSectionHeader
import com.mediasieve.app.ui.theme.RaylineSize
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RaylineStatusTag
import com.mediasieve.app.ui.theme.RaylineSurfaceCard
import com.mediasieve.app.ui.theme.RaylineTonalIconBox
import com.mediasieve.app.ui.theme.RaylineTopBarDivider
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.SkyInfo
import com.mediasieve.app.ui.theme.VioletSecondary
import com.mediasieve.app.ui.theme.raylineHairlineColor
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    hasStoragePermission: Boolean,
    quickFolders: List<FolderSummary>,
    isDiscoveringFolders: Boolean,
    pinnedFolders: List<PinnedFolderEntity>,
    pinnedFolderCounts: Map<String, Int>,
    recentFolders: List<RecentFolderEntity>,
    categories: List<CategoryTarget>,
    trashEntries: List<TrashEntry>,
    undoableCount: Int,
    discreetMode: Boolean,
    hasPin: Boolean,
    storageRootPath: String,
    onRequestPermission: () -> Unit,
    onRefreshFolders: () -> Unit,
    onToggleDiscreetMode: () -> Unit,
    onQuickToggleDayNight: (Boolean) -> Unit,
    onOpenFolder: (String, Boolean) -> Unit,
    onPinFolder: (String, Boolean) -> Unit,
    onUnpinFolder: (String) -> Unit,
    onAddFolderAsCategory: (String) -> Unit,
    onNavigateCategories: () -> Unit,
    onNavigateTrash: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigatePrivacy: () -> Unit,
    onNavigateAppearance: () -> Unit,
    onNavigateAbout: () -> Unit,
    onListChildren: suspend (String, Boolean) -> List<DirectoryEntry>,
    onCreateSubfolder: suspend (String, String) -> File?
) {
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current

    var showFolderPicker by remember { mutableStateOf(false) }
    var pickerPinOnlyMode by remember { mutableStateOf(false) }
    var scanRecursive by remember { mutableStateOf(false) }
    var showAllRecent by remember { mutableStateOf(false) }

    val pinnedPaths = remember(pinnedFolders) { pinnedFolders.map { it.path }.toSet() }
    val categoryPaths = remember(categories) {
        categories.map { CategoryFolderHelper.normalizePath(it.targetPath) }.toSet()
    }

    if (showFolderPicker) {
        FolderPickerDialog(
            title = if (pickerPinOnlyMode) "选择要固定到首页的文件夹" else "选择要整理的杂乱文件夹",
            initialPath = storageRootPath,
            storageRootPath = storageRootPath,
            showPinToHomeOption = !pickerPinOnlyMode,
            defaultPinToHome = true,
            showAddAsCategoryOption = true,
            onListChildren = onListChildren,
            onCreateSubfolder = onCreateSubfolder,
            onConfirmPathOptions = { picked, shouldPin, shouldAddCat ->
                showFolderPicker = false
                if (shouldAddCat) {
                    onAddFolderAsCategory(picked)
                }
                if (pickerPinOnlyMode) {
                    onPinFolder(picked, scanRecursive)
                } else {
                    if (shouldPin) {
                        onPinFolder(picked, scanRecursive)
                    }
                    onOpenFolder(picked, scanRecursive)
                }
            },
            onDismiss = { showFolderPicker = false }
        )
    }

    val trashTotalBytes = remember(trashEntries) { trashEntries.sumOf { it.sizeBytes } }
    val noMediaCatCount = remember(categories) { categories.count { it.createNoMedia } }
    val displayedRecents = if (showAllRecent) recentFolders else recentFolders.take(6)

    Scaffold(
        containerColor = visual.scaffoldContainerColor(),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = visual.topBarContainerColor()
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_rayline_logo),
                                contentDescription = "折光归序 Rayline 图标",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RaylineRadius.card)
                            )
                            Spacer(modifier = Modifier.width(RaylineSpace.s3))
                            Column {
                                Text("折光归序 · Rayline", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    text = "v${BuildConfig.VERSION_NAME} · 本地离线整理",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { onQuickToggleDayNight(visual.isDark) }) {
                            Icon(
                                imageVector = if (visual.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "切换浅色/深色模式",
                                tint = colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onToggleDiscreetMode) {
                            Icon(
                                imageVector = if (discreetMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "防社死模糊模式",
                                tint = if (discreetMode) RoseDanger else colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = onNavigatePrivacy) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = "隐私与设置",
                                tint = if (hasPin) colors.primary else colors.onSurfaceVariant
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
            contentPadding = PaddingValues(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s4),
            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s5)
        ) {
            // Permission Onboarding Card (only when storage permission missing)
            if (!hasStoragePermission) {
                item(key = "perm_gate") {
                    RaylineSurfaceCard(
                        borderColor = AmberAccent.copy(alpha = 0.45f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                        ) {
                            RaylineTonalIconBox(icon = Icons.Rounded.Security, tint = AmberAccent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "需要「所有文件访问权限」",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    "用于高速移动文件及写入 .nomedia，全部识别均 100% 本地离线完成",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onRequestPermission,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RaylineRadius.card
                        ) {
                            Text("前往系统设置开启权限", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Task-First Utility Header + Live Telemetry Strip + Single Primary CTA
            item(key = "utility_header") {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)) {
                    Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1)) {
                        Text(
                            text = "选择要整理的本地文件夹",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.onSurface
                        )
                        HomeTelemetryStrip(
                            pinnedCount = pinnedFolders.size,
                            categoryCount = categories.size,
                            trashCount = trashEntries.size
                        )
                    }

                    Button(
                        enabled = hasStoragePermission,
                        onClick = {
                            pickerPinOnlyMode = false
                            showFolderPicker = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = RaylineRadius.card
                    ) {
                        Icon(
                            Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(RaylineSpace.s2))
                        Text("浏览手机存储选择任意文件夹", fontWeight = FontWeight.SemiBold)
                    }

                    // Compact hairline recursive-scan strip (zero bulky gray card nesting)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RaylineRadius.card)
                            .clickable { scanRecursive = !scanRecursive },
                        shape = RaylineRadius.card,
                        color = colors.surface,
                        border = BorderStroke(0.85.dp, raylineHairlineColor())
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s1_5),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "同时扫描子文件夹（递归模式）",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    "浏览或打开常见目录时一并纳管深层子目录",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = scanRecursive,
                                onCheckedChange = { scanRecursive = it }
                            )
                        }
                    }
                }
            }

            // 2x2 Utility Hub Grid (Hairline-bordered tonal tiles with clear visual hierarchy)
            item(key = "hub_grid") {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                    RaylineSectionHeader(title = "快捷管理")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                    ) {
                        HubTileCard(
                            title = "分类目标",
                            subtitle = "${categories.size} 个 · $noMediaCatCount 含隐藏",
                            icon = Icons.Rounded.Category,
                            accent = VioletSecondary,
                            onClick = onNavigateCategories,
                            modifier = Modifier.weight(1f)
                        )
                        HubTileCard(
                            title = "回收站",
                            subtitle = if (trashEntries.isEmpty()) "空 · 防误删"
                            else "${trashEntries.size} 项 · ${MediaItem.formatFileSize(trashTotalBytes)}",
                            icon = Icons.Rounded.DeleteOutline,
                            accent = RoseDanger,
                            onClick = onNavigateTrash,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                    ) {
                        HubTileCard(
                            title = "整理历史",
                            subtitle = if (undoableCount > 0) "$undoableCount 项可撤销" else "随时整批回退",
                            icon = Icons.Rounded.History,
                            accent = SkyInfo,
                            onClick = onNavigateHistory,
                            modifier = Modifier.weight(1f)
                        )
                        HubTileCard(
                            title = "外观与背景",
                            subtitle = buildString {
                                append(if (visual.isDark) "石墨深色" else "纸白浅色")
                                if (visual.hasCustomBackground) append(" · 壁纸")
                            },
                            icon = Icons.Rounded.Palette,
                            accent = colors.primary,
                            onClick = onNavigateAppearance,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ==================== PINNED FOLDERS (Unified Grouped Panel) ====================
            if (hasStoragePermission) {
                item(key = "pinned_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                        RaylineSectionHeader(
                            title = "已固定目录",
                            countText = "${pinnedFolders.size}"
                        ) {
                            TextButton(
                                onClick = {
                                    pickerPinOnlyMode = true
                                    showFolderPicker = true
                                },
                                contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = 0.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("添加固定", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        if (pinnedFolders.isEmpty()) {
                            RaylineSurfaceCard(
                                modifier = Modifier.clickable {
                                    pickerPinOnlyMode = true
                                    showFolderPicker = true
                                }
                            ) {
                                Text(
                                    text = "还没有固定目录。点右上角「添加固定」或在下方目录点击图钉图标，即可常驻首页。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        } else {
                            RaylineGroupedSurface {
                                pinnedFolders.forEachIndexed { idx, pinned ->
                                    val count = pinnedFolderCounts[pinned.path]
                                    val hasNoMedia = remember(pinned.path) { File(pinned.path, ".nomedia").exists() }
                                    val isCategory = CategoryFolderHelper.normalizePath(pinned.path) in categoryPaths
                                    FolderGroupedRow(
                                        title = pinned.displayName,
                                        subtitle = pinned.path.removePrefix(storageRootPath).ifBlank { pinned.path },
                                        icon = Icons.Rounded.PushPin,
                                        iconTint = colors.primary,
                                        countText = count?.toString(),
                                        tags = buildList {
                                            if (pinned.includeSubfolders) add("含子目录")
                                            if (hasNoMedia) add(".nomedia")
                                        },
                                        isPinned = true,
                                        isCategory = isCategory,
                                        onToggleCategory = { onAddFolderAsCategory(pinned.path) },
                                        onTogglePin = { onUnpinFolder(pinned.path) },
                                        onClick = { onOpenFolder(pinned.path, pinned.includeSubfolders) }
                                    )
                                    if (idx < pinnedFolders.lastIndex) {
                                        RaylineListDivider(startIndent = 64.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ==================== RECENT FOLDERS (Unified Grouped Panel) ====================
            if (recentFolders.isNotEmpty() && hasStoragePermission) {
                item(key = "recent_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                        RaylineSectionHeader(
                            title = "最近整理",
                            countText = "${recentFolders.size}"
                        ) {
                            if (recentFolders.size > 6) {
                                TextButton(
                                    onClick = { showAllRecent = !showAllRecent },
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = 0.dp)
                                ) {
                                    Text(
                                        if (showAllRecent) "收起" else "展开全部",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        RaylineGroupedSurface {
                            displayedRecents.forEachIndexed { idx, recent ->
                                val isPinned = recent.path in pinnedPaths
                                val isCategory = CategoryFolderHelper.normalizePath(recent.path) in categoryPaths
                                FolderGroupedRow(
                                    title = recent.displayName,
                                    subtitle = recent.path.removePrefix(storageRootPath).ifBlank { recent.path },
                                    icon = Icons.Rounded.History,
                                    iconTint = colors.onSurfaceVariant,
                                    countText = null,
                                    tags = emptyList(),
                                    isPinned = isPinned,
                                    isCategory = isCategory,
                                    onToggleCategory = { onAddFolderAsCategory(recent.path) },
                                    onTogglePin = {
                                        if (isPinned) onUnpinFolder(recent.path)
                                        else onPinFolder(recent.path, recent.includeSubfolders)
                                    },
                                    onClick = { onOpenFolder(recent.path, recent.includeSubfolders) }
                                )
                                if (idx < displayedRecents.lastIndex) {
                                    RaylineListDivider(startIndent = 64.dp)
                                }
                            }
                        }
                    }
                }
            }

            // ==================== COMMON SYSTEM FOLDERS (Unified Grouped Panel) ====================
            if (hasStoragePermission) {
                item(key = "quick_section") {
                    Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                        RaylineSectionHeader(
                            title = "常见媒体目录",
                            countText = if (quickFolders.isNotEmpty()) "${quickFolders.size}" else null
                        ) {
                            IconButton(
                                onClick = onRefreshFolders,
                                modifier = Modifier.size(32.dp)
                            ) {
                                if (isDiscoveringFolders) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "刷新",
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        if (quickFolders.isEmpty() && !isDiscoveringFolders) {
                            RaylineSurfaceCard {
                                Text(
                                    "未检测到常见默认目录，可点击上方按钮浏览手机存储。",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        } else if (quickFolders.isNotEmpty()) {
                            RaylineGroupedSurface {
                                quickFolders.forEachIndexed { idx, folder ->
                                    val isPinned = folder.path in pinnedPaths
                                    val isCategory = CategoryFolderHelper.normalizePath(folder.path) in categoryPaths
                                    FolderGroupedRow(
                                        title = folder.displayName,
                                        subtitle = folder.subtitle,
                                        icon = Icons.Rounded.FolderOpen,
                                        iconTint = colors.primary,
                                        countText = "${folder.mediaCount}",
                                        tags = if (folder.hasNoMedia) listOf(".nomedia") else emptyList(),
                                        isPinned = isPinned,
                                        isCategory = isCategory,
                                        onToggleCategory = { onAddFolderAsCategory(folder.path) },
                                        onTogglePin = {
                                            if (isPinned) onUnpinFolder(folder.path)
                                            else onPinFolder(folder.path, scanRecursive)
                                        },
                                        onClick = { onOpenFolder(folder.path, scanRecursive) }
                                    )
                                    if (idx < quickFolders.lastIndex) {
                                        RaylineListDivider(startIndent = 64.dp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Footer About & Legal Entry
            item(key = "about_entry") {
                RaylineGroupedSurface {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onNavigateAbout)
                            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RaylineTonalIconBox(
                            icon = Icons.Rounded.Info,
                            tint = colors.onSurfaceVariant,
                            containerColor = colors.surfaceVariant,
                            borderColor = raylineHairlineColor(),
                            size = 34.dp,
                            iconSize = 18.dp
                        )
                        Spacer(modifier = Modifier.width(RaylineSpace.s3))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "关于折光归序 · 检查更新与声明",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} · 开源仓库 · 协议与免责声明",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(RaylineSpace.s4)) }
        }
    }
}

@Composable
private fun HomeTelemetryStrip(
    pinnedCount: Int,
    categoryCount: Int,
    trashCount: Int
) {
    val colors = MaterialTheme.colorScheme
    val sepColor = raylineHairlineColor()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
    ) {
        TelemetryBit(label = "已固定", value = "$pinnedCount")
        Box(modifier = Modifier.width(1.dp).height(11.dp).background(sepColor))
        TelemetryBit(label = "分类目标", value = "$categoryCount")
        Box(modifier = Modifier.width(1.dp).height(11.dp).background(sepColor))
        TelemetryBit(label = "回收站", value = "$trashCount")
    }
}

@Composable
private fun TelemetryBit(label: String, value: String) {
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = colors.onSurface
        )
    }
}

@Composable
private fun HubTileCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(RaylineRadius.sheet)
            .clickable(onClick = onClick),
        shape = RaylineRadius.sheet,
        color = colors.surface,
        border = BorderStroke(0.85.dp, raylineHairlineColor())
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RaylineTonalIconBox(
                icon = icon,
                tint = accent,
                size = 36.dp,
                iconSize = 18.dp
            )
            Spacer(modifier = Modifier.width(RaylineSpace.s2))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FolderGroupedRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    countText: String?,
    tags: List<String>,
    isPinned: Boolean,
    isCategory: Boolean,
    onToggleCategory: () -> Unit,
    onTogglePin: () -> Unit,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RaylineTonalIconBox(
            icon = icon,
            tint = iconTint,
            containerColor = if (isPinned) colors.primaryContainer.copy(alpha = 0.55f) else colors.surfaceVariant,
            borderColor = if (isPinned) colors.primary.copy(alpha = 0.28f) else raylineHairlineColor()
        )
        Spacer(modifier = Modifier.width(RaylineSpace.s3))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                tags.forEach { tag ->
                    if (tag == ".nomedia") {
                        RaylineStatusTag(text = tag, tint = AmberAccent)
                    } else {
                        RaylineMonoChip(text = tag)
                    }
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (countText != null) {
            Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
            Text(
                text = countText,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = if (countText != "0") colors.primary else colors.onSurfaceVariant
            )
        }
        IconButton(
            onClick = onToggleCategory,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Category,
                contentDescription = if (isCategory) "已是分类目标" else "设为分类目标",
                tint = if (isCategory) VioletSecondary else colors.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
        }
        IconButton(
            onClick = onTogglePin,
            modifier = Modifier.size(38.dp)
        ) {
            Icon(
                imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                contentDescription = if (isPinned) "取消固定" else "固定到首页",
                tint = if (isPinned) colors.primary else colors.onSurfaceVariant.copy(alpha = 0.72f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
