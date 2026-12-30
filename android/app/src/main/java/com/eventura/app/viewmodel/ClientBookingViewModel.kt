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
class ClientBookingViewModel @Inject constructor(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingUiState>(BookingUiState.Idle)
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings: StateFlow<List<Booking>> = _bookings.asStateFlow()

    private val _pendingBookings = MutableStateFlow<List<Booking>>(emptyList())
    val pendingBookings: StateFlow<List<Booking>> = _pendingBookings.asStateFlow()

    private val _confirmedBookings = MutableStateFlow<List<Booking>>(emptyList())
    val confirmedBookings: StateFlow<List<Booking>> = _confirmedBookings.asStateFlow()

    private val _completedBookings = MutableStateFlow<List<Booking>>(emptyList())
    val completedBookings: StateFlow<List<Booking>> = _completedBookings.asStateFlow()

    fun createBooking(request: BookingRequest) {
        viewModelScope.launch {
            _uiState.value = BookingUiState.Loading

            bookingRepository.createBooking(request).fold(
                onSuccess = { data ->
                    _uiState.value = BookingUiState.BookingCreated(
                        bookingId = data.id ?: 0,
                        bookingReference = data.bookingReference ?: "",
                        message = "Booking request submitted! Waiting for admin approval."
                    )

                    // Refresh bookings list
                    loadClientBookings()
                },
                onFailure = { error ->
                    _uiState.value = BookingUiState.Error(
                        error.message ?: "Failed to create booking"
                    )
                }
            )
        }
    }

    // ✅ REMOVED userId parameter - token provides user ID
    fun loadClientBookings(clientId: Int? = null, status: String? = null) {
        viewModelScope.launch {
            _uiState.value = BookingUiState.Loading

            bookingRepository.getClientBookings(clientId, status).fold(  // ✅ Pass clientId
                onSuccess = { response ->
                    _bookings.value = response.data

                    // Separate by status
                    _pendingBookings.value = response.data.filter {
                        it.getStatusEnum() == BookingStatus.PENDING
                    }
                    _confirmedBookings.value = response.data.filter {
                        it.getStatusEnum() == BookingStatus.CONFIRMED
                    }
                    _completedBookings.value = response.data.filter {
                        it.getStatusEnum() == BookingStatus.COMPLETED
                    }

                    _uiState.value = BookingUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = BookingUiState.Error(
                        error.message ?: "Failed to load bookings"
                    )
                }
            )
        }
    }
    fun cancelBooking(bookingId: Int, userId: Int) {
        viewModelScope.launch {
            _uiState.value = BookingUiState.Loading

            bookingRepository.cancelBooking(bookingId, userId).fold(
                onSuccess = { message ->
                    _uiState.value = BookingUiState.BookingCancelled(message)
                    loadClientBookings()
                },
                onFailure = { error ->
                    _uiState.value = BookingUiState.Error(
                        error.message ?: "Failed to cancel booking"
                    )
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = BookingUiState.Idle
    }
}

sealed class BookingUiState {
    object Idle : BookingUiState()
    object Loading : BookingUiState()
    object Success : BookingUiState()
    data class BookingCreated(
        val bookingId: Int,
        val bookingReference: String,
        val message: String
    ) : BookingUiState()
    data class BookingCancelled(val message: String) : BookingUiState()
    data class Error(val message: String) : BookingUiState()
}