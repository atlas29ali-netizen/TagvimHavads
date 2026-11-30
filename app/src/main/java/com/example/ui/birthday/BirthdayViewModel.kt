package com.example.ui.birthday

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.BirthdayCalculation
import com.example.domain.model.BirthdayProfile
import com.example.domain.model.HistoricalEvent
import com.example.domain.model.PersianDate
import com.example.domain.usecase.BirthdayCalculator
import com.example.utils.PersianCalendarEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BirthdayUiState(
    val profile: BirthdayProfile? = null,
    val calculation: BirthdayCalculation? = null,
    val birthdayEvents: List<HistoricalEvent> = emptyList(),
    val todayPersian: PersianDate = PersianCalendarEngine.todayPersian(),
    val settings: AppSettings = AppSettings(),
    val isLoaded: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class BirthdayViewModel(
    private val repository: CalendarRepository
) : ViewModel() {

    private val profileFlow = repository.observeBirthdayProfile()

    private val birthdayEventsFlow = profileFlow.flatMapLatest { profile ->
        if (profile == null) {
            flowOf(emptyList())
        } else {
            repository.observeEventsForMonthDay(profile.birthMonth, profile.birthDay)
        }
    }

    val uiState: StateFlow<BirthdayUiState> = combine(
        profileFlow,
        birthdayEventsFlow,
        repository.settings
    ) { profile, events, settings ->
        val today = PersianCalendarEngine.todayPersian()
        val calculation = profile?.let {
            val birthDate = PersianDate(it.birthYear, it.birthMonth, it.birthDay)
            runCatching { BirthdayCalculator.calculate(birthDate, today) }.getOrNull()
        }
        BirthdayUiState(
            profile = profile,
            calculation = calculation,
            birthdayEvents = events,
            todayPersian = today,
            settings = settings,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BirthdayUiState()
    )

    fun saveBirthday(name: String, birthDate: PersianDate) {
        viewModelScope.launch {
            repository.saveBirthdayProfile(
                BirthdayProfile(
                    id = 1,
                    name = name.trim(),
                    birthYear = birthDate.year,
                    birthMonth = birthDate.month,
                    birthDay = birthDate.day
                )
            )
        }
    }

    fun deleteBirthday() {
        viewModelScope.launch {
            repository.deleteBirthdayProfile()
        }
    }
}
