package com.eventura.app.data.models.admin

import com.google.gson.annotations.SerializedName

/**
 * One row of the public service catalog (`get_services.php`).
 *
 * This is the admin's view of "every service in the system" — the endpoint is
 * unauthenticated and returns the full shared catalog, so the admin list is
 * never scoped down to a single organizer.
 */
data class AdminService(
    val id: Int,
    @SerializedName("service_name")
    val serviceName: String,
    val category: String,
    @SerializedName("vendor_name")
    val vendorName: String,
    val description: String? = null,
    @SerializedName("base_price")
    val basePrice: String? = null,
    @SerializedName("price_unit")
    val priceUnit: String? = null,
    val rating: String? = null,
    @SerializedName("review_count")
    val reviewCount: Int = 0,
    @SerializedName("service_image")
    val serviceImage: String? = null,
    @SerializedName("is_available")
    val isAvailable: Int = 1,
    /** Organizers toggle this independently of `is_available`. */
    @SerializedName("is_active")
    val isActive: Int = 1,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

/** `{ "success": true, "data": [ ... ] }` */
data class AdminServicesResponse(
    val success: Boolean,
    val data: List<AdminService> = emptyList(),
    val message: String? = null
)
