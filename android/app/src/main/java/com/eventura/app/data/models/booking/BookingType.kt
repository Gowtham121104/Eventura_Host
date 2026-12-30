package com.eventura.app.data.models.booking

enum class BookingType {
    EVENT,
    SERVICE,
    PACKAGE;

    companion object {
        fun fromString(type: String): BookingType {
            return try {
                valueOf(type.uppercase())
            } catch (e: Exception) {
                SERVICE
            }
        }
    }
}