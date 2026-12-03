package com.qingji.todo.love

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.Period
import java.time.ZoneId
import java.time.temporal.ChronoUnit

enum class SpecialOccasion {
    NONE,
    MONTHLY_ANNIVERSARY,
    YEARLY_ANNIVERSARY,
    BIRTHDAY
}

enum class SplashLaunchMode {
    NONE,
    FIRST_TIME,
    DAILY
}

data class NextMilestone(
    val label: String,
    val targetDate: LocalDate,
    val daysRemaining: Long
)

data class LoveStats(
    val startDate: LocalDate,
    val today: LocalDate,
    val daysTogether: Long,
    val years: Int,
    val months: Int,
    val days: Int,
    val hoursTogether: Long,
    val nextMilestone: NextMilestone,
    val nextBirthdayDate: LocalDate?,
    val daysUntilBirthday: Long?,
    val specialOccasion: SpecialOccasion,
    val anniversaryYears: Int
) {
    val exactDurationText: String
        get() = buildString {
            if (years > 0) append("${years}年")
            if (months > 0 || years > 0) append("${months}个月")
            append("${days}天")
        }
}

object LoveStatsCalculator {

    /**
     * 计算恋爱纪念日完整数据（严格按本地时区，起始日 2023-11-18 当天记为第 1 天）
     */
    fun calculate(
        today: LocalDate = LocalDate.now(ZoneId.systemDefault()),
        nowTime: LocalDateTime = LocalDateTime.now(ZoneId.systemDefault()),
        startDate: LocalDate = LoveConfig.LOVE_START_DATE
    ): LoveStats {
        val rawDays = ChronoUnit.DAYS.between(startDate, today)
        val daysTogether = if (rawDays >= 0) rawDays + 1 else 1L

        val effectiveDate = if (today.isBefore(startDate)) startDate else today
        val period = Period.between(startDate, effectiveDate)

        val startDateTime = startDate.atStartOfDay()
        val effectiveDateTime = if (nowTime.toLocalDate() == today) {
            nowTime
        } else {
            today.atStartOfDay()
        }
        val hoursTogether = maxOf(
            (daysTogether - 1) * 24L,
            ChronoUnit.HOURS.between(startDateTime, effectiveDateTime)
        ).coerceAtLeast(0L)

        // 1. 下一个整百天纪念日（例如当前 1112 天 -> 下一个 1200 天）
        val nextHundredTarget = ((daysTogether / 100L) + 1L) * 100L
        val nextHundredDate = startDate.plusDays(nextHundredTarget - 1L)
        val daysToHundred = ChronoUnit.DAYS.between(today, nextHundredDate).coerceAtLeast(0L)
        val hundredMilestone = NextMilestone(
            label = "相恋第 $nextHundredTarget 天",
            targetDate = nextHundredDate,
            daysRemaining = daysToHundred
        )

        // 2. 下一个 11 月 18 日周年纪念日（若今天正好是周年日，则计算明年的周年日作为下一个倒计时）
        var nextAnnivYear = today.year
        var nextAnnivDate = LocalDate.of(nextAnnivYear, startDate.month, startDate.dayOfMonth)
        if (!nextAnnivDate.isAfter(today)) {
            nextAnnivYear += 1
            nextAnnivDate = LocalDate.of(nextAnnivYear, startDate.month, startDate.dayOfMonth)
        }
        val nextAnnivCount = (nextAnnivYear - startDate.year).coerceAtLeast(1)
        val daysToAnniv = ChronoUnit.DAYS.between(today, nextAnnivDate).coerceAtLeast(0L)
        val annivMilestone = NextMilestone(
            label = "第 $nextAnnivCount 周年纪念日",
            targetDate = nextAnnivDate,
            daysRemaining = daysToAnniv
        )

        // 取距离更近的一个重要纪念日作为主倒计时
        val nextMilestone = if (annivMilestone.daysRemaining <= hundredMilestone.daysRemaining) {
            annivMilestone
        } else {
            hundredMilestone
        }

        // 3. 生日判断与下一个生日倒计时（支持中国农历腊月二十或公历）
        val isBirthdayToday = isBirthday(today)
        val nextBirthdayDate = calculateNextBirthday(today)
        val daysUntilBirthday = nextBirthdayDate?.let {
            ChronoUnit.DAYS.between(today, it).coerceAtLeast(0L)
        }

        // 4. 特殊日期判定（优先级：生日 > 周年日 > 每月 18 日）
        val isYearlyAnniv = today.month == startDate.month &&
            today.dayOfMonth == startDate.dayOfMonth &&
            today.year > startDate.year
        val isMonthlyAnniv = today.dayOfMonth == startDate.dayOfMonth &&
            !today.isBefore(startDate) &&
            !isYearlyAnniv

        val occasion = when {
            isBirthdayToday -> SpecialOccasion.BIRTHDAY
            isYearlyAnniv -> SpecialOccasion.YEARLY_ANNIVERSARY
            isMonthlyAnniv -> SpecialOccasion.MONTHLY_ANNIVERSARY
            else -> SpecialOccasion.NONE
        }

        val anniversaryYears = if (today.year > startDate.year) {
            today.year - startDate.year
        } else {
            0
        }

        return LoveStats(
            startDate = startDate,
            today = today,
            daysTogether = daysTogether,
            years = period.years.coerceAtLeast(0),
            months = period.months.coerceAtLeast(0),
            days = period.days.coerceAtLeast(0),
            hoursTogether = hoursTogether,
            nextMilestone = nextMilestone,
            nextBirthdayDate = nextBirthdayDate,
            daysUntilBirthday = daysUntilBirthday,
            specialOccasion = occasion,
            anniversaryYears = anniversaryYears
        )
    }

