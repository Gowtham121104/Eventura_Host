package com.eventura.app.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.client.BookingStats
import com.eventura.app.network.*
import com.eventura.app.utils.TokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.eventura.app.data.models.client.UpcomingEventData
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val tokenManager: TokenManager
) : ViewModel() {

    // ✅ Updated Retrofit setup with auth interceptor
    private val retrofit = Retrofit.Builder()
        .baseUrl("${RetrofitClient.BASE_URL}api/")  // ✅ IMPORTANT: Include /api/
        .addConverterFactory(GsonConverterFactory.create())
        .client(
            OkHttpClient.Builder()
                .addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                )
                .addInterceptor { chain ->
                    val token = tokenManager.getToken()
                    val request = if (token != null) {
                        android.util.Log.d("ProfileViewModel", "🔑 Adding token: $token")
                        chain.request().newBuilder()
                            .addHeader("Authorization", "Bearer $token")
                            .build()
                    } else {
                        android.util.Log.e("ProfileViewModel", "❌ No token found!")
                        chain.request()
                    }
                    chain.proceed(request)
                }
                .build()
        )
        .build()

    private val api = retrofit.create(ProfileApi::class.java)
    private val apiService = ProfileApiService(api)

    // ✅ ADD CLIENT API SERVICE
    private val clientApi = retrofit.create(ClientApiService::class.java)

    private val _profileData = MutableLiveData<UserData?>()
    val profileData: LiveData<UserData?> = _profileData

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _bookingStats = MutableStateFlow(BookingStats())
    val bookingStats: StateFlow<BookingStats> = _bookingStats.asStateFlow()

    private val _upcomingEvents = MutableStateFlow<List<UpcomingEventData>>(emptyList())
    val upcomingEvents: StateFlow<List<UpcomingEventData>> = _upcomingEvents.asStateFlow()

    fun loadUpcomingEvents() {
        viewModelScope.launch {
            try {
                android.util.Log.d("ProfileViewModel", "📅 Loading upcoming events...")

                val response = clientApi.getUpcomingEvents()

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _upcomingEvents.value = body.data
                        android.util.Log.d("ProfileViewModel", "✅ Loaded ${body.data.size} upcoming events")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "💥 Error loading events: ${e.message}", e)
            }
        }
    }
    // ✅ FIXED - Load booking stats
    fun loadBookingStats() {
        viewModelScope.launch {
            try {
                android.util.Log.d("ProfileViewModel", "📊 Loading booking stats...")

                val response = clientApi.getBookingStats()

                android.util.Log.d("ProfileViewModel", "📊 Stats response: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _bookingStats.value = body.data
                        android.util.Log.d("ProfileViewModel", "✅ Stats loaded: ${body.data}")
                    } else {
                        android.util.Log.e("ProfileViewModel", "❌ Stats error: ${body.message}")
                    }
                } else {
                    android.util.Log.e("ProfileViewModel", "❌ Stats failed: ${response.code()}")
                }
            } catch (e: Exception) {
                android.util.Log.e("ProfileViewModel", "💥 Error loading stats: ${e.message}", e)
            }
        }
    }

    fun loadProfile() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                Log.d("ProfileViewModel", "🔍 Loading profile from token")

                val response = apiService.getProfile()

                Log.d("ProfileViewModel", "📡 Response code: ${response.code()}")
                Log.d("ProfileViewModel", "📡 Response body: ${response.body()}")

                if (response.isSuccessful && response.body()?.success == true) {
                    _profileData.value = response.body()?.user
                    Log.d("ProfileViewModel", "✅ Profile loaded")
                } else {
                    val errorMsg = response.body()?.message ?: "Failed to load profile"
                    _errorMessage.value = errorMsg
                    Log.e("ProfileViewModel", "❌ Error: $errorMsg")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                Log.e("ProfileViewModel", "💥 Exception loading profile", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadProfileImage(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val response = apiService.uploadProfileImage(context, imageUri)

                if (response.isSuccessful && response.body()?.success == true) {
                    _errorMessage.value = "Profile image updated!"
                    loadProfile()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Failed to upload image"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Upload error: ${e.message}"
                Log.e("ProfileViewModel", "Upload image error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateProfile(name: String, email: String, phone: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val response = apiService.updateProfile(name, email, phone)

                if (response.isSuccessful && response.body()?.success == true) {
                    _errorMessage.value = "Profile updated successfully!"
                    _profileData.value = response.body()?.data
                    loadProfile()
                } else {
                    _errorMessage.value = response.body()?.message ?: "Failed to update profile"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Update error: ${e.message}"
                Log.e("ProfileViewModel", "Update profile error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun changePassword(currentPassword: String, newPassword: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val response = apiService.changePassword(currentPassword, newPassword)

                if (response.isSuccessful && response.body()?.success == true) {
                    _errorMessage.value = "Password changed successfully!"
                } else {
                    _errorMessage.value = response.body()?.message ?: "Failed to change password"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.message}"
                Log.e("ProfileViewModel", "Change password error", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}