package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerEvent
import com.eventura.app.network.*
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    private val _events = MutableStateFlow<List<OrganizerEvent>>(emptyList())
    val events: StateFlow<List<OrganizerEvent>> = _events.asStateFlow()

    private val _uiState = MutableStateFlow<EventsUiState>(EventsUiState.Loading)
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    private val _currentFilter = MutableStateFlow<EventFilter>(EventFilter())
    val currentFilter: StateFlow<EventFilter> = _currentFilter.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _uiState.value = EventsUiState.Loading
            val filter = _currentFilter.value

            repository.getEvents(
                status = filter.status,
                category = filter.category,
                search = filter.search,
                page = filter.page
            ).fold(
                onSuccess = { response ->
                    _events.value = response.data
                    _uiState.value = EventsUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = EventsUiState.Error(
                        error.message ?: "Failed to load events"
                    )
                }
            )
        }
    }

    fun updateFilter(filter: EventFilter) {
        _currentFilter.value = filter
        loadEvents()
    }

    fun refresh() {
        loadEvents()
    }
}

data class EventFilter(
    val status: String? = null,
    val category: String? = null,
    val search: String? = null,
    val page: Int = 1
)

sealed class EventsUiState {
    object Loading : EventsUiState()
    object Success : EventsUiState()
    data class Error(val message: String) : EventsUiState()
}