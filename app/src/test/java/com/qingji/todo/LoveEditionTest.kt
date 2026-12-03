package com.qingji.todo

import android.content.SharedPreferences
import com.qingji.todo.data.AppPreferences
import com.qingji.todo.data.RepeatRule
import com.qingji.todo.island.IslandGestureClassifier
import com.qingji.todo.island.IslandGestureResult
import com.qingji.todo.island.IslandPlacementCalculator
import com.qingji.todo.love.ChineseLunarCalendar
import com.qingji.todo.love.LoveConfig
import com.qingji.todo.love.LoveStatsCalculator
import com.qingji.todo.love.SpecialOccasion
import com.qingji.todo.love.SplashLaunchMode
import com.qingji.todo.ota.OtaUpdateManager
import com.qingji.todo.ui.theme.LoveSkin
import com.qingji.todo.util.NaturalLanguageTodoParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class LoveEditionTest {

    @Test
    fun anniversaryDayOneAndExactDurationAreAccurate() {
        // 2023-11-18 当天记为第 1 天
        val dayOne = LoveStatsCalculator.calculate(
            today = LocalDate.of(2023, 11, 18),
            nowTime = LocalDateTime.of(2023, 11, 18, 12, 0)
        )
        assertEquals(1L, dayOne.daysTogether)
        assertEquals(0, dayOne.years)
        assertEquals(0, dayOne.months)
        assertEquals(0, dayOne.days)

        // 2024-11-18（闰年，隔 366 天 -> 第 367 天，相恋 1 周年）
        val firstYear = LoveStatsCalculator.calculate(
            today = LocalDate.of(2024, 11, 18),
            nowTime = LocalDateTime.of(2024, 11, 18, 9, 0)
        )
        assertEquals(367L, firstYear.daysTogether)
        assertEquals(1, firstYear.years)
        assertEquals(0, firstYear.months)
        assertEquals(0, firstYear.days)
        assertEquals(SpecialOccasion.YEARLY_ANNIVERSARY, firstYear.specialOccasion)
        assertEquals(1, firstYear.anniversaryYears)

        // 2026-12-03 精确计算与下一个纪念日倒计时
        val sampleDay = LoveStatsCalculator.calculate(
            today = LocalDate.of(2026, 12, 3),
            nowTime = LocalDateTime.of(2026, 12, 3, 17, 0)
        )
        // 2023-11-18 -> 2026-11-18 = 366 + 365 + 365 = 1096; +15天 = 1111; +1 = 第 1112 天
        assertEquals(1112L, sampleDay.daysTogether)
        assertEquals(3, sampleDay.years)
        assertEquals(0, sampleDay.months)
        assertEquals(15, sampleDay.days)
        assertEquals("3年0个月15天", sampleDay.exactDurationText)
        assertEquals(SpecialOccasion.NONE, sampleDay.specialOccasion)
        // 下一个整百天为第 1200 天（距 1112 天还有 88 天），早于 4 周年（350 天）
        assertEquals("相恋第 1200 天", sampleDay.nextMilestone.label)
        assertEquals(88L, sampleDay.nextMilestone.daysRemaining)
    }

    @Test
    fun monthlyAndYearlyAnniversaryOccasionsTriggerCorrectly() {
        val monthly = LoveStatsCalculator.calculate(today = LocalDate.of(2026, 12, 18))
        assertEquals(SpecialOccasion.MONTHLY_ANNIVERSARY, monthly.specialOccasion)

        val yearly = LoveStatsCalculator.calculate(today = LocalDate.of(2026, 11, 18))
        assertEquals(SpecialOccasion.YEARLY_ANNIVERSARY, yearly.specialOccasion)
        assertEquals(3, yearly.anniversaryYears)
    }

    @Test
    fun chineseLunarCalendarAndBirthdayMatchAccurately() {
        // 校验近年春节（正月初一）公历日期
        assertEquals(LocalDate.of(2024, 2, 10), ChineseLunarCalendar.toSolar(2024, 1, 1))
        assertEquals(LocalDate.of(2025, 1, 29), ChineseLunarCalendar.toSolar(2025, 1, 1))
        assertEquals(LocalDate.of(2026, 2, 17), ChineseLunarCalendar.toSolar(2026, 1, 1))
        assertEquals(LocalDate.of(2027, 2, 6), ChineseLunarCalendar.toSolar(2027, 1, 1))

        // 校验女朋友农历生日（腊月二十）：2025-01-19 / 2026-02-07 / 2027-01-27
        assertTrue(LoveStatsCalculator.isBirthday(LocalDate.of(2025, 1, 19)))
        assertTrue(LoveStatsCalculator.isBirthday(LocalDate.of(2026, 2, 7)))
        assertTrue(LoveStatsCalculator.isBirthday(LocalDate.of(2027, 1, 27)))
        assertFalse(LoveStatsCalculator.isBirthday(LocalDate.of(2027, 1, 28)))

        val onBirthday = LoveStatsCalculator.calculate(today = LocalDate.of(2027, 1, 27))
        assertEquals(SpecialOccasion.BIRTHDAY, onBirthday.specialOccasion)
        assertEquals(0L, onBirthday.daysUntilBirthday)

        val beforeBirthday = LoveStatsCalculator.calculate(today = LocalDate.of(2026, 12, 3))
        assertEquals(LocalDate.of(2027, 1, 27), beforeBirthday.nextBirthdayDate)
        assertEquals(55L, beforeBirthday.daysUntilBirthday)
    }

    @Test
    fun skinPersistenceAndOtaIsolationDefaultsWork() {
        val fakePrefs = InMemorySharedPreferences()

        // 默认皮肤应为樱花奶霜，默认开启专属高速自动检查且锁定独立仓库地址（绝不指向 vivo 主线）
        assertEquals(LoveSkin.SAKURA_CREAM.id, AppPreferences.getSelectedSkinId(fakePrefs))
        assertEquals(LoveSkin.SAKURA_CREAM, LoveSkin.fromId(AppPreferences.getSelectedSkinId(fakePrefs)))
        assertTrue(AppPreferences.isOtaAutoPushEnabled(fakePrefs))
        assertEquals(
            "https://sssjhn-998.github.io/qingji-todo-love/version.json",
            AppPreferences.getOtaFeedUrl(fakePrefs)
        )
        assertEquals(
            "sssjhn-998" to "qingji-todo-love",
            OtaUpdateManager.extractGithubOwnerRepo(AppPreferences.getOtaFeedUrl(fakePrefs))
        )

        // 切换全部 5 套皮肤均可准确持久化
        LoveSkin.entries.forEach { skin ->
            AppPreferences.setSelectedSkinId(fakePrefs, skin.id)
            assertEquals(skin, LoveSkin.fromId(AppPreferences.getSelectedSkinId(fakePrefs)))
        }

        // 未知皮肤 ID 安全回退到默认樱花奶霜
        assertEquals(LoveSkin.SAKURA_CREAM, LoveSkin.fromId("unknown_skin"))

        // 灵动岛默认关闭（可选项），可自由开关并持久化
        assertFalse(AppPreferences.isDynamicIslandEnabled(fakePrefs))
        assertFalse(AppPreferences.isDynamicIslandPreAlertEnabled(fakePrefs))
        AppPreferences.setDynamicIslandEnabled(fakePrefs, true)
        assertTrue(AppPreferences.isDynamicIslandEnabled(fakePrefs))

        // 校验 v1.5.4 灵动岛位置与手势分类逻辑
        val placement = IslandPlacementCalculator.calculateBelowStatusBar(
            statusBarTopPx = 108,
            cutoutSafeTopPx = 96,
            density = 3f,
            userOffsetDp = 0
        )
        assertTrue(placement.windowTopY > placement.safeTopPx)
        assertEquals(
            IslandGestureResult.SWIPE_UP,
            IslandGestureClassifier.classify(dxPx = 3f, dyPx = -120f, density = 3f, taskCount = 2)
        )
    }

    @Test
    fun splashModeAndSpecialDayPopupTriggerRulesWork() {
        val fakePrefs = InMemorySharedPreferences()

        // 首次打开：进入首次欢迎页
        assertEquals(
            SplashLaunchMode.FIRST_TIME,
            LoveStatsCalculator.decideSplashMode(
                hasSeenFirstWelcome = AppPreferences.hasSeenFirstWelcome(fakePrefs),
                splashEnabled = AppPreferences.isSplashEnabled(fakePrefs),
                skipForDirectAction = false
            )
        )

        // 从小组件快捷编辑进入：直接跳过开屏
        assertEquals(
            SplashLaunchMode.NONE,
            LoveStatsCalculator.decideSplashMode(
                hasSeenFirstWelcome = false,
                splashEnabled = true,
                skipForDirectAction = true
            )
        )

        // 标记看过首次欢迎页后：日常打开进入轻开屏
        AppPreferences.setHasSeenFirstWelcome(fakePrefs, true)
        assertEquals(
            SplashLaunchMode.DAILY,
            LoveStatsCalculator.decideSplashMode(
                hasSeenFirstWelcome = AppPreferences.hasSeenFirstWelcome(fakePrefs),
                splashEnabled = AppPreferences.isSplashEnabled(fakePrefs),
                skipForDirectAction = false
            )
        )

        // 关闭启动欢迎页开关后：直接秒进首页
        AppPreferences.setSplashEnabled(fakePrefs, false)
        assertEquals(
            SplashLaunchMode.NONE,
            LoveStatsCalculator.decideSplashMode(
                hasSeenFirstWelcome = AppPreferences.hasSeenFirstWelcome(fakePrefs),
                splashEnabled = AppPreferences.isSplashEnabled(fakePrefs),
                skipForDirectAction = false
            )
        )

        // 特殊日期弹窗当天只触发一次
        val specialDate = LocalDate.of(2027, 1, 27)
        assertTrue(
            LoveStatsCalculator.shouldShowSpecialDayPopup(
                occasion = SpecialOccasion.BIRTHDAY,
                today = specialDate,
                lastShownIsoDate = AppPreferences.getLastSpecialDayShownDate(fakePrefs)
            )
        )
        AppPreferences.setLastSpecialDayShownDate(fakePrefs, specialDate.toString())
        assertFalse(
            LoveStatsCalculator.shouldShowSpecialDayPopup(
                occasion = SpecialOccasion.BIRTHDAY,
                today = specialDate,
                lastShownIsoDate = AppPreferences.getLastSpecialDayShownDate(fakePrefs)
            )
        )
        // 普通日期永不弹出
        assertFalse(
            LoveStatsCalculator.shouldShowSpecialDayPopup(
                occasion = SpecialOccasion.NONE,
                today = LocalDate.of(2026, 12, 3),
                lastShownIsoDate = ""
            )
        )
    }

    @Test
    fun praiseNotesAndCoreFeaturesStayIntact() {
        assertTrue(LoveConfig.COMPLETION_PRAISE_NOTES.size >= 25)
        assertTrue(OtaUpdateManager.compareSemver("1.5.0", "1.4.6") > 0)
        assertEquals(0, OtaUpdateManager.compareSemver("v1.5.0", "1.5.0"))

        val parsed1 = NaturalLanguageTodoParser.parse("明天下午3点开会")
        assertNotNull(parsed1)
        assertEquals("开会", parsed1!!.cleanedTitle)
        assertEquals(RepeatRule.NONE, parsed1.repeatRule)

        val parsed2 = NaturalLanguageTodoParser.parse("工作日9点打卡")
        assertNotNull(parsed2)
        assertEquals("打卡", parsed2!!.cleanedTitle)
        assertEquals(RepeatRule.WEEKDAYS, parsed2.repeatRule)
    }
}

