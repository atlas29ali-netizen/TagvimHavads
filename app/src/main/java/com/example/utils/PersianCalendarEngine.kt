package com.example.utils

import com.example.domain.model.GregorianDate
import com.example.domain.model.IslamicDate
import com.example.domain.model.PersianDate
import java.util.Calendar
import java.util.TimeZone

/**
 * Exact astronomical / algorithmic calendar conversion engine using Julian Day Number (JDN)
 * as the integer pivot between:
 * 1) Iranian Solar Hijri (Jalali) calendar via Kazimierz Borkowski's exact break-year table.
 * 2) Proleptic Gregorian calendar via Fliegel–Van Flandern JDN algorithm.
 * 3) Islamic Hijri calendar via the standard 30-year Kuwaiti / Tabular astronomical algorithm.
 */
object PersianCalendarEngine {

    private val jalaliBreaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    // Standard 30-year Islamic tabular leap years (1-indexed within 30-year cycle)
    private val islamicLeapYearsInCycle = setOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)
    private const val ISLAMIC_EPOCH_JDN = 1948440L // 1 Muharram 1 AH = Friday July 16, 622 CE (Julian)

    val persianMonthNames = listOf(
        "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
    )

    val gregorianMonthNamesPersian = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "ژوئیه", "اوت", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    val islamicMonthNamesPersian = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی", "جمادی‌الاول", "جمادی‌الثانی",
        "رجب", "شعبان", "رمضان", "شوال", "ذیقعده", "ذیحجه"
    )

    // Saturday (شنبه) is index 0 for Persian calendar grid
    val weekdayNamesPersian = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنج‌شنبه", "جمعه"
    )

    val weekdayShortNamesPersian = listOf(
        "ش", "ی", "د", "س", "چ", "پ", "ج"
    )

    private data class JalaliYearInfo(
        val leapOffset: Int,
        val gregorianYear: Int,
        val marchDay: Int
    ) {
        val isLeap: Boolean get() = leapOffset == 0
    }

    private fun computeJalaliYearInfo(jy: Int): JalaliYearInfo {
        require(jy in -61..3177) { "سال شمسی باید بین ۶۱- تا ۳۱۷۷ باشد." }
        val gy = jy + 621
        var leapJ = -14
        var jp = jalaliBreaks[0]
        var jump = 0

        for (i in 1 until jalaliBreaks.size) {
            val jm = jalaliBreaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + ((jump % 33) / 4)
            jp = jm
        }

        var n = jy - jp
        leapJ += (n / 33) * 8 + (((n % 33) + 3) / 4)
        if (jump % 33 == 4 && jump - n == 4) {
            leapJ += 1
        }

        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG

        if (jump - n < 6) {
            n = n - jump + ((jump + 4) / 33) * 33
        }
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) {
            leap = 4
        }
        return JalaliYearInfo(leapOffset = leap, gregorianYear = gy, marchDay = march)
    }

    fun isPersianLeapYear(year: Int): Boolean {
        if (year !in -61..3177) return false
        return computeJalaliYearInfo(year).isLeap
    }

    fun isGregorianLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun isIslamicLeapYear(year: Int): Boolean {
        val cycleYear = ((year - 1) % 30) + 1
        return cycleYear in islamicLeapYearsInCycle
    }

    fun persianMonthLength(year: Int, month: Int): Int {
        return when (month) {
            in 1..6 -> 31
            in 7..11 -> 30
            12 -> if (isPersianLeapYear(year)) 30 else 29
            else -> throw IllegalArgumentException("ماه شمسی نامعتبر: $month")
        }
    }

    fun gregorianMonthLength(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isGregorianLeapYear(year)) 29 else 28
            else -> throw IllegalArgumentException("ماه میلادی نامعتبر: $month")
        }
    }

    fun islamicMonthLength(year: Int, month: Int): Int {
        return when {
            month !in 1..12 -> throw IllegalArgumentException("ماه قمری نامعتبر: $month")
            month % 2 == 1 -> 30
            month == 12 && isIslamicLeapYear(year) -> 30
            else -> 29
        }
    }

    fun isValidPersianDate(year: Int, month: Int, day: Int): Boolean {
        if (year !in 1..3177 || month !in 1..12) return false
        return day in 1..persianMonthLength(year, month)
    }

    fun isValidGregorianDate(year: Int, month: Int, day: Int): Boolean {
        if (year !in 622..3800 || month !in 1..12) return false
        return day in 1..gregorianMonthLength(year, month)
    }

    fun isValidIslamicDate(year: Int, month: Int, day: Int): Boolean {
        if (year !in 1..3000 || month !in 1..12) return false
        return day in 1..islamicMonthLength(year, month)
    }

    fun persianToJdn(date: PersianDate): Long {
        require(isValidPersianDate(date.year, date.month, date.day)) {
            "تاریخ شمسی نامعتبر است: ${date.year}/${date.month}/${date.day}"
        }
        val info = computeJalaliYearInfo(date.year)
        val firstDayOfYearJdn = gregorianToJdn(GregorianDate(info.gregorianYear, 3, info.marchDay))
        val dayOfYearOffset = if (date.month <= 7) {
            (date.month - 1) * 31L + (date.day - 1)
        } else {
            6 * 31L + (date.month - 7) * 30L + (date.day - 1)
        }
        return firstDayOfYearJdn + dayOfYearOffset
    }

    fun jdnToPersian(jdn: Long): PersianDate {
        val gDate = jdnToGregorian(jdn)
        var jy = gDate.year - 621
        val info = computeJalaliYearInfo(jy)
        var jdn1f = gregorianToJdn(GregorianDate(info.gregorianYear, 3, info.marchDay))
        var k = (jdn - jdn1f).toInt()
        if (k < 0) {
            jy -= 1
            val prevInfo = computeJalaliYearInfo(jy)
            jdn1f = gregorianToJdn(GregorianDate(prevInfo.gregorianYear, 3, prevInfo.marchDay))
            k = (jdn - jdn1f).toInt()
        }
        return if (k <= 185) {
            val jm = 1 + k / 31
            val jd = (k % 31) + 1
            PersianDate(jy, jm, jd)
        } else {
            val rem = k - 186
            val jm = 7 + rem / 30
            val jd = (rem % 30) + 1
            PersianDate(jy, jm, jd)
        }
    }

    fun gregorianToJdn(date: GregorianDate): Long {
        require(isValidGregorianDate(date.year, date.month, date.day)) {
            "تاریخ میلادی نامعتبر است: ${date.year}/${date.month}/${date.day}"
        }
        val a = (14 - date.month) / 12
        val y = date.year + 4800 - a
        val m = date.month + 12 * a - 3
        return date.day.toLong() +
            ((153 * m + 2) / 5).toLong() +
            365L * y +
            y / 4 -
            y / 100 +
            y / 400 -
            32045L
    }

    fun jdnToGregorian(jdn: Long): GregorianDate {
        val a = jdn + 32044L
        val b = (4 * a + 3) / 146097L
        val c = a - (146097L * b) / 4
        val d = (4 * c + 3) / 1461L
        val e = c - (1461L * d) / 4
        val m = (5 * e + 2) / 153L

        val day = (e - (153 * m + 2) / 5 + 1).toInt()
        val month = (m + 3 - 12 * (m / 10)).toInt()
        val year = (100 * b + d - 4800 + (m / 10)).toInt()
        return GregorianDate(year, month, day)
    }

    fun islamicToJdn(date: IslamicDate): Long {
        require(isValidIslamicDate(date.year, date.month, date.day)) {
            "تاریخ قمری نامعتبر است: ${date.year}/${date.month}/${date.day}"
        }
        val yearOffset = date.year - 1L
        val monthDays = 29L * (date.month - 1) + (date.month / 2L)
        val leapDays = (3L + 11L * date.year) / 30L
        return date.day.toLong() + monthDays + yearOffset * 354L + leapDays + ISLAMIC_EPOCH_JDN - 1L
    }

    fun jdnToIslamic(jdn: Long): IslamicDate {
        val daysSinceEpoch = jdn - ISLAMIC_EPOCH_JDN
        var year = ((30L * daysSinceEpoch + 10646L) / 10631L).toInt().coerceAtLeast(1)
        while (year > 1 && jdn < islamicToJdn(IslamicDate(year, 1, 1))) {
            year--
        }
        while (jdn >= islamicToJdn(IslamicDate(year + 1, 1, 1))) {
            year++
        }
        val firstOfYear = islamicToJdn(IslamicDate(year, 1, 1))
        var month = (((jdn - firstOfYear) / 29L).toInt() + 1).coerceIn(1, 12)
        while (month < 12 && jdn >= islamicToJdn(IslamicDate(year, month + 1, 1))) {
            month++
        }
        while (month > 1 && jdn < islamicToJdn(IslamicDate(year, month, 1))) {
            month--
        }
        val day = (jdn - islamicToJdn(IslamicDate(year, month, 1)) + 1L).toInt()
        return IslamicDate(year, month, day)
    }

    fun persianToGregorian(date: PersianDate): GregorianDate = jdnToGregorian(persianToJdn(date))
    fun gregorianToPersian(date: GregorianDate): PersianDate = jdnToPersian(gregorianToJdn(date))
    fun persianToIslamic(date: PersianDate): IslamicDate = jdnToIslamic(persianToJdn(date))
    fun islamicToPersian(date: IslamicDate): PersianDate = jdnToPersian(islamicToJdn(date))
    fun gregorianToIslamic(date: GregorianDate): IslamicDate = jdnToIslamic(gregorianToJdn(date))
    fun islamicToGregorian(date: IslamicDate): GregorianDate = jdnToGregorian(islamicToJdn(date))

    /**
     * Returns 0 for Saturday (شنبه) ... 6 for Friday (جمعه).
     * Note: JDN % 7 == 0 is Monday -> Saturday is (JDN + 2) % 7.
     */
    fun weekdayIndexFromJdn(jdn: Long): Int {
        return (((jdn + 2L) % 7L + 7L) % 7L).toInt()
    }

    fun weekdayNameFromJdn(jdn: Long): String = weekdayNamesPersian[weekdayIndexFromJdn(jdn)]
    fun weekdayName(date: PersianDate): String = weekdayNameFromJdn(persianToJdn(date))

    fun todayGregorian(timeZone: TimeZone = TimeZone.getDefault()): GregorianDate {
        val cal = Calendar.getInstance(timeZone)
        return GregorianDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun todayPersian(timeZone: TimeZone = TimeZone.getDefault()): PersianDate {
        return gregorianToPersian(todayGregorian(timeZone))
    }

    fun addPersianMonths(date: PersianDate, deltaMonths: Int): PersianDate {
        val totalMonths = (date.year * 12) + (date.month - 1) + deltaMonths
        val newYear = totalMonths / 12
        val newMonth = (totalMonths % 12) + 1
        val maxDay = persianMonthLength(newYear, newMonth)
        return PersianDate(newYear, newMonth, date.day.coerceAtMost(maxDay))
    }

    fun formatPersianDate(date: PersianDate, usePersianDigits: Boolean = true, includeYear: Boolean = true): String {
        val monthName = persianMonthNames[date.month - 1]
        val dayStr = PersianNumberUtils.formatNumber(date.day, usePersianDigits)
        return if (includeYear) {
            val yearStr = PersianNumberUtils.formatNumber(date.year, usePersianDigits)
            "$dayStr $monthName $yearStr"
        } else {
            "$dayStr $monthName"
        }
    }

    fun formatGregorianDate(date: GregorianDate, usePersianDigits: Boolean = true): String {
        val monthName = gregorianMonthNamesPersian[date.month - 1]
        val dayStr = PersianNumberUtils.formatNumber(date.day, usePersianDigits)
        val yearStr = PersianNumberUtils.formatNumber(date.year, usePersianDigits)
        return "$dayStr $monthName $yearStr"
    }

    fun formatIslamicDate(date: IslamicDate, usePersianDigits: Boolean = true): String {
        val monthName = islamicMonthNamesPersian[date.month - 1]
        val dayStr = PersianNumberUtils.formatNumber(date.day, usePersianDigits)
        val yearStr = PersianNumberUtils.formatNumber(date.year, usePersianDigits)
        return "$dayStr $monthName $yearStr"
    }
}
