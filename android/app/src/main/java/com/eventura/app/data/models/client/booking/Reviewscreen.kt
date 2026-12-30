package com.eventura.app.ui.client.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import android.util.Log
import androidx.compose.runtime.livedata.observeAsState
import com.eventura.app.data.models.client.ContactMethod
import com.eventura.app.data.models.organizer.EventCategory
import com.eventura.app.viewmodel.IBookingViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReviewScreen(
    viewModel: IBookingViewModel,
    onConfirm: () -> Unit,
    onBack: () -> Unit
) {
    Log.d("ReviewScreen", "ReviewScreen rendered")
    Log.d("ReviewScreen", "Service: ${viewModel.serviceName.value}")
    Log.d("ReviewScreen", "Event details: ${viewModel.eventDetails.value}")
    Log.d("ReviewScreen", "Customer info: ${viewModel.customerInfo.value}")

    val serviceName by viewModel.serviceName.observeAsState("")
    val eventDetails by viewModel.eventDetails.observeAsState()
    val customerInfo by viewModel.customerInfo.observeAsState()

    var agreedToTerms by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Review Your Booking",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Please verify all information before confirming",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        // Service Summary
        item {
            ReviewSection(
                title = "Service",
                icon = Icons.Filled.Business,
                color = Color(0xFF4CAF50)
            ) {
                Text(
                    text = serviceName ?: "Unknown Service",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Event Details Summary
        item {
            ReviewSection(
                title = "Event Details",
                icon = Icons.Filled.Event,
                color = Color(0xFF2196F3)
            ) {
                eventDetails?.let { details ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReviewItem("Event Type", getEventTypeDisplayName(details.eventType))
                        details.eventName?.let { name ->
                            ReviewItem("Event Name", name)
                        }
                        ReviewItem("Date", formatDate(details.eventDate))
                        ReviewItem("Time", details.eventTime ?: "Not specified")
                        ReviewItem("Duration", details.duration ?: "Not specified")
                        ReviewItem("Venue", details.venue ?: "Not specified")
                        ReviewItem("Guests", details.guestCount.toString())
                    }
                } ?: Text("No event details provided")
            }
        }

        // Contact Information Summary
        item {
            ReviewSection(
                title = "Contact Information",
                icon = Icons.Filled.Person,
                color = Color(0xFF9C27B0)
            ) {
                customerInfo?.let { info ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReviewItem("Name", info.name ?: "Not provided")
                        ReviewItem("Phone", info.phone ?: "Not provided")
                        ReviewItem("Email", info.email ?: "Not provided")
                        info.alternatePhone?.let { altPhone ->
                            if (altPhone.isNotEmpty()) {
                                ReviewItem("Alternate Phone", altPhone)
                            }
                        }
                        ReviewItem("Preferred Contact", getContactMethodDisplayName(info.preferredContactMethod))
                    }
                } ?: Text("No contact information provided")
            }
        }

        // Terms and Conditions
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9),
                    contentColor = Color(0xFF1B5E20)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Checkbox(
                        checked = agreedToTerms,
                        onCheckedChange = { agreedToTerms = it }
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "I agree to the terms and conditions",
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "By confirming, you agree to our booking policy.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    TextButton(onClick = { showTermsDialog = true }) {
                        Text("View")
                    }
                }
            }
        }

        // Action Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }

                Button(
                    onClick = {
                        Log.d("ReviewScreen", "✅ Confirm button clicked!")
                        onConfirm()
                    },
                    modifier = Modifier.weight(1f),
                    enabled = agreedToTerms
                ) {
                    Icon(Icons.Filled.Check, "Confirm")
                    Spacer(Modifier.width(8.dp))
                    Text("Confirm Booking")
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }

    // Terms Dialog
    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms and Conditions") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    item {
                        Text(
                            text = """
                                1. Booking Confirmation: Your booking is confirmed only after payment.
                                
                                2. Cancellation Policy: Cancellations must be made at least 48 hours in advance.
                                
                                3. Vendor Contact: We'll share your contact details with the vendor.
                                
                                4. Price Changes: Final price may vary based on requirements.
                                
                                5. Privacy: Your information is secure.
                            """.trimIndent()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("I Understand")
                }
            }
        )
    }
}

@Composable
fun ReviewSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
            }

            HorizontalDivider(color = color.copy(alpha = 0.2f))

            content()
        }
    }
}

@Composable
fun ReviewItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun getEventTypeDisplayName(eventType: EventCategory): String {
    return when (eventType) {
        EventCategory.WEDDING -> "Wedding"
        EventCategory.BIRTHDAY -> "Birthday"
        EventCategory.CORPORATE -> "Corporate"
        EventCategory.PARTY -> "Party"
        EventCategory.OTHER -> "Other"
    }
}

private fun getContactMethodDisplayName(contactMethod: ContactMethod): String {
    return when (contactMethod) {
        ContactMethod.PHONE -> "Phone Call"
        ContactMethod.EMAIL -> "Email"
        ContactMethod.WHATSAPP -> "WhatsApp"
    }
}

private fun formatDate(date: Date): String {
    val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    return format.format(date)
}