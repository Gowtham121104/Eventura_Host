package com.eventura.app.ui.organizer.bookings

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
import com.eventura.app.ui.components.BookingStatusBadge
import com.eventura.app.viewmodel.AdminBookingViewModel
import com.eventura.app.viewmodel.AdminBookingUiState
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingRequestsScreen(
    onBackClick: () -> Unit = {},
    onBookingClick: (Booking) -> Unit = {},
    viewModel: AdminBookingViewModel = hiltViewModel()
) {
    // Load pending bookings on init
    LaunchedEffect(Unit) {
        viewModel.loadPendingBookings()
    }

    val uiState by viewModel.uiState.collectAsState()
    val pendingBookings by viewModel.pendingBookings.collectAsState()
    var showApprovalDialog by remember { mutableStateOf(false) }
    var showRejectionDialog by remember { mutableStateOf(false) }
    var selectedBooking by remember { mutableStateOf<Booking?>(null) }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Today", "This Week", "This Month")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Booking Requests")
                        Text(
                            text = "${pendingBookings.size} pending requests",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Filter */ }) {
                        Icon(Icons.Default.FilterList, "Filter", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.loadPendingBookings() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFF5F5F5))
        ) {
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        leadingIcon = if (selectedFilter == filter) {
                            { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            // Content
            when (uiState) {
                is AdminBookingUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("Loading booking requests...")
                        }
                    }
                }

                is AdminBookingUiState.Error -> {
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
                                text = (uiState as AdminBookingUiState.Error).message,
                                color = Color.Red
                            )
                            Button(onClick = { viewModel.loadPendingBookings() }) {
                                Icon(Icons.Default.Refresh, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Retry")
                            }
                        }
                    }
                }

                else -> {
                    val filteredBookings = filterBookings(pendingBookings, selectedFilter)

                    if (filteredBookings.isEmpty()) {
                        EmptyRequestsState()
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filteredBookings) { booking ->
                                BookingRequestCard(
                                    booking = booking,
                                    onApprove = {
                                        selectedBooking = booking
                                        showApprovalDialog = true
                                    },
                                    onReject = {
                                        selectedBooking = booking
                                        showRejectionDialog = true
                                    },
                                    onClick = { onBookingClick(booking) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ✅ Dialogs placed OUTSIDE Scaffold
    // Approval Dialog
    if (showApprovalDialog && selectedBooking != null) {
        ApprovalDialog(
            booking = selectedBooking!!,
            onDismiss = {
                showApprovalDialog = false
                selectedBooking = null
            },
            onConfirm = { remarks, modifiedPrice ->
                viewModel.approveBooking(
                    bookingId = selectedBooking!!.id,
                    remarks = remarks,
                    modifiedPrice = modifiedPrice
                )
                showApprovalDialog = false
                selectedBooking = null
            }
        )
    }

    // Rejection Dialog
    if (showRejectionDialog && selectedBooking != null) {
        RejectionDialog(
            booking = selectedBooking!!,
            onDismiss = {
                showRejectionDialog = false
                selectedBooking = null
            },
            onConfirm = { reason ->
                viewModel.rejectBooking(
                    bookingId = selectedBooking!!.id,
                    rejectionReason = reason
                )
                showRejectionDialog = false
                selectedBooking = null
            }
        )
    }
}

@Composable
private fun BookingRequestCard(
    booking: Booking,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Customer Name + Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.customerName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = booking.bookingReference,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                BookingStatusBadge(status = booking.getStatusEnum())
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Event Details
            InfoRow(
                icon = Icons.Default.Event,
                label = "Event",
                value = booking.eventName ?: "Unnamed Event"
            )

            InfoRow(
                icon = Icons.Default.CalendarToday,
                label = "Date",
                value = formatBookingDate(booking.eventDate)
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

            InfoRow(
                icon = Icons.Default.People,
                label = "Guests",
                value = "${booking.guestCount} people"
            )

            booking.packageName?.let {
                InfoRow(
                    icon = Icons.Default.CardGiftcard,
                    label = "Package",
                    value = it
                )
            }

            booking.specialRequirements?.let {
                InfoRow(
                    icon = Icons.Default.Notes,
                    label = "Requirements",
                    value = it
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Contact Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Phone,
                            null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            booking.customerPhone,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Email,
                            null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            booking.customerEmail,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Price + Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Requested Amount",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Text(
                        text = "₹${booking.totalAmount.toInt()}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onReject,
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFD32F2F)
                        )
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Reject")
                    }

                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32)
                        )
                    ) {
                        Icon(
                            Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Approve")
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
        verticalAlignment = Alignment.Top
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
            color = Color.Gray,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EmptyRequestsState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.EventBusy,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = Color.Gray
            )
            Text(
                text = "No Pending Requests",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = "All booking requests have been processed",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

private fun filterBookings(bookings: List<Booking>, filter: String): List<Booking> {
    val now = Calendar.getInstance()
    return when (filter) {
        "Today" -> bookings.filter {
            isSameDay(parseDate(it.eventDate), now.time)
        }
        "This Week" -> bookings.filter {
            isThisWeek(parseDate(it.eventDate))
        }
        "This Month" -> bookings.filter {
            isThisMonth(parseDate(it.eventDate))
        }
        else -> bookings
    }
}

private fun parseDate(dateString: String): Date {
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString) ?: Date()
    } catch (e: Exception) {
        Date()
    }
}

private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance().apply { time = date1 }
    val cal2 = Calendar.getInstance().apply { time = date2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun isThisWeek(date: Date): Boolean {
    val cal = Calendar.getInstance().apply { time = date }
    val now = Calendar.getInstance()
    return cal.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR) &&
            cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
}

private fun isThisMonth(date: Date): Boolean {
    val cal = Calendar.getInstance().apply { time = date }
    val now = Calendar.getInstance()
    return cal.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
            cal.get(Calendar.YEAR) == now.get(Calendar.YEAR)
}

private fun formatBookingDate(dateString: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: Date())
    } catch (e: Exception) {
        dateString
    }
}