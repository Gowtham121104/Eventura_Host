package com.eventura.app.data.models.rag

import com.google.gson.annotations.SerializedName

/**
 * Response model from RAG recommendation API
 */
data class RagResponse(
    @SerializedName("eventId")
    val eventId: String,

    @SerializedName("query")
    val query: String,

    @SerializedName("packages")
    val packages: List<RagPackage> = emptyList(),

    @SerializedName("services")
    val services: List<RagService> = emptyList()
)

/**
 * Package recommendation from RAG
 */
data class RagPackage(
    @SerializedName("packageId")
    val packageId: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("price")
    val price: Double,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("reviewCount")
    val reviewCount: Int,

    @SerializedName("recommended")
    val recommended: Boolean = false,

    @SerializedName("description")
    val description: String? = null
)

/**
 * Service recommendation from RAG
 */
data class RagService(
    @SerializedName("serviceId")
    val serviceId: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("category")
    val category: String,

    @SerializedName("basePrice")
    val basePrice: Double,

    @SerializedName("rating")
    val rating: Float,

    @SerializedName("reviewCount")
    val reviewCount: Int,

    @SerializedName("vendorIds")
    val vendorIds: List<String> = emptyList(),

    @SerializedName("description")
    val description: String? = null
)
