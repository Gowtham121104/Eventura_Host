package com.eventura.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.client.*
import com.eventura.app.data.models.client.booking.CreateBookingRequest
import com.eventura.app.network.BookingApi
import com.eventura.app.utils.UserSessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val userSessionManager: UserSessionManager,
    private val bookingApiService: BookingApi  // ✅ INJECT THIS
) : ViewModel(), IBookingViewModel {

    // ... all existing LiveData declarations remain the same ...

    private val _serviceId = MutableLiveData<String?>()
    val serviceId: LiveData<String?> = _serviceId

    private val _serviceName = MutableLiveData<String?>()
    override val serviceName: LiveData<String?> = _serviceName

    private val _vendorId = MutableLiveData<String?>()
    val vendorId: LiveData<String?> = _vendorId

    private val _vendorName = MutableLiveData<String?>()
    val vendorName: LiveData<String?> = _vendorName

    private val _basePrice = MutableLiveData<Double?>()
    val basePrice: LiveData<Double?> = _basePrice

    private val _currentStep = MutableLiveData(1)
    override val currentStep: LiveData<Int> = _currentStep

    private val _eventDetails = MutableLiveData<EventDetails?>()
    override val eventDetails: LiveData<EventDetails?> = _eventDetails

    private val _specialRequirements = MutableLiveData<String?>()
    val specialRequirements: LiveData<String?> = _specialRequirements

    private val _customerInfo = MutableLiveData<CustomerInfo?>()
    override val customerInfo: LiveData<CustomerInfo?> = _customerInfo

    private val _estimatedPrice = MutableLiveData<Double?>(0.0)
    override val estimatedPrice: LiveData<Double?> = _estimatedPrice

    // StateFlow for dynamic pricing
    private val _guestCountFlow = MutableStateFlow(0)
    val guestCountFlow: StateFlow<Int> = _guestCountFlow.asStateFlow()

    private val _totalPriceFlow = MutableStateFlow(0.0)
    val totalPriceFlow: StateFlow<Double> = _totalPriceFlow.asStateFlow()

    private val _venuesFlow = MutableStateFlow<List<com.eventura.app.data.models.client.booking.Venue>>(emptyList())
    val venuesFlow: StateFlow<List<com.eventura.app.data.models.client.booking.Venue>> = _venuesFlow.asStateFlow()

    private val _selectedVenueFlow = MutableStateFlow<com.eventura.app.data.models.client.booking.Venue?>(null)
    val selectedVenueFlow: StateFlow<com.eventura.app.data.models.client.booking.Venue?> = _selectedVenueFlow.asStateFlow()

    fun selectVenue(venue: com.eventura.app.data.models.client.booking.Venue?) {
        _selectedVenueFlow.value = venue
        recalculateTotalPrice()
    }

    fun updateGuestCount(count: Int) {
        _guestCountFlow.value = count
        recalculateTotalPrice()
    }

    private fun recalculateTotalPrice() {
        val count = _guestCountFlow.value
        val perGuestPrice = 1000.0
        val baseEventPrice = count * perGuestPrice
        val venuePrice = _selectedVenueFlow.value?.amount ?: 0.0
        val total = baseEventPrice + venuePrice
        _totalPriceFlow.value = total
        _estimatedPrice.value = total
    }

    fun loadVenues() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val response = bookingApiService.getVenues()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _venuesFlow.value = body.data
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun addVenue(name: String, address: String, city: String, amount: Double, base64Image: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val request = com.eventura.app.data.models.client.booking.AddVenueRequest(
                    name = name,
                    address = address,
                    city = city,
                    amount = amount,
                    images = if (!base64Image.isNullOrBlank()) listOf(base64Image) else emptyList()
                )
                val response = bookingApiService.addVenue(request)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body["success"] == true) {
                        loadVenues()
                        onSuccess()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteVenue(id: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                val request = mapOf("id" to id)
                val response = bookingApiService.deleteVenue(request)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body["success"] == true) {
                        loadVenues()
                        onSuccess()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private val _isLoading = MutableLiveData(false)
    override val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    override val errorMessage: LiveData<String?> = _errorMessage

    private val _bookingSuccess = MutableLiveData(false)
    override val bookingSuccess: LiveData<Boolean> = _bookingSuccess

    // ❌ DELETE THESE LINES:
    // private val retrofit = Retrofit.Builder()...
    // private val bookingApiService = retrofit.create(BookingApi::class.java)

    fun initializeBooking(
        serviceId: String,
        serviceName: String,
        vendorId: String,
        vendorName: String,
        basePrice: Double
    ) {
        _serviceId.value = serviceId
        _serviceName.value = serviceName
        _vendorId.value = vendorId
        _vendorName.value = vendorName
        _basePrice.value = basePrice
        _estimatedPrice.value = basePrice
    }

    override fun nextStep() {
        val current = _currentStep.value ?: 1
        if (current < 4) {
            _currentStep.value = current + 1
        }
    }

    override fun previousStep() {
        val current = _currentStep.value ?: 1
        if (current > 1) {
            _currentStep.value = current - 1
        }
    }

    override fun updateEventDetails(eventDetails: EventDetails) {
        _eventDetails.value = eventDetails
        calculateEstimatedPrice(eventDetails.guestCount, eventDetails.duration)
    }

    override fun updateSpecialRequirements(requirements: String?) {
        _specialRequirements.value = requirements
    }

    override fun updateCustomerInfo(customerInfo: CustomerInfo) {
        _customerInfo.value = customerInfo
    }

    private fun calculateEstimatedPrice(guestCount: Int, duration: String) {
        val base = _basePrice.value ?: 0.0
        var total = base

        if (guestCount > 100) {
            total += base * 0.2
        } else if (guestCount > 50) {
            total += base * 0.1
        }

        if (duration.contains("Full day", ignoreCase = true) ||
            duration.contains("8", ignoreCase = true)) {
            total += base * 0.15
        }

        _estimatedPrice.value = total
    }

    override fun submitBooking() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                val userId = userSessionManager.getUserId()
                if (userId <= 0) {
                    _errorMessage.value = "User not logged in"
                    _isLoading.value = false
                    android.util.Log.e("BookingViewModel", "❌ User not logged in!")
                    return@launch
                }

                android.util.Log.d("BookingViewModel", "✅ User logged in with ID: $userId")

                val userIdInt = try {
                    userId.toInt()
                } catch (e: Exception) {
                    _errorMessage.value = "Invalid user ID"
                    _isLoading.value = false
                    android.util.Log.e("BookingViewModel", "❌ Invalid user ID: $userId")
                    return@launch
                }

                val eventDet = _eventDetails.value
                val customerInf = _customerInfo.value

                if (eventDet == null) {
                    _errorMessage.value = "Please complete event details"
                    _isLoading.value = false
                    return@launch
                }

                if (customerInf == null) {
                    _errorMessage.value = "Please complete customer information"
                    _isLoading.value = false
                    return@launch
                }

                val vendorIdInt = try {
                    _vendorId.value?.toInt() ?: 1
                } catch (e: Exception) {
                    1
                }

                val serviceIdInt = try {
                    _serviceId.value?.toInt()
                } catch (e: Exception) {
                    null
                }

                val request = CreateBookingRequest(
                    user_id = userIdInt,
                    client_id = userIdInt,
                    vendor_id = vendorIdInt,
                    service_id = serviceIdInt,
                    service_name = _serviceName.value ?: "",
                    vendor_name = _vendorName.value ?: "",
                    event_type = eventDet.eventType.name,
                    event_name = eventDet.eventName,
                    event_date = formatDateForAPI(eventDet.eventDate),
                    event_time = formatTimeForAPI(eventDet.eventTime),
                    duration = eventDet.duration,
                    venue = eventDet.venue,
                    guest_count = eventDet.guestCount,
                    customer_name = customerInf.name,
                    customer_phone = customerInf.phone,
                    customer_email = customerInf.email,
                    alternate_phone = customerInf.alternatePhone,
                    preferred_contact_method = customerInf.preferredContactMethod.name,
                    special_requirements = _specialRequirements.value,
                    estimated_price = _estimatedPrice.value ?: 0.0
                )

                android.util.Log.d("BookingViewModel", "✅ Creating booking for user ID: $userIdInt")
                val response = bookingApiService.createBooking(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _bookingSuccess.value = true
                        _errorMessage.value = null
                        android.util.Log.d("BookingViewModel", "✅ Booking successful!")
                    } else {
                        _errorMessage.value = body.message
                        _bookingSuccess.value = false
                    }
                } else {
                    _errorMessage.value = "Server error: ${response.code()}"
                    _bookingSuccess.value = false
                }

            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                _bookingSuccess.value = false
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun formatDateForAPI(date: Date): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return format.format(date)
    }

    private fun formatTimeForAPI(timeString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
            val outputFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val date = inputFormat.parse(timeString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            "14:00:00"
        }
    }

    fun resetBooking() {
        _currentStep.value = 1
        _eventDetails.value = null
        _specialRequirements.value = null
        _customerInfo.value = null
        _bookingSuccess.value = false
        _errorMessage.value = null
        _estimatedPrice.value = _basePrice.value ?: 0.0
    }

    fun clearError() {
        _errorMessage.value = null
    }
}