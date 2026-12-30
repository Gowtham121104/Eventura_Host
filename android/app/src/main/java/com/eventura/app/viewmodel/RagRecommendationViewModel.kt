package com.eventura.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.rag.RagEventCategory
import com.eventura.app.data.models.rag.RagPackage
import com.eventura.app.data.models.rag.RagService
import com.eventura.app.data.repository.RagRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for RAG-powered recommendations
 */
@HiltViewModel
class RagRecommendationViewModel @Inject constructor(
    private val ragRepository: RagRepository
) : ViewModel() {

    private val TAG = "RagRecommendationVM"

    // UI State
    private val _uiState = MutableStateFlow<RagUiState>(RagUiState.Initial)
    val uiState: StateFlow<RagUiState> = _uiState.asStateFlow()

    // Recommended packages
    private val _recommendedPackages = MutableStateFlow<List<RagPackage>>(emptyList())
    val recommendedPackages: StateFlow<List<RagPackage>> = _recommendedPackages.asStateFlow()

    // Recommended services
    private val _recommendedServices = MutableStateFlow<List<RagService>>(emptyList())
    val recommendedServices: StateFlow<List<RagService>> = _recommendedServices.asStateFlow()

    // Event categories the knowledge base actually covers (empty = not loaded yet)
    private val _eventCategories = MutableStateFlow<List<RagEventCategory>>(emptyList())
    val eventCategories: StateFlow<List<RagEventCategory>> = _eventCategories.asStateFlow()

    private val _eventsLoaded = MutableStateFlow(false)
    val eventsLoaded: StateFlow<Boolean> = _eventsLoaded.asStateFlow()

    init {
        testRagConnection()
        loadEventCategories()
    }

    /**
     * Load the real event categories (with package counts) for the launcher.
     * On failure the flow stays empty and the launcher falls back to its
     * built-in list so the screen still works offline.
     */
    fun loadEventCategories() {
        viewModelScope.launch {
            ragRepository.getEvents().fold(
                onSuccess = { events ->
                    if (events.isNotEmpty()) _eventCategories.value = events
                    _eventsLoaded.value = true
                },
                onFailure = { error ->
                    Log.w(TAG, "⚠️ Event categories unavailable: ${error.message}")
                    _eventsLoaded.value = true
                }
            )
        }
    }

    /**
     * Test RAG server connection on initialization
     */
    private fun testRagConnection() {
        viewModelScope.launch {
            Log.d(TAG, "🔗 Testing RAG server connection...")
            ragRepository.testConnection().fold(
                onSuccess = { connected ->
                    if (connected) {
                        Log.d(TAG, "✅ RAG server is reachable")
                    } else {
                        Log.w(TAG, "⚠️ RAG server responded with error")
                    }
                },
                onFailure = { error ->
                    Log.e(TAG, "❌ RAG server is not reachable: ${error.message}")
                }
            )
        }
    }

    /**
     * Get AI recommendations based on user query
     */
    fun getRecommendations(
        query: String,
        eventType: String,
        budget: Double? = null,
        recommendedPackagesOnly: Boolean = true,
        serviceCategory: String? = null
    ) {
        viewModelScope.launch {
            Log.d(TAG, "🚀 Starting recommendation request...")
            _uiState.value = RagUiState.Loading

            ragRepository.getRecommendations(
                query = query,
                eventType = eventType,
                budget = budget,
                recommendedPackagesOnly = recommendedPackagesOnly,
                serviceCategory = serviceCategory
            ).fold(
                onSuccess = { response ->
                    Log.d(TAG, "✅ Successfully received ${response.packages.size} packages and ${response.services.size} services")

                    _recommendedPackages.value = response.packages
                    _recommendedServices.value = response.services
                    _uiState.value = RagUiState.Success(
                        packages = response.packages,
                        services = response.services,
                        query = response.query
                    )
                },
                onFailure = { error ->
                    val errorMessage = when {
                        error.message?.contains("Unable to resolve host") == true ->
                            "Cannot connect to RAG server. Make sure it's running on http://10.0.2.2:8000/"
                        error.message?.contains("timeout") == true ->
                            "Connection timeout. RAG server is not responding."
                        error.message?.contains("404") == true ->
                            "RAG endpoint not found. Check server is running."
                        else ->
                            error.message ?: "Failed to get recommendations"
                    }

                    Log.e(TAG, "❌ Error: $errorMessage")
                    _uiState.value = RagUiState.Error(message = errorMessage)
                }
            )
        }
    }

    /**
     * Reset state
     */
    fun resetState() {
        _uiState.value = RagUiState.Initial
        _recommendedPackages.value = emptyList()
        _recommendedServices.value = emptyList()
    }
}

/**
 * UI State for RAG recommendations
 */
sealed class RagUiState {
    object Initial : RagUiState()
    object Loading : RagUiState()
    data class Success(
        val packages: List<RagPackage>,
        val services: List<RagService>,
        val query: String
    ) : RagUiState()
    data class Error(val message: String) : RagUiState()
}