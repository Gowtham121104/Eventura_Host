package com.eventura.app.repository

import com.eventura.app.data.models.client.ClientDashboardData
import com.eventura.app.network.ClientApiService
import com.eventura.app.data.models.SpecialOffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClientDashboardRepository @Inject constructor(
    private val clientApiService: ClientApiService
) {

    // ✅ REMOVED userId parameter - it comes from token now
    suspend fun getDashboardData(): Result<ClientDashboardData> {
        return withContext(Dispatchers.IO) {
            try {
                val response = clientApiService.getDashboardData() // ✅ No userId parameter

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(Exception("Failed to load dashboard data"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getSpecialOffers(): Result<List<SpecialOffer>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = clientApiService.getSpecialOffers()
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception("Failed to load offers"))
                    }
                } else {
                    Result.failure(Exception("Server error: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}