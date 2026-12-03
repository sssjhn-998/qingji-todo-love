package com.qingji.todo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LockClock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qingji.todo.BuildConfig
import com.qingji.todo.oppo.CheckableSetting
import com.qingji.todo.oppo.ColorOsHealthStatus
import com.qingji.todo.oppo.PermissionVerificationFeedback
import com.qingji.todo.ota.OtaReleaseInfo
import com.qingji.todo.ota.OtaUiState
import com.qingji.todo.ui.theme.AppleGreen
import com.qingji.todo.ui.theme.AppleGreenDark
import com.qingji.todo.ui.theme.AppleOrange
import com.qingji.todo.ui.theme.AppleOrangeDark
import com.qingji.todo.ui.theme.AppleRed
import com.qingji.todo.ui.theme.AppleRedDark
import com.qingji.todo.ui.theme.LoveSkin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorOsGuideSheet(
    status: ColorOsHealthStatus,
    currentSkin: LoveSkin,
    splashEnabled: Boolean,
    lastFeedback: PermissionVerificationFeedback?,
    otaUiState: OtaUiState,
    otaAutoPushEnabled: Boolean,
    onDismiss: () -> Unit,
    onOpenSkinPicker: () -> Unit,
    onToggleSplashEnabled: (Boolean) -> Unit,
    onReplayFirstWelcome: () -> Unit,
    onToggleWidgetLoveBadge: (Boolean) -> Unit,
    onLaunchSettingCheck: (CheckableSetting) -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onToggleDynamicIslandPreAlert: (Boolean) -> Unit,
    onAdjustIslandTopOffset: (Int) -> Unit,
    onPreviewDynamicIsland: (Boolean) -> Unit,
    onToggleLockScreenTodo: (Boolean) -> Unit,
    onToggleExcludeFromRecents: (Boolean) -> Unit,
    onTestLockScreenTodo: () -> Unit,
    onOpenLockScreenChannelSettings: () -> Unit,
    onChangeWidgetOpacity: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onToggleOtaAutoPush: (Boolean) -> Unit,
    onCheckOtaNow: () -> Unit,
    onDownloadAndInstallOta: (OtaReleaseInfo) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.background
    ) {
        ColorOsGuideContent(
            status = status,
            currentSkin = currentSkin,
            splashEnabled = splashEnabled,
            lastFeedback = lastFeedback,
            otaUiState = otaUiState,
            otaAutoPushEnabled = otaAutoPushEnabled,
            onOpenSkinPicker = {
                onDismiss()
                onOpenSkinPicker()
            },
            onToggleSplashEnabled = onToggleSplashEnabled,
            onReplayFirstWelcome = {
                onDismiss()
                onReplayFirstWelcome()
            },
            onToggleWidgetLoveBadge = onToggleWidgetLoveBadge,
            onLaunchSettingCheck = onLaunchSettingCheck,
            onToggleDynamicIsland = onToggleDynamicIsland,
            onToggleDynamicIslandPreAlert = onToggleDynamicIslandPreAlert,
            onAdjustIslandTopOffset = onAdjustIslandTopOffset,
            onPreviewDynamicIsland = onPreviewDynamicIsland,
            onToggleLockScreenTodo = onToggleLockScreenTodo,
            onToggleExcludeFromRecents = onToggleExcludeFromRecents,
            onTestLockScreenTodo = onTestLockScreenTodo,
            onOpenLockScreenChannelSettings = onOpenLockScreenChannelSettings,
            onChangeWidgetOpacity = onChangeWidgetOpacity,
            onExportBackup = onExportBackup,
            onImportBackup = onImportBackup,
            onToggleOtaAutoPush = onToggleOtaAutoPush,
            onCheckOtaNow = onCheckOtaNow,
            onDownloadAndInstallOta = onDownloadAndInstallOta
        )
    }
}

