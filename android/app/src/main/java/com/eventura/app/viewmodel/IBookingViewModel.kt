package com.eventura.app.viewmodel

import androidx.lifecycle.LiveData
import com.eventura.app.data.models.client.CustomerInfo
import com.eventura.app.data.models.client.EventDetails

interface IBookingViewModel {
    val currentStep: LiveData<Int>
    val eventDetails: LiveData<EventDetails?>
    val customerInfo: LiveData<CustomerInfo?>
    val estimatedPrice: LiveData<Double?>
    val serviceName: LiveData<String?>
    val isLoading: LiveData<Boolean>
    val errorMessage: LiveData<String?>
    val bookingSuccess: LiveData<Boolean>

    fun nextStep()
    fun previousStep()
    fun updateEventDetails(eventDetails: EventDetails)
    fun updateCustomerInfo(customerInfo: CustomerInfo)
    fun updateSpecialRequirements(requirements: String?)
    fun submitBooking()
}