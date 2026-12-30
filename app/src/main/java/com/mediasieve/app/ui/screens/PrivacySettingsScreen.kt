package com.mediasieve.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhonelinkLock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mediasieve.app.BuildConfig
import com.mediasieve.app.data.model.ConflictPolicy
import com.mediasieve.app.data.prefs.AppSettings
import com.mediasieve.app.ui.theme.LocalAppVisualContext
import com.mediasieve.app.ui.theme.RaylineGroupedSurface
import com.mediasieve.app.ui.theme.RaylineListDivider
import com.mediasieve.app.ui.theme.RaylineRadius
import com.mediasieve.app.ui.theme.RaylineSectionHeader
import com.mediasieve.app.ui.theme.RaylineSize
import com.mediasieve.app.ui.theme.RaylineSpace
import com.mediasieve.app.ui.theme.RaylineStatusTag
import com.mediasieve.app.ui.theme.RaylineTonalIconBox
import com.mediasieve.app.ui.theme.RaylineTopBarDivider
import com.mediasieve.app.ui.theme.RoseDanger
import com.mediasieve.app.ui.theme.VioletSecondary
import com.mediasieve.app.ui.theme.raylineHairlineColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    settings: AppSettings,
    canUseBiometrics: Boolean,
    deviceHasLockScreen: Boolean,
    isWindowFlagSecureActive: Boolean = false,
    latestGeneratedRecoveryCode: String?,
    onBack: () -> Unit,
    onNavigateAppearance: () -> Unit,
    onNavigateAbout: () -> Unit,
    onSetPin: (String) -> Unit,
    onClearPin: () -> Unit,
    onSetBiometric: (Boolean) -> Unit,
    onSetAppLockOnLaunch: (Boolean) -> Unit,
    onSetProtectPrivateCategories: (Boolean) -> Unit,
    onSetAllowDeviceCredentialRecovery: (Boolean) -> Unit,
    onSaveSecurityQuestion: (String, String) -> Unit,
    onClearSecurityQuestion: () -> Unit,
    onGenerateRecoveryCode: () -> Unit,
    onDismissGeneratedRecoveryCode: () -> Unit,
    onClearRecoveryCode: () -> Unit,
    onSetFlagSecure: (Boolean) -> Unit,
    onSetDefaultDiscreetBlur: (Boolean) -> Unit,
    onSetDisguisePrivateNames: (Boolean) -> Unit,
    onSetHidePrivateInDiscreet: (Boolean) -> Unit,
    onSetConflictPolicy: (ConflictPolicy) -> Unit,
    onSetCopyMode: (Boolean) -> Unit,
    onSetFourWayGesture: (Boolean) -> Unit,
    onNotifyCopied: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val visual = LocalAppVisualContext.current
    val hairline = raylineHairlineColor()

    var showPinDialog by remember { mutableStateOf(false) }
    var showSecurityQuestionDialog by remember { mutableStateOf(false) }

    if (showPinDialog) {
        SetPinDialog(
            isChanging = settings.hasPin,
            onConfirmPin = { pin ->
                onSetPin(pin)
                showPinDialog = false
            },
            onDismiss = { showPinDialog = false }
        )
    }

    if (showSecurityQuestionDialog) {
        SecurityQuestionDialog(
            initialQuestion = settings.securityQuestion,
            onConfirm = { q, a ->
                onSaveSecurityQuestion(q, a)
                showSecurityQuestionDialog = false
            },
            onDismiss = { showSecurityQuestionDialog = false }
        )
    }

    if (latestGeneratedRecoveryCode != null) {
        AlertDialog(
            onDismissRequest = onDismissGeneratedRecoveryCode,
            shape = RaylineRadius.sheet,
            containerColor = colors.surface.copy(alpha = 0.98f),
            title = { Text("请妥善保存备用恢复码") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)) {
                    Text(
                        text = "这是你专属的 12 位备用恢复码（仅此次明文展示，应用内只保存加密哈希）。忘记密码时输入此码即可直接重置且不丢任何数据：",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RaylineRadius.card)
                            .background(colors.primaryContainer)
                            .border(0.85.dp, colors.primary.copy(alpha = 0.35f), RaylineRadius.card)
                            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = latestGeneratedRecoveryCode,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer
                        )
                        IconButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("RaylineRecoveryCode", latestGeneratedRecoveryCode))
                                onNotifyCopied("已复制恢复码到剪贴板")
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "复制恢复码",
                                tint = colors.primary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissGeneratedRecoveryCode,
                    shape = RaylineRadius.card
                ) {
                    Text("我已保存")
                }
            }
        )
    }

    val enabledRecoveryLabels = buildList {
        if (settings.allowDeviceCredentialRecovery && deviceHasLockScreen) add("系统锁屏")
        if (settings.hasSecurityQuestion) add("密保问题")
        if (settings.hasRecoveryCode) add("备用恢复码")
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
                            Text("隐私保护与整理设置", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "密码锁 · 双重找回 · 防社死 · 文件策略",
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
            // Top Navigation Group: Appearance & About
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "通用与外观")
                    RaylineGroupedSurface {
                        SettingsNavRow(
                            icon = Icons.Rounded.Palette,
                            tint = colors.primary,
                            title = "外观、浅深色模式与自定义背景",
                            subtitle = "白天/夜间切换、壁纸自动取色与对比度适配",
                            onClick = onNavigateAppearance
                        )
                        RaylineListDivider(startIndent = 64.dp)
                        SettingsNavRow(
                            icon = Icons.Rounded.Info,
                            tint = VioletSecondary,
                            title = "关于折光归序 · 更新与法律声明",
                            subtitle = "版本 v${BuildConfig.VERSION_NAME} · GitHub 更新检测、仓库与协议",
                            onClick = onNavigateAbout
                        )
                    }
                }
            }

            // Section 1: PIN & Biometric Lock
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(
                        title = "隐私密码与生物识别锁",
                        countText = if (settings.hasPin) "已启用" else "未设置"
                    )
                    RaylineGroupedSurface {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Button(
                                onClick = { showPinDialog = true },
                                shape = RaylineRadius.card,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (settings.hasPin) "修改 4 位密码" else "设置 4 位隐私密码")
                            }
                            if (settings.hasPin) {
                                OutlinedButton(
                                    onClick = onClearPin,
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, RoseDanger.copy(alpha = 0.45f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseDanger)
                                ) {
                                    Text("清除密码")
                                }
                            }
                        }

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "指纹 / 面部生物识别解锁",
                            subtitle = if (canUseBiometrics) "配合隐私密码快速解锁私密目录与应用" else "当前设备未开启或不支持生物识别",
                            checked = settings.biometricEnabled,
                            enabled = settings.hasPin && canUseBiometrics,
                            onCheckedChange = onSetBiometric
                        )

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "保护私密分类与模糊解锁",
                            subtitle = "查看私密分类目录或关闭防社死模糊模式时需要验证密码",
                            checked = settings.protectPrivateCategories,
                            enabled = settings.hasPin,
                            onCheckedChange = onSetProtectPrivateCategories
                        )

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "应用启动锁",
                            subtitle = "每次打开折光归序时先验证密码或指纹",
                            checked = settings.appLockOnLaunch,
                            enabled = settings.hasPin,
                            onCheckedChange = onSetAppLockOnLaunch
                        )
                    }
                }
            }

            // Section 2: Dual-Method Forgot PIN Recovery
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(
                        title = "忘记密码找回（完成任一均可重置）",
                        countText = "${enabledRecoveryLabels.size} / 3"
                    )
                    RaylineGroupedSurface {
                        // Status summary row
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)
                        ) {
                            RaylineStatusTag(
                                text = if (enabledRecoveryLabels.isEmpty()) "未配置找回方式" else "已启用 ${enabledRecoveryLabels.joinToString(" + ")}",
                                tint = if (enabledRecoveryLabels.isEmpty()) RoseDanger else colors.primary,
                                showDot = true
                            )
                            Text(
                                text = if (enabledRecoveryLabels.isEmpty()) {
                                    "建议同时开启多种找回方式，忘密码时可直接重置且所有分类与数据完整保留。"
                                } else {
                                    "忘密码时通过以上任意一种验证即可直接重置密码，所有分类、固定目录与整理记录均不丢失。"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }

                        RaylineListDivider()

                        // Method 1: System Device Credential
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RaylineTonalIconBox(
                                icon = Icons.Rounded.PhonelinkLock,
                                tint = colors.primary,
                                size = 36.dp,
                                iconSize = 18.dp
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text("方式一：手机系统锁屏验证", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = if (deviceHasLockScreen) {
                                        "用手机锁屏密码、图案、指纹或面部验证即可重置"
                                    } else {
                                        "当前设备未设置系统锁屏密码，请先在系统设置开启或使用方式二"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.allowDeviceCredentialRecovery && deviceHasLockScreen,
                                enabled = deviceHasLockScreen,
                                onCheckedChange = onSetAllowDeviceCredentialRecovery
                            )
                        }

                        RaylineListDivider()

                        // Method 2A: Security Question
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                            ) {
                                RaylineTonalIconBox(
                                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                                    tint = colors.primary,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("方式二（A）：自定义密保问题", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = if (settings.hasSecurityQuestion) {
                                            "已设置：「${settings.securityQuestion}」（加盐哈希存储）"
                                        } else {
                                            "未设置，可与方式一同时生效，答对即可重置。"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                                OutlinedButton(
                                    onClick = { showSecurityQuestionDialog = true },
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (settings.hasSecurityQuestion) "修改密保问题" else "设置密保问题")
                                }
                                if (settings.hasSecurityQuestion) {
                                    TextButton(
                                        onClick = onClearSecurityQuestion,
                                        colors = ButtonDefaults.textButtonColors(contentColor = RoseDanger)
                                    ) {
                                        Text("清除")
                                    }
                                }
                            }
                        }

                        RaylineListDivider()

                        // Method 2B: 12-char Backup Recovery Code
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s3)
                            ) {
                                RaylineTonalIconBox(
                                    icon = Icons.Rounded.Key,
                                    tint = colors.primary,
                                    size = 36.dp,
                                    iconSize = 18.dp
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text("方式二（B）：12 位备用恢复码", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = if (settings.hasRecoveryCode) {
                                            "已生成并启用恢复码（重新生成将使旧码失效）"
                                        } else {
                                            "生成离线 12 位恢复码记在备忘录，作为最后一道保险。"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s2)) {
                                OutlinedButton(
                                    onClick = onGenerateRecoveryCode,
                                    shape = RaylineRadius.card,
                                    border = BorderStroke(0.85.dp, hairline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (settings.hasRecoveryCode) "重新生成恢复码" else "生成 12 位恢复码")
                                }
                                if (settings.hasRecoveryCode) {
                                    TextButton(
                                        onClick = onClearRecoveryCode,
                                        colors = ButtonDefaults.textButtonColors(contentColor = RoseDanger)
                                    ) {
                                        Text("清除")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 3: Anti-Embarrassment / Screen Protection (with fixed immediate behavior & accurate descriptions)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "防社死与屏幕保护")
                    RaylineGroupedSurface {
                        SettingsSwitchRow(
                            title = "防截屏与多任务后台防偷窥 (FLAG_SECURE)",
                            subtitle = "开启后立即生效：写入系统安全窗口标志并禁止后台缩略图；视频播放页同步启用安全图层",
                            checked = settings.flagSecureEnabled,
                            onCheckedChange = onSetFlagSecure
                        )

                        if (settings.flagSecureEnabled) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = RaylineSpace.s4)
                                    .padding(bottom = RaylineSpace.s3),
                                verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1)
                            ) {
                                RaylineStatusTag(
                                    text = if (isWindowFlagSecureActive) {
                                        "窗口安全位已生效 · FLAG_SECURE=1"
                                    } else {
                                        "警告：窗口 FLAG_SECURE 被系统或模块清除"
                                    },
                                    tint = if (isWindowFlagSecureActive) Color(0xFF10B981) else RoseDanger,
                                    showDot = true
                                )
                                Text(
                                    text = if (isWindowFlagSecureActive) {
                                        "若此处显示已生效但手机仍能截屏（且银行 App / 浏览器无痕页也能截屏），则是手机系统或模块（如 HyperCeiler、LSPosed 解除截屏限制 / 官改 ROM）在系统层全局放行了截屏，请在对应模块中排除折光归序。"
                                    } else {
                                        "检测到当前窗口的 FLAG_SECURE 标志被外部插件移除，建议检查 Xposed/LSPosed 相关模块配置。"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "防社死模糊遮罩（启动默认开启）",
                            subtitle = "开启后立即模糊所有缩略图与大图，且此后每次打开软件均默认启用；全屏模式下按住画面可临时预览",
                            checked = settings.defaultDiscreetBlur,
                            onCheckedChange = onSetDefaultDiscreetBlur
                        )

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "模糊模式下伪装敏感分类名称",
                            subtitle = "例如将「私密收藏」显示为自定义的「系统归档」",
                            checked = settings.disguisePrivateNames,
                            onCheckedChange = onSetDisguisePrivateNames
                        )

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "模糊模式下隐藏敏感分类按钮",
                            subtitle = "开启防社死后，底部快捷栏暂不显示标记为私密的分类",
                            checked = settings.hidePrivateInDiscreet,
                            onCheckedChange = onSetHidePrivateInDiscreet
                        )
                    }
                }
            }

            // Section 4: File Operation & Triage Behavior
            item {
                Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5)) {
                    RaylineSectionHeader(title = "整理与手势行为")
                    RaylineGroupedSurface {
                        SettingsSwitchRow(
                            title = "默认使用「复制」而非「移动」",
                            subtitle = "关闭（推荐）：直接移动文件释放原目录；开启：保留原文件并复制副本",
                            checked = settings.copyInsteadOfMove,
                            onCheckedChange = onSetCopyMode
                        )

                        RaylineListDivider()

                        SettingsSwitchRow(
                            title = "全屏模式启用「四向快划分类」",
                            subtitle = "开启后上/下/左/右滑动按绑定方向秒分；关闭则左右切换、上滑进回收站",
                            checked = settings.fourWayGestureMode,
                            onCheckedChange = onSetFourWayGesture
                        )

                        RaylineListDivider()

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
                            verticalArrangement = Arrangement.spacedBy(RaylineSpace.s2)
                        ) {
                            Text(
                                text = "同名文件冲突策略",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                            ConflictPolicy.entries.forEach { policy ->
                                val selected = settings.conflictPolicy == policy
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RaylineRadius.card)
                                        .background(
                                            if (selected) colors.primary.copy(alpha = 0.09f)
                                            else colors.surfaceVariant.copy(alpha = 0.45f)
                                        )
                                        .border(
                                            width = 0.85.dp,
                                            color = if (selected) colors.primary.copy(alpha = 0.55f) else hairline,
                                            shape = RaylineRadius.card
                                        )
                                        .clickable { onSetConflictPolicy(policy) }
                                        .padding(horizontal = RaylineSpace.s2, vertical = RaylineSpace.s2),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { onSetConflictPolicy(policy) }
                                    )
                                    Spacer(modifier = Modifier.width(RaylineSpace.s1))
                                    Column {
                                        Text(
                                            text = policy.displayName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                            color = colors.onSurface
                                        )
                                        Text(
                                            text = policy.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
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
private fun SettingsNavRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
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
        RaylineTonalIconBox(icon = icon, tint = tint)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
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

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(horizontal = RaylineSpace.s4, vertical = RaylineSpace.s3),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = RaylineSpace.s3),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.6f)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SetPinDialog(
    isChanging: Boolean,
    onConfirmPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var pin1 by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RaylineRadius.sheet,
        containerColor = colors.surface.copy(alpha = 0.98f),
        title = { Text(if (isChanging) "修改 4 位隐私密码" else "设置 4 位隐私密码") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)) {
                OutlinedTextField(
                    value = pin1,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin1 = it },
                    label = { Text("输入 4 位数字密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin2,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pin2 = it },
                    label = { Text("再次确认 4 位数字密码") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = RoseDanger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        pin1.length != 4 -> error = "请输入完整的 4 位数字"
                        pin1 != pin2 -> error = "两次输入的密码不一致"
                        else -> onConfirmPin(pin1)
                    }
                },
                shape = RaylineRadius.card
            ) { Text("保存密码") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecurityQuestionDialog(
    initialQuestion: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val suggestions = listOf(
        "我最喜欢的动漫角色是？",
        "我第一部手机的品牌？",
        "我最常去的城市是？",
        "我的宠物或昵称叫什么？"
    )
    var question by remember { mutableStateOf(initialQuestion) }
    var answer by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RaylineRadius.sheet,
        containerColor = colors.surface.copy(alpha = 0.98f),
        title = { Text("设置自定义密保问题") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(RaylineSpace.s3)) {
                Text("可点选常用问题或自行输入：", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(RaylineSpace.s1_5),
                    verticalArrangement = Arrangement.spacedBy(RaylineSpace.s1)
                ) {
                    suggestions.forEach { preset ->
                        FilterChip(
                            selected = question == preset,
                            onClick = { question = preset },
                            shape = RaylineRadius.chip,
                            label = { Text(preset, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = question,
                    onValueChange = {
                        question = it
                        error = null
                    },
                    label = { Text("密保问题") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = answer,
                    onValueChange = {
                        answer = it
                        error = null
                    },
                    label = { Text("密保答案（不区分大小写）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = RoseDanger)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        question.isBlank() -> error = "请输入密保问题"
                        answer.trim().isEmpty() -> error = "请输入密保答案"
                        else -> onConfirm(question.trim(), answer.trim())
                    }
                },
                shape = RaylineRadius.card
            ) { Text("保存密保") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
