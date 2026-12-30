package com.eventura.app.ui.organizer.bookings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.eventura.app.data.models.booking.Booking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RejectionDialog(
    booking: Booking,
    onDismiss: () -> Unit,
    onConfirm: (reason: String) -> Unit
) {
    var selectedReason by remember { mutableStateOf("") }
    var customReason by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

    val predefinedReasons = listOf(
        "Date already fully booked",
        "Venue not available on selected date",
        "Unable to accommodate guest count",
        "Service not available in selected area",
        "Package requirements cannot be met",
        "Insufficient advance notice",
        "Outside service area",
        "Custom reason..."
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Reject Booking",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD32F2F)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.Gray
                        )
                    }
                }

                Divider()

                // Warning Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3E0)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFFF6F00)
                        )
                        Column {
                            Text(
                                text = "Rejection Notice",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Customer will be notified via email with the rejection reason.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Booking Summary
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Booking Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    InfoItem(label = "Customer", value = booking.customerName)
                    InfoItem(label = "Event", value = booking.eventName ?: "N/A")
                    InfoItem(label = "Date", value = booking.eventDate)
                    InfoItem(label = "Amount", value = "₹${booking.totalAmount.toInt()}")
                }

                Divider()

                // Reason Selection
                Text(
                    text = "Rejection Reason *",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedReason,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select reason") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        isError = showError && selectedReason.isEmpty(),
                        supportingText = if (showError && selectedReason.isEmpty()) {
                            { Text("Please select a reason", color = Color.Red) }
                        } else null
                    )

                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        predefinedReasons.forEach { reason ->
                            DropdownMenuItem(
                                text = { Text(reason) },
                                onClick = {
                                    selectedReason = reason
                                    expanded = false
                                    showError = false
                                }
                            )
                        }
                    }
                }

                // Custom Reason Input (shown if "Custom reason..." selected)
                if (selectedReason == "Custom reason...") {
                    OutlinedTextField(
                        value = customReason,
                        onValueChange = {
                            customReason = it
                            showError = false
                        },
                        label = { Text("Enter custom reason *") },
                        placeholder = { Text("Describe the reason for rejection") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        maxLines = 4,
                        isError = showError && customReason.isEmpty(),
                        supportingText = if (showError && customReason.isEmpty()) {
                            { Text("Custom reason cannot be empty", color = Color.Red) }
                        } else null
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            val finalReason = if (selectedReason == "Custom reason...") {
                                if (customReason.isEmpty()) {
                                    showError = true
                                    return@Button
                                }
                                customReason
                            } else {
                                if (selectedReason.isEmpty()) {
                                    showError = true
                                    return@Button
                                }
                                selectedReason
                            }
                            onConfirm(finalReason)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD32F2F)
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
                }
            }
        }
    }
}