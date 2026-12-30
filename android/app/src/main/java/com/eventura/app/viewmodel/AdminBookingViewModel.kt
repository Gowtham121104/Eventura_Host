package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.booking.*
import com.eventura.app.repository.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminBookingViewModel @Inject constructor(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminBookingUiState>(AdminBookingUiState.Idle)
    val uiState: StateFlow<AdminBookingUiState> = _uiState.asStateFlow()

    private val _pendingBookings = MutableStateFlow<List<Booking>>(emptyList())
    val pendingBookings: StateFlow<List<Booking>> = _pendingBookings.asStateFlow()

    private val _selectedBooking = MutableStateFlow<Booking?>(null)
    val selectedBooking: StateFlow<Booking?> = _selectedBooking.asStateFlow()

    // Filters
    private val _selectedStatus = MutableStateFlow("PENDING")
    val selectedStatus: StateFlow<String> = _selectedStatus.asStateFlow()

    private val _selectedBookingType = MutableStateFlow<String?>(null)
    val selectedBookingType: StateFlow<String?> = _selectedBookingType.asStateFlow()

    /**
     * Load pending bookings for admin review
     */
    fun loadPendingBookings(
        status: String = "PENDING",
        bookingType: String? = null,
        clientId: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = AdminBookingUiState.Loading

            bookingRepository.getPendingBookings(
                status = status,
                bookingType = bookingType,
                clientId = clientId,
                dateFrom = dateFrom,
                dateTo = dateTo
            ).fold(
                onSuccess = { response ->
                    _pendingBookings.value = response.data
                    _uiState.value = AdminBookingUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = AdminBookingUiState.Error(
                        error.message ?: "Failed to load bookings"
                    )
                }
            )
        }
    }

    /**
     * Approve a booking
     */
    fun approveBooking(
        bookingId: Int,
        remarks: String? = null,
        modifiedPrice: Double? = null,
        assignedOrganizerId: Int? = null
    ) {
        viewModelScope.launch {
            _uiState.value = AdminBookingUiState.Loading

            bookingRepository.approveBooking(
                bookingId = bookingId,
                remarks = remarks,
                modifiedPrice = modifiedPrice,
                assignedOrganizerId = assignedOrganizerId
            ).fold(
                onSuccess = { message ->
                    _uiState.value = AdminBookingUiState.BookingApproved(message)
                    // Refresh list
                    loadPendingBookings()
                },
                onFailure = { error ->
                    _uiState.value = AdminBookingUiState.Error(
                        error.message ?: "Failed to approve booking"
                    )
                }
            )
        }
    }

    /**
     * Reject a booking
     */
    fun rejectBooking(
        bookingId: Int,
        rejectionReason: String,
        remarks: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = AdminBookingUiState.Loading

            bookingRepository.rejectBooking(
                bookingId = bookingId,
                rejectionReason = rejectionReason,
                remarks = remarks
            ).fold(
                onSuccess = { message ->
                    _uiState.value = AdminBookingUiState.BookingRejected(message)
                    // Refresh list
                    loadPendingBookings()
                },
                onFailure = { error ->
                    _uiState.value = AdminBookingUiState.Error(
                        error.message ?: "Failed to reject booking"
                    )
                }
            )
        }
    }

    /**
     * Select a booking for detailed view
     */
    fun selectBooking(booking: Booking?) {
        _selectedBooking.value = booking
    }

    /**
     * Update filters
     */
    fun setStatusFilter(status: String) {
        _selectedStatus.value = status
        loadPendingBookings(status = status, bookingType = _selectedBookingType.value)
    }

    fun setBookingTypeFilter(type: String?) {
        _selectedBookingType.value = type
        loadPendingBookings(status = _selectedStatus.value, bookingType = type)
    }

    fun resetState() {
        _uiState.value = AdminBookingUiState.Idle
    }
}

/**
 * UI State for admin booking operations
 */
sealed class AdminBookingUiState {
    object Idle : AdminBookingUiState()
    object Loading : AdminBookingUiState()
    object Success : AdminBookingUiState()
    data class BookingApproved(val message: String) : AdminBookingUiState()
    data class BookingRejected(val message: String) : AdminBookingUiState()
    data class Error(val message: String) : AdminBookingUiState()
}