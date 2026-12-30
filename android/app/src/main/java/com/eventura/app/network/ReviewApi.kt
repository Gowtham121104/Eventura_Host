package com.eventura.app.network

import com.eventura.app.data.models.review.ReviewRequest
import com.eventura.app.data.models.review.ReviewResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ReviewApi {

    @POST("submit_review.php")
    suspend fun submitReview(
        @Body request: ReviewRequest
    ): Response<ReviewResponse>
}