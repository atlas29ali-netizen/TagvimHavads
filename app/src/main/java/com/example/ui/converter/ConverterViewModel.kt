package com.example.ui.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.CalendarType
import com.example.domain.model.GregorianDate
import com.example.domain.model.IslamicDate
import com.example.domain.model.PersianDate
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ConverterResult(
    val convertedFormatted: String,
    val secondaryFormatted: String,
    val weekdayName: String
)

data class ConverterUiState(
    val sourceCalendar: CalendarType = CalendarType.PERSIAN,
    val targetCalendar: CalendarType = CalendarType.GREGORIAN,
    val yearText: String = "",
    val month: Int = 1,
    val dayText: String = "",
    val result: ConverterResult? = null,
    val validationError: String? = null,
    val settings: AppSettings = AppSettings()
)

private data class ConverterDraft(
    val sourceCalendar: CalendarType,
    val targetCalendar: CalendarType,
    val yearText: String,
    val month: Int,
    val dayText: String
)

class ConverterViewModel(
    repository: CalendarRepository
) : ViewModel() {

    private val initialToday = PersianCalendarEngine.todayPersian()

    private val draftFlow = MutableStateFlow(
        ConverterDraft(
            sourceCalendar = CalendarType.PERSIAN,
            targetCalendar = CalendarType.GREGORIAN,
            yearText = initialToday.year.toString(),
            month = initialToday.month,
            dayText = initialToday.day.toString()
        )
    )

    val uiState: StateFlow<ConverterUiState> = combine(
        draftFlow,
        repository.settings
    ) { draft, settings ->
        val (result, error) = evaluateConversion(draft, settings.usePersianDigits)
        ConverterUiState(
            sourceCalendar = draft.sourceCalendar,
            targetCalendar = draft.targetCalendar,
            yearText = draft.yearText,
            month = draft.month,
            dayText = draft.dayText,
            result = result,
            validationError = error,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ConverterUiState(
            yearText = initialToday.year.toString(),
            month = initialToday.month,
            dayText = initialToday.day.toString()
        )
    )

    private fun evaluateConversion(
        draft: ConverterDraft,
        usePersianDigits: Boolean
    ): Pair<ConverterResult?, String?> {
        val rawYear = PersianNumberUtils.toLatinDigits(draft.yearText).trim()
        val rawDay = PersianNumberUtils.toLatinDigits(draft.dayText).trim()

        if (rawYear.isEmpty() || rawDay.isEmpty()) {
            return null to "لطفاً سال و روز را وارد کنید."
        }

        val year = rawYear.toIntOrNull()
        val day = rawDay.toIntOrNull()
        val month = draft.month

        if (year == null || day == null) {
            return null to "مقادیر عددی معتبر وارد کنید."
        }

        val jdn: Long = when (draft.sourceCalendar) {
            CalendarType.PERSIAN -> {
                if (year !in 1..3177) return null to "سال شمسی باید بین ۱ تا ۳۱۷۷ باشد."
                if (month !in 1..12) return null to "ماه باید بین ۱ تا ۱۲ باشد."
                val maxDay = PersianCalendarEngine.persianMonthLength(year, month)
                if (day !in 1..maxDay) {
                    val leapNote = if (month == 12 && !PersianCalendarEngine.isPersianLeapYear(year)) {
                        " (سال غیرکبیسه ۲۹ روزه است)"
                    } else ""
                    return null to "روز نامعتبر برای ${PersianCalendarEngine.persianMonthNames[month - 1]}$leapNote."
                }
                PersianCalendarEngine.persianToJdn(PersianDate(year, month, day))
            }

            CalendarType.GREGORIAN -> {
                if (year !in 622..3800) return null to "سال میلادی باید بین ۶۲۲ تا ۳۸۰۰ باشد."
                if (month !in 1..12) return null to "ماه باید بین ۱ تا ۱۲ باشد."
                val maxDay = PersianCalendarEngine.gregorianMonthLength(year, month)
                if (day !in 1..maxDay) {
                    return null to "روز نامعتبر برای ${PersianCalendarEngine.gregorianMonthNamesPersian[month - 1]} (حداکثر $maxDay روز)."
                }
                PersianCalendarEngine.gregorianToJdn(GregorianDate(year, month, day))
            }

            CalendarType.ISLAMIC -> {
                if (year !in 1..3000) return null to "سال قمری باید بین ۱ تا ۳۰۰۰ باشد."
                if (month !in 1..12) return null to "ماه باید بین ۱ تا ۱۲ باشد."
                val maxDay = PersianCalendarEngine.islamicMonthLength(year, month)
                if (day !in 1..maxDay) {
                    return null to "روز نامعتبر برای ${PersianCalendarEngine.islamicMonthNamesPersian[month - 1]} (حداکثر $maxDay روز)."
                }
                PersianCalendarEngine.islamicToJdn(IslamicDate(year, month, day))
            }
        }

        val weekday = PersianCalendarEngine.weekdayNameFromJdn(jdn)
        val persian = PersianCalendarEngine.jdnToPersian(jdn)
        val gregorian = PersianCalendarEngine.jdnToGregorian(jdn)
        val islamic = PersianCalendarEngine.jdnToIslamic(jdn)

        fun formatFor(type: CalendarType): String = when (type) {
            CalendarType.PERSIAN -> PersianCalendarEngine.formatPersianDate(persian, usePersianDigits)
            CalendarType.GREGORIAN -> PersianCalendarEngine.formatGregorianDate(gregorian, usePersianDigits)
            CalendarType.ISLAMIC -> PersianCalendarEngine.formatIslamicDate(islamic, usePersianDigits)
        }

        val thirdType = CalendarType.entries.firstOrNull {
            it != draft.sourceCalendar && it != draft.targetCalendar
        } ?: CalendarType.PERSIAN

        return ConverterResult(
            convertedFormatted = formatFor(draft.targetCalendar),
            secondaryFormatted = "${thirdType.persianTitle}: ${formatFor(thirdType)}",
            weekdayName = weekday
        ) to null
    }

    fun setSourceCalendar(type: CalendarType) {
        val current = draftFlow.value
        val newTarget = if (type == current.targetCalendar) current.sourceCalendar else current.targetCalendar
        // Keep a valid current representation by syncing with today in the newly chosen source calendar
        val todayJdn = PersianCalendarEngine.persianToJdn(PersianCalendarEngine.todayPersian())
        val (y, m, d) = when (type) {
            CalendarType.PERSIAN -> {
                val p = PersianCalendarEngine.jdnToPersian(todayJdn)
                Triple(p.year, p.month, p.day)
            }
            CalendarType.GREGORIAN -> {
                val g = PersianCalendarEngine.jdnToGregorian(todayJdn)
                Triple(g.year, g.month, g.day)
            }
            CalendarType.ISLAMIC -> {
                val i = PersianCalendarEngine.jdnToIslamic(todayJdn)
                Triple(i.year, i.month, i.day)
            }
        }
        draftFlow.value = current.copy(
            sourceCalendar = type,
            targetCalendar = newTarget,
            yearText = y.toString(),
            month = m,
            dayText = d.toString()
        )
    }

    fun setTargetCalendar(type: CalendarType) {
        val current = draftFlow.value
        if (type == current.sourceCalendar) {
            swapCalendars()
        } else {
            draftFlow.value = current.copy(targetCalendar = type)
        }
    }

    fun swapCalendars() {
        val current = draftFlow.value
        val resultCheck = evaluateConversion(current, false).first
        val newSource = current.targetCalendar
        val newTarget = current.sourceCalendar

        if (resultCheck != null) {
            val rawYear = PersianNumberUtils.toLatinDigits(current.yearText).toIntOrNull()
            val rawDay = PersianNumberUtils.toLatinDigits(current.dayText).toIntOrNull()
            if (rawYear != null && rawDay != null) {
                val jdn = when (current.sourceCalendar) {
                    CalendarType.PERSIAN -> PersianCalendarEngine.persianToJdn(PersianDate(rawYear, current.month, rawDay))
                    CalendarType.GREGORIAN -> PersianCalendarEngine.gregorianToJdn(GregorianDate(rawYear, current.month, rawDay))
                    CalendarType.ISLAMIC -> PersianCalendarEngine.islamicToJdn(IslamicDate(rawYear, current.month, rawDay))
                }
                val (y, m, d) = when (newSource) {
                    CalendarType.PERSIAN -> PersianCalendarEngine.jdnToPersian(jdn).let { Triple(it.year, it.month, it.day) }
                    CalendarType.GREGORIAN -> PersianCalendarEngine.jdnToGregorian(jdn).let { Triple(it.year, it.month, it.day) }
                    CalendarType.ISLAMIC -> PersianCalendarEngine.jdnToIslamic(jdn).let { Triple(it.year, it.month, it.day) }
                }
                draftFlow.value = current.copy(
                    sourceCalendar = newSource,
                    targetCalendar = newTarget,
                    yearText = y.toString(),
                    month = m,
                    dayText = d.toString()
                )
                return
            }
        }

        draftFlow.value = current.copy(
            sourceCalendar = newSource,
            targetCalendar = newTarget
        )
    }

    fun updateYearText(text: String) {
        draftFlow.value = draftFlow.value.copy(yearText = text)
    }

    fun updateMonth(month: Int) {
        draftFlow.value = draftFlow.value.copy(month = month.coerceIn(1, 12))
    }

    fun updateDayText(text: String) {
        draftFlow.value = draftFlow.value.copy(dayText = text)
    }

    fun setSourceDate(year: Int, month: Int, day: Int) {
        draftFlow.value = draftFlow.value.copy(
            yearText = year.toString(),
            month = month,
            dayText = day.toString()
        )
    }

    fun clearInputs() {
        draftFlow.value = draftFlow.value.copy(yearText = "", dayText = "")
    }

    fun resetToToday() {
        val todayJdn = PersianCalendarEngine.persianToJdn(PersianCalendarEngine.todayPersian())
        val current = draftFlow.value
        val (y, m, d) = when (current.sourceCalendar) {
            CalendarType.PERSIAN -> PersianCalendarEngine.jdnToPersian(todayJdn).let { Triple(it.year, it.month, it.day) }
            CalendarType.GREGORIAN -> PersianCalendarEngine.jdnToGregorian(todayJdn).let { Triple(it.year, it.month, it.day) }
            CalendarType.ISLAMIC -> PersianCalendarEngine.jdnToIslamic(todayJdn).let { Triple(it.year, it.month, it.day) }
        }
        draftFlow.value = current.copy(
            yearText = y.toString(),
            month = m,
            dayText = d.toString()
        )
    }
}
