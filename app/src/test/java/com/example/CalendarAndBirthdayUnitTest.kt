package com.example

import com.example.data.local.seed.VerifiedHistoricalEventsSeed
import com.example.domain.model.GregorianDate
import com.example.domain.model.PersianDate
import com.example.domain.usecase.BirthdayCalculator
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarAndBirthdayUnitTest {

    @Test
    fun `persian leap years match Iranian astronomical calendar`() {
        val leapYears = listOf(1370, 1375, 1379, 1383, 1387, 1391, 1395, 1399, 1403, 1408)
        val nonLeapYears = listOf(1398, 1400, 1401, 1402, 1404, 1405, 1406, 1407)

        leapYears.forEach { year ->
            assertTrue("Expected $year to be leap", PersianCalendarEngine.isPersianLeapYear(year))
            assertEquals(30, PersianCalendarEngine.persianMonthLength(year, 12))
        }
        nonLeapYears.forEach { year ->
            assertFalse("Expected $year to be non-leap", PersianCalendarEngine.isPersianLeapYear(year))
            assertEquals(29, PersianCalendarEngine.persianMonthLength(year, 12))
        }
    }

    @Test
    fun `gregorian leap years follow 4-100-400 rule`() {
        assertTrue(PersianCalendarEngine.isGregorianLeapYear(2000))
        assertTrue(PersianCalendarEngine.isGregorianLeapYear(2024))
        assertFalse(PersianCalendarEngine.isGregorianLeapYear(1900))
        assertFalse(PersianCalendarEngine.isGregorianLeapYear(2026))
    }

    @Test
    fun `known anchor dates convert accurately between Persian and Gregorian`() {
        assertEquals(
            PersianDate(1405, 9, 9),
            PersianCalendarEngine.gregorianToPersian(GregorianDate(2026, 11, 30))
        )
        assertEquals(
            "دوشنبه",
            PersianCalendarEngine.weekdayName(PersianDate(1405, 9, 9))
        )
        assertEquals(
            GregorianDate(2025, 3, 20),
            PersianCalendarEngine.persianToGregorian(PersianDate(1403, 12, 30))
        )
        assertEquals(
            GregorianDate(2025, 3, 21),
            PersianCalendarEngine.persianToGregorian(PersianDate(1404, 1, 1))
        )
        assertEquals(
            GregorianDate(2026, 3, 21),
            PersianCalendarEngine.persianToGregorian(PersianDate(1405, 1, 1))
        )
        // Historical verified dates cross-check
        assertEquals(PersianDate(1348, 4, 29), PersianCalendarEngine.gregorianToPersian(GregorianDate(1969, 7, 20)))
        assertEquals(PersianDate(1336, 7, 12), PersianCalendarEngine.gregorianToPersian(GregorianDate(1957, 10, 4)))
        assertEquals(PersianDate(1282, 9, 25), PersianCalendarEngine.gregorianToPersian(GregorianDate(1903, 12, 17)))
        assertEquals(PersianDate(1324, 11, 25), PersianCalendarEngine.gregorianToPersian(GregorianDate(1946, 2, 14)))
        assertEquals(PersianDate(1254, 12, 20), PersianCalendarEngine.gregorianToPersian(GregorianDate(1876, 3, 10)))
    }

    @Test
    fun `round-trip conversions hold across multi-year spans`() {
        val startJdn = PersianCalendarEngine.persianToJdn(PersianDate(1395, 1, 1))
        val endJdn = PersianCalendarEngine.persianToJdn(PersianDate(1410, 12, 29))

        for (jdn in startJdn..endJdn) {
            val p = PersianCalendarEngine.jdnToPersian(jdn)
            val g = PersianCalendarEngine.jdnToGregorian(jdn)
            val i = PersianCalendarEngine.jdnToIslamic(jdn)

            assertEquals(jdn, PersianCalendarEngine.persianToJdn(p))
            assertEquals(jdn, PersianCalendarEngine.gregorianToJdn(g))
            assertEquals(jdn, PersianCalendarEngine.islamicToJdn(i))
        }
    }

    @Test
    fun `birthday calculator handles exact birthday, year boundaries, and leap day`() {
        // Exact birthday today
        val sameDay = BirthdayCalculator.calculate(
            birthDate = PersianDate(1375, 9, 9),
            today = PersianDate(1405, 9, 9)
        )
        assertTrue(sameDay.isBirthdayToday)
        assertEquals(30, sameDay.ageYears)
        assertEquals(0, sameDay.ageMonths)
        assertEquals(0, sameDay.ageDays)
        assertEquals(0, sameDay.daysUntilNextBirthday)

        // Year boundary: born 1 Farvardin, today 29 Esfand of non-leap 1404 -> 1 day left
        val yearBoundary = BirthdayCalculator.calculate(
            birthDate = PersianDate(1380, 1, 1),
            today = PersianDate(1404, 12, 29)
        )
        assertEquals(24, yearBoundary.ageYears)
        assertEquals(11, yearBoundary.ageMonths)
        assertEquals(28, yearBoundary.ageDays)
        assertEquals(1, yearBoundary.daysUntilNextBirthday)
        assertEquals(PersianDate(1405, 1, 1), yearBoundary.nextBirthday)

        // Leap day birth (1379/12/30) observed on 1404/12/29 (non-leap)
        val leapObserved = BirthdayCalculator.calculate(
            birthDate = PersianDate(1379, 12, 30),
            today = PersianDate(1404, 12, 29)
        )
        assertTrue(leapObserved.isBirthdayToday)
        assertTrue(leapObserved.adjustedFromLeapDay)
        assertEquals(0, leapObserved.daysUntilNextBirthday)
    }

    @Test
    fun `persian number and text normalization works accurately`() {
        assertEquals("۱۴۰۵/۰۹/۰۹", PersianNumberUtils.toPersianDigits("1405/09/09", true))
        assertEquals("1405", PersianNumberUtils.toLatinDigits("۱۴۰۵"))
        assertEquals(
            PersianNumberUtils.normalizePersianText("کودک و كتاب"),
            PersianNumberUtils.normalizePersianText("كودك و کتاب")
        )
    }

    @Test
    fun `verified historical seed has valid dates and non-empty fields`() {
        assertTrue(VerifiedHistoricalEventsSeed.initialEvents.isNotEmpty())
        VerifiedHistoricalEventsSeed.initialEvents.forEach { ev ->
            assertTrue(ev.persianMonth in 1..12)
            val maxDay = if (ev.persianMonth <= 6) 31 else 30
            assertTrue(ev.persianDay in 1..maxDay)
            assertTrue(ev.title.isNotBlank())
            assertTrue(ev.description.isNotBlank())
            assertTrue(ev.source.isNotBlank())
        }
    }
}
