package com.eventura.app.data.models.client.booking

import com.google.gson.annotations.SerializedName

data class Venue(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("address") val address: String,
    @SerializedName("city") val city: String,
    @SerializedName("image_path") val imagePath: String?,      // Legacy single image (backward compat)
    @SerializedName("amount") val amount: Double,
    @SerializedName("images") val images: List<String> = emptyList() // All images (new)
) {
    /** Returns all image paths, falling back to legacy imagePath if images is empty */
    fun allImages(): List<String> {
        return if (images.isNotEmpty()) images
        else if (!imagePath.isNullOrEmpty()) listOf(imagePath)
        else emptyList()
    }
}

data class VenueListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: List<Venue>
)

data class AddVenueRequest(
    val name: String,
    val address: String,
    val city: String,
    val amount: Double,
    val images: List<String> = emptyList()  // Base64 encoded images array
)

data class EditVenueRequest(
    val id: Int,
    val name: String,
    val address: String,
    val city: String,
    val amount: Double,
    val deleted_images: List<String> = emptyList(), // paths to delete
    val new_images: List<String> = emptyList()       // Base64 encoded new images
)
