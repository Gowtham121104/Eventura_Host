package com.eventura.app.data.models.rag

import com.google.gson.annotations.SerializedName

/**
 * Request model for RAG recommendation API
 */
data class RagRequest(
    @SerializedName("query")
    val query: String,

    @SerializedName("eventId")
    val eventId: String,

    @SerializedName("budget")
    val budget: Double? = null,

    @SerializedName("recommendedPackagesOnly")
    val recommendedPackagesOnly: Boolean = true,

    @SerializedName("serviceCategory")
    val serviceCategory: String? = null
)