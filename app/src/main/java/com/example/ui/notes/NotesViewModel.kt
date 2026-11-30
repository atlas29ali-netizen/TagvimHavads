package com.example.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.PersianDate
import com.example.domain.model.PersonalNote
import com.example.utils.PersianNumberUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val query: String = "",
    val notes: List<PersonalNote> = emptyList(),
    val settings: AppSettings = AppSettings()
)

class NotesViewModel(
    private val repository: CalendarRepository
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    val uiState: StateFlow<NotesUiState> = combine(
        queryFlow,
        repository.observeAllNotes(),
        repository.settings
    ) { query, notes, settings ->
        val norm = PersianNumberUtils.normalizePersianText(query)
        val filtered = if (norm.isEmpty()) {
            notes
        } else {
            notes.filter {
                PersianNumberUtils.normalizePersianText(it.title).contains(norm) ||
                    PersianNumberUtils.normalizePersianText(it.description).contains(norm)
            }
        }
        NotesUiState(
            query = query,
            notes = filtered,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesUiState()
    )

    fun setQuery(query: String) {
        queryFlow.value = query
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
