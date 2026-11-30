package com.example.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.FontScaleOption
import com.example.domain.model.ThemeMode
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val notesCount: Int = 0,
    val eventsCount: Int = 0,
    val hasBirthday: Boolean = false,
    val statusMessage: String? = null
)

class SettingsViewModel(
    private val repository: CalendarRepository
) : ViewModel() {

    private val statusMessageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settings,
        repository.observeAllNotes(),
        repository.observeAllEvents(),
        repository.observeBirthdayProfile(),
        statusMessageFlow
    ) { settings, notes, events, profile, message ->
        SettingsUiState(
            settings = settings,
            notesCount = notes.size,
            eventsCount = events.size,
            hasBirthday = profile != null,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setUsePersianDigits(enabled: Boolean) {
        viewModelScope.launch { repository.setUsePersianDigits(enabled) }
    }

    fun setFontScale(option: FontScaleOption) {
        viewModelScope.launch { repository.setFontScale(option) }
    }

    fun setBirthdayReminderEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.setBirthdayReminderEnabled(enabled)
            val current = uiState.value.settings
            ReminderScheduler.scheduleDailyReminderCheck(
                context = context,
                enabled = enabled || current.notesReminderEnabled,
                hour = current.reminderHour,
                minute = current.reminderMinute
            )
        }
    }

    fun setNotesReminderEnabled(context: Context, enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotesReminderEnabled(enabled)
            val current = uiState.value.settings
            ReminderScheduler.scheduleDailyReminderCheck(
                context = context,
                enabled = current.birthdayReminderEnabled || enabled,
                hour = current.reminderHour,
                minute = current.reminderMinute
            )
        }
    }

    fun setReminderTime(context: Context, hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setReminderTime(hour, minute)
            val current = uiState.value.settings
            if (current.birthdayReminderEnabled || current.notesReminderEnabled) {
                ReminderScheduler.scheduleDailyReminderCheck(
                    context = context,
                    enabled = true,
                    hour = hour,
                    minute = minute
                )
            }
        }
    }

    suspend fun generateBackupJson(): String = repository.exportUserBackupJson()

    fun restoreFromBackupJson(jsonText: String) {
        viewModelScope.launch {
            runCatching {
                repository.importUserBackupJson(jsonText)
            }.onSuccess { summary ->
                val bdayText = if (summary.restoredBirthday) " و اطلاعات تولد" else ""
                statusMessageFlow.value = "بازیابی موفق: ${summary.restoredNotesCount} یادداشت$bdayText بازیابی شد."
            }.onFailure {
                statusMessageFlow.value = "فایل پشتیبان معتبر نیست یا خواندن آن با خطا مواجه شد."
            }
        }
    }

    fun importHistoricalEventsJson(jsonText: String) {
        viewModelScope.launch {
            runCatching {
                repository.importHistoricalEventsJson(jsonText)
            }.onSuccess { count ->
                statusMessageFlow.value = if (count > 0) {
                    "$count رویداد تاریخی با موفقیت به پایگاه‌داده افزوده شد."
                } else {
                    "هیچ رویداد معتبری در فایل یافت نشد."
                }
            }.onFailure {
                statusMessageFlow.value = "قالب فایل JSON رویدادها معتبر نیست."
            }
        }
    }

    fun clearAllPersonalNotes() {
        viewModelScope.launch {
            repository.deleteAllNotes()
            statusMessageFlow.value = "تمام یادداشت‌های شخصی حذف شدند."
        }
    }

    fun clearBirthdayProfile() {
        viewModelScope.launch {
            repository.deleteBirthdayProfile()
            statusMessageFlow.value = "اطلاعات تولد حذف شد."
        }
    }

    fun resetEventsToVerifiedSeed() {
        viewModelScope.launch {
            repository.resetHistoricalEventsToVerifiedSeed()
            statusMessageFlow.value = "رویدادهای تاریخی به فهرست تاییدشده اولیه بازنشانی شد."
        }
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }
}