/** 轻量内存 SharedPreferences 替身，供纯 JVM 单元测试验证持久化读写 */
private class InMemorySharedPreferences : SharedPreferences {
    private val map = mutableMapOf<String, Any?>()

    override fun getAll(): MutableMap<String, *> = map.toMutableMap()
    override fun getString(key: String?, defValue: String?): String? = map[key] as? String ?: defValue
    @Suppress("UNCHECKED_CAST")
    override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? =
        map[key] as? MutableSet<String> ?: defValues
    override fun getInt(key: String?, defValue: Int): Int = map[key] as? Int ?: defValue
    override fun getLong(key: String?, defValue: Long): Long = map[key] as? Long ?: defValue
    override fun getFloat(key: String?, defValue: Float): Float = map[key] as? Float ?: defValue
    override fun getBoolean(key: String?, defValue: Boolean): Boolean = map[key] as? Boolean ?: defValue
    override fun contains(key: String?): Boolean = map.containsKey(key)
    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private val removals = mutableSetOf<String>()
        private var clear = false

        override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
        override fun putStringSet(key: String?, values: MutableSet<String>?) = apply { if (key != null) pending[key] = values }
        override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
        override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
        override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
        override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
        override fun remove(key: String?) = apply { if (key != null) removals.add(key) }
        override fun clear() = apply { clear = true }
        override fun commit(): Boolean {
            apply()
            return true
        }
        override fun apply() {
            if (clear) map.clear()
            removals.forEach { map.remove(it) }
            map.putAll(pending)
        }
    }
}
