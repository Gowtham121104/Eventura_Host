package com.eventura.app.data.models.booking

import com.google.gson.annotations.SerializedName

/**
 * Data class for creating a new booking request
 * This is what the client sends to the API
 */
data class BookingRequest(
    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("booking_type")
    val bookingType: String, // "event", "service", "package"

    @SerializedName("vendor_id")
    val vendorId: Int? = null,

    @SerializedName("service_id")
    val serviceId: String? = null,

    @SerializedName("package_id")
    val packageId: Int? = null,

    @SerializedName("service_name")
    val serviceName: String? = null,

    @SerializedName("vendor_name")
    val vendorName: String? = null,

    @SerializedName("event_type")
    val eventType: String, // "wedding", "birthday", etc.

    @SerializedName("event_name")
    val eventName: String? = null,

    @SerializedName("event_date")
    val eventDate: String, // Format: YYYY-MM-DD

    @SerializedName("event_time")
    val eventTime: String, // Format: HH:MM

    @SerializedName("duration")
    val duration: String? = "4-8 hours",

    @SerializedName("venue")
    val venue: String,

    @SerializedName("guest_count")
    val guestCount: Int = 0,

    @SerializedName("customer_name")
    val customerName: String,

    @SerializedName("customer_phone")
    val customerPhone: String,

    @SerializedName("customer_email")
    val customerEmail: String,

    @SerializedName("alternate_phone")
    val alternatePhone: String? = null,

    @SerializedName("preferred_contact_method")
    val preferredContactMethod: String = "phone",

    @SerializedName("special_requirements")
    val specialRequirements: String? = null,

    @SerializedName("estimated_price")
    val estimatedPrice: Double = 0.0,

    @SerializedName("total_amount")
    val totalAmount: Double = 0.0
)