package com.eventura.app.data.models.organizer

import com.google.gson.annotations.SerializedName

// Full update request
data class UpdateServiceRequest(
    @SerializedName("service_id")
    val serviceId: Int,
    val name: String,
    val description: String,
    val category: String,
    @SerializedName("base_price")
    val basePrice: Double,
    val features: List<String>
)

// Toggle status request
data class ToggleServiceStatusRequest(
    @SerializedName("service_id")
    val serviceId: Int,
    @SerializedName("is_active")
    val isActive: Boolean? = null
)