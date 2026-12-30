package com.eventura.app.network

import com.eventura.app.data.models.ai.AIRecommendationRequest
import com.eventura.app.data.models.ai.AIRecommendationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Health check response
 */
data class HealthResponse(val status: String)

/**
 * Main API service interface
 */
interface ApiService {

    @GET("health")
    suspend fun health(): Response<HealthResponse>

    // Removed register - use OrganizerApiService for organizer registration

    /**
     * Get AI-powered event recommendations based on user requirements
     */
    @POST("api/ai_recommendations.php?endpoint=get_recommendations")
    suspend fun getAIRecommendations(
        @Body request: AIRecommendationRequest
    ): AIRecommendationResponse
}