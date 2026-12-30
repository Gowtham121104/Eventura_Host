package com.eventura.app.repository

import android.util.Log
import com.eventura.app.data.models.subscription.*
import com.eventura.app.network.SubscriptionApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepository @Inject constructor(
    private val apiService: SubscriptionApiService
) {
    companion object {
        private const val TAG = "SubscriptionRepo"
    }

    /**
     * Get all available subscription plans
     */
    suspend fun getSubscriptionPlans(): Result<List<SubscriptionPlan>> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching subscription plans...")
            val response = apiService.getSubscriptionPlans()

            if (response.isSuccessful && response.body()?.success == true) {
                val plans = response.body()!!.data
                Log.d(TAG, "Successfully fetched ${plans.size} plans")
                Result.success(plans)
            } else {
                val errorMsg = response.body()?.message ?: "Failed to fetch plans"
                Log.e(TAG, "Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception fetching plans", e)
            Result.failure(e)
        }
    }

    /**
     * Get current user's subscription
     */
    suspend fun getUserSubscription(): Result<UserSubscriptionData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching user subscription...")
            val response = apiService.getUserSubscription()

            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                Log.d(TAG, "Has subscription: ${data.hasSubscription}")
                Result.success(data)
            } else {
                val errorMsg = response.body()?.message ?: "Failed to fetch subscription"
                Log.e(TAG, "Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception fetching user subscription", e)
            Result.failure(e)
        }
    }

    /**
     * Create new subscription
     */
    suspend fun createSubscription(
        planId: Int,
        paymentId: String?,
        orderId: String?
    ): Result<CreateSubscriptionData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Creating subscription for plan: $planId")
            val request = CreateSubscriptionRequest(
                planId = planId,
                paymentId = paymentId,
                orderId = orderId
            )

            val response = apiService.createSubscription(request)

            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data!!
                Log.d(TAG, "Subscription created successfully: ${data.subscriptionId}")
                Result.success(data)
            } else {
                val errorMsg = response.body()?.message ?: "Failed to create subscription"
                Log.e(TAG, "Error: $errorMsg")
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception creating subscription", e)
            Result.failure(e)
        }
    }
}