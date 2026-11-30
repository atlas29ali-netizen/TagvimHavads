package com.example.ui.explorer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.CalendarRepository
import com.example.domain.model.AppSettings
import com.example.domain.model.EventCategory
import com.example.domain.model.HistoricalEvent
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

data class ExplorerFilter(
    val query: String = "",
    val month: Int? = null,
    val day: Int? = null,
    val category: EventCategory? = null
)

data class ExplorerUiState(
    val filter: ExplorerFilter = ExplorerFilter(),
    val results: List<HistoricalEvent> = emptyList(),
    val settings: AppSettings = AppSettings()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExplorerViewModel(
    private val repository: CalendarRepository
) : ViewModel() {

    private val filterFlow = MutableStateFlow(ExplorerFilter())

    private val resultsFlow = filterFlow.flatMapLatest { filter ->
        repository.searchEvents(
            query = filter.query,
            month = filter.month,
            day = filter.day,
            category = filter.category
        )
    }

    val uiState: StateFlow<ExplorerUiState> = combine(
        filterFlow,
        resultsFlow,
        repository.settings
    ) { filter, results, settings ->
        ExplorerUiState(
            filter = filter,
            results = results,
            settings = settings
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ExplorerUiState()
    )

    fun setQuery(query: String) {
        filterFlow.value = filterFlow.value.copy(query = query)
    }

    fun setMonth(month: Int?) {
        val currentDay = filterFlow.value.day
        val clampedDay = if (month != null && currentDay != null && month in 7..12 && currentDay > 30) {
            30
        } else {
            currentDay
        }
        filterFlow.value = filterFlow.value.copy(month = month, day = clampedDay)
    }

    fun setDay(day: Int?) {
        filterFlow.value = filterFlow.value.copy(day = day)
    }

    fun setCategory(category: EventCategory?) {
        filterFlow.value = filterFlow.value.copy(category = category)
    }

    fun clearFilters() {
        filterFlow.value = ExplorerFilter()
    }
}
