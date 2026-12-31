package com.eventura.app.network

import com.eventura.app.data.models.client.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

object NotificationApiService_OLD {
    private val BASE_URL = "${RetrofitClient.BASE_URL}api/notifications"

    /**
     * This client uses HttpURLConnection rather than Retrofit, so it is NOT
     * covered by AuthInterceptor and would otherwise send no credentials.
     * The backend now rejects unauthenticated calls to the notification
     * write endpoints, so the bearer token is attached explicitly here.
     */
    private fun HttpURLConnection.authorize(token: String?) {
        if (!token.isNullOrBlank()) {
            setRequestProperty("Authorization", "Bearer $token")
        }
    }

    suspend fun getNotifications(
        userId: Int,
        category: NotificationCategory = NotificationCategory.ALL,
        authToken: String? = null
    ): Result<Pair<List<ClientNotification>, Int>> = withContext(Dispatchers.IO) {
        try {
            val url =
                URL("$BASE_URL/get_notifications.php?user_id=$userId&category=${category.name}")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.authorize(authToken)
            connection.setRequestProperty("Content-Type", "application/json")
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }

                val jsonResponse = JSONObject(response)
                if (jsonResponse.getBoolean("success")) {
                    val notificationsArray = jsonResponse.getJSONArray("notifications")
                    val unreadCount = jsonResponse.getInt("unread_count")
                    val notifications = mutableListOf<ClientNotification>()

                    for (i in 0 until notificationsArray.length()) {
                        val notifJson = notificationsArray.getJSONObject(i)
                        notifications.add(parseNotification(notifJson))
                    }

                    Result.success(Pair(notifications, unreadCount))
                } else {
                    Result.failure(Exception(jsonResponse.getString("message")))
                }
            } else {
                Result.failure(Exception("HTTP Error: $responseCode"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun markAsRead(
        notificationId: String,
        userId: Int,
        authToken: String? = null
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL/mark_notification_read.php")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.authorize(authToken)
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val jsonBody = JSONObject().apply {
                put("notification_id", notificationId)
                put("user_id", userId)
            }

            OutputStreamWriter(connection.outputStream).use {
                it.write(jsonBody.toString())
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }

                val jsonResponse = JSONObject(response)
                Result.success(jsonResponse.getBoolean("success"))
            } else {
                Result.failure(Exception("HTTP Error: $responseCode"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun markAllAsRead(
        userId: Int,
        authToken: String? = null
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val url = URL("$BASE_URL/mark_all_read.php")
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.authorize(authToken)
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.connectTimeout = 10000
            connection.readTimeout = 10000

            val jsonBody = JSONObject().apply {
                put("user_id", userId)
            }

            OutputStreamWriter(connection.outputStream).use {
                it.write(jsonBody.toString())
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream)).use {
                    it.readText()
                }

                val jsonResponse = JSONObject(response)
                Result.success(jsonResponse.getBoolean("success"))
            } else {
                Result.failure(Exception("HTTP Error: $responseCode"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    private fun parseNotification(json: JSONObject): ClientNotification {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

        val rawPriority = json.optString("priority", "NORMAL")

        val mappedPriority = when (rawPriority.uppercase()) {
            "HIGH", "URGENT" -> NotificationPriority.URGENT
            "IMPORTANT" -> NotificationPriority.IMPORTANT
            "NORMAL" -> NotificationPriority.NORMAL
            "LOW" -> NotificationPriority.LOW
            else -> NotificationPriority.NORMAL
        }

        val rawType = json.optString("type", "SYSTEM")
        val mappedType = try {
            NotificationType.valueOf(rawType)
        } catch (e: Exception) {
            NotificationType.SYSTEM
        }

        return ClientNotification(
            id = json.getString("id"),
            type = mappedType,
            priority = mappedPriority,
            title = json.optString("title", ""),
            message = json.optString("message", ""),
            timestamp = try {
                dateFormat.parse(json.optString("timestamp")) ?: Date()
            } catch (e: Exception) {
                Date()
            },
            isRead = json.optInt("is_read", 0) == 1,
            actionUrl = json.optionalString("action_url"),
            actionLabel = json.optionalString("action_label"),
            imageUrl = json.optionalString("image_url"),
            relatedEventId = json.optionalString("related_event_id"),
            relatedBookingId = json.optionalString("related_booking_id")
        )
    }

    /**
     * `optString()` renders a JSON `null` as the literal text "null" on modern
     * Android, which would surface as a button reading "null" in the UI.
     * Everything blank — or literally "null" — is treated as absent.
     */
    private fun JSONObject.optionalString(name: String): String? =
        optString(name, "")
            .trim()
            .takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
}