package com.eventura.app.data.api

import com.eventura.app.data.models.rag.RagRequest
import com.eventura.app.data.models.rag.RagResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit API interface for RAG recommendation service
 */
interface RagApiService {

    @POST("rag/recommend")
    suspend fun getRecommendations(
        @Body request: RagRequest
    ): Response<RagResponse>
}