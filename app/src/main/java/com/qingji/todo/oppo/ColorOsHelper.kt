package com.qingji.todo.oppo

import android.Manifest
import android.app.ActivityManager
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.island.IslandAccessibilityService
import com.qingji.todo.lockscreen.LockScreenTodoManager
import com.qingji.todo.reminder.ReminderScheduler
import com.qingji.todo.widget.TodoWidgetReceiver

enum class CheckableSetting(val displayName: String, val retryHint: String) {
    NOTIFICATIONS(
        "通知与锁屏显示权限",
        "请在「通知与状态栏 → 通知管理」中打开「允许通知」与「锁屏通知显示」"
    ),
    EXACT_ALARM(
        "精准闹钟提醒",
        "请打开「允许设置闹钟和提醒」开关，确保准时响铃"
    ),
    BATTERY_OPTIMIZATION(
        "电池优化白名单",
        "请在电池设置中选择「不优化 / 允许后台运行」"
    ),
    OVERLAY(
        "悬浮窗权限（开启灵动岛时需要）",
        "请在「显示在其他应用上层」中找到「森语轻记」并打开"
    ),
    ACCESSIBILITY_ISLAND(
        "无障碍挖孔置顶（灵动岛进阶可选）",
        "请在无障碍 → 已下载的应用中开启「森语轻记 · 灵动岛顶层置顶」"
    ),
    COLOROS_BACKGROUND(
        "ColorOS 后台保活与自启动",
        "请在「应用管理 → 森语轻记 → 耗电管理」中开启「允许完全后台行为」与「允许自启动」"
    ),
    INSTALL_PACKAGES(
        "应用内安装权限（可选）",
        "仅在更新安装新版本时需要开启"
    ),
    PIN_WIDGET(
        "桌面待办小组件",
        "如未弹出添加窗口，请在桌面空白处双指捏合 → 卡片/插件 添加「森语轻记 · 专属卡片」"
    )
}

data class PermissionVerificationFeedback(
    val setting: CheckableSetting,
    val succeeded: Boolean,
    val requiresManualConfirm: Boolean = false,
    val message: String
)

data class ColorOsHealthStatus(
    val isOppoDevice: Boolean,
    val notificationsGranted: Boolean,
    val exactAlarmsGranted: Boolean,
    val ignoringBatteryOptimizations: Boolean,
    val overlayPermissionGranted: Boolean = false,
    val accessibilityIslandGranted: Boolean = false,
    val installPackagesGranted: Boolean = false,
    val colorOsBackgroundConfirmed: Boolean = false,
    val dynamicIslandEnabled: Boolean = false,
    val dynamicIslandPreAlertEnabled: Boolean = false,
    val islandTopOffsetDp: Int = 0,
    val lockScreenTodoEnabled: Boolean = true,
    val lockScreenChannelReady: Boolean = true,
    val excludeFromRecents: Boolean = true,
    val widgetOpacityPercent: Int = 100,
    val widgetLoveBadgeEnabled: Boolean = true,
    val widgetPinnedCount: Int = 0
) {
    /** 启动体检仅校验核心三项，绝不强制弹出悬浮窗/无障碍授权提示 */
    val missingCorePermissions: List<CheckableSetting>
        get() = buildList {
            if (!notificationsGranted) add(CheckableSetting.NOTIFICATIONS)
            if (!exactAlarmsGranted) add(CheckableSetting.EXACT_ALARM)
            if (!ignoringBatteryOptimizations) add(CheckableSetting.BATTERY_OPTIMIZATION)
        }

    val coreReady: Boolean
        get() = missingCorePermissions.isEmpty()

    val allReady: Boolean
        get() = coreReady && colorOsBackgroundConfirmed

    fun isSettingGranted(setting: CheckableSetting): Boolean = when (setting) {
        CheckableSetting.NOTIFICATIONS -> notificationsGranted
        CheckableSetting.EXACT_ALARM -> exactAlarmsGranted
        CheckableSetting.BATTERY_OPTIMIZATION -> ignoringBatteryOptimizations
        CheckableSetting.OVERLAY -> overlayPermissionGranted
        CheckableSetting.ACCESSIBILITY_ISLAND -> accessibilityIslandGranted
        CheckableSetting.INSTALL_PACKAGES -> installPackagesGranted
        CheckableSetting.COLOROS_BACKGROUND -> colorOsBackgroundConfirmed
        CheckableSetting.PIN_WIDGET -> widgetPinnedCount > 0
    }
}

