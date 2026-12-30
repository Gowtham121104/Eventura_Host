package com.eventura.app.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.OrganizerStats
import com.eventura.app.data.network.OrganizerStatsApiService
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class StatsUiState {
    object Idle : StatsUiState()
    object Loading : StatsUiState()
    data class Success(val stats: OrganizerStats) : StatsUiState()
    data class Error(val message: String) : StatsUiState()
}

@HiltViewModel
class OrganizerStatsViewModel @Inject constructor(
    private val statsApiService: OrganizerStatsApiService,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatsUiState>(StatsUiState.Idle)
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    private val _stats = MutableStateFlow(OrganizerStats())
    val stats: StateFlow<OrganizerStats> = _stats.asStateFlow()

    init {
        loadStats()
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.value = StatsUiState.Loading

            try {
                val token = tokenManager.getToken()
                if (token == null) {
                    _uiState.value = StatsUiState.Error("Authentication token not found")
                    return@launch
                }

                Log.d("OrganizerStatsVM", "Fetching stats with token...")

                // ✅ FIXED: Properly handle Response<StatsResponse>
                val response = statsApiService.getOrganizerStats("Bearer $token")

                Log.d("OrganizerStatsVM", "Response code: ${response.code()}")
                Log.d("OrganizerStatsVM", "Response body: ${response.body()}")

                if (response.isSuccessful && response.body()?.success == true) {
                    val statsData = response.body()!!.data
                    _stats.value = statsData
                    _uiState.value = StatsUiState.Success(statsData)
                    Log.d("OrganizerStatsVM", "✅ Stats loaded successfully!")
                    Log.d("OrganizerStatsVM", "Total Events: ${statsData.totalEvents}")
                    Log.d("OrganizerStatsVM", "Active Bookings: ${statsData.activeBookings}")
                    Log.d("OrganizerStatsVM", "Revenue: ${statsData.totalRevenue}")
                } else {
                    val errorMsg = response.body()?.message ?: "Failed to load stats (${response.code()})"
                    _uiState.value = StatsUiState.Error(errorMsg)
                    Log.e("OrganizerStatsVM", "❌ Failed: $errorMsg")
                }
            } catch (e: Exception) {
                val errorMessage = "Failed to load statistics: ${e.message}"
                _uiState.value = StatsUiState.Error(errorMessage)
                Log.e("OrganizerStatsVM", "❌ Exception: $errorMessage", e)
            }
        }
    }
}