@Composable
fun ColorOsGuideContent(
    status: ColorOsHealthStatus,
    currentSkin: LoveSkin,
    splashEnabled: Boolean,
    lastFeedback: PermissionVerificationFeedback?,
    otaUiState: OtaUiState,
    otaAutoPushEnabled: Boolean,
    onOpenSkinPicker: () -> Unit,
    onToggleSplashEnabled: (Boolean) -> Unit,
    onReplayFirstWelcome: () -> Unit,
    onToggleWidgetLoveBadge: (Boolean) -> Unit,
    onLaunchSettingCheck: (CheckableSetting) -> Unit,
    onToggleDynamicIsland: (Boolean) -> Unit,
    onToggleDynamicIslandPreAlert: (Boolean) -> Unit,
    onAdjustIslandTopOffset: (Int) -> Unit,
    onPreviewDynamicIsland: (Boolean) -> Unit,
    onToggleLockScreenTodo: (Boolean) -> Unit,
    onToggleExcludeFromRecents: (Boolean) -> Unit,
    onTestLockScreenTodo: () -> Unit,
    onOpenLockScreenChannelSettings: () -> Unit,
    onChangeWidgetOpacity: (Int) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onToggleOtaAutoPush: (Boolean) -> Unit,
    onCheckOtaNow: () -> Unit,
    onDownloadAndInstallOta: (OtaReleaseInfo) -> Unit
) {
    val dark = isSystemInDarkTheme()
    val primary = MaterialTheme.colorScheme.primary
    val green = if (dark) AppleGreenDark else AppleGreen
    val orange = if (dark) AppleOrangeDark else AppleOrange
    val red = if (dark) AppleRedDark else AppleRed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp)
    ) {
        Text(
            text = "专属外观 · 锁屏与提醒设置",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "专为 OPPO ColorOS 精简适配，无需悬浮窗权限；下拉控制中心可添加「轻记快记」磁贴。",
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        if (lastFeedback != null) {
            Spacer(modifier = Modifier.height(12.dp))
            val fbColor = if (lastFeedback.succeeded) green else orange
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = fbColor.copy(alpha = 0.14f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (lastFeedback.succeeded) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = fbColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = lastFeedback.message,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = fbColor,
                        modifier = Modifier.weight(1f)
                    )
                    if (!lastFeedback.succeeded) {
                        TextButton(onClick = { onLaunchSettingCheck(lastFeedback.setting) }) {
                            Text("重试", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = fbColor)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 分组 1：专属主题与开屏欢迎页
        SectionCaption("专属皮肤与开屏小惊喜")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PermissionRow(
                    icon = Icons.Rounded.Palette,
                    iconBg = primary,
                    title = "主题皮肤切换",
                    subtitle = "当前：${currentSkin.displayName}（支持 5 套低饱和皮肤即时换肤）",
                    statusText = "去换肤",
                    statusColor = primary,
                    onClick = onOpenSkinPicker
                )
                InsetDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.AutoAwesome, MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("启动欢迎页", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "开启时展示 1.3 秒轻盈开屏（点屏幕可秒跳过），关闭则秒进首页",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = splashEnabled, onCheckedChange = onToggleSplashEnabled)
                }
                InsetDivider()
                PermissionRow(
                    icon = Icons.Rounded.Replay,
                    iconBg = Color(0xFFD4889E),
                    title = "重温初次见面欢迎页",
                    subtitle = "随时再看一遍第一次打开时的专属开屏寄语",
                    statusText = "重温",
                    statusColor = primary,
                    onClick = onReplayFirstWelcome
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分组 2：灵动岛到时提醒（可选 · 默认关闭）
        SectionCaption("灵动岛到时提醒（可选 · 默认关闭）")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.PictureInPictureAlt, Color(0xFF2C2C2E))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("开启桌面灵动岛", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "关闭时不占用悬浮窗权限；开启后到点顶部弹出灵动胶囊",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = status.dynamicIslandEnabled, onCheckedChange = onToggleDynamicIsland)
                }

                if (status.dynamicIslandEnabled) {
                    InsetDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(Icons.Rounded.Timer, primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("到期前 10 分钟灵动倒计时", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "解锁状态下悄然弹出紧凑倒计时胶囊，不打扰当前操作",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = status.dynamicIslandPreAlertEnabled,
                            onCheckedChange = onToggleDynamicIslandPreAlert
                        )
                    }

                    InsetDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 42.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.clickable { onPreviewDynamicIsland(false) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = primary, modifier = Modifier.size(16.dp))
                                Text("演示到期岛", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = primary)
                            }
                            Row(
                                modifier = Modifier.clickable { onPreviewDynamicIsland(true) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Timer, null, tint = primary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("演示倒计时岛", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = primary)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 42.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "悬浮高度微调：${if (status.islandTopOffsetDp == 0) "自动对齐" else "${status.islandTopOffsetDp}dp"}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    onClick = { onAdjustIslandTopOffset(status.islandTopOffsetDp - 2) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Text("上移", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, color = primary)
                                }
                                Surface(
                                    onClick = { onAdjustIslandTopOffset(0) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Text("自动", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    onClick = { onAdjustIslandTopOffset(status.islandTopOffsetDp + 2) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.background
                                ) {
                                    Text("下移", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontSize = 11.sp, color = primary)
                                }
                            }
                        }
                    }

                    InsetDivider()
                    PermissionRow(
                        icon = Icons.Rounded.PictureInPictureAlt,
                        iconBg = Color(0xFF48484A),
                        title = "悬浮窗权限",
                        subtitle = "开启灵动岛必需，允许在屏幕顶部显示胶囊",
                        statusText = if (status.overlayPermissionGranted) "已验证" else "去开启",
                        statusColor = if (status.overlayPermissionGranted) green else orange,
                        onClick = { onLaunchSettingCheck(CheckableSetting.OVERLAY) }
                    )

                    InsetDivider()
                    PermissionRow(
                        icon = Icons.Rounded.AutoAwesome,
                        iconBg = MaterialTheme.colorScheme.secondary,
                        title = "无障碍挖孔置顶（进阶可选）",
                        subtitle = "开启后灵动岛可绘制在状态栏之上包裹前置镜头",
                        statusText = if (status.accessibilityIslandGranted) "已开启" else "可选开启",
                        statusColor = if (status.accessibilityIslandGranted) green else primary,
                        onClick = { onLaunchSettingCheck(CheckableSetting.ACCESSIBILITY_ISLAND) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分组 3：锁屏待办与桌面小组件
        SectionCaption("锁屏待办与桌面小组件")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.LockClock, primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("锁屏待办清单卡片", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "在 ColorOS 锁屏直接展示待办清单，支持点圆圈勾选与一键快记",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = status.lockScreenTodoEnabled, onCheckedChange = onToggleLockScreenTodo)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 56.dp, end = 14.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "同步并预览卡片",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = primary,
                        modifier = Modifier.clickable(onClick = onTestLockScreenTodo)
                    )
                    Text(
                        text = "锁屏通知显示设置",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = orange,
                        modifier = Modifier.clickable(onClick = onOpenLockScreenChannelSettings)
                    )
                }

                InsetDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.Security, Color(0xFF5856D6))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("不在最近任务中显示（防误划清理）", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "退回桌面后自动隐藏多任务卡片，避免一键清理误杀提醒与锁屏小组件",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = status.excludeFromRecents, onCheckedChange = onToggleExcludeFromRecents)
                }

                InsetDivider()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.Favorite, Color(0xFFE07C94))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("小组件显示恋爱天数", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "在桌面小组件标题栏低调展示「在一起第 XXXX 天 ♥」",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = status.widgetLoveBadgeEnabled, onCheckedChange = onToggleWidgetLoveBadge)
                }

                InsetDivider()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SettingsIconBadge(Icons.Rounded.Opacity, Color(0xFF7B73C7))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("桌面小组件背景透明度", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text(
                                "切换后桌面卡片立即实时刷新，适配深浅壁纸",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.padding(start = 42.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(100 to "100% 纯净", 85 to "85% 轻透", 70 to "70% 通透").forEach { (pct, label) ->
                            FilterChip(
                                selected = status.widgetOpacityPercent == pct,
                                onClick = { onChangeWidgetOpacity(pct) },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                InsetDivider()

                PermissionRow(
                    icon = Icons.Rounded.Widgets,
                    iconBg = Color(0xFF6B8CC7),
                    title = if (status.widgetPinnedCount > 0) {
                        "桌面已添加 ${status.widgetPinnedCount} 个待办卡片"
                    } else {
                        "添加桌面待办小组件"
                    },
                    subtitle = "也可在 OPPO 桌面双指捏合 → 卡片/插件 中添加，支持 4×2 / 4×4",
                    statusText = if (status.widgetPinnedCount > 0) "已添加" else "去添加",
                    statusColor = if (status.widgetPinnedCount > 0) green else primary,
                    onClick = { onLaunchSettingCheck(CheckableSetting.PIN_WIDGET) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分组 3：OPPO ColorOS 准时提醒体检
        SectionCaption("OPPO ColorOS 准时提醒体检")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PermissionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    iconBg = red,
                    title = "通知与锁屏显示权限",
                    subtitle = "路径：通知与状态栏 → 锁屏通知显示（到期提醒与锁屏卡片必需）",
                    statusText = if (status.notificationsGranted) "已验证" else "去开启",
                    statusColor = if (status.notificationsGranted) green else orange,
                    onClick = { onLaunchSettingCheck(CheckableSetting.NOTIFICATIONS) }
                )
                InsetDivider()
                PermissionRow(
                    icon = Icons.Rounded.AlarmOn,
                    iconBg = orange,
                    title = "精准闹钟提醒",
                    subtitle = "到点准时响铃提醒，不因省电策略延迟",
                    statusText = if (status.exactAlarmsGranted) "已验证" else "去授权",
                    statusColor = if (status.exactAlarmsGranted) green else orange,
                    onClick = { onLaunchSettingCheck(CheckableSetting.EXACT_ALARM) }
                )
                InsetDivider()
                PermissionRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconBg = green,
                    title = "电池优化白名单",
                    subtitle = "防止待机或夜间熄屏时提醒闹钟被系统冻结",
                    statusText = if (status.ignoringBatteryOptimizations) "已验证" else "去放行",
                    statusColor = if (status.ignoringBatteryOptimizations) green else orange,
                    onClick = { onLaunchSettingCheck(CheckableSetting.BATTERY_OPTIMIZATION) }
                )
                InsetDivider()
                PermissionRow(
                    icon = Icons.Rounded.Security,
                    iconBg = primary,
                    title = "ColorOS 耗电管理 / 自启动",
                    subtitle = "路径：应用管理 → 耗电管理 → 允许完全后台行为 / 允许自启动",
                    statusText = if (status.colorOsBackgroundConfirmed) "已确认" else "去设置",
                    statusColor = if (status.colorOsBackgroundConfirmed) green else primary,
                    onClick = { onLaunchSettingCheck(CheckableSetting.COLOROS_BACKGROUND) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分组 4：本地数据备份
        SectionCaption("本地数据安全备份（换机无忧）")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PermissionRow(
                    icon = Icons.Rounded.Backup,
                    iconBg = green,
                    title = "导出 JSON 本地备份",
                    subtitle = "完整保存全部待办、分组、重复周期与子步骤",
                    statusText = "导出",
                    statusColor = primary,
                    onClick = onExportBackup
                )
                InsetDivider()
                PermissionRow(
                    icon = Icons.Rounded.Restore,
                    iconBg = orange,
                    title = "从 JSON 备份恢复",
                    subtitle = "智能去重合并导入，并自动重建未到期提醒闹钟",
                    statusText = "恢复",
                    statusColor = primary,
                    onClick = onImportBackup
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 分组 6：专属版固定高速自动更新（无需填写更新地址）
        SectionCaption("专属高速更新 · 当前 v${BuildConfig.VERSION_NAME}")
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.SystemUpdate, primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("启动自动检查更新（内置专属源）", fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "每次打开自动高速检测新版本，无需手动填写地址，绝不与主线混用",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(checked = otaAutoPushEnabled, onCheckedChange = onToggleOtaAutoPush)
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (otaUiState) {
                    is OtaUiState.Checking -> {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("正在高速检查新版本…", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    is OtaUiState.UpToDate -> {
                        Text("✓ 当前已是最新版本（v${otaUiState.currentVersion}）", fontSize = 13.sp, color = green)
                    }
                    is OtaUiState.Available -> {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = primary.copy(alpha = 0.10f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("发现专属版新版本 v${otaUiState.info.versionName}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = primary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(otaUiState.info.releaseNotes, fontSize = 12.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onDownloadAndInstallOta(otaUiState.info) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("立即高速更新")
                                }
                            }
                        }
                    }
                    is OtaUiState.Downloading -> {
                        LinearProgressIndicator(
                            progress = { otaUiState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("正在高速下载… ${(otaUiState.progress * 100).toInt()}%", fontSize = 12.sp, color = primary)
                    }
                    is OtaUiState.ReadyToInstall -> {
                        Button(
                            onClick = { onDownloadAndInstallOta(otaUiState.info) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("下载完成，立即安装 v${otaUiState.info.versionName}")
                        }
                    }
                    is OtaUiState.Error -> {
                        Text(otaUiState.message, fontSize = 12.sp, color = red)
                    }
                    OtaUiState.Idle -> Unit
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onCheckOtaNow,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("立即检查更新", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun SectionCaption(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 10.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, bgColor: Color) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun InsetDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 56.dp),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    statusText: String,
    statusColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon, iconBg)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(statusText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = statusColor)
    }
}
