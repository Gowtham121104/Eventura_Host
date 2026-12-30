package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.network.OrganizerApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateServiceUiState(
    val isLoading: Boolean = false,
    val success: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateServiceViewModel @Inject constructor(
    private val apiService: OrganizerApiService
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateServiceUiState())
    val uiState: StateFlow<CreateServiceUiState> = _uiState.asStateFlow()

    fun createService(
        name: String,
        description: String,
        category: String,
        basePrice: Double,
        features: List<String>
    ) {
        viewModelScope.launch {
            try {
                _uiState.value = CreateServiceUiState(isLoading = true)

                val request = mapOf(
                    "name" to name,
                    "description" to description,
                    "category" to category,
                    "base_price" to basePrice,
                    "features" to features
                )

                val response = apiService.createService(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _uiState.value = CreateServiceUiState(success = true)
                    } else {
                        _uiState.value = CreateServiceUiState(error = body.message)
                    }
                } else {
                    _uiState.value = CreateServiceUiState(error = "Failed to create service")
                }
            } catch (e: Exception) {
                _uiState.value = CreateServiceUiState(error = e.message ?: "Unknown error")
            }
        }
    }
}