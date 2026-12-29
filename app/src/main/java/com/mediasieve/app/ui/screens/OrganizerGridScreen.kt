package com.mediasieve.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Deselect
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.data.db.PinnedFolderEntity
import com.mediasieve.app.data.db.RecentFolderEntity
import com.mediasieve.app.data.model.CategoryTarget
import com.mediasieve.app.data.model.FilterState
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.model.SmartBucket
import com.mediasieve.app.data.storage.DirectoryEntry
import com.mediasieve.app.ui.components.CategoryEditorDialog
import com.mediasieve.app.ui.components.CategoryPickerSheet
import com.mediasieve.app.ui.components.CrossFolderTransferSheet
import com.mediasieve.app.ui.components.FilterBottomSheet
import com.mediasieve.app.ui.components.MediaGridTile
import com.mediasieve.app.ui.theme.CategoryIcons
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineMonoChip
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSize
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RaylineSurfaceCard
import com.mediasieve.app.ui.theme.RaylineTonalIconBox
import com.mediasieve.app.ui.theme.RaylineTopBarDivider
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.VioletSecondary
import com.mediasieve.app.ui.theme.raylineHairlineColor
import com.mediasieve.app.ui.viewmodel.WorkspaceUiState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganizerGridScreen(
    uiState: WorkspaceUiState,
    filteredItems: List<MediaItem>,
    bucketCounts: Map<SmartBucket, Int>,
    categories: List<CategoryTarget>,
    pinnedFolders: List<PinnedFolderEntity>,
    recentFolders: List<RecentFolderEntity>,
    isCurrentFolderPinned: Boolean,
    isCurrentFolderCategory: Boolean,
    isCopyMode: Boolean,
    disguisePrivateNames: Boolean,
    storageRootPath: String,
    defaultCategoryRootPath: String,
    onBack: () -> Unit,
    onTogglePinCurrentFolder: () -> Unit,
    onPromoteCurrentFolderAsCategory: () -> Unit,
    onOpenTriage: (String?) -> Unit,
    onSelectBucket: (SmartBucket?) -> Unit,
    onUpdateFilter: ((FilterState) -> FilterState) -> Unit,
    onResetFilters: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onSelectAllFiltered: () -> Unit,
    onInvertSelection: () -> Unit,
    onClearSelection: () -> Unit,
    onClassifySelected: (CategoryTarget) -> Unit,
    onTransferSelectedToFolder: (String, Boolean, Boolean) -> Unit,
    onTrashSelected: () -> Unit,
    onStartVisualScan: () -> Unit,
    onStartAiScan: () -> Unit,
    onStopAiScan: () -> Unit,
    onToggleDiscreetMode: () -> Unit,
    onToggleCopyMode: (Boolean) -> Unit,
    onUndoLast: () -> Unit,
    onRescan: () -> Unit,
    onSaveNewCategory: (CategoryTarget) -> Unit,
    onListChildren: suspend (String, Boolean) -> List<DirectoryEntry>,
    onCreateSubfolder: suspend (String, String) -> File?
) {
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()

    var showFilterSheet by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showCrossFolderSheet by remember { mutableStateOf(false) }
    var showCreateCategory by remember { mutableStateOf(false) }
    var showAiModeSheet by remember { mutableStateOf(false) }

    val selectionMode = uiState.selectedPaths.isNotEmpty()
    val analyzedCount = remember(uiState.allItems) { uiState.allItems.count { it.aiSignals != null } }
    val visualCount = remember(uiState.allItems) { uiState.allItems.count { it.aiSignals?.visualAnalyzed == true } }
    val mlKitCount = remember(uiState.allItems) { uiState.allItems.count { it.aiSignals?.mlKitAnalyzed == true } }

    if (showFilterSheet) {
        FilterBottomSheet(
            filterState = uiState.filterState,
            matchedCount = filteredItems.size,
            onUpdateFilter = onUpdateFilter,
            onResetFilters = onResetFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    if (showCategoryPicker) {
        CategoryPickerSheet(
            title = "批量归类已选 ${uiState.selectedPaths.size} 项",
            categories = categories,
            isCopyMode = isCopyMode,
            discreetMode = uiState.discreetMode,
            disguisePrivateNames = disguisePrivateNames,
            onToggleCopyMode = onToggleCopyMode,
            onSelectCategory = onClassifySelected,
            onCreateNewCategory = { showCreateCategory = true },
            onOpenCrossFolderTransfer = { showCrossFolderSheet = true },
            onDismiss = { showCategoryPicker = false }
        )
    }

    if (showCrossFolderSheet) {
        CrossFolderTransferSheet(
            itemCount = uiState.selectedPaths.size,
            currentFolderPath = uiState.currentFolderPath,
            defaultCopyMode = isCopyMode,
            pinnedFolders = pinnedFolders,
            quickFolders = uiState.quickFolders,
            recentFolders = recentFolders,
            storageRootPath = storageRootPath,
            onListChildren = onListChildren,
            onCreateSubfolder = onCreateSubfolder,
            onExecuteTransfer = onTransferSelectedToFolder,
            onDismiss = { showCrossFolderSheet = false }
        )
    }

    if (showCreateCategory) {
        CategoryEditorDialog(
            initial = null,
            storageRootPath = storageRootPath,
            defaultCategoryRootPath = defaultCategoryRootPath,
            onListChildren = onListChildren,
            onCreateSubfolder = onCreateSubfolder,
            onSave = onSaveNewCategory,
            onDismiss = { showCreateCategory = false }
        )
    }

    if (showAiModeSheet) {
        val aiSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAiModeSheet = false },
            sheetState = aiSheetState,
            shape = RaylineRadius.sheet,
            containerColor = colors.surface.copy(alpha = 0.98f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = RaylineSpace.s4)
                    .padding(bottom = RaylineSpace.s6),
                verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1)) {
                    Text("选择本地智能分析引擎", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "两种引擎均 100% 本地离线运行，可单独执行也可叠加融合，结果自动缓存。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                RaylineSurfaceCard(
                    modifier = Modifier.clickable {
                        showAiModeSheet = false
                        onStartVisualScan()
                    },
                    contentPadding = RaylineSpace.s3
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                    ) {
                        RaylineTonalIconBox(
                            icon = Icons.Rounded.Tune,
                            tint = colors.primary
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                            ) {
                                RaylineMonoChip(text = "00")
                                Text(
                                    text = "极速视觉特征分析",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "纯像素毫秒级分析：识别二次元插画、界面截图、实拍画风与高饱和色彩。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Text(
                                text = "进度 $visualCount / ${uiState.allItems.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.primary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(RaylineSize.iconMd)
                        )
                    }
                }

                RaylineSurfaceCard(
                    modifier = Modifier.clickable {
                        showAiModeSheet = false
                        onStartAiScan()
                    },
                    contentPadding = RaylineSpace.s3
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                    ) {
                        RaylineTonalIconBox(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = VioletSecondary
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                            ) {
                                RaylineMonoChip(text = "01")
                                Text(
                                    text = "AI 模型 + 视觉融合",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "内置 Google ML Kit 端侧模型并融合视觉特征：人脸检测、中英文 OCR、语义标签与敏感提示。",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Text(
                                text = "进度 $mlKitCount / ${uiState.allItems.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = VioletSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(RaylineSize.iconMd)
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = visual.scaffoldContainerColor(),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = visual.topBarContainerColor()
                    ),
                    navigationIcon = {
                        IconButton(onClick = if (selectionMode) onClearSelection else onBack) {
                            Icon(
                                imageVector = if (selectionMode) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "返回"
                            )
                        }
                    },
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = if (selectionMode) "已选 ${uiState.selectedPaths.size} 项"
                                else uiState.currentFolderName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "剩余 ${uiState.allItems.size} · 显示 ${filteredItems.size} · 已整 ${uiState.sessionOrganizedCount}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onPromoteCurrentFolderAsCategory) {
                            Icon(
                                imageVector = Icons.Rounded.Category,
                                contentDescription = if (isCurrentFolderCategory) "已是分类目标" else "将当前目录设为分类目标",
                                tint = if (isCurrentFolderCategory) VioletSecondary else colors.onSurfaceVariant,
                                modifier = Modifier.size(RaylineSize.iconMd)
                            )
                        }
                        IconButton(onClick = onTogglePinCurrentFolder) {
                            Icon(
                                imageVector = if (isCurrentFolderPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                contentDescription = if (isCurrentFolderPinned) "取消固定到首页" else "固定此文件夹到首页",
                                tint = if (isCurrentFolderPinned) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(RaylineSize.iconMd)
                            )
                        }
                        IconButton(onClick = onUndoLast) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Undo,
                                contentDescription = "撤销上一步",
                                tint = colors.onSurface,
                                modifier = Modifier.size(RaylineSize.iconMd)
                            )
                        }
                        IconButton(onClick = onToggleDiscreetMode) {
                            Icon(
                                imageVector = if (uiState.discreetMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "防社死模糊",
                                tint = if (uiState.discreetMode) RoseDanger else colors.onSurfaceVariant,
                                modifier = Modifier.size(RaylineSize.iconMd)
                            )
                        }
                        IconButton(onClick = { showFilterSheet = true }) {
                            BadgedBox(
                                badge = {
                                    if (uiState.filterState.activeFilterCount > 0) {
                                        Badge(containerColor = colors.primary) {
                                            Text(
                                                text = uiState.filterState.activeFilterCount.toString(),
                                                color = colors.onPrimary,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FilterList,
                                    contentDescription = "多维筛选",
                                    tint = if (uiState.filterState.activeFilterCount > 0) colors.primary else colors.onSurface,
                                    modifier = Modifier.size(RaylineSize.iconMd)
                                )
                            }
                        }
                    }
                )
                RaylineTopBarDivider()
            }
        },
        bottomBar = {
            if (selectionMode) {
                Surface(
                    color = colors.surface.copy(alpha = 0.98f),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        RaylineTopBarDivider()
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                                items(categories.take(8), key = { it.id }) { cat ->
                                    val catColor = Color(cat.colorHex)
                                    val label = cat.effectiveName(uiState.discreetMode, disguisePrivateNames)
                                    Row(
                                        modifier = Modifier
                                            .clip(RaylineRadius.chip)
                                            .background(colors.surfaceVariant.copy(alpha = 0.65f))
                                            .border(0.85.dp, hairline, RaylineRadius.chip)
                                            .clickable { onClassifySelected(cat) }
                                            .padding(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(catColor)
                                        )
                                        Icon(
                                            imageVector = CategoryIcons.resolve(cat.iconKey),
                                            contentDescription = null,
                                            tint = catColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = label,
                                            color = colors.onSurface,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            val allFilteredSelected = filteredItems.isNotEmpty() &&
                                filteredItems.all { it.path in uiState.selectedPaths }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (allFilteredSelected) onClearSelection() else onSelectAllFiltered()
                                    },
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Text(if (allFilteredSelected) "全不选" else "全选", fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = onInvertSelection,
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Text("反选", fontSize = 12.sp)
                                }
                                Button(
                                    onClick = { showCrossFolderSheet = true },
                                    shape = RaylineRadius.card,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 38.dp),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.DriveFileMove,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1))
                                    Text(
                                        "跨目录",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showCategoryPicker = true },
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Text("分类", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                OutlinedButton(
                                    onClick = onTrashSelected,
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, RoseDanger.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = RoseDanger.copy(alpha = 0.10f),
                                        contentColor = RoseDanger
                                    ),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
                                    modifier = Modifier.heightIn(min = 38.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "回收站",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (uiState.isScanning) {
                ProgressStrip(
                    label = "正在极速扫描元数据与 EXIF (${uiState.scanDone}/${uiState.scanTotal})…",
                    progress = if (uiState.scanTotal > 0) uiState.scanDone.toFloat() / uiState.scanTotal else null,
                    accent = colors.primary
                )
            }
            if (uiState.isBatchOperating) {
                ProgressStrip(
                    label = "正在批量整理文件 (${uiState.batchDone}/${uiState.batchTotal})…",
                    progress = if (uiState.batchTotal > 0) uiState.batchDone.toFloat() / uiState.batchTotal else null,
                    accent = colors.primary
                )
            }
            if (uiState.isAiScanning) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(VioletSecondary.copy(alpha = 0.10f))
                            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s2),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${uiState.aiScanModeLabel.ifBlank { "本地智能分析中" }}  ${uiState.aiDone}/${uiState.aiTotal}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = VioletSecondary
                            )
                            Spacer(modifier = Modifier.height(RaylineSpace.s1))
                            LinearProgressIndicator(
                                progress = {
                                    if (uiState.aiTotal > 0) uiState.aiDone.toFloat() / uiState.aiTotal else 0f
                                },
                                color = VioletSecondary,
                                trackColor = VioletSecondary.copy(alpha = 0.18f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(RaylineSpace.s2))
                        IconButton(onClick = onStopAiScan, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.StopCircle,
                                contentDescription = "暂停分析",
                                tint = VioletSecondary
                            )
                        }
                    }
                    RaylineTopBarDivider()
                }
            }

            // Quiet Command Strip: Smart Buckets + Focal Action Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(visual.topBarContainerColor().copy(alpha = if (visual.hasCustomBackground) 0.55f else 0.7f))
            ) {
                // Smart Bucket Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                ) {
                    item(key = "bucket_all") {
                        BucketFilterChip(
                            label = "全部",
                            count = uiState.allItems.size,
                            color = colors.primary,
                            selected = uiState.filterState.selectedBucket == null,
                            onClick = { onSelectBucket(null) }
                        )
                    }
                    items(SmartBucket.entries, key = { it.name }) { bucket ->
                        val count = bucketCounts[bucket] ?: 0
                        if (count > 0 || uiState.filterState.selectedBucket == bucket) {
                            BucketFilterChip(
                                label = bucket.displayName,
                                count = count,
                                color = Color(bucket.colorHex),
                                selected = uiState.filterState.selectedBucket == bucket,
                                onClick = {
                                    onSelectBucket(if (uiState.filterState.selectedBucket == bucket) null else bucket)
                                }
                            )
                        }
                    }
                }

                // Action Row: Single Focal Primary CTA + Outlined Secondary Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RaylineSpace.s3)
                        .padding(bottom = RaylineSpace.s2),
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        enabled = filteredItems.isNotEmpty(),
                        onClick = { onOpenTriage(null) },
                        shape = RaylineRadius.card,
                        contentPadding = PaddingValues(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = RaylineSize.controlMd)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(RaylineSpace.s1))
                        Text(
                            text = "极速精分 (${filteredItems.size})",
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        enabled = !uiState.isAiScanning && uiState.allItems.isNotEmpty(),
                        onClick = { showAiModeSheet = true },
                        shape = RaylineRadius.card,
                        border = BorderStroke(
                            0.85.dp,
                            if (analyzedCount > 0) VioletSecondary.copy(alpha = 0.45f) else hairline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (analyzedCount > 0) VioletSecondary.copy(alpha = 0.08f) else colors.surface,
                            contentColor = if (analyzedCount > 0) VioletSecondary else colors.onSurface
                        ),
                        contentPadding = PaddingValues(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s2),
                        modifier = Modifier.heightIn(min = RaylineSize.controlMd)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = VioletSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(RaylineSpace.s1))
                        Text(
                            text = if (analyzedCount > 0) "AI/视觉 $analyzedCount" else "AI/视觉",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }

                    if (filteredItems.isNotEmpty()) {
                        val allFilteredSelected = filteredItems.all { it.path in uiState.selectedPaths }
                        OutlinedButton(
                            onClick = {
                                if (allFilteredSelected) onClearSelection() else onSelectAllFiltered()
                            },
                            shape = RaylineRadius.card,
                            border = BorderStroke(
                                0.85.dp,
                                if (allFilteredSelected) colors.primary.copy(alpha = 0.55f) else hairline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (allFilteredSelected) colors.primary.copy(alpha = 0.12f) else colors.surface,
                                contentColor = if (allFilteredSelected) colors.primary else colors.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s2),
                            modifier = Modifier.heightIn(min = RaylineSize.controlMd)
                        ) {
                            Icon(
                                imageVector = if (allFilteredSelected) Icons.Rounded.Deselect else Icons.Rounded.SelectAll,
                                contentDescription = if (allFilteredSelected) "取消全选" else "全选当前",
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                if (uiState.filterState.hasAnyFilter) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = RaylineSpace.s3)
                            .padding(bottom = RaylineSpace.s1),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = buildString {
                                uiState.filterState.selectedBucket?.let { append("分桶: ${it.displayName}  ") }
                                if (uiState.filterState.activeFilterCount > 0) {
                                    append("筛选条件: ${uiState.filterState.activeFilterCount} 项")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                        TextButton(
                            onClick = onResetFilters,
                            contentPadding = PaddingValues(horizontal = RaylineSpace.s2, vertical = 0.dp)
                        ) {
                            Text("清除筛选", fontSize = 12.sp)
                        }
                    }
                }

                RaylineTopBarDivider()
            }

            if (filteredItems.isEmpty() && !uiState.isScanning) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3),
                        modifier = Modifier.padding(RaylineSpace.s8)
                    ) {
                        RaylineTonalIconBox(
                            icon = Icons.Rounded.CheckCircle,
                            tint = colors.primary,
                            size = 52.dp,
                            iconSize = 26.dp
                        )
                        Text(
                            text = if (uiState.allItems.isEmpty()) "该目录已整理干净" else "当前筛选下无匹配媒体",
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (uiState.allItems.isEmpty()) {
                                "本次共整理 ${uiState.sessionOrganizedCount} 个文件，可随时点击右上角撤销或返回切换目录。"
                            } else {
                                "可重置筛选条件查看剩余的 ${uiState.allItems.size} 个媒体文件。"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        if (uiState.filterState.hasAnyFilter) {
                            Button(
                                onClick = onResetFilters,
                                shape = RaylineRadius.card
                            ) {
                                Text("显示全部文件")
                            }
                        } else {
                            OutlinedButton(
                                onClick = onRescan,
                                shape = RaylineRadius.card,
                                border = BorderStroke(0.85.dp, hairline)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(RaylineSize.iconSm)
                                )
                                Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                                Text("重新扫描")
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s3),
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2),
                    verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems, key = { it.path }) { item ->
                        val isSelected = item.path in uiState.selectedPaths
                        MediaGridTile(
                            item = item,
                            isSelected = isSelected,
                            selectionMode = selectionMode,
                            discreetMode = uiState.discreetMode,
                            onClick = {
                                if (selectionMode) {
                                    onToggleSelection(item.path)
                                } else {
                                    onOpenTriage(item.path)
                                }
                            },
                            onLongClick = { onToggleSelection(item.path) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BucketFilterChip(
    label: String,
    count: Int,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val hairline = raylineHairlineColor()
    val bg = if (selected) scheme.primary else scheme.surface
    val border = if (selected) scheme.primary else hairline
    val fg = if (selected) scheme.onPrimary else scheme.onSurface
    val countColor = if (selected) scheme.onPrimary.copy(alpha = 0.85f) else scheme.onSurfaceVariant

    Row(
        modifier = Modifier
            .clip(RaylineRadius.chip)
            .background(bg)
            .border(0.85.dp, border, RaylineRadius.chip)
            .clickable(onClick = onClick)
            .padding(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s1_5),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (selected) scheme.onPrimary else color)
        )
        Text(
            text = label,
            color = fg,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1
        )
        Text(
            text = count.toString(),
            color = countColor,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ProgressStrip(
    label: String,
    progress: Float?,
    accent: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s2)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = accent
            )
            Spacer(modifier = Modifier.height(RaylineSpace.s1))
            if (progress != null) {
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            } else {
                LinearProgressIndicator(
                    color = accent,
                    trackColor = accent.copy(alpha = 0.16f),
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
        RaylineTopBarDivider()
    }
}