/**
 * OPPO A1 / ColorOS（Android 13）适配助手：
 * - 所有系统设置跳转均带 try-catch 安全降级至应用详情页（ACTION_APPLICATION_DETAILS_SETTINGS），绝不崩溃
 * - 灵动岛默认关闭，只有用户主动打开开关时才按需引导悬浮窗或无障碍权限
 */
object ColorOsHelper {

    fun isOppoOrColorOs(): Boolean {
        val brand = Build.BRAND.orEmpty().lowercase()
        val manufacturer = Build.MANUFACTURER.orEmpty().lowercase()
        return brand.contains("oppo") || brand.contains("oneplus") || brand.contains("realme") ||
            manufacturer.contains("oppo") || manufacturer.contains("oneplus") || manufacturer.contains("realme")
    }

    fun inspectStatus(context: Context): ColorOsHealthStatus {
        val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED &&
                NotificationManagerCompat.from(context).areNotificationsEnabled()
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }

        val exactOk = ReminderScheduler.canScheduleExactAlarms(context)

        val batteryOk = try {
            val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            pm.isIgnoringBatteryOptimizations(context.packageName)
        } catch (_: Exception) {
            true
        }

        val overlayOk = try {
            Settings.canDrawOverlays(context)
        } catch (_: Exception) {
            false
        }

        val accessibilityOk = try {
            IslandAccessibilityService.isEnabled(context)
        } catch (_: Exception) {
            false
        }

        val installOk = try {
            context.packageManager.canRequestPackageInstalls()
        } catch (_: Exception) {
            false
        }

        val widgetCount = try {
            val awm = AppWidgetManager.getInstance(context)
            awm.getAppWidgetIds(ComponentName(context, TodoWidgetReceiver::class.java)).size
        } catch (_: Exception) {
            0
        }

