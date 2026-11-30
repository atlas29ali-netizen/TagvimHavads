package com.example.domain.usecase

import com.example.domain.model.BirthdayCalculation
import com.example.domain.model.PersianDate
import com.example.utils.PersianCalendarEngine

object BirthdayCalculator {

    /**
     * Computes exact age (years, months, days), birth weekday, next birthday date,
     * remaining days, total days lived, and progress through the current birthday year.
     *
     * Leap birthday handling: if born on 30 Esfand and a target year is non-leap,
     * the observed birthday in that non-leap year is 29 Esfand.
     */
    fun calculate(birthDate: PersianDate, today: PersianDate): BirthdayCalculation {
        require(PersianCalendarEngine.isValidPersianDate(birthDate.year, birthDate.month, birthDate.day)) {
            "تاریخ تولد نامعتبر است."
        }
        val birthJdn = PersianCalendarEngine.persianToJdn(birthDate)
        val todayJdn = PersianCalendarEngine.persianToJdn(today)
        require(birthJdn <= todayJdn) {
            "تاریخ تولد نمی‌تواند در آینده باشد."
        }

        val totalDaysLived = todayJdn - birthJdn
        val birthWeekdayName = PersianCalendarEngine.weekdayNameFromJdn(birthJdn)

        // Exact age in Persian years, months, days
        var years = today.year - birthDate.year
        var months = today.month - birthDate.month
        var days = today.day - birthDate.day

        if (days < 0) {
            val prevMonthYear = if (today.month == 1) today.year - 1 else today.year
            val prevMonth = if (today.month == 1) 12 else today.month - 1
            val prevMonthDays = PersianCalendarEngine.persianMonthLength(prevMonthYear, prevMonth)
            days += prevMonthDays
            months -= 1
        }
        if (months < 0) {
            months += 12
            years -= 1
        }

        // Birthday in current Persian year (observing 29 Esfand when 30 Esfand falls in non-leap year)
        val currentYearBirthday = resolveBirthdayInYear(birthDate, today.year)
        val currentYearBirthdayJdn = PersianCalendarEngine.persianToJdn(currentYearBirthday)

        val isBirthdayToday = currentYearBirthday == today

        val (lastBirthdayJdn, nextBirthday, adjustedFromLeapDay) = when {
            isBirthdayToday -> {
                val next = resolveBirthdayInYear(birthDate, today.year + 1)
                Triple(currentYearBirthdayJdn, currentYearBirthday, birthDate.month == 12 && birthDate.day == 30 && !PersianCalendarEngine.isPersianLeapYear(today.year))
            }
            todayJdn < currentYearBirthdayJdn -> {
                val prev = resolveBirthdayInYear(birthDate, today.year - 1)
                val prevJdn = PersianCalendarEngine.persianToJdn(prev)
                val adjusted = birthDate.month == 12 && birthDate.day == 30 && !PersianCalendarEngine.isPersianLeapYear(today.year)
                Triple(prevJdn, currentYearBirthday, adjusted)
            }
            else -> {
                val next = resolveBirthdayInYear(birthDate, today.year + 1)
                val adjusted = birthDate.month == 12 && birthDate.day == 30 && !PersianCalendarEngine.isPersianLeapYear(today.year + 1)
                Triple(currentYearBirthdayJdn, next, adjusted)
            }
        }

        val daysUntilNext = if (isBirthdayToday) {
            0
        } else {
            (PersianCalendarEngine.persianToJdn(nextBirthday) - todayJdn).toInt()
        }

        val yearProgressFraction = if (isBirthdayToday) {
            1f
        } else {
            val nextJdn = PersianCalendarEngine.persianToJdn(nextBirthday)
            val span = (nextJdn - lastBirthdayJdn).coerceAtLeast(1L).toFloat()
            ((todayJdn - lastBirthdayJdn).toFloat() / span).coerceIn(0f, 1f)
        }

        return BirthdayCalculation(
            ageYears = years,
            ageMonths = months,
            ageDays = days,
            birthWeekdayName = birthWeekdayName,
            nextBirthday = nextBirthday,
            daysUntilNextBirthday = daysUntilNext,
            totalDaysLived = totalDaysLived,
            yearProgressFraction = yearProgressFraction,
            isBirthdayToday = isBirthdayToday,
            adjustedFromLeapDay = adjustedFromLeapDay
        )
    }

    fun resolveBirthdayInYear(birthDate: PersianDate, targetYear: Int): PersianDate {
        val maxDay = PersianCalendarEngine.persianMonthLength(targetYear, birthDate.month)
        return PersianDate(
            year = targetYear,
            month = birthDate.month,
            day = birthDate.day.coerceAtMost(maxDay)
        )
    }
}
