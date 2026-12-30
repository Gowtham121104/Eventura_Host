package com.eventura.app.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.client.*
import com.eventura.app.data.models.client.booking.CreatePackageBookingRequest
import com.eventura.app.network.PackageBookingApi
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
class PackageBookingViewModel @Inject constructor(
    private val userSessionManager: UserSessionManager,
    private val packageBookingApi: PackageBookingApi,
    private val bookingApiService: com.eventura.app.network.BookingApi
) : ViewModel(), IBookingViewModel {
    // Package and Vendor info
    private val _packageId = MutableLiveData<String?>()
    val packageId: LiveData<String?> = _packageId

    private val _packageName = MutableLiveData<String?>()
    val packageName: LiveData<String?> = _packageName

    private val _vendorId = MutableLiveData<String?>()
    val vendorId: LiveData<String?> = _vendorId

    private val _vendorName = MutableLiveData<String?>()
    val vendorName: LiveData<String?> = _vendorName

    private val _basePrice = MutableLiveData<Double?>()
    val basePrice: LiveData<Double?> = _basePrice

    // Current step in booking flow
    private val _currentStep = MutableLiveData(1)
    override val currentStep: LiveData<Int> = _currentStep

    // Event Details
    private val _eventDetails = MutableLiveData<EventDetails?>()
    override val eventDetails: LiveData<EventDetails?> = _eventDetails

    // Special Requirements
    private val _specialRequirements = MutableLiveData<String?>()
    val specialRequirements: LiveData<String?> = _specialRequirements

    // Customer Info
    private val _customerInfo = MutableLiveData<CustomerInfo?>()
    override val customerInfo: LiveData<CustomerInfo?> = _customerInfo

    // Estimated Price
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

    fun addVenue(name: String, address: String, city: String, amount: Double, images: List<String>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                android.util.Log.d("PackageBookingViewModel", "addVenue: Sending request for name=$name, city=$city, amount=$amount, imagesCount=${images.size}")
                val request = com.eventura.app.data.models.client.booking.AddVenueRequest(
                    name = name,
                    address = address,
                    city = city,
                    amount = amount,
                    images = images
                )
                val response = bookingApiService.addVenue(request)
                android.util.Log.d("PackageBookingViewModel", "addVenue: Response code = ${response.code()}")
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    android.util.Log.d("PackageBookingViewModel", "addVenue: Response body = $body")
                    if (body["success"] == true) {
                        android.util.Log.d("PackageBookingViewModel", "addVenue: Success! Reloading venues...")
                        loadVenues()
                        onSuccess()
                    } else {
                        val errMsg = body["message"]?.toString() ?: "Unknown error"
                        _errorMessage.value = errMsg
                        android.util.Log.e("PackageBookingViewModel", "addVenue: Server returned success = false. Message = $errMsg")
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Server error"
                    _errorMessage.value = "Failed to save: $errorBody"
                    android.util.Log.e("PackageBookingViewModel", "addVenue: Request failed. Code = ${response.code()}, Error = $errorBody")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
                android.util.Log.e("PackageBookingViewModel", "addVenue: Exception occurred", e)
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun editVenue(
        id: Int,
        name: String,
        address: String,
        city: String,
        amount: Double,
        deletedImages: List<String>,
        newImages: List<String>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                android.util.Log.d("PackageBookingViewModel", "editVenue: Sending request for id=$id, name=$name, deletedCount=${deletedImages.size}, newCount=${newImages.size}")
                val request = com.eventura.app.data.models.client.booking.EditVenueRequest(
                    id = id,
                    name = name,
                    address = address,
                    city = city,
                    amount = amount,
                    deleted_images = deletedImages,
                    new_images = newImages
                )
                val response = bookingApiService.editVenue(request)
                android.util.Log.d("PackageBookingViewModel", "editVenue: Response code = ${response.code()}")
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    android.util.Log.d("PackageBookingViewModel", "editVenue: Response body = $body")
                    if (body["success"] == true) {
                        android.util.Log.d("PackageBookingViewModel", "editVenue: Success! Reloading venues...")
                        loadVenues()
                        onSuccess()
                    } else {
                        val errMsg = body["message"]?.toString() ?: "Unknown error"
                        _errorMessage.value = errMsg
                        android.util.Log.e("PackageBookingViewModel", "editVenue: Server returned success = false. Message = $errMsg")
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "Server error"
                    _errorMessage.value = "Failed to update: $errorBody"
                    android.util.Log.e("PackageBookingViewModel", "editVenue: Request failed. Code = ${response.code()}, Error = $errorBody")
                }
            } catch (e: Exception) {
                _errorMessage.value = "Error: ${e.localizedMessage}"
                android.util.Log.e("PackageBookingViewModel", "editVenue: Exception occurred", e)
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

    // Loading state
    private val _isLoading = MutableLiveData(false)
    override val isLoading: LiveData<Boolean> = _isLoading

    // Error message
    private val _errorMessage = MutableLiveData<String?>()
    override val errorMessage: LiveData<String?> = _errorMessage

    // Booking success
    private val _bookingSuccess = MutableLiveData(false)
    override val bookingSuccess: LiveData<Boolean> = _bookingSuccess

    // Map packageName to serviceName for interface
    override val serviceName: LiveData<String?> = _packageName

    // Retrofit instance with logging



    fun initializeBooking(
        packageId: String,
        packageName: String,
        vendorId: String,
        vendorName: String,
        basePrice: Double
    ) {
        _packageId.value = packageId
        _packageName.value = packageName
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

    fun submitPackageBookingFromReview(
        packageId: String,
        packageName: String,
        vendorId: String,
        vendorName: String,
        clientName: String,
        clientEmail: String,
        clientPhone: String,
        eventDate: String,
        eventTime: String,
        venue: String,
        guestCount: Int,
        specialRequirements: String,
        totalAmount: Double,
        selectedServices: List<String>,
        venueName: String? = null,
        venueAddress: String? = null,
        venueCity: String? = null,
        venueType: String? = null,
        numberOfGuests: Int? = null
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _errorMessage.value = null

                // ✅ Check if user is logged in
                val userId = userSessionManager.getUserId()
                if (userId <= 0) {
                    _errorMessage.value = "Please log in to book events"
                    _isLoading.value = false
                    android.util.Log.e("PackageBookingVM", "❌ User not logged in! userId=$userId")
                    return@launch
                }

                android.util.Log.d("PackageBookingVM", "✅ User logged in with ID: $userId")

                val vendorIdInt = try {
                    vendorId.toInt()
                } catch (e: Exception) {
                    1
                }

                val packageIdInt = try {
                    packageId.toInt()
                } catch (e: Exception) {
                    null
                }

                val request = CreatePackageBookingRequest(
                    user_id = vendorIdInt,     // ✅ CHANGED - Organizer/vendor ID
                    client_id = userId,         // ✅ ADDED - Client who is booking
                    vendor_id = vendorIdInt,
                    package_id = packageIdInt,
                    package_name = packageName,
                    vendor_name = vendorName,
                    event_type = "Package",
                    event_name = "",
                    event_date = eventDate,
                    event_time = eventTime,
                    duration = "Full day",
                    venue = venue,
                    guest_count = guestCount,
                    customer_name = clientName,
                    customer_phone = clientPhone,
                    customer_email = clientEmail,
                    alternate_phone = null,
                    preferred_contact_method = "PHONE",
                    special_requirements = specialRequirements,
                    estimated_price = totalAmount,
                    venue_name = venueName,
                    venue_address = venueAddress,
                    venue_city = venueCity,
                    venue_type = venueType,
                    number_of_guests = numberOfGuests
                )

                android.util.Log.d("PackageBookingVM", "Review Screen - Sending request: $request")

                val response = packageBookingApi.createPackageBooking(request)

                android.util.Log.d("PackageBookingVM", "Response code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _bookingSuccess.value = true
                        _errorMessage.value = null
                        android.util.Log.d("PackageBookingVM", "✅ Booking successful: ${body.booking_reference}")
                    } else {
                        _errorMessage.value = body.message
                        _bookingSuccess.value = false
                        android.util.Log.e("PackageBookingVM", "❌ Booking failed: ${body.message}")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _errorMessage.value = "Server error: ${response.code()}"
                    _bookingSuccess.value = false
                    android.util.Log.e("PackageBookingVM", "❌ API Error: ${response.code()} - $errorBody")
                }

            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                _bookingSuccess.value = false
                android.util.Log.e("PackageBookingVM", "❌ Exception: ${e.message}", e)
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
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
                // Check if user is logged in
                val userId = userSessionManager.getUserId()
                if (userId <= 0) {
                    _errorMessage.value = "Please log in to book events"
                    _isLoading.value = false
                    android.util.Log.e("PackageBookingVM", "❌ User not logged in! userId=$userId")
                    return@launch
                }

                android.util.Log.d("PackageBookingVM", "✅ User logged in with ID: $userId")
                _errorMessage.value = null

                val eventDet = _eventDetails.value
                val customerInf = _customerInfo.value

                if (eventDet == null) {
                    _errorMessage.value = "Please complete event details"
                    _isLoading.value = false
                    android.util.Log.e("PackageBookingVM", "Event details null")
                    return@launch
                }

                if (customerInf == null) {
                    _errorMessage.value = "Please complete customer information"
                    _isLoading.value = false
                    android.util.Log.e("PackageBookingVM", "Customer info null")
                    return@launch
                }

                val vendorIdInt = try {
                    _vendorId.value?.toInt() ?: 1
                } catch (e: Exception) {
                    1
                }

                val packageIdInt = try {
                    _packageId.value?.toInt()
                } catch (e: Exception) {
                    null
                }

                val request = CreatePackageBookingRequest(
                    user_id = vendorIdInt,     // ✅ CHANGED - Organizer/vendor ID
                    client_id = userId,         // ✅ ADDED - Client who is booking
                    vendor_id = vendorIdInt,
                    package_id = packageIdInt,
                    package_name = _packageName.value ?: "",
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

                android.util.Log.d("PackageBookingVM", "Sending request: $request")

                val response = packageBookingApi.createPackageBooking(request)

                android.util.Log.d("PackageBookingVM", "Response code: ${response.code()}")

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        _bookingSuccess.value = true
                        _errorMessage.value = null
                        android.util.Log.d("PackageBookingVM", "✅ Booking successful: ${body.booking_reference}")
                    } else {
                        _errorMessage.value = body.message
                        _bookingSuccess.value = false
                        android.util.Log.e("PackageBookingVM", "❌ Booking failed: ${body.message}")
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    _errorMessage.value = "Server error: ${response.code()}"
                    _bookingSuccess.value = false
                    android.util.Log.e("PackageBookingVM", "❌ API Error: ${response.code()} - $errorBody")
                }

            } catch (e: Exception) {
                _errorMessage.value = "Network error: ${e.message}"
                _bookingSuccess.value = false
                android.util.Log.e("PackageBookingVM", "❌ Exception: ${e.message}", e)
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