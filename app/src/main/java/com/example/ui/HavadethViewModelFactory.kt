package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.repository.CalendarRepository
import com.example.ui.birthday.BirthdayViewModel
import com.example.ui.calendar.CalendarViewModel
import com.example.ui.converter.ConverterViewModel
import com.example.ui.explorer.ExplorerViewModel
import com.example.ui.notes.NotesViewModel
import com.example.ui.settings.SettingsViewModel

class HavadethViewModelFactory(
    private val repository: CalendarRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> CalendarViewModel(repository) as T
            modelClass.isAssignableFrom(ExplorerViewModel::class.java) -> ExplorerViewModel(repository) as T
            modelClass.isAssignableFrom(BirthdayViewModel::class.java) -> BirthdayViewModel(repository) as T
            modelClass.isAssignableFrom(ConverterViewModel::class.java) -> ConverterViewModel(repository) as T
            modelClass.isAssignableFrom(NotesViewModel::class.java) -> NotesViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
