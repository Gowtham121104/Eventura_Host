package com.eventura.app.data.models.organizer

data class OrganizerPackage(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val event_type: String,
    val rating: Double,
    val review_count: Int,
    val status: String,
    val image: String?,
    val inclusions: List<PackageInclusion>,
    val created_at: String,
    val updated_at: String?
)


data class PackageInclusion(
    val service_name: String,
    val description: String?,
    val quantity: Int
)

data class OrganizerPackagesResponse(
    val success: Boolean,
    val packages: List<OrganizerPackage>
)