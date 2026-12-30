package com.eventura.app.viewmodel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.booking.PackageBookingItem
import com.eventura.app.network.BookingApi
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject

@HiltViewModel
class RecentBookingsViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val bookingApiService: BookingApi  // ✅ ADD THIS
) : ViewModel() {

    private val _bookings = MutableLiveData<List<PackageBookingItem>>()
    val bookings: LiveData<List<PackageBookingItem>> = _bookings

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // ✅ Create Retrofit with auth interceptor

    // ✅ REMOVED userId parameter - comes from token
    fun fetchBookings() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                _bookings.value = emptyList()

                Log.d("RecentBookingsVM", "Fetching bookings from token")

                val response = bookingApiService.getPackageBookings() // ✅ No userId

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _bookings.value = body.bookings
                        Log.d("RecentBookingsVM", "✅ Loaded ${body.bookings.size} bookings")
                    } else {
                        _errorMessage.value = "Failed to load bookings"
                    }
                } else {
                    _errorMessage.value = "Server error: ${response.code()}"
                }

            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                Log.e("RecentBookingsVM", "❌ ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}