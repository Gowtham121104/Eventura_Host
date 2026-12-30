package com.eventura.app.data.repository

import android.util.Log
import com.eventura.app.data.models.rag.RagEventCategory
import com.eventura.app.data.models.rag.RagRequest
import com.eventura.app.data.models.rag.RagResponse
import com.eventura.app.data.remote.RagApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for RAG recommendation operations
 */
@Singleton
class RagRepository @Inject constructor(
    private val apiService: RagApiService
) {

    private val TAG = "RagRepository"

    /**
     * Get AI-powered recommendations from RAG server
     *
     * @param query User's search query
     * @param eventType Type of event (wedding, birthday, etc.)
     * @param budget Optional budget constraint
     * @param recommendedPackagesOnly Filter for recommended packages only
     * @param serviceCategory Optional service category filter
     * @return Result containing RagResponse or error
     */
    suspend fun getRecommendations(
        query: String,
        eventType: String,
        budget: Double? = null,
        recommendedPackagesOnly: Boolean = true,
        serviceCategory: String? = null
    ): Result<RagResponse> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "🔍 Fetching recommendations from RAG server...")
            Log.d(TAG, "Query: $query, EventType: $eventType, Budget: $budget")

            // Map event type to eventId format (e.g., "wedding" -> "event_wedding")
            val eventId = mapEventTypeToEventId(eventType)

            val request = RagRequest(
                query = query,
                eventId = eventId,
                budget = budget,
                recommendedPackagesOnly = recommendedPackagesOnly,
                serviceCategory = serviceCategory
            )

            Log.d(TAG, "📤 Request: $request")

            val response = apiService.getRecommendations(request)

            Log.d(TAG, "📥 Response code: ${response.code()}")

            if (response.isSuccessful && response.body() != null) {
                val ragResponse = response.body()!!
                Log.d(TAG, "✅ Success! Packages: ${ragResponse.packages.size}, Services: ${ragResponse.services.size}")
                Result.success(ragResponse)
            } else {
                val errorMsg = "RAG API Error: ${response.code()} - ${response.message()}"
                Log.e(TAG, "❌ $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Exception: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Map user-friendly event types to RAG event IDs
     *
     * NOTE: The ids must match the ones used when the FAISS indexes were built
     * (see eventura_rag/data/events.json). "conference" and "other" have no
     * dedicated id in the dataset - conferences are covered by event_corporate
     * ("Professional events such as conferences, seminars, meetings...").
     */
    private fun mapEventTypeToEventId(eventType: String): String {
        // Already a dataset id (launcher passes "event_wedding" straight through)
        if (eventType.startsWith("event_")) return eventType
        return when (eventType.lowercase().trim()) {
            "wedding", "weddings" -> "event_wedding"
            "birthday", "birthdays" -> "event_birthday"
            "corporate", "corporate event" -> "event_corporate"
            "conference", "conferences", "seminar", "seminars" -> "event_corporate"
            "party", "parties" -> "event_party"
            "celebration", "celebrations" -> "event_celebration"
            "anniversary", "anniversaries" -> "event_anniversary"
            "engagement", "engagements" -> "event_engagement"
            "graduation", "graduations" -> "event_graduation"
            "baby shower", "babyshower" -> "event_baby_shower"
            else -> "event_${eventType.lowercase().replace(" ", "_")}"
        }
    }

    /**
     * Fetch the event categories the knowledge base actually covers, with live
     * package counts. Used by the launcher so chips never offer event types
     * that return zero results.
     */
    suspend fun getEvents(): Result<List<RagEventCategory>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getEvents()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.events.filter { it.packageCount > 0 })
            } else {
                Result.failure(Exception("RAG API Error: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to fetch RAG events: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Test connection to RAG server
     */
    suspend fun testConnection(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getRecommendations(
                RagRequest(
                    query = "test",
                    eventId = "event_wedding",
                    budget = null,
                    recommendedPackagesOnly = true
                )
            )

            if (response.isSuccessful) {
                Log.d(TAG, "✅ RAG server connection successful")
                Result.success(true)
            } else {
                Log.e(TAG, "❌ RAG server returned error: ${response.code()}")
                Result.success(false)
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ RAG server connection failed: ${e.message}")
            Result.failure(e)
        }
    }
}
