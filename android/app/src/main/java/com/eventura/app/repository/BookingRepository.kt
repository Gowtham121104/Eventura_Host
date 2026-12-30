package com.eventura.app.repository

import com.eventura.app.data.models.booking.*
import com.eventura.app.network.BookingApprovalApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepository @Inject constructor(
    private val bookingApprovalApiService: BookingApprovalApiService
) {

    suspend fun createBooking(request: BookingRequest): Result<BookingData> {
        return withContext(Dispatchers.IO) {
            try {
                android.util.Log.d("BookingRepository", "🔥 Creating booking request")
                android.util.Log.d("BookingRepository", "Request data: $request")

                val response = bookingApprovalApiService.createBookingWithApproval(request)

                android.util.Log.d("BookingRepository", "📡 Response code: ${response.code()}")
                android.util.Log.d("BookingRepository", "📡 Response message: ${response.message()}")

                if (!response.isSuccessful) {
                    val errorBody = response.errorBody()?.string()
                    android.util.Log.e("BookingRepository", "❌ Error response: $errorBody")
                }

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    android.util.Log.d("BookingRepository", "✅ Success: ${body.success}, Message: ${body.message}")
                    if (body.success && body.data != null) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(Exception("Failed to create booking: ${response.message()}"))
                }
            } catch (e: Exception) {
                android.util.Log.e("BookingRepository", "💥 Exception: ${e.message}", e)
                Result.failure(e)
            }
        }
    }

    // ✅ REMOVED userId parameter - token provides user ID
    suspend fun getClientBookings(
        clientId: Int? = null,
        status: String? = null,
        page: Int = 1,
        perPage: Int = 20
    ): Result<BookingListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = bookingApprovalApiService.getClientBookings(
                    clientId = clientId,
                    status = status,
                    page = page,
                    perPage = perPage
                )

                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to fetch bookings"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getBookingById(bookingId: Int): Result<Booking> {
        return withContext(Dispatchers.IO) {
            try {
                val response = bookingApprovalApiService.getBookingById(bookingId)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success && body.data != null) {
                        Result.success(body.data)
                    } else {
                        Result.failure(Exception(body.message ?: "Booking not found"))
                    }
                } else {
                    Result.failure(Exception("Failed to fetch booking details"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun cancelBooking(bookingId: Int, userId: Int): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val request = mapOf(
                    "booking_id" to bookingId,
                    "user_id" to userId
                )

                val response = bookingApprovalApiService.cancelBooking(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        Result.success(body.message)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(Exception("Failed to cancel booking"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getPendingBookings(
        status: String = "PENDING",
        bookingType: String? = null,
        clientId: Int? = null,
        dateFrom: String? = null,
        dateTo: String? = null,
        page: Int = 1,
        perPage: Int = 20
    ): Result<BookingListResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = bookingApprovalApiService.getPendingBookings(
                    status = status,
                    bookingType = bookingType,
                    clientId = clientId,
                    dateFrom = dateFrom,
                    dateTo = dateTo,
                    page = page,
                    perPage = perPage
                )

                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Failed to fetch pending bookings"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun approveBooking(
        bookingId: Int,
        remarks: String? = null,
        modifiedPrice: Double? = null,
        assignedOrganizerId: Int? = null
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val request = BookingApprovalRequest(
                    bookingId = bookingId,
                    action = "APPROVE",
                    remarks = remarks,
                    modifiedPrice = modifiedPrice,
                    assignedOrganizerId = assignedOrganizerId
                )

                val response = bookingApprovalApiService.updateBookingStatus(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        Result.success(body.message)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(Exception("Failed to approve booking"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun rejectBooking(
        bookingId: Int,
        rejectionReason: String,
        remarks: String? = null
    ): Result<String> {
        return withContext(Dispatchers.IO) {
            try {
                val request = BookingApprovalRequest(
                    bookingId = bookingId,
                    action = "REJECT",
                    rejectionReason = rejectionReason,
                    remarks = remarks
                )

                val response = bookingApprovalApiService.updateBookingStatus(request)

                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    if (body.success) {
                        Result.success(body.message)
                    } else {
                        Result.failure(Exception(body.message))
                    }
                } else {
                    Result.failure(Exception("Failed to reject booking"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}