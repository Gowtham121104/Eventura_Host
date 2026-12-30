package com.eventura.app.data.models.organizer

data class Service(
    val id: String,
    val name: String,
    val description: String? = null,
    val category: String,
    val priceRange: PriceRange? = null, // This was causing the error
    val vendorId: String,
    val vendorName: String
)

data class PriceRange(
    val min: Double,
    val max: Double
) {
    fun average(): Double = (min + max) / 2
}