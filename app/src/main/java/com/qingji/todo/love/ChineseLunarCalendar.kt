package com.qingji.todo.love

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 轻量纯 Kotlin 中国农历转换器（1900 - 2100），用于精确识别「农历腊月二十」生日与生日倒计时。
 * 不依赖 Android ICU，保证在 Android 13 真机与 JVM 单元测试中行为 100% 一致。
 */
data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false
)

object ChineseLunarCalendar {

    private val BASE_SOLAR_DATE: LocalDate = LocalDate.of(1900, 1, 31)
    private const val MIN_YEAR = 1900
    private const val MAX_YEAR = 2100

    /**
     * 1900 - 2100 农历压缩数据表（每项 20 位）：
     * - 低 4 位 (0x0000F)：闰月月份（0 表示无闰月）
     * - 第 17 位 (0x10000)：闰月是否为大月（1=30天，0=29天）
     * - 第 5..16 位 (0x08000..0x00010)：正月至腊月大小月标记（1=30天，0=29天）
     */
    private val LUNAR_INFO = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2, // 1900-1909
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977, // 1910-1919
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970, // 1920-1929
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950, // 1930-1939
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557, // 1940-1949
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0, // 1950-1959
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0, // 1960-1969
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6, // 1970-1979
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570, // 1980-1989
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0, // 1990-1999
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5, // 2000-2009
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930, // 2010-2019
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530, // 2020-2029
        0x05aa0, 0x076a3, 0x096d0, 0x04afb, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45, // 2030-2039
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0, // 2040-2049
        0x14b63, 0x09370, 0x049f8, 0x04970, 0x064b0, 0x168a6, 0x0ea50, 0x06b20, 0x1a6c4, 0x0aae0, // 2050-2059
        0x0a2e0, 0x0d2e3, 0x0c960, 0x0d557, 0x0d4a0, 0x0da50, 0x05d55, 0x056a0, 0x0a6d0, 0x055d4, // 2060-2069
        0x052d0, 0x0a9b8, 0x0a950, 0x0b4a0, 0x0b6a6, 0x0ad50, 0x055a0, 0x0aba4, 0x0a5b0, 0x052b0, // 2070-2079
        0x0b273, 0x06930, 0x07337, 0x06aa0, 0x0ad50, 0x14b55, 0x04b60, 0x0a570, 0x054e4, 0x0d160, // 2080-2089
        0x0e968, 0x0d520, 0x0daa0, 0x16aa6, 0x056d0, 0x04ae0, 0x0a9d4, 0x0a2d0, 0x0d150, 0x0f252, // 2090-2099
        0x0d520 // 2100
    )

    private fun leapMonth(year: Int): Int = LUNAR_INFO[year - MIN_YEAR] and 0xF

    private fun leapDays(year: Int): Int {
        if (leapMonth(year) == 0) return 0
        return if ((LUNAR_INFO[year - MIN_YEAR] and 0x10000) != 0) 30 else 29
    }

    private fun monthDays(year: Int, month: Int): Int {
        return if ((LUNAR_INFO[year - MIN_YEAR] and (0x10000 shr month)) != 0) 30 else 29
    }

    private fun yearDays(year: Int): Int {
        var sum = 348
        var mask = 0x8000
        while (mask > 0x8) {
            if ((LUNAR_INFO[year - MIN_YEAR] and mask) != 0) sum += 1
            mask = mask shr 1
        }
        return sum + leapDays(year)
    }

    /** 将公历日期转换为农历日期 */
    fun toLunar(solarDate: LocalDate): LunarDate? {
        if (solarDate.isBefore(BASE_SOLAR_DATE) || solarDate.year > MAX_YEAR) return null
        var offset = ChronoUnit.DAYS.between(BASE_SOLAR_DATE, solarDate).toInt()

        var lunarYear = MIN_YEAR
        while (lunarYear <= MAX_YEAR && offset > 0) {
            val daysInYear = yearDays(lunarYear)
            if (offset < daysInYear) break
            offset -= daysInYear
            lunarYear++
        }
        if (lunarYear > MAX_YEAR) return null

        val leap = leapMonth(lunarYear)
        var isLeap = false
        var lunarMonth = 1

        while (lunarMonth <= 12) {
            val daysInMonth = if (isLeap) leapDays(lunarYear) else monthDays(lunarYear, lunarMonth)
            if (offset < daysInMonth) break
            offset -= daysInMonth

            if (leap > 0 && lunarMonth == leap && !isLeap) {
                isLeap = true
            } else {
                if (isLeap) isLeap = false
                lunarMonth++
            }
        }

        val lunarDay = offset + 1
        return LunarDate(lunarYear, lunarMonth, lunarDay, isLeap)
    }

    /** 将指定农历年份的某月某日（非闰月）转换为公历日期 */
    fun toSolar(lunarYear: Int, lunarMonth: Int, lunarDay: Int): LocalDate? {
        if (lunarYear !in MIN_YEAR..MAX_YEAR || lunarMonth !in 1..12 || lunarDay !in 1..30) return null
        var offset = 0L
        for (y in MIN_YEAR until lunarYear) {
            offset += yearDays(y)
        }
        val leap = leapMonth(lunarYear)
        for (m in 1 until lunarMonth) {
            offset += monthDays(lunarYear, m)
            if (leap == m) {
                offset += leapDays(lunarYear)
            }
        }
        val maxDay = monthDays(lunarYear, lunarMonth)
        val clampedDay = lunarDay.coerceAtMost(maxDay)
        offset += (clampedDay - 1)
        return BASE_SOLAR_DATE.plusDays(offset)
    }

    /** 判断某天是否是目标农历月日（不含闰月重复触发） */
    fun isLunarMatch(solarDate: LocalDate, targetMonth: Int, targetDay: Int): Boolean {
        val lunar = toLunar(solarDate) ?: return false
        if (lunar.isLeapMonth) return false
        if (lunar.month != targetMonth) return false
        val maxDay = monthDays(lunar.year, targetMonth)
        val effectiveDay = targetDay.coerceAtMost(maxDay)
        return lunar.day == effectiveDay
    }

    /** 计算从 fromDate 起（含当天）最近的下一个目标农历日期对应的公历日期 */
    fun nextLunarOccurrence(fromDate: LocalDate, targetMonth: Int, targetDay: Int): LocalDate? {
        val currentLunar = toLunar(fromDate) ?: return null
        for (y in (currentLunar.year - 1)..(currentLunar.year + 2)) {
            if (y !in MIN_YEAR..MAX_YEAR) continue
            val candidate = toSolar(y, targetMonth, targetDay) ?: continue
            if (!candidate.isBefore(fromDate)) {
                return candidate
            }
        }
        return null
    }
}
