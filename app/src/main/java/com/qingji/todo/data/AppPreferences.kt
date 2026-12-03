package com.qingji.todo.data

import android.content.Context
import android.content.SharedPreferences

/**
 * 本地偏好设置（专属皮肤、开屏欢迎页、纪念日小组件、锁屏待办、ColorOS 后台确认、独立 OTA 隔离）
 */
object AppPreferences {
    private const val PREFS_NAME = "qingji_love_prefs"

    private const val KEY_LOCK_SCREEN_TODO_ENABLED = "lock_screen_todo_enabled"
    private const val KEY_EXCLUDE_FROM_RECENTS = "exclude_from_recents"
    private const val KEY_DYNAMIC_ISLAND_ENABLED = "dynamic_island_enabled"
    private const val KEY_DYNAMIC_ISLAND_PRE_ALERT = "dynamic_island_pre_alert"
    private const val KEY_ISLAND_TOP_OFFSET_DP = "island_top_offset_dp"
    private const val KEY_WIDGET_OPACITY_PERCENT = "widget_opacity_percent"
    private const val KEY_WIDGET_CATEGORY_FILTER = "widget_category_filter"
    private const val KEY_WIDGET_LOVE_BADGE_ENABLED = "widget_love_badge_enabled"
    private const val KEY_COLOROS_BG_CONFIRMED = "coloros_bg_confirmed"

    // 专属皮肤与开屏/彩蛋状态
    private const val KEY_SELECTED_SKIN_ID = "selected_skin_id"
    private const val KEY_HAS_SEEN_FIRST_WELCOME = "has_seen_first_welcome"
    private const val KEY_SPLASH_ENABLED = "splash_enabled"
    private const val KEY_LAST_SPECIAL_DAY_SHOWN = "last_special_day_shown"

    // 专属版固定高速 OTA 更新源（独立仓库 sssjhn-998/qingji-todo-love，永不与 vivo 主线冲突，无需手动填写）
    private const val KEY_OTA_AUTO_PUSH = "ota_auto_push"
    private const val KEY_OTA_LAST_NOTIFIED_VERSION = "ota_last_notified_version"
    const val DEFAULT_OTA_FEED_URL = "https://sssjhn-998.github.io/qingji-todo-love/version.json"
    const val DEFAULT_SKIN_ID = "sakura_cream"

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // --- 皮肤系统 ---

    fun getSelectedSkinId(context: Context): String =
        getSelectedSkinId(prefs(context))

    fun getSelectedSkinId(prefs: SharedPreferences): String =
        prefs.getString(KEY_SELECTED_SKIN_ID, DEFAULT_SKIN_ID)?.takeIf { it.isNotBlank() } ?: DEFAULT_SKIN_ID

    fun setSelectedSkinId(context: Context, skinId: String) =
        setSelectedSkinId(prefs(context), skinId)

    fun setSelectedSkinId(prefs: SharedPreferences, skinId: String) {
        prefs.edit().putString(KEY_SELECTED_SKIN_ID, skinId).apply()
    }

    // --- 开屏欢迎页与特殊日期彩蛋 ---

    fun hasSeenFirstWelcome(context: Context): Boolean =
        hasSeenFirstWelcome(prefs(context))

    fun hasSeenFirstWelcome(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(KEY_HAS_SEEN_FIRST_WELCOME, false)

    fun setHasSeenFirstWelcome(context: Context, seen: Boolean) =
        setHasSeenFirstWelcome(prefs(context), seen)

    fun setHasSeenFirstWelcome(prefs: SharedPreferences, seen: Boolean) {
        prefs.edit().putBoolean(KEY_HAS_SEEN_FIRST_WELCOME, seen).apply()
    }

    fun isSplashEnabled(context: Context): Boolean =
        isSplashEnabled(prefs(context))

    fun isSplashEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(KEY_SPLASH_ENABLED, true)

    fun setSplashEnabled(context: Context, enabled: Boolean) =
        setSplashEnabled(prefs(context), enabled)

    fun setSplashEnabled(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SPLASH_ENABLED, enabled).apply()
    }

    fun getLastSpecialDayShownDate(context: Context): String =
        getLastSpecialDayShownDate(prefs(context))

    fun getLastSpecialDayShownDate(prefs: SharedPreferences): String =
        prefs.getString(KEY_LAST_SPECIAL_DAY_SHOWN, "").orEmpty()

    fun setLastSpecialDayShownDate(context: Context, isoDate: String) =
        setLastSpecialDayShownDate(prefs(context), isoDate)

    fun setLastSpecialDayShownDate(prefs: SharedPreferences, isoDate: String) {
        prefs.edit().putString(KEY_LAST_SPECIAL_DAY_SHOWN, isoDate).apply()
    }

    // --- 灵动岛（可选功能，专属版默认关闭，不打扰 OPPO 用户） ---

