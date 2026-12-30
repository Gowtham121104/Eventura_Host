package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerEvent
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerEventsViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EventsUiState>(EventsUiState.Loading)
    val uiState: StateFlow<EventsUiState> = _uiState.asStateFlow()

    private val _events = MutableStateFlow<List<OrganizerEvent>>(emptyList())
    val events: StateFlow<List<OrganizerEvent>> = _events.asStateFlow()

    // ✅ Add this missing property
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents(
        status: String? = null,
        category: String? = null,
        search: String? = null
    ) {
        viewModelScope.launch {
            _isLoading.value = true  // ✅ Set loading to true
            _uiState.value = EventsUiState.Loading

            repository.getEvents(
                status = status,
                category = category,
                search = search,
                page = 1,
                perPage = 100
            ).fold(
                onSuccess = { response ->
                    _events.value = response.data
                    _uiState.value = EventsUiState.Success
                    _isLoading.value = false  // ✅ Set loading to false
                },
                onFailure = { error ->
                    _uiState.value = EventsUiState.Error(
                        error.message ?: "Failed to load events"
                    )
                    _isLoading.value = false  // ✅ Set loading to false
                }
            )
        }
    }

    fun refresh() {
        loadEvents()
    }
}

sealed class OrganizerEventsUiState {
    object Loading : OrganizerEventsUiState()
    object Success : OrganizerEventsUiState()
    data class Error(val message: String) : OrganizerEventsUiState()
}