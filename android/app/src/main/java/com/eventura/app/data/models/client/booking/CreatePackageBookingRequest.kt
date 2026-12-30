package com.eventura.app.data.models.client.booking

import com.google.gson.annotations.SerializedName

data class CreatePackageBookingRequest(
    @SerializedName("user_id")
    val user_id: Int,

    @SerializedName("client_id")  // ✅ ADD THIS
    val client_id: Int,            // ✅ ADD THIS

    @SerializedName("vendor_id")
    val vendor_id: Int,

    @SerializedName("package_id")
    val package_id: Int? = null,

    @SerializedName("package_name")
    val package_name: String,

    @SerializedName("vendor_name")
    val vendor_name: String,

    @SerializedName("event_type")
    val event_type: String,

    @SerializedName("event_name")
    val event_name: String? = null,

    @SerializedName("event_date")
    val event_date: String,

    @SerializedName("event_time")
    val event_time: String,

    @SerializedName("duration")
    val duration: String,

    @SerializedName("venue")
    val venue: String,

    @SerializedName("guest_count")
    val guest_count: Int,

    @SerializedName("customer_name")
    val customer_name: String,

    @SerializedName("customer_phone")
    val customer_phone: String,

    @SerializedName("customer_email")
    val customer_email: String,

    @SerializedName("alternate_phone")
    val alternate_phone: String? = null,

    @SerializedName("preferred_contact_method")
    val preferred_contact_method: String,

    @SerializedName("special_requirements")
    val special_requirements: String? = null,

    @SerializedName("estimated_price")
    val estimated_price: Double,

    @SerializedName("venue_name")
    val venue_name: String? = null,

    @SerializedName("venue_address")
    val venue_address: String? = null,

    @SerializedName("venue_city")
    val venue_city: String? = null,

    @SerializedName("venue_type")
    val venue_type: String? = null,

    @SerializedName("number_of_guests")
    val number_of_guests: Int? = null
)