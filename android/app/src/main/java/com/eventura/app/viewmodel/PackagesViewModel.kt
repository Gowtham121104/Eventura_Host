package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerPackage
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PackagesViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PackagesUiState>(PackagesUiState.Loading)
    val uiState: StateFlow<PackagesUiState> = _uiState.asStateFlow()

    private val _packages = MutableStateFlow<List<OrganizerPackage>>(emptyList())
    val packages: StateFlow<List<OrganizerPackage>> = _packages.asStateFlow()

    private var currentEventType: String? = null

    fun loadPackages(
        organizerId: String? = null,
        eventType: String? = null
    ) {
        currentEventType = eventType

        viewModelScope.launch {
            _uiState.value = PackagesUiState.Loading
            _packages.value = emptyList() // Clear old data

            repository.getPackages(
                organizerId = organizerId,
                eventType = currentEventType,
                page = 1,
                perPage = 100
            ).fold(
                onSuccess = { packagesList ->
                    // ✅ FIXED: response is List<OrganizerPackage>, not PaginatedResponse
                    _packages.value = packagesList
                    _uiState.value = PackagesUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = PackagesUiState.Error(
                        error.message ?: "Failed to load packages"
                    )
                }
            )
        }
    }

    fun refresh() {
        loadPackages(eventType = currentEventType)
    }
}

sealed class PackagesUiState {
    object Loading : PackagesUiState()
    object Success : PackagesUiState()
    data class Error(val message: String) : PackagesUiState()
}