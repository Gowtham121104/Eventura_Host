package com.eventura.app.data.models

import com.google.gson.annotations.SerializedName

data class SpecialOffer(
    val id: Int,
    val title: String,
    val description: String?,
    @SerializedName("discount_percentage")
    val discountPercentage: Double?,
    @SerializedName("valid_from")
    val validFrom: String,
    @SerializedName("valid_until")
    val validUntil: String,
    @SerializedName("image_url")
    val imageUrl: String?,
    @SerializedName("package_id")
    val packageId: Int?,
    @SerializedName("package_name")
    val packageName: String?,
    @SerializedName("package_price")
    val packagePrice: Double?,
    @SerializedName("package_image")
    val packageImage: String?
)

data class SpecialOffersResponse(
    val success: Boolean,
    val data: List<SpecialOffer>
)