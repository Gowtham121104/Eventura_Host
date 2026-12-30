package com.eventura.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eventura.app.data.models.booking.BookingStatus

@Composable
fun BookingStatusBadge(
    status: BookingStatus,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, statusText, emoji) = when (status) {
        BookingStatus.PENDING -> Tuple4(
            Color(0xFFFFF3E0),
            Color(0xFFE65100),
            "Pending Approval",
            "⏳"
        )
        BookingStatus.CONFIRMED -> Tuple4(
            Color(0xFFE8F5E9),
            Color(0xFF2E7D32),
            "Confirmed",
            "✅"
        )
        BookingStatus.REJECTED -> Tuple4(
            Color(0xFFFFEBEE),
            Color(0xFFC62828),
            "Rejected",
            "❌"
        )
        BookingStatus.CANCELLED -> Tuple4(
            Color(0xFFF5F5F5),
            Color(0xFF616161),
            "Cancelled",
            "🚫"
        )
        BookingStatus.COMPLETED -> Tuple4(
            Color(0xFFE3F2FD),
            Color(0xFF1565C0),
            "Completed",
            "🎉"
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = emoji,
                fontSize = 16.sp
            )
            Text(
                text = statusText,
                color = textColor,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

// Helper data class for tuple
private data class Tuple4<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)