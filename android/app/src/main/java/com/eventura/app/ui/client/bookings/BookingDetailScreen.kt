package com.eventura.app.ui.client.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.data.models.booking.Booking
import com.eventura.app.data.models.booking.BookingStatus
import com.eventura.app.ui.components.BookingStatusBadge
import com.eventura.app.viewmodel.BookingDetailViewModel
import com.eventura.app.viewmodel.BookingDetailUiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(
    bookingId: Int,
    onBackClick: () -> Unit,
    viewModel: BookingDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val booking by viewModel.booking.collectAsState()

    // Load booking details
    LaunchedEffect(bookingId) {
        viewModel.loadBookingDetails(bookingId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Details") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        when (uiState) {
            is BookingDetailUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is BookingDetailUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Error,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Red
                        )
                        Text(
                            text = (uiState as BookingDetailUiState.Error).message,
                            color = Color.Red
                        )
                        Button(onClick = { viewModel.loadBookingDetails(bookingId) }) {
                            Text("Retry")
                        }
                    }
                }
            }

            is BookingDetailUiState.Success -> {
                booking?.let { bookingData ->
                    BookingDetailContent(
                        booking = bookingData,
                        modifier = Modifier.padding(padding)
                    )
                }
            }

            else -> {
                // Idle state
            }
        }
    }
}

@Composable
private fun BookingDetailContent(
    booking: Booking,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status Card
        StatusCard(booking)

        // Event Information
        SectionCard(title = "Event Information") {
            DetailRow(
                icon = Icons.Default.Event,
                label = "Event Type",
                value = booking.eventType ?: "N/A"
            )
            DetailRow(
                icon = Icons.Default.Title,
                label = "Event Name",
                value = booking.eventName ?: booking.packageName ?: "N/A"
            )
            DetailRow(
                icon = Icons.Default.CalendarToday,
                label = "Date",
                value = formatBookingDate(booking.eventDate)
            )
            DetailRow(
                icon = Icons.Default.AccessTime,
                label = "Time",
                value = booking.eventTime
            )
            DetailRow(
                icon = Icons.Default.Schedule,
                label = "Duration",
                value = booking.duration ?: "N/A"
            )
        }

        // Venue & Guests
        SectionCard(title = "Venue & Guests") {
            DetailRow(
                icon = Icons.Default.LocationOn,
                label = "Venue",
                value = booking.venue
            )
            DetailRow(
                icon = Icons.Default.People,
                label = "Guest Count",
                value = "${booking.guestCount} guests"
            )
        }

        // Package/Service Details
        if (booking.packageName != null || booking.serviceName != null) {
            SectionCard(title = "Package/Service") {
                booking.packageName?.let {
                    DetailRow(
                        icon = Icons.Default.CardGiftcard,
                        label = "Package",
                        value = it
                    )
                }
                booking.serviceName?.let {
                    DetailRow(
                        icon = Icons.Default.BusinessCenter,
                        label = "Service",
                        value = it
                    )
                }
                booking.vendorName?.let {
                    DetailRow(
                        icon = Icons.Default.Store,
                        label = "Vendor",
                        value = it
                    )
                }
            }
        }

        // Customer Information
        SectionCard(title = "Customer Information") {
            DetailRow(
                icon = Icons.Default.Person,
                label = "Name",
                value = booking.customerName
            )
            DetailRow(
                icon = Icons.Default.Phone,
                label = "Phone",
                value = booking.customerPhone
            )
            DetailRow(
                icon = Icons.Default.Email,
                label = "Email",
                value = booking.customerEmail
            )
        }

        // Special Requirements
        if (!booking.specialRequirements.isNullOrBlank()) {
            SectionCard(title = "Special Requirements") {
                Text(
                    text = booking.specialRequirements,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // Price Information
        SectionCard(title = "Price Information") {
            DetailRow(
                icon = Icons.Default.AttachMoney,
                label = "Total Amount",
                value = "₹${booking.totalAmount.toInt()}"

            )

            booking.modifiedPrice?.let {
                DetailRow(
                    icon = Icons.Default.Edit,
                    label = "Modified Price",
                    value = "₹${it.toInt()}",
                    valueColor = MaterialTheme.colorScheme.secondary
                )
            }

            DetailRow(
                icon = Icons.Default.AccountBalance,
                label = "Final Amount",
                value = "₹${booking.getFinalPrice().toInt()}",
                valueColor = MaterialTheme.colorScheme.primary
            )
        }

        // Admin Remarks (if any)
        if (!booking.adminRemarks.isNullOrBlank()) {
            SectionCard(
                title = "Admin Remarks",
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = booking.adminRemarks,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // Rejection Reason (if rejected)
        if (booking.getStatusEnum() == BookingStatus.REJECTED && !booking.rejectionReason.isNullOrBlank()) {
            SectionCard(
                title = "Rejection Reason",
                containerColor = Color(0xFFFFEBEE)
            ) {
                Text(
                    text = booking.rejectionReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Red,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        // Booking Reference
        SectionCard(title = "Booking Reference") {
            Text(
                text = booking.bookingReference,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Text(
                text = "Created on ${formatDateTime(booking.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun StatusCard(booking: Booking) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = getStatusBackgroundColor(booking.getStatusEnum())
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BookingStatusBadge(
                status = booking.getStatusEnum(),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            Text(
                text = booking.eventName ?: booking.packageName ?: "Event Booking",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray,
                fontSize = 12.sp
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = valueColor
            )
        }
    }
}

