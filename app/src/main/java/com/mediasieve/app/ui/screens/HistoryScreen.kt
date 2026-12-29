package com.mediasieve.app.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.History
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.model.OperationAction
import com.mediasieve.app.data.model.OperationRecord
import com.mediasieve.app.ui.theme.AmberAccent
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineMonoChip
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class BatchSummary(
    val batchId: String,
    val action: OperationAction,
    val categoryName: String,
    val count: Int,
    val totalBytes: Long,
    val timestampMs: Long,
    val sampleFileName: String,
    val canUndo: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    records: List<OperationRecord>,
    onBack: () -> Unit,
    onUndoBatch: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()
    val formatter = remember { SimpleDateFormat("MM-dd HH:mm:ss", Locale.getDefault()) }

    val batches = remember(records) {
        records.groupBy { it.batchId }
            .map { (batchId, items) ->
                val head = items.first()
                BatchSummary(
                    batchId = batchId,
                    action = head.action,
                    categoryName = head.categoryName,
                    count = items.size,
                    totalBytes = items.sumOf { it.sizeBytes },
                    timestampMs = items.maxOf { it.timestampMs },
                    sampleFileName = File(head.sourcePath).name,
                    canUndo = items.any { !it.undone }
                )
            }
            .sortedByDescending { it.timestampMs }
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
                            Text("整理历史与批量撤销", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "支持一键将整批移动/复制/删除的文件原路还原",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        if (batches.isNotEmpty()) {
                            TextButton(onClick = onClearHistory) {
                                Text("清空记录", color = colors.onSurfaceVariant)
                            }
                        }
                    }
                )
                RaylineTopBarDivider()
            }
        }
    ) { padding ->
        if (batches.isEmpty()) {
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
                        icon = Icons.Rounded.History,
                        tint = colors.onSurfaceVariant,
                        size = 52.dp,
                        iconSize = 26.dp
                    )
                    Text("暂无整理操作记录", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "整理后的每一次单张或批量操作都会安全记录在这里，随时可原路撤销。",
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
                    RaylineSectionHeader(
                        title = "操作流水",
                        countText = "${batches.size} 批"
                    )
                }

                items(batches, key = { it.batchId }) { batch ->
                    val (icon, tint) = when (batch.action) {
                        OperationAction.MOVE -> Icons.AutoMirrored.Rounded.DriveFileMove to colors.primary
                        OperationAction.COPY -> Icons.Rounded.FileCopy to AmberAccent
                        OperationAction.TRASH -> Icons.Rounded.DeleteOutline to RoseDanger
                    }
                    RaylineSurfaceCard(contentPadding = RaylineSpace.s3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RaylineTonalIconBox(icon = icon, tint = tint)
                            Spacer(modifier = Modifier.width(RaylineSpace.s3))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${batch.action.displayName} ${batch.count} 项 → 「${batch.categoryName}」",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${batch.sampleFileName}${if (batch.count > 1) " 等 ${batch.count} 个文件" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${formatter.format(Date(batch.timestampMs))} · ${MediaItem.formatFileSize(batch.totalBytes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = FontFamily.Monospace,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(RaylineSpace.s2))
                            if (batch.canUndo) {
                                OutlinedButton(
                                    onClick = { onUndoBatch(batch.batchId) },
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    contentPadding = PaddingValues(horizontal = RaylineSpace.s3, vertical = RaylineSpace.s1_5)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                                        contentDescription = null,
                                        modifier = Modifier.size(RaylineSize.iconSm)
                                    )
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1))
                                    Text("撤销", fontSize = 12.sp)
                                }
                            } else {
                                RaylineMonoChip(text = "已撤销")
                            }
                        }
                    }
                }
            }
        }
    }
}
