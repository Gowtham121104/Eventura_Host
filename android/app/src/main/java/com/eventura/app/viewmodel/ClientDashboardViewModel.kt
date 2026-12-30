package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.SpecialOffer
import com.eventura.app.data.models.client.*
import com.eventura.app.repository.ClientDashboardRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClientDashboardViewModel @Inject constructor(
    private val repository: ClientDashboardRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ClientDashboardUiState>(ClientDashboardUiState.Loading)
    val uiState: StateFlow<ClientDashboardUiState> = _uiState.asStateFlow()

    private val _eventTypes = MutableStateFlow<List<EventType>>(emptyList())
    val eventTypes: StateFlow<List<EventType>> = _eventTypes.asStateFlow()

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services.asStateFlow()

    private val _packages = MutableStateFlow<List<EventPackage>>(emptyList())
    val packages: StateFlow<List<EventPackage>> = _packages.asStateFlow()

    private val _recentBookings = MutableStateFlow<List<RecentBooking>>(emptyList())
    val recentBookings: StateFlow<List<RecentBooking>> = _recentBookings.asStateFlow()

    private val _specialOffers = MutableStateFlow<List<SpecialOffer>>(emptyList())
    val specialOffers: StateFlow<List<SpecialOffer>> = _specialOffers.asStateFlow()

    fun loadSpecialOffers() {
        viewModelScope.launch {
            try {
                android.util.Log.d("ClientDashboard", "🔥 Loading special offers...")
                val response = repository.getSpecialOffers()
                response.fold(
                    onSuccess = { offers ->
                        android.util.Log.d("ClientDashboard", "✅ Loaded ${offers.size} offers: $offers")
                        _specialOffers.value = offers
                    },
                    onFailure = { error ->
                        android.util.Log.e("ClientDashboard", "❌ Error loading offers: ${error.message}")
                    }
                )
            } catch (e: Exception) {
                android.util.Log.e("ClientDashboard", "💥 Exception loading offers: ${e.message}", e)
            }
        }
    }
    init {
        loadDashboardData()
        loadSpecialOffers()  // Add this line
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = ClientDashboardUiState.Loading

            repository.getDashboardData().fold(
                onSuccess = { data ->
                    _eventTypes.value = data.eventTypes
                    _services.value = data.services
                    _packages.value = data.packages
                    _recentBookings.value = data.recentBookings
                    _uiState.value = ClientDashboardUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = ClientDashboardUiState.Error(
                        error.message ?: "Failed to load dashboard"
                    )
                }
            )
        }
    }

    fun refresh() {
        loadDashboardData()
    }
}

sealed class ClientDashboardUiState {
    object Loading : ClientDashboardUiState()
    object Success : ClientDashboardUiState()
    data class Error(val message: String) : ClientDashboardUiState()
}