    fun isDynamicIslandEnabled(context: Context): Boolean =
        isDynamicIslandEnabled(prefs(context))

    fun isDynamicIslandEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(KEY_DYNAMIC_ISLAND_ENABLED, false)

    fun setDynamicIslandEnabled(context: Context, enabled: Boolean) =
        setDynamicIslandEnabled(prefs(context), enabled)

    fun setDynamicIslandEnabled(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_ISLAND_ENABLED, enabled).apply()
    }

    fun isDynamicIslandPreAlertEnabled(context: Context): Boolean =
        isDynamicIslandPreAlertEnabled(prefs(context))

    fun isDynamicIslandPreAlertEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(KEY_DYNAMIC_ISLAND_PRE_ALERT, false)

    fun setDynamicIslandPreAlertEnabled(context: Context, enabled: Boolean) =
        setDynamicIslandPreAlertEnabled(prefs(context), enabled)

    fun setDynamicIslandPreAlertEnabled(prefs: SharedPreferences, enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_ISLAND_PRE_ALERT, enabled).apply()
    }

    fun getIslandTopOffsetDp(context: Context): Int =
        prefs(context).getInt(KEY_ISLAND_TOP_OFFSET_DP, 0).coerceIn(-8, 16)

    fun setIslandTopOffsetDp(context: Context, offsetDp: Int) {
        prefs(context).edit().putInt(KEY_ISLAND_TOP_OFFSET_DP, offsetDp.coerceIn(-8, 16)).apply()
    }

    // --- 锁屏待办与桌面小组件 ---

    fun isLockScreenTodoEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LOCK_SCREEN_TODO_ENABLED, true)

    fun setLockScreenTodoEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_LOCK_SCREEN_TODO_ENABLED, enabled).apply()
    }

    /** 隐藏最近任务卡片（防日常清理后台时误划掉森语轻记导致提醒/锁屏掉线，默认开启） */
    fun isExcludeFromRecents(context: Context): Boolean =
        prefs(context).getBoolean(KEY_EXCLUDE_FROM_RECENTS, true)

    fun setExcludeFromRecents(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_EXCLUDE_FROM_RECENTS, enabled).apply()
    }

    /** 100 = 纯净不透明, 85 = 轻透, 70 = 通透毛玻璃感 */
    fun getWidgetOpacityPercent(context: Context): Int =
        prefs(context).getInt(KEY_WIDGET_OPACITY_PERCENT, 100).coerceIn(65, 100)

    fun setWidgetOpacityPercent(context: Context, percent: Int) {
        prefs(context).edit().putInt(KEY_WIDGET_OPACITY_PERCENT, percent.coerceIn(65, 100)).apply()
    }

    /** "ALL" 或 TodoCategory.name */
    fun getWidgetCategoryFilter(context: Context): String =
        prefs(context).getString(KEY_WIDGET_CATEGORY_FILTER, "ALL") ?: "ALL"

    fun setWidgetCategoryFilter(context: Context, filter: String) {
        prefs(context).edit().putString(KEY_WIDGET_CATEGORY_FILTER, filter).apply()
    }

    fun isWidgetLoveBadgeEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_WIDGET_LOVE_BADGE_ENABLED, true)

    fun setWidgetLoveBadgeEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_WIDGET_LOVE_BADGE_ENABLED, enabled).apply()
    }

    // --- ColorOS 后台权限确认 ---

    fun isColorOsBackgroundConfirmed(context: Context): Boolean =
        prefs(context).getBoolean(KEY_COLOROS_BG_CONFIRMED, false)

    fun setColorOsBackgroundConfirmed(context: Context, confirmed: Boolean) {
        prefs(context).edit().putBoolean(KEY_COLOROS_BG_CONFIRMED, confirmed).apply()
    }

    // --- 专属版固定 OTA 配置（自动检测 + 高速直连，无需填写地址） ---

    fun getOtaFeedUrl(@Suppress("UNUSED_PARAMETER") context: Context): String = DEFAULT_OTA_FEED_URL

    fun getOtaFeedUrl(@Suppress("UNUSED_PARAMETER") prefs: SharedPreferences): String = DEFAULT_OTA_FEED_URL

    fun isOtaAutoPushEnabled(context: Context): Boolean =
        isOtaAutoPushEnabled(prefs(context))

    fun isOtaAutoPushEnabled(prefs: SharedPreferences): Boolean =
        prefs.getBoolean(KEY_OTA_AUTO_PUSH, true)

    fun setOtaAutoPushEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_OTA_AUTO_PUSH, enabled).apply()
    }

    fun getLastNotifiedOtaVersion(context: Context): Int =
        prefs(context).getInt(KEY_OTA_LAST_NOTIFIED_VERSION, 0)

    fun setLastNotifiedOtaVersion(context: Context, versionCode: Int) {
        prefs(context).edit().putInt(KEY_OTA_LAST_NOTIFIED_VERSION, versionCode).apply()
    }
}
