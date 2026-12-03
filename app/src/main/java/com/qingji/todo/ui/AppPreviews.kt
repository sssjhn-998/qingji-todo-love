package com.qingji.todo.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.qingji.todo.data.RepeatRule
import com.qingji.todo.data.SubTask
import com.qingji.todo.data.SubTaskCodec
import com.qingji.todo.data.TodoCategory
import com.qingji.todo.data.TodoItem
import com.qingji.todo.love.LoveStatsCalculator
import com.qingji.todo.love.SplashLaunchMode
import com.qingji.todo.oppo.CheckableSetting
import com.qingji.todo.oppo.ColorOsHealthStatus
import com.qingji.todo.oppo.PermissionVerificationFeedback
import com.qingji.todo.ota.OtaUiState
import com.qingji.todo.ui.components.ColorOsGuideContent
import com.qingji.todo.ui.components.LoveSplashOverlay
import com.qingji.todo.ui.theme.LoveSkin
import com.qingji.todo.ui.theme.QingJiTheme
import com.qingji.todo.util.DateTimeUtil
import java.time.LocalDate

private fun sampleUiState(): MainUiState {
    val now = System.currentTimeMillis()
    val items = listOf(
        TodoItem(
            id = 1L,
            title = "下午茶买一杯少糖芋泥波波",
            note = "记得多加一份小丸子",
            dueAtMillis = DateTimeUtil.nextQuickTimeToday(16, 0),
            reminderEnabled = true,
            isCompleted = false,
            category = TodoCategory.LIFE.name
        ),
        TodoItem(
            id = 2L,
            title = "晚上 8 点服维生素",
            note = "饭后半小时温水送服",
            dueAtMillis = DateTimeUtil.nextQuickTimeToday(20, 0),
            reminderEnabled = true,
            isCompleted = false,
            repeatRule = RepeatRule.DAILY.name,
            category = TodoCategory.LIFE.name,
            subtasksJson = SubTaskCodec.encode(
                listOf(
                    SubTask(title = "温水一杯", isDone = true),
                    SubTask(title = "维C一片", isDone = false)
                )
            )
        ),
        TodoItem(
            id = 3L,
            title = "周末约会看电影",
            note = "提前选好靠中间的座位",
            dueAtMillis = DateTimeUtil.tomorrowAt(14, 0),
            reminderEnabled = true,
            isCompleted = false,
            category = TodoCategory.GENERAL.name
        ),
        TodoItem(
            id = 4L,
            title = "把专属待办卡片添加到 OPPO 桌面",
            note = "支持 70% 通透毛玻璃与纪念日显示",
            dueAtMillis = null,
            reminderEnabled = false,
            isCompleted = true,
            completedAtMillis = now - 2 * 3600_000L,
            category = TodoCategory.LIFE.name
        )
    )
    return MainUiState(
        allItems = items,
        visibleItems = items,
        filter = TodoFilter.ALL,
        pendingCount = 3,
        todayPendingCount = 2,
        scheduledCount = 3,
        completedCount = 1,
        overdueCount = 0
    )
}