    fun isBirthday(
        date: LocalDate,
        isLunar: Boolean = LoveConfig.BIRTHDAY_IS_LUNAR,
        month: Int = LoveConfig.BIRTHDAY_MONTH,
        day: Int = LoveConfig.BIRTHDAY_DAY
    ): Boolean {
        return if (isLunar) {
            ChineseLunarCalendar.isLunarMatch(date, month, day)
        } else {
            date.monthValue == month && date.dayOfMonth == day
        }
    }

    fun calculateNextBirthday(
        fromDate: LocalDate,
        isLunar: Boolean = LoveConfig.BIRTHDAY_IS_LUNAR,
        month: Int = LoveConfig.BIRTHDAY_MONTH,
        day: Int = LoveConfig.BIRTHDAY_DAY
    ): LocalDate? {
        return if (isLunar) {
            ChineseLunarCalendar.nextLunarOccurrence(fromDate, month, day)
        } else {
            var candidate = LocalDate.of(fromDate.year, month, day)
            if (candidate.isBefore(fromDate)) {
                candidate = LocalDate.of(fromDate.year + 1, month, day)
            }
            candidate
        }
    }

    /** 决定本次启动 MainActivity 应展示哪种开屏模式 */
    fun decideSplashMode(
        hasSeenFirstWelcome: Boolean,
        splashEnabled: Boolean,
        skipForDirectAction: Boolean
    ): SplashLaunchMode {
        if (skipForDirectAction) return SplashLaunchMode.NONE
        if (!hasSeenFirstWelcome) return SplashLaunchMode.FIRST_TIME
        return if (splashEnabled) SplashLaunchMode.DAILY else SplashLaunchMode.NONE
    }

    /** 判断今天是否应该弹出一次特殊日期祝福卡片（当天仅自动弹出一次） */
    fun shouldShowSpecialDayPopup(
        occasion: SpecialOccasion,
        today: LocalDate,
        lastShownIsoDate: String
    ): Boolean {
        if (occasion == SpecialOccasion.NONE) return false
        return lastShownIsoDate != today.toString()
    }
}
