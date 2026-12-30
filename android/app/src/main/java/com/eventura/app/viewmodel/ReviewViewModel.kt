package com.eventura.app.viewmodels

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.review.ReviewRequest
import com.eventura.app.network.ReviewApi
import com.eventura.app.network.RetrofitClient
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ReviewViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _reviewSuccess = MutableLiveData<Boolean>()
    val reviewSuccess: LiveData<Boolean> = _reviewSuccess

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    // Create Retrofit instance
    private val retrofit = Retrofit.Builder()
        .baseUrl("${RetrofitClient.BASE_URL}api/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val reviewApiService = retrofit.create(ReviewApi::class.java)

    fun submitReview(
        bookingType: String,
        bookingId: Int,
        rating: Int,
        comment: String?,
        vendorId: Int? = null,
        userId: Int = 1
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                Log.d("ReviewViewModel", "Submitting review: type=$bookingType, id=$bookingId, rating=$rating")

                val request = ReviewRequest(
                    booking_type = bookingType,
                    booking_id = bookingId,
                    user_id = userId,
                    vendor_id = vendorId,
                    rating = rating,
                    comment = comment
                )

                val response = reviewApiService.submitReview(request)

                Log.d("ReviewViewModel", "Response code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _reviewSuccess.value = true
                        Log.d("ReviewViewModel", "✅ Review submitted successfully")
                    } else {
                        _errorMessage.value = body.message
                        Log.e("ReviewViewModel", "❌ Review failed: ${body.message}")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _errorMessage.value = "Server error: ${response.code()}"
                    Log.e("ReviewViewModel", "❌ API Error: ${response.code()} - $errorBody")
                }

            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                Log.e("ReviewViewModel", "❌ Exception: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetReviewState() {
        _reviewSuccess.value = false
        _errorMessage.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}