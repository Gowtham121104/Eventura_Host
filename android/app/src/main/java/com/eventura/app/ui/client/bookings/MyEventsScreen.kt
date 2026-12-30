package com.eventura.app.ui.client.bookings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.eventura.app.viewmodel.ClientBookingViewModel
import com.eventura.app.viewmodel.BookingUiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyEventsScreen(
    userId: Int,
    onBackClick: () -> Unit,
    onBookingClick: (Booking) -> Unit = {},
    viewModel: ClientBookingViewModel = hiltViewModel()
) {
    // Load bookings on init
    LaunchedEffect(userId) {
        android.util.Log.d("MyEvents", "🔥 Loading bookings for userId: $userId")
        viewModel.loadClientBookings(userId)  // ✅ Pass userId
    }

    val uiState by viewModel.uiState.collectAsState()
    val allBookings by viewModel.bookings.collectAsState()
    val pendingBookings by viewModel.pendingBookings.collectAsState()
    val confirmedBookings by viewModel.confirmedBookings.collectAsState()
    val completedBookings by viewModel.completedBookings.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Events") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Tab Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "All (${allBookings.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "⏳ Pending (${pendingBookings.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            "✅ Confirmed (${confirmedBookings.size})",
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = {
                        Text(
                            "🎉 Completed (${completedBookings.size})",
                            fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }

            // Content
            when (uiState) {
                is BookingUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is BookingUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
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
                                text = (uiState as BookingUiState.Error).message,
                                color = Color.Red
                            )
                            Button(onClick = { viewModel.loadClientBookings(userId) }) {  // ✅ Pass userId
                                Text("Retry")
                            }
                        }
                    }
                }

                else -> {
                    val bookingsToShow = when (selectedTab) {
                        0 -> allBookings
                        1 -> pendingBookings
                        2 -> confirmedBookings
                        3 -> completedBookings
                        else -> allBookings
                    }

                    if (bookingsToShow.isEmpty()) {
                        EmptyBookingsState(selectedTab)
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bookingsToShow) { booking ->
                                BookingCard(
                                    booking = booking,
                                    onClick = { onBookingClick(booking) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(
    booking: Booking,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Event Name + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.eventName ?: "Untitled Event",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.bookingReference,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                BookingStatusBadge(
                    status = booking.getStatusEnum()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Event Details
            InfoRow(
                icon = Icons.Default.CalendarToday,
                label = "Date",
                value = formatBookingDate(booking.eventDate)  // ✅ NEW
            )

            InfoRow(
                icon = Icons.Default.AccessTime,
                label = "Time",
                value = booking.eventTime
            )

            InfoRow(
                icon = Icons.Default.LocationOn,
                label = "Venue",
                value = booking.venue
            )

            booking.packageName?.let {
                InfoRow(
                    icon = Icons.Default.CardGiftcard,
                    label = "Package",
                    value = it
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Price + Action Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total Amount",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${booking.getFinalPrice().toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                when (booking.getStatusEnum()) {
                    BookingStatus.PENDING -> {
                        OutlinedButton(
                            onClick = onClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFE65100)
                            )
                        ) {
                            Icon(
                                Icons.Default.HourglassEmpty,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Waiting")
                        }
                    }

                    BookingStatus.CONFIRMED -> {
                        Button(
                            onClick = onClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF2E7D32)
                            )
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("View Details")
                        }
                    }

                    BookingStatus.REJECTED -> {
                        OutlinedButton(
                            onClick = onClick,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.Red
                            )
                        ) {
                            Text("See Reason")
                        }
                    }

                    BookingStatus.CANCELLED -> {
                        OutlinedButton(
                            onClick = onClick,
                            enabled = false
                        ) {
                            Text("Cancelled")
                        }
                    }

                    BookingStatus.COMPLETED -> {
                        Button(onClick = onClick) {
                            Icon(Icons.Default.RateReview, null)
                            Spacer(Modifier.width(4.dp))
                            Text("Review")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = Color.Gray
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun EmptyBookingsState(tabIndex: Int) {
    val (message, icon) = when (tabIndex) {
        1 -> "No pending bookings" to Icons.Default.HourglassEmpty
        2 -> "No confirmed events yet" to Icons.Default.EventAvailable
        3 -> "No completed events" to Icons.Default.CheckCircle
        else -> "No bookings yet" to Icons.Default.EventBusy
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = Color.Gray
            )
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = Color.Gray
            )
        }
    }
}
