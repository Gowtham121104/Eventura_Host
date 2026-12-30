package com.eventura.app.data.models.booking

enum class BookingStatus {
    PENDING,
    CONFIRMED,
    REJECTED,
    CANCELLED,
    COMPLETED;

    companion object {
        fun fromString(status: String): BookingStatus {
            return try {
                valueOf(status.uppercase())
            } catch (e: Exception) {
                PENDING
            }
        }
    }
}