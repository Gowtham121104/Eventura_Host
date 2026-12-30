package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.network.*
import com.eventura.app.repository.OrganizerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerDashboardViewModel @Inject constructor(
    private val repository: OrganizerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrganizerDashboardUiState>(OrganizerDashboardUiState.Loading)
    val uiState: StateFlow<OrganizerDashboardUiState> = _uiState.asStateFlow()

    private val _dashboardData = MutableStateFlow<DashboardData?>(null)
    val dashboardData: StateFlow<DashboardData?> = _dashboardData.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _uiState.value = OrganizerDashboardUiState.Loading

            // For now, use mock data until backend is connected
            kotlinx.coroutines.delay(500)

            val mockData = DashboardData(
                stats = DashboardStats(
                    total_events = 15,
                    upcoming_events = 5,
                    completed_events = 10,
                    total_booking_requests = 8,
                    pending_requests = 3,
                    total_revenue = 450000.0,
                    pending_payments = 50000.0,
                    total_team_members = 12,
                    average_rating = 4.5,
                    total_reviews = 45
                ),
                upcoming_events = listOf(
                    UpcomingEvent(
                        id = "1",
                        title = "Kumar Wedding",
                        category = "Wedding",
                        event_date = "2026-02-15",
                        expected_guests = 500,
                        venue_name = "Grand Ballroom",
                        cover_image = null
                    ),
                    UpcomingEvent(
                        id = "2",
                        title = "Corporate Annual Meet",
                        category = "Corporate",
                        event_date = "2026-02-20",
                        expected_guests = 200,
                        venue_name = "Convention Center",
                        cover_image = null
                    )
                ),
                recent_bookings = listOf(
                    RecentBooking(
                        id = "1",
                        client_name = "Priya Sharma",
                        event_type = "Wedding",
                        event_date = "2026-03-10",
                        status = "new",
                        priority = "high",
                        created_at = "2026-01-01"
                    ),
                    RecentBooking(
                        id = "2",
                        client_name = "TechCorp",
                        event_type = "Corporate",
                        event_date = "2026-02-25",
                        status = "contacted",
                        priority = "medium",
                        created_at = "2026-01-02"
                    )
                ),
                revenue_by_month = listOf(
                    MonthlyRevenue("Jan", 50000.0),
                    MonthlyRevenue("Feb", 75000.0),
                    MonthlyRevenue("Mar", 60000.0)
                )
            )

            _dashboardData.value = mockData
            _uiState.value = OrganizerDashboardUiState.Success

            // TODO: Uncomment when backend is ready
            /*
            repository.getDashboardStats().fold(
                onSuccess = { data ->
                    _dashboardData.value = data
                    _uiState.value = OrganizerDashboardUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = OrganizerDashboardUiState.Error(
                        error.message ?: "Failed to load dashboard"
                    )
                }
            )
            */
        }
    }

    fun refresh() {
        loadDashboard()
    }
}

sealed class OrganizerDashboardUiState {
    object Loading : OrganizerDashboardUiState()
    object Success : OrganizerDashboardUiState()
    data class Error(val message: String) : OrganizerDashboardUiState()
}