package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerService
import com.eventura.app.data.models.organizer.ToggleServiceStatusRequest
import com.eventura.app.network.OrganizerApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerServicesViewModel @Inject constructor(
    private val apiService: OrganizerApiService
) : ViewModel() {

    private val _services = MutableStateFlow<List<OrganizerService>>(emptyList())
    val services: StateFlow<List<OrganizerService>> = _services.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            try {
                _loading.value = true
                _error.value = null

                val response = apiService.getOrganizerServices()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _services.value = body.data
                    } else {
                        _error.value = "Failed to load services"
                    }
                } else {
                    _error.value = "Server error: ${response.code()}"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _loading.value = false
            }
        }
    }

    fun toggleServiceStatus(serviceId: Int) {
        viewModelScope.launch {
            try {
                val service = _services.value.find { it.id == serviceId } ?: return@launch

                // ✅ Use the proper request model
                val request = ToggleServiceStatusRequest(
                    serviceId = serviceId,
                    isActive = !service.isActive
                )

                val response = apiService.toggleServiceStatus(request)

                if (response.isSuccessful && response.body()?.success == true) {
                    // Reload services to get updated data
                    loadServices()
                } else {
                    _error.value = "Failed to toggle service status"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            }
        }
    }

    fun deleteService(serviceId: Int) {
        viewModelScope.launch {
            try {
                // Note: You'll need to add a delete endpoint to your API
                // For now, we'll just remove it from local state
                _services.value = _services.value.filter { it.id != serviceId }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            }
        }
    }
}