        return ColorOsHealthStatus(
            isOppoDevice = isOppoOrColorOs(),
            notificationsGranted = notifOk,
            exactAlarmsGranted = exactOk,
            ignoringBatteryOptimizations = batteryOk,
            overlayPermissionGranted = overlayOk,
            accessibilityIslandGranted = accessibilityOk,
            installPackagesGranted = installOk,
            colorOsBackgroundConfirmed = AppPreferences.isColorOsBackgroundConfirmed(context),
            dynamicIslandEnabled = AppPreferences.isDynamicIslandEnabled(context),
            dynamicIslandPreAlertEnabled = AppPreferences.isDynamicIslandPreAlertEnabled(context),
            islandTopOffsetDp = AppPreferences.getIslandTopOffsetDp(context),
            lockScreenTodoEnabled = AppPreferences.isLockScreenTodoEnabled(context),
            lockScreenChannelReady = LockScreenTodoManager.isChannelReady(context),
            excludeFromRecents = AppPreferences.isExcludeFromRecents(context),
            widgetOpacityPercent = AppPreferences.getWidgetOpacityPercent(context),
            widgetLoveBadgeEnabled = AppPreferences.isWidgetLoveBadgeEnabled(context),
            widgetPinnedCount = widgetCount
        )
    }

    fun verifySettingReturn(
        setting: CheckableSetting,
        newStatus: ColorOsHealthStatus,
        previousWidgetCount: Int
    ): PermissionVerificationFeedback {
        if (setting == CheckableSetting.COLOROS_BACKGROUND) {
            return PermissionVerificationFeedback(
                setting = setting,
                succeeded = newStatus.colorOsBackgroundConfirmed,
                requiresManualConfirm = true,
                message = "ColorOS 耗电管理与自启动开关无法直接读取，请确认是否已开启「允许完全后台行为」？"
            )
        }
        if (setting == CheckableSetting.PIN_WIDGET) {
            val added = newStatus.widgetPinnedCount > previousWidgetCount || newStatus.widgetPinnedCount > 0
            return PermissionVerificationFeedback(
                setting = setting,
                succeeded = added,
                message = if (added) {
                    "桌面小组件已添加成功（当前共 ${newStatus.widgetPinnedCount} 个）"
                } else {
                    "暂未检测到新添加的小组件，可在桌面空白处双指捏合 → 卡片/插件 添加「轻记 · 专属待办卡片」"
                }
            )
        }

        val ok = newStatus.isSettingGranted(setting)
        return PermissionVerificationFeedback(
            setting = setting,
            succeeded = ok,
            message = if (ok) {
                "「${setting.displayName}」已验证开启"
            } else {
                "暂未检测到「${setting.displayName}」开启，${setting.retryHint}"
            }
        )
    }

    fun openSetting(context: Context, setting: CheckableSetting) {
        when (setting) {
            CheckableSetting.NOTIFICATIONS -> openNotificationSettings(context)
            CheckableSetting.EXACT_ALARM -> openExactAlarmSettings(context)
            CheckableSetting.BATTERY_OPTIMIZATION -> openBatteryOptimizationSettings(context)
            CheckableSetting.OVERLAY -> openOverlayPermissionSettings(context)
            CheckableSetting.ACCESSIBILITY_ISLAND -> openAccessibilitySettings(context)
            CheckableSetting.COLOROS_BACKGROUND -> openColorOsBackgroundSettings(context)
            CheckableSetting.INSTALL_PACKAGES -> openUnknownAppSourcesSettings(context)
            CheckableSetting.PIN_WIDGET -> requestPinTodoWidget(context)
        }
    }

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        if (startSafely(context, intent)) return
        openAppDetailsSettings(context)
    }

    fun openAccessibilitySettings(context: Context) {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafely(context, intent)) return
        openAppDetailsSettings(context)
    }

    fun openNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafely(context, intent)) return
        openAppDetailsSettings(context)
    }

    /** 跳转 ColorOS 锁屏通知通道设置，失败自动降级至通知管理或应用详情 */
    fun openLockScreenChannelSettings(context: Context) {
        LockScreenTodoManager.ensureChannel(context)
        val channelIntent = Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            putExtra(Settings.EXTRA_CHANNEL_ID, LockScreenTodoManager.CHANNEL_ID)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafely(context, channelIntent)) return
        openNotificationSettings(context)
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (startSafely(context, intent)) return
        }
        openAppDetailsSettings(context)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafely(context, direct)) return

        val listIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startSafely(context, listIntent)) return
        openAppDetailsSettings(context)
    }

    /** 跳转 OPPO / ColorOS 耗电管理或自启动管理，全链路 try-catch 降级到应用详情页 */
    fun openColorOsBackgroundSettings(context: Context) {
        val candidates = listOf(
            ComponentName(
                "com.oplus.battery",
                "com.oplus.powermanager.fuelgaue.PowerUsageModelActivity"
            ),
            ComponentName(
                "com.coloros.safecenter",
                "com.coloros.safecenter.permission.startup.StartupAppListActivity"
            ),
            ComponentName(
                "com.coloros.safecenter",
                "com.coloros.safecenter.startupapp.StartupAppListActivity"
            ),
            ComponentName(
                "com.coloros.oppoguardelf",
                "com.coloros.powermanager.fuelgaue.PowerUsageModelActivity"
            )
        )
        for (cn in candidates) {
            val intent = Intent().apply {
                component = cn
                putExtra("package_name", context.packageName)
                putExtra("packageName", context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (startSafely(context, intent)) return
        }
        openAppDetailsSettings(context)
    }

    fun openUnknownAppSourcesSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        if (startSafely(context, intent)) return
        openAppDetailsSettings(context)
    }

    fun openAppDetailsSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        startSafely(context, intent)
    }

    fun applyExcludeFromRecents(context: Context, exclude: Boolean) {
        try {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            am.appTasks?.forEach { task ->
                task.setExcludeFromRecents(exclude)
            }
        } catch (_: Exception) {
        }
    }

    fun requestPinTodoWidget(context: Context): Boolean {
        return try {
            val awm = AppWidgetManager.getInstance(context)
            if (!awm.isRequestPinAppWidgetSupported) return false
            val provider = ComponentName(context, TodoWidgetReceiver::class.java)
            awm.requestPinAppWidget(provider, null, null)
        } catch (_: Exception) {
            false
        }
    }

    private fun startSafely(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
