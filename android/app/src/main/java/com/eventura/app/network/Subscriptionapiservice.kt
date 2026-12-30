package com.eventura.app.network

import com.eventura.app.data.models.subscription.*
import retrofit2.Response
import retrofit2.http.*

interface SubscriptionApiService {

    @GET("subscription/get_plans.php")
    suspend fun getSubscriptionPlans(): Response<SubscriptionPlansResponse>

    @GET("subscription/get_user_subscription.php")
    suspend fun getUserSubscription(): Response<UserSubscriptionResponse>

    @POST("subscription/create_subscription.php")
    suspend fun createSubscription(
        @Body request: CreateSubscriptionRequest
    ): Response<CreateSubscriptionResponse>
}