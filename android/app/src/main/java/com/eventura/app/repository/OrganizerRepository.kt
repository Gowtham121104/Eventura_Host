package com.eventura.app.repository

import com.eventura.app.data.models.organizer.*
import com.eventura.app.network.OrganizerApiService
import com.eventura.app.network.OrganizerProfileData
import com.eventura.app.network.UpdateOrganizerProfileRequest
import com.eventura.app.network.DashboardData
import com.eventura.app.network.DashboardStatsData
import com.eventura.app.network.PaginatedResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log

@Singleton
class OrganizerRepository @Inject constructor(
    private val apiService: OrganizerApiService
) {
    private val TAG = "OrganizerRepository"

    /* ================= DASHBOARD ================= */

    suspend fun getDashboardStats(): Result<DashboardData> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getDashboardStats()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Dashboard data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch dashboard stats"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching dashboard stats", e)
            Result.failure(e)
        }
    }

    // ✅ NEW: Get real-time dashboard statistics
    suspend fun getRealDashboardStats(): Result<DashboardStatsData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching real dashboard stats...")
            val response = apiService.getRealDashboardStats()

            Log.d(TAG, "Response code: ${response.code()}")

            if (response.isSuccessful && response.body()?.success == true) {
                val stats = response.body()!!.data
                if (stats != null) {
                    Log.d(TAG, "Stats fetched - Today: ${stats.activeTasksToday}, Events: ${stats.totalEvents}")
                    Result.success(stats)
                } else {
                    Result.failure(Exception("Dashboard stats data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch stats"
                Log.e(TAG, "Failed: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching real dashboard stats", e)
            Result.failure(e)
        }
    }

    /* ================= EVENTS ================= */

    suspend fun getEvents(
        status: String? = null,
        category: String? = null,
        search: String? = null,
        page: Int = 1,
        perPage: Int = 10
    ): Result<PaginatedResponse<OrganizerEvent>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getEvents(status, category, search, page, perPage)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Events data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch events"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching events", e)
            Result.failure(e)
        }
    }

    /* ================= PACKAGES ================= */

    suspend fun getPackages(
        organizerId: String? = null,
        eventType: String? = null,
        page: Int = 1,
        perPage: Int = 20
    ): Result<List<OrganizerPackage>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPackages(organizerId, eventType, page, perPage)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Packages data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch packages"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching packages", e)
            Result.failure(e)
        }
    }

    suspend fun getPackageById(packageId: Int): Result<OrganizerPackage> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getPackageById(packageId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Package data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Package not found"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching package by ID", e)
            Result.failure(e)
        }
    }

    suspend fun updatePackage(packageData: OrganizerPackage): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updatePackage(packageData)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                val errorMessage = response.body()?.message ?: "Failed to update package"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating package", e)
            Result.failure(e)
        }
    }

    /* ================= SERVICES ================= */

    suspend fun getServices(): Result<List<OrganizerService>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getServices()
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Services data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch services"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching services", e)
            Result.failure(e)
        }
    }

    suspend fun getServiceById(serviceId: Int): Result<OrganizerService> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getServiceById(serviceId)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Service data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Service not found"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching service by ID", e)
            Result.failure(e)
        }
    }

    suspend fun updateService(serviceData: UpdateServiceRequest): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.updateService(serviceData)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                val errorMessage = response.body()?.message ?: "Failed to update service"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating service", e)
            Result.failure(e)
        }
    }

    suspend fun toggleServiceStatus(serviceId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val request = ToggleServiceStatusRequest(serviceId)
            val response = apiService.toggleServiceStatus(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(Unit)
            } else {
                val errorMessage = response.body()?.message ?: "Failed to toggle service status"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error toggling service status", e)
            Result.failure(e)
        }
    }

    /* ================= BOOKINGS ================= */

    suspend fun getBookingRequests(
        status: String? = null,
        page: Int = 1,
        perPage: Int = 10
    ): Result<PaginatedResponse<BookingRequest>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getBookingRequests(status, page, perPage)
            if (response.isSuccessful && response.body()?.success == true) {
                val data = response.body()!!.data
                if (data != null) {
                    Result.success(data)
                } else {
                    Result.failure(Exception("Booking requests data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch booking requests"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching booking requests", e)
            Result.failure(e)
        }
    }

    /* ================= PROFILE ================= */

    /**
     * Fetch organizer profile from the users table
     */
    suspend fun getOrganizerProfile(): Result<OrganizerProfileData> = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Fetching organizer profile...")
            val response = apiService.getOrganizerProfile()

            Log.d(TAG, "Response code: ${response.code()}")
            Log.d(TAG, "Response body: ${response.body()}")

            if (response.isSuccessful && response.body()?.success == true) {
                val profileData = response.body()!!.data
                if (profileData != null) {
                    Log.d(TAG, "Profile fetched successfully: ${profileData.businessName}")
                    Result.success(profileData)
                } else {
                    Log.e(TAG, "Profile data is null")
                    Result.failure(Exception("Profile data is null"))
                }
            } else {
                val errorMessage = response.body()?.message ?: "Failed to fetch profile"
                Log.e(TAG, "Failed to fetch profile: $errorMessage")
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching organizer profile", e)
            Result.failure(e)
        }
    }

    /**
     * Update organizer profile in the users table
     */
    suspend fun updateOrganizerProfile(request: UpdateOrganizerProfileRequest): Result<OrganizerProfileData> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Updating organizer profile...")
                Log.d(TAG, "Request data: $request")

                val response = apiService.updateOrganizerProfile(request)

                Log.d(TAG, "Response code: ${response.code()}")
                Log.d(TAG, "Response body: ${response.body()}")

                if (response.isSuccessful && response.body()?.success == true) {
                    val profileData = response.body()!!.data
                    if (profileData != null) {
                        Log.d(TAG, "Profile updated successfully: ${profileData.businessName}")
                        Result.success(profileData)
                    } else {
                        Log.e(TAG, "Profile data is null after update")
                        Result.failure(Exception("Profile data is null"))
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to update profile"
                    Log.e(TAG, "Failed to update profile: $errorMessage")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error updating organizer profile", e)
                Result.failure(e)
            }
        }

    /**
     * Change password
     */
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Log.d(TAG, "Changing password...")

                // You need to add this method to your OrganizerApiService interface
                // Or use the existing endpoint if it's different
                val requestBody = mapOf(
                    "current_password" to currentPassword,
                    "new_password" to newPassword
                )

                val response = apiService.changePassword(requestBody)

                Log.d(TAG, "Response code: ${response.code()}")

                if (response.isSuccessful && response.body()?.success == true) {
                    Log.d(TAG, "Password changed successfully")
                    Result.success(Unit)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to change password"
                    Log.e(TAG, "Failed to change password: $errorMessage")
                    Result.failure(Exception(errorMessage))
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error changing password", e)
                Result.failure(e)
            }
        }
}