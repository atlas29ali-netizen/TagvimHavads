package com.example.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.GregorianDate
import com.example.domain.model.HistoricalEvent
import com.example.domain.model.IslamicDate
import com.example.domain.model.PersianDate
import com.example.domain.model.PersonalNote
import com.example.utils.PersianCalendarEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalendarUiState(
    val todayPersian: PersianDate,
    val todayGregorian: GregorianDate,
    val todayIslamic: IslamicDate,
    val todayWeekday: String,
    val visibleMonth: PersianDate,
    val selectedDate: PersianDate,
    val selectedGregorian: GregorianDate,
    val selectedIslamic: IslamicDate,
    val selectedWeekday: String,
    val monthEventDays: Set<Int> = emptySet(),
    val monthNoteDays: Set<Int> = emptySet(),
    val birthdayMonthDay: Pair<Int, Int>? = null,
    val selectedDayEvents: List<HistoricalEvent> = emptyList(),
    val selectedDayNotes: List<PersonalNote> = emptyList(),
    val settings: AppSettings = AppSettings()
)

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val repository: CalendarRepository
) : ViewModel() {

    private val initialToday = PersianCalendarEngine.todayPersian()
    private val visibleMonthFlow = MutableStateFlow(PersianDate(initialToday.year, initialToday.month, 1))
    private val selectedDateFlow = MutableStateFlow(initialToday)

    private val monthEventsFlow = visibleMonthFlow.flatMapLatest { monthDate ->
        repository.observeEventsForMonth(monthDate.month)
    }

    private val monthNotesFlow = visibleMonthFlow.flatMapLatest { monthDate ->
        repository.observeNotesForMonth(monthDate.year, monthDate.month)
    }

    private val selectedEventsFlow = selectedDateFlow.flatMapLatest { date ->
        repository.observeEventsForMonthDay(date.month, date.day)
    }

    private val selectedNotesFlow = selectedDateFlow.flatMapLatest { date ->
        repository.observeNotesForDate(date.year, date.month, date.day)
    }

    val uiState: StateFlow<CalendarUiState> = combine(
        visibleMonthFlow,
        selectedDateFlow,
        monthEventsFlow,
        monthNotesFlow,
        selectedEventsFlow,
        selectedNotesFlow,
        repository.observeBirthdayProfile(),
        repository.settings
    ) { values ->
        val visibleMonth = values[0] as PersianDate
        val selectedDate = values[1] as PersianDate
        @Suppress("UNCHECKED_CAST")
        val monthEvents = values[2] as List<HistoricalEvent>
        @Suppress("UNCHECKED_CAST")
        val monthNotes = values[3] as List<PersonalNote>
        @Suppress("UNCHECKED_CAST")
        val selectedEvents = values[4] as List<HistoricalEvent>
        @Suppress("UNCHECKED_CAST")
        val selectedNotes = values[5] as List<PersonalNote>
        val birthday = values[6] as com.example.domain.model.BirthdayProfile?
        val settings = values[7] as AppSettings

        val today = PersianCalendarEngine.todayPersian()
        val todayJdn = PersianCalendarEngine.persianToJdn(today)
        val selectedJdn = PersianCalendarEngine.persianToJdn(selectedDate)

        CalendarUiState(
            todayPersian = today,
            todayGregorian = PersianCalendarEngine.jdnToGregorian(todayJdn),
            todayIslamic = PersianCalendarEngine.jdnToIslamic(todayJdn),
            todayWeekday = PersianCalendarEngine.weekdayNameFromJdn(todayJdn),
            visibleMonth = visibleMonth,
            selectedDate = selectedDate,
            selectedGregorian = PersianCalendarEngine.jdnToGregorian(selectedJdn),
            selectedIslamic = PersianCalendarEngine.jdnToIslamic(selectedJdn),
            selectedWeekday = PersianCalendarEngine.weekdayNameFromJdn(selectedJdn),
            monthEventDays = monthEvents.map { it.persianDay }.toSet(),
            monthNoteDays = monthNotes.map { it.persianDay }.toSet(),
            birthdayMonthDay = birthday?.let { it.birthMonth to it.birthDay },
            selectedDayEvents = selectedEvents,
            selectedDayNotes = selectedNotes,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = run {
            val today = initialToday
            val jdn = PersianCalendarEngine.persianToJdn(today)
            CalendarUiState(
                todayPersian = today,
                todayGregorian = PersianCalendarEngine.jdnToGregorian(jdn),
                todayIslamic = PersianCalendarEngine.jdnToIslamic(jdn),
                todayWeekday = PersianCalendarEngine.weekdayNameFromJdn(jdn),
                visibleMonth = PersianDate(today.year, today.month, 1),
                selectedDate = today,
                selectedGregorian = PersianCalendarEngine.jdnToGregorian(jdn),
                selectedIslamic = PersianCalendarEngine.jdnToIslamic(jdn),
                selectedWeekday = PersianCalendarEngine.weekdayNameFromJdn(jdn)
            )
        }
    )

    fun goToPreviousMonth() {
        val current = visibleMonthFlow.value
        if (current.year > 1 || current.month > 1) {
            visibleMonthFlow.value = PersianCalendarEngine.addPersianMonths(current, -1)
        }
    }

    fun goToNextMonth() {
        val current = visibleMonthFlow.value
        if (current.year < 3177 || current.month < 12) {
            visibleMonthFlow.value = PersianCalendarEngine.addPersianMonths(current, 1)
        }
    }

    fun jumpToMonth(year: Int, month: Int) {
        if (PersianCalendarEngine.isValidPersianDate(year, month, 1)) {
            visibleMonthFlow.value = PersianDate(year, month, 1)
        }
    }

    fun selectDate(date: PersianDate) {
        if (PersianCalendarEngine.isValidPersianDate(date.year, date.month, date.day)) {
            selectedDateFlow.value = date
            if (date.year != visibleMonthFlow.value.year || date.month != visibleMonthFlow.value.month) {
                visibleMonthFlow.value = PersianDate(date.year, date.month, 1)
            }
        }
    }

    fun goToToday() {
        val today = PersianCalendarEngine.todayPersian()
        visibleMonthFlow.value = PersianDate(today.year, today.month, 1)
        selectedDateFlow.value = today
    }

    fun saveNote(
        existingId: Long = 0,
        existingCreatedAt: Long = 0,
        title: String,
        description: String,
        date: PersianDate,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.saveNote(
                PersonalNote(
                    id = existingId,
                    title = title,
                    description = description,
                    persianYear = date.year,
                    persianMonth = date.month,
                    persianDay = date.day,
                    createdAt = existingCreatedAt,
                    reminderEnabled = reminderEnabled
                )
            )
        }
    }

    fun deleteNote(note: PersonalNote) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }
}
