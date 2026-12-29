package com.mediasieve.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.model.MediaType
import com.mediasieve.app.data.model.TrashEntry
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSectionHeader
import com.mediasieve.app.ui.theme.RaylineSize
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RaylineSurfaceCard
import com.mediasieve.app.ui.theme.RaylineTonalIconBox
import com.mediasieve.app.ui.theme.RaylineTopBarDivider
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.raylineHairlineColor
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    entries: List<TrashEntry>,
    discreetMode: Boolean,
    onBack: () -> Unit,
    onRestore: (TrashEntry) -> Unit,
    onRestoreAll: () -> Unit,
    onDeletePermanently: (TrashEntry) -> Unit,
    onEmptyTrash: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()

    var showEmptyConfirm by remember { mutableStateOf(false) }
    var pendingSingleDelete by remember { mutableStateOf<TrashEntry?>(null) }

    val totalBytes = remember(entries) { entries.sumOf { it.sizeBytes } }

    if (showEmptyConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyConfirm = false },
            shape = RaylineRadius.sheet,
            containerColor = colors.surface.copy(alpha = 0.98f),
            title = { Text("彻底清空回收站？") },
            text = {
                Text(
                    "将永久删除 ${entries.size} 个文件并释放 ${MediaItem.formatFileSize(totalBytes)} 空间，此操作不可撤销。"
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
                    shape = RaylineRadius.card,
                    onClick = {
                        showEmptyConfirm = false
                        onEmptyTrash()
                    }
                ) { Text("彻底删除") }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyConfirm = false }) { Text("取消") }
            }
        )
    }

    pendingSingleDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingSingleDelete = null },
            shape = RaylineRadius.sheet,
            containerColor = colors.surface.copy(alpha = 0.98f),
            title = { Text("彻底删除此文件？") },
            text = { Text("「${item.fileName}」(${MediaItem.formatFileSize(item.sizeBytes)}) 将被永久删除且无法恢复。") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
                    shape = RaylineRadius.card,
                    onClick = {
                        onDeletePermanently(item)
                        pendingSingleDelete = null
                    }
                ) { Text("永久删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingSingleDelete = null }) { Text("取消") }
            }
        )
    }

    Scaffold(
        containerColor = visual.scaffoldContainerColor(),
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = visual.topBarContainerColor()),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回")
                        }
                    },
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text("待删除回收站", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (entries.isEmpty()) "回收站为空"
                                else "${entries.size} 项 · 可释放 ${MediaItem.formatFileSize(totalBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        if (entries.isNotEmpty()) {
                            TextButton(onClick = onRestoreAll) {
                                Text("全部还原", color = colors.primary)
                            }
                            IconButton(onClick = { showEmptyConfirm = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = "清空回收站",
                                    tint = RoseDanger
                                )
                            }
                        }
                    }
                )
                RaylineTopBarDivider()
            }
        }
    ) { padding ->
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3),
                    modifier = Modifier.padding(RaylineSpace.s8)
                ) {
                    RaylineTonalIconBox(
                        icon = Icons.Rounded.DeleteSweep,
                        tint = colors.onSurfaceVariant,
                        size = 52.dp,
                        iconSize = 26.dp
                    )
                    Text("回收站空空如也", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "整理时标记删除的文件会先暂存于此（含 .nomedia 隐藏），随时可一键还原。",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = RaylineSpace.s1),
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                    ) {
                        OutlinedButton(
                            onClick = onRestoreAll,
                            shape = RaylineRadius.card,
                            border = BorderStroke(0.85.dp, hairline),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(RaylineSize.iconSm))
                            Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                            Text("全部还原")
                        }
                        Button(
                            onClick = { showEmptyConfirm = true },
                            shape = RaylineRadius.card,
                            colors = ButtonDefaults.buttonColors(containerColor = RoseDanger),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(RaylineSize.iconSm))
                            Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                            Text("清空释放 ${MediaItem.formatFileSize(totalBytes)}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                item {
                    RaylineSectionHeader(
                        title = "暂存待删文件",
                        countText = "${entries.size} 项"
                    )
                }

                items(entries, key = { it.id }) { entry ->
                    RaylineSurfaceCard(contentPadding = RaylineSpace.s3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RaylineRadius.card)
                                    .background(colors.surfaceVariant)
                                    .border(0.75.dp, hairline, RaylineRadius.card),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(File(entry.trashPath))
                                        .size(200)
                                        .apply {
                                            if (entry.mediaType == MediaType.VIDEO) videoFrameMillis(500L)
                                        }
                                        .build(),
                                    contentDescription = entry.fileName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (discreetMode) Modifier.blur(20.dp) else Modifier)
                                )
                                if (discreetMode) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(colors.surfaceVariant.copy(alpha = 0.94f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VisibilityOff,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(RaylineSpace.s3))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = entry.fileName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "原位置：${File(entry.originalPath).parent ?: entry.originalPath}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${entry.mediaType.displayName} · ${MediaItem.formatFileSize(entry.sizeBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = RoseDanger
                                )
                            }

                            IconButton(onClick = { onRestore(entry) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = "还原",
                                    tint = colors.primary
                                )
                            }
                            IconButton(onClick = { pendingSingleDelete = entry }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteForever,
                                    contentDescription = "永久删除",
                                    tint = RoseDanger
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
