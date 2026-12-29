package com.mediasieve.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mediasieve.app.BuildConfig
import com.mediasieve.app.R
import com.mediasieve.app.data.legal.LegalDocType
import com.mediasieve.app.data.legal.LegalDocuments
import com.mediasieve.app.data.model.MediaItem
import com.mediasieve.app.data.update.UpdateCheckResult
import com.mediasieve.app.ui.components.LegalDocumentDialog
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
import com.mediasieve.app.ui.theme.VioletSecondary
import com.mediasieve.app.ui.theme.raylineHairlineColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutAndLegalScreen(
    isCheckingUpdate: Boolean,
    updateResult: UpdateCheckResult?,
    onBack: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onDismissUpdateResult: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onNotifyCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()

    var viewingLegalDoc by remember { mutableStateOf<LegalDocType?>(null) }

    viewingLegalDoc?.let { doc ->
        LegalDocumentDialog(
            docType = doc,
            onDismiss = { viewingLegalDoc = null }
        )
    }

    // Update Available modal dialog
    if (updateResult is UpdateCheckResult.UpdateAvailable) {
        val latest = updateResult.latest
        AlertDialog(
            onDismissRequest = onDismissUpdateResult,
            shape = RaylineRadius.sheet,
            containerColor = colors.surface.copy(alpha = 0.98f),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text("发现新版本 ${latest.tagName}")
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                ) {
                    Text(
                        text = "v${updateResult.currentVersion}  →  ${latest.tagName}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = FontFamily.Monospace,
                        color = colors.primary
                    )
                    if (latest.apkSizeBytes > 0L) {
                        Text(
                            text = "安装包：${latest.apkFileName ?: "APK"} (${MediaItem.formatFileSize(latest.apkSizeBytes)})" +
                                if (latest.publishedAt.isNotBlank()) " · ${latest.publishedAt}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = colors.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(thickness = 0.75.dp, color = hairline)
                    Text(
                        text = latest.releaseNotes,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onOpenUrl(latest.apkDownloadUrl ?: latest.releasePageUrl)
                        onDismissUpdateResult()
                    },
                    shape = RaylineRadius.card
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                    Text(if (latest.apkDownloadUrl != null) "下载新版本 APK" else "前往 Release 页面")
                }
            },
            dismissButton = {
                Row {
                    if (latest.apkDownloadUrl != null) {
                        TextButton(
                            onClick = {
                                onOpenUrl(latest.releasePageUrl)
                                onDismissUpdateResult()
                            }
                        ) {
                            Text("查看发布页")
                        }
                    }
                    TextButton(onClick = onDismissUpdateResult) {
                        Text("稍后")
                    }
                }
            }
        )
    }

    fun copyUrl(label: String, url: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, url))
        onNotifyCopied("已复制$label：$url")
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
                            Text("关于折光归序与法律声明", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "版本更新检测 · 开源项目地址 · 协议与免责声明",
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
            // Brand Identity Card
            item {
                RaylineSurfaceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_rayline_logo),
                            contentDescription = "折光归序 Rayline 图标",
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RaylineRadius.sheet)
                                .border(0.85.dp, hairline, RaylineRadius.sheet)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                            ) {
                                Text("折光归序 · Rayline", style = MaterialTheme.typography.titleLarge)
                                RaylineMonoChip(text = "v${BuildConfig.VERSION_NAME}")
                            }
                            Text(
                                text = "Build ${BuildConfig.VERSION_CODE} · 100% 本地离线媒体归序引擎",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Section 1: Version & Update Check
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "应用版本更新")
                    RaylineSurfaceCard {
                        Text(
                            text = "向 GitHub Releases 查询最新版本（仅读取公开版本号，绝不上传任何本地文件或隐私数据）。",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )

                        when (updateResult) {
                            is UpdateCheckResult.UpToDate -> {
                                RaylineStatusTag(
                                    text = "已是最新 v${updateResult.currentVersion} (${updateResult.latestTag})",
                                    tint = colors.primary,
                                    showDot = true
                                )
                            }

                            is UpdateCheckResult.Error -> {
                                Text(
                                    text = updateResult.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseDanger
                                )
                            }

                            else -> Unit
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Button(
                                enabled = !isCheckingUpdate,
                                onClick = onCheckForUpdate,
                                shape = RaylineRadius.card,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (isCheckingUpdate) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.onPrimary
                                    )
                                    Spacer(modifier = Modifier.width(RaylineSpace.s2))
                                    Text("正在检测更新…")
                                } else {
                                    Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1_5))
                                    Text("立即检查更新", fontWeight = FontWeight.SemiBold)
                                }
                            }
                            OutlinedButton(
                                onClick = { onOpenUrl(LegalDocuments.RELEASES_URL) },
                                shape = RaylineRadius.card,
                                border = BorderStroke(0.85.dp, hairline)
                            ) {
                                Text("发布历史")
                            }
                        }
                    }
                }
            }

            // Section 2: Project Repository & Author Homepage
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "开源项目与作者信息")
                    RaylineGroupedSurface {
                        ExternalLinkRow(
                            title = "项目开源地址 (GitHub)",
                            subtitle = LegalDocuments.REPO_URL,
                            icon = Icons.Rounded.Code,
                            tint = colors.primary,
                            onOpen = { onOpenUrl(LegalDocuments.REPO_URL) },
                            onCopy = { copyUrl("项目地址", LegalDocuments.REPO_URL) }
                        )
                        RaylineListDivider(startIndent = 64.dp)
                        ExternalLinkRow(
                            title = "作者首页 (${LegalDocuments.AUTHOR_NAME})",
                            subtitle = LegalDocuments.AUTHOR_URL,
                            icon = Icons.Rounded.Person,
                            tint = VioletSecondary,
                            onOpen = { onOpenUrl(LegalDocuments.AUTHOR_URL) },
                            onCopy = { copyUrl("作者首页", LegalDocuments.AUTHOR_URL) }
                        )
                        RaylineListDivider(startIndent = 64.dp)
                        ExternalLinkRow(
                            title = "问题反馈与功能建议 (Issues)",
                            subtitle = LegalDocuments.ISSUES_URL,
                            icon = Icons.Rounded.BugReport,
                            tint = AmberAccent,
                            onOpen = { onOpenUrl(LegalDocuments.ISSUES_URL) },
                            onCopy = { copyUrl("反馈地址", LegalDocuments.ISSUES_URL) }
                        )
                    }
                }
            }

            // Section 3: Legal Documents
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "用户协议、隐私政策与免责声明")
                    RaylineGroupedSurface {
                        LegalRow(
                            docType = LegalDocType.USER_AGREEMENT,
                            icon = Icons.Rounded.Description,
                            tint = colors.primary,
                            onClick = { viewingLegalDoc = LegalDocType.USER_AGREEMENT }
                        )
                        RaylineListDivider(startIndent = 64.dp)
                        LegalRow(
                            docType = LegalDocType.PRIVACY_POLICY,
                            icon = Icons.Rounded.PrivacyTip,
                            tint = colors.primary,
                            onClick = { viewingLegalDoc = LegalDocType.PRIVACY_POLICY }
                        )
                        RaylineListDivider(startIndent = 64.dp)
                        LegalRow(
                            docType = LegalDocType.DISCLAIMER,
                            icon = Icons.Rounded.WarningAmber,
                            tint = AmberAccent,
                            onClick = { viewingLegalDoc = LegalDocType.DISCLAIMER }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(RaylineSpace.s6)) }
        }
    }
}

@Composable
private fun ExternalLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    onOpen: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
    ) {
        RaylineTonalIconBox(icon = icon, tint = tint, size = 36.dp, iconSize = 18.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onCopy, modifier = Modifier.size(34.dp)) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "复制链接",
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "打开网页",
            tint = colors.primary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun LegalRow(
    docType: LegalDocType,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
    ) {
        RaylineTonalIconBox(icon = icon, tint = tint, size = 36.dp, iconSize = 18.dp)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text("《${docType.title}》", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(docType.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(RaylineSize.iconMd)
        )
    }
}