@Preview(
    name = "专属版主界面 · 樱花奶霜（浅色）",
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420"
)
@Preview(
    name = "专属版主界面 · 樱花奶霜（深色）",
    showSystemUi = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    device = "spec:width=412dp,height=915dp,dpi=420"
)
@Composable
fun MainScreenLovePreview() {
    QingJiTheme(skin = LoveSkin.SAKURA_CREAM) {
        MainScreen(
            uiState = sampleUiState(),
            healthStatus = ColorOsHealthStatus(
                isOppoDevice = true,
                notificationsGranted = true,
                exactAlarmsGranted = true,
                ignoringBatteryOptimizations = true,
                colorOsBackgroundConfirmed = true,
                lockScreenTodoEnabled = true,
                widgetOpacityPercent = 85,
                widgetLoveBadgeEnabled = true,
                widgetPinnedCount = 1
            ),
            loveStats = LoveStatsCalculator.calculate(today = LocalDate.of(2026, 12, 3)),
            splashMode = SplashLaunchMode.NONE,
            splashEnabled = true,
            externalEditTodoId = null,
            onConsumedExternalEdit = {},
            showStartupPermissionDialog = false,
            showSettingsSheet = false,
            showThemeSheet = false,
            showColorOsManualConfirmDialog = false,
            showSpecialDayDialog = false,
            showOtaUpdateDialog = false,
            lastVerificationFeedback = null,
            otaUiState = OtaUiState.Idle,
            otaAutoPushEnabled = true,
            onSplashFinished = {},
            onSelectSkin = {},
            onToggleSplashEnabled = {},
            onReplayFirstWelcome = {},
            onToggleWidgetLoveBadge = {},
            onDismissStartupDialog = {},
            onDismissSpecialDayDialog = {},
            onDismissOtaUpdateDialog = {},
            onSetShowSettingsSheet = {},
            onSetShowThemeSheet = {},
            onConfirmColorOsBackground = {},
            onDismissColorOsConfirmDialog = {},
            onLaunchSettingCheck = {},
            onSelectFilter = {},
            onSelectCategory = {},
            onAddTodo = { _, _, _, _, _, _, _ -> },
            onUpdateTodo = {},
            onToggleComplete = {},
            onPostponeOneDay = { _, _ -> },
            onDeleteTodo = {},
            onRestoreTodo = {},
            onClearCompleted = {},
            onToggleDynamicIsland = {},
            onToggleDynamicIslandPreAlert = {},
            onAdjustIslandTopOffset = {},
            onPreviewDynamicIsland = {},
            onToggleLockScreenTodo = {},
            onToggleExcludeFromRecents = {},
            onTestLockScreenTodo = {},
            onOpenLockScreenChannelSettings = {},
            onChangeWidgetOpacity = {},
            onExportBackup = {},
            onImportBackup = {},
            onToggleOtaAutoPush = {},
            onCheckOtaNow = {},
            onDownloadAndInstallOta = {}
        )
    }
}

@Preview(
    name = "首次启动仪式感欢迎页",
    showSystemUi = true,
    device = "spec:width=412dp,height=915dp,dpi=420"
)
@Composable
fun FirstTimeWelcomePreview() {
    QingJiTheme(skin = LoveSkin.SAKURA_CREAM) {
        LoveSplashOverlay(
            mode = SplashLaunchMode.FIRST_TIME,
            stats = LoveStatsCalculator.calculate(today = LocalDate.of(2026, 12, 3)),
            onFinish = {}
        )
    }
}

@Preview(
    name = "OPPO ColorOS 设置页预览",
    widthDp = 412,
    heightDp = 1100
)
@Composable
fun ColorOsGuidePreview() {
    QingJiTheme(skin = LoveSkin.SAKURA_CREAM) {
        Surface(color = MaterialTheme.colorScheme.background, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
            Box(modifier = Modifier.padding(top = 18.dp)) {
                ColorOsGuideContent(
                    status = ColorOsHealthStatus(
                        isOppoDevice = true,
                        notificationsGranted = true,
                        exactAlarmsGranted = true,
                        ignoringBatteryOptimizations = true,
                        colorOsBackgroundConfirmed = true,
                        lockScreenTodoEnabled = true,
                        widgetOpacityPercent = 85,
                        widgetLoveBadgeEnabled = true,
                        widgetPinnedCount = 1
                    ),
                    currentSkin = LoveSkin.SAKURA_CREAM,
                    splashEnabled = true,
                    lastFeedback = PermissionVerificationFeedback(
                        setting = CheckableSetting.NOTIFICATIONS,
                        succeeded = true,
                        message = "「通知与锁屏显示权限」已验证开启"
                    ),
                    otaUiState = OtaUiState.Idle,
                    otaAutoPushEnabled = true,
                    onOpenSkinPicker = {},
                    onToggleSplashEnabled = {},
                    onReplayFirstWelcome = {},
                    onToggleWidgetLoveBadge = {},
                    onLaunchSettingCheck = {},
                    onToggleDynamicIsland = {},
                    onToggleDynamicIslandPreAlert = {},
                    onAdjustIslandTopOffset = {},
                    onPreviewDynamicIsland = {},
                    onToggleLockScreenTodo = {},
                    onToggleExcludeFromRecents = {},
                    onTestLockScreenTodo = {},
                    onOpenLockScreenChannelSettings = {},
                    onChangeWidgetOpacity = {},
                    onExportBackup = {},
                    onImportBackup = {},
                    onToggleOtaAutoPush = {},
                    onCheckOtaNow = {},
                    onDownloadAndInstallOta = {}
                )
            }
        }
    }
}
