package com.eventura.app.data.models.client.booking

data class CreateBookingRequest(
    val user_id: Int?,
    val client_id: Int,      // ✅ ADD THIS if missing
    val vendor_id: Int,
    val service_id: Int? = null,
    val service_name: String,
    val vendor_name: String,
    val event_type: String,
    val event_name: String? = null,
    val event_date: String,
    val event_time: String,
    val duration: String,
    val venue: String,
    val guest_count: Int,
    val customer_name: String,
    val customer_phone: String,
    val customer_email: String,
    val alternate_phone: String? = null,
    val preferred_contact_method: String,
    val special_requirements: String? = null,
    val estimated_price: Double,
    val venue_name: String? = null,
    val venue_address: String? = null,
    val venue_city: String? = null,
    val venue_type: String? = null,
    val number_of_guests: Int? = null
)