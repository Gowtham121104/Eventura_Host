package com.eventura.app.ui.client.bookings

import androidx.compose.ui.graphics.Color
import com.eventura.app.data.models.booking.BookingStatus
import java.text.SimpleDateFormat
import java.util.*

fun formatBookingDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("EEEE, MMM dd, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}

fun formatDateTime(dateTimeString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
        val date = inputFormat.parse(dateTimeString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateTimeString
    }
}

fun getStatusBackgroundColor(status: BookingStatus): Color {
    return when (status) {
        BookingStatus.PENDING -> Color(0xFFFF6F00)
        BookingStatus.CONFIRMED -> Color(0xFF2E7D32)
        BookingStatus.REJECTED -> Color(0xFFD32F2F)
        BookingStatus.CANCELLED -> Color(0xFF757575)
        BookingStatus.COMPLETED -> Color(0xFF1976D2)
    }
}