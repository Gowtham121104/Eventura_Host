package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerService
import com.eventura.app.network.OrganizerApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.eventura.app.data.models.organizer.UpdateServiceRequest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditServiceUiState(
    val isLoadingService: Boolean = false,
    val isUpdating: Boolean = false,
    val service: OrganizerService? = null,
    val success: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class EditServiceViewModel @Inject constructor(
    private val apiService: OrganizerApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditServiceUiState())
    val uiState: StateFlow<EditServiceUiState> = _uiState.asStateFlow()

    fun loadService(serviceId: Int) {
        viewModelScope.launch {
            try {
                _uiState.value = EditServiceUiState(isLoadingService = true)

                val response = apiService.getServiceById(serviceId)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success && body.data != null) {
                        _uiState.value = EditServiceUiState(service = body.data)
                    } else {
                        _uiState.value = EditServiceUiState(error = "Service not found")
                    }
                } else {
                    _uiState.value = EditServiceUiState(error = "Failed to load service")
                }
            } catch (e: Exception) {
                _uiState.value = EditServiceUiState(error = e.message ?: "Unknown error")
            }
        }
    }

    fun updateService(
        serviceId: Int,
        name: String,
        description: String,
        category: String,
        basePrice: Double,
        features: List<String>
    ) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isUpdating = true, error = null)

                // ✅ Use the proper request model
                val request = UpdateServiceRequest(
                    serviceId = serviceId,
                    name = name,
                    description = description,
                    category = category,
                    basePrice = basePrice,
                    features = features
                )

                val response = apiService.updateService(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _uiState.value = _uiState.value.copy(
                            isUpdating = false,
                            success = true
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isUpdating = false,
                            error = body.message
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isUpdating = false,
                        error = "Failed to update service"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdating = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}