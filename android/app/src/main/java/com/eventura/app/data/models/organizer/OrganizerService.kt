package com.eventura.app.data.models.organizer

import com.google.gson.annotations.SerializedName

data class OrganizerService(
    val id: Int,
    val name: String,
    val description: String?,
    val category: String,
    @SerializedName("basePrice")  // ✅ Changed from "base_price" to "basePrice"
    val basePrice: Double,
    @SerializedName("imageUrl")  // ✅ Changed from "image_url" to "imageUrl"
    val imageUrl: String?,
    @SerializedName("isActive")  // ✅ Changed from "is_active" to "isActive"
    val isActive: Boolean,
    val features: List<String>,
    @SerializedName("totalBookings")  // ✅ Changed from "total_bookings" to "totalBookings"
    val totalBookings: Int,
    @SerializedName("avgRating")  // ✅ Changed from "avg_rating" to "avgRating"
    val avgRating: Double,
    @SerializedName("reviewCount")  // ✅ Changed from "review_count" to "reviewCount"
    val reviewCount: Int,
    @SerializedName("createdAt")  // ✅ Changed from "created_at" to "createdAt"
    val createdAt: String,
    @SerializedName("updatedAt")  // ✅ Changed from "updated_at" to "updatedAt"
    val updatedAt: String
)

data class OrganizerServicesResponse(
    val success: Boolean,
    val data: List<OrganizerService>,
    val total: Int
)

