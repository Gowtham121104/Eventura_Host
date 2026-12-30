package com.eventura.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.booking.Booking
import com.eventura.app.repository.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingDetailViewModel @Inject constructor(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<BookingDetailUiState>(BookingDetailUiState.Idle)
    val uiState: StateFlow<BookingDetailUiState> = _uiState.asStateFlow()

    private val _booking = MutableStateFlow<Booking?>(null)
    val booking: StateFlow<Booking?> = _booking.asStateFlow()

    fun loadBookingDetails(bookingId: Int) {
        viewModelScope.launch {
            _uiState.value = BookingDetailUiState.Loading

            bookingRepository.getBookingById(bookingId).fold(
                onSuccess = { booking ->
                    _booking.value = booking
                    _uiState.value = BookingDetailUiState.Success
                },
                onFailure = { error ->
                    _uiState.value = BookingDetailUiState.Error(
                        error.message ?: "Failed to load booking details"
                    )
                }
            )
        }
    }

}

sealed class BookingDetailUiState {
    object Idle : BookingDetailUiState()
    object Loading : BookingDetailUiState()
    object Success : BookingDetailUiState()
    data class Error(val message: String) : BookingDetailUiState()
}