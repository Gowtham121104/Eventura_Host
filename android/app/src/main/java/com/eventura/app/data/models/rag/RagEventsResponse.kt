package com.eventura.app.data.models.rag

import com.google.gson.annotations.SerializedName

/** One event category returned by `GET /rag/events`. */
data class RagEventCategory(
    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String? = null,

    /** Number of packages in the knowledge base for this event type. */
    @SerializedName("packageCount")
    val packageCount: Int = 0
)

/** Envelope for `GET /rag/events`. */
data class RagEventsResponse(
    @SerializedName("events")
    val events: List<RagEventCategory> = emptyList()
)
