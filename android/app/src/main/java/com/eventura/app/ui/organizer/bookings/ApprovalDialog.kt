package com.eventura.app.ui.organizer.bookings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.eventura.app.data.models.booking.Booking

@Composable
fun ApprovalDialog(
    booking: Booking,
    onDismiss: () -> Unit,
    onConfirm: (remarks: String, modifiedPrice: Double?) -> Unit
) {
    var remarks by remember { mutableStateOf("") }
    var modifiedPriceText by remember { mutableStateOf("") }
    var showPriceModification by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf(false) }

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
                        text = "Approve Booking",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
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
                    InfoItem(label = "Venue", value = booking.venue)
                    InfoItem(label = "Guests", value = "${booking.guestCount}")

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Original Amount:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${booking.totalAmount.toInt()}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Price Modification Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Modify Price?",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = showPriceModification,
                        onCheckedChange = {
                            showPriceModification = it
                            if (!it) {
                                modifiedPriceText = ""
                                showError = false
                            }
                        }
                    )
                }

                // Price Modification Input
                if (showPriceModification) {
                    OutlinedTextField(
                        value = modifiedPriceText,
                        onValueChange = {
                            modifiedPriceText = it
                            showError = false
                        },
                        label = { Text("Modified Amount (₹)") },
                        placeholder = { Text("Enter new amount") },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        isError = showError,
                        supportingText = if (showError) {
                            { Text("Please enter a valid amount", color = Color.Red) }
                        } else null,
                        singleLine = true
                    )

                    if (modifiedPriceText.isNotEmpty()) {
                        val modifiedAmount = modifiedPriceText.toDoubleOrNull()
                        if (modifiedAmount != null) {
                            val difference = modifiedAmount - booking.totalAmount
                            val isIncrease = difference > 0

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isIncrease)
                                        Color(0xFFFFF3E0)
                                    else
                                        Color(0xFFE8F5E9)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (isIncrease) "Increase:" else "Discount:",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${if (isIncrease) "+" else ""}₹${kotlin.math.abs(difference).toInt()}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIncrease) Color(0xFFFF6F00) else Color(0xFF2E7D32)
                                    )
                                }
                            }
                        }
                    }
                }

                // Remarks Input
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Remarks (Optional)") },
                    placeholder = { Text("Add any notes for the customer") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 4
                )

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
                            if (showPriceModification) {
                                val modifiedPrice = modifiedPriceText.toDoubleOrNull()
                                if (modifiedPrice == null || modifiedPrice <= 0) {
                                    showError = true
                                    return@Button
                                }
                                onConfirm(
                                    remarks.ifEmpty { "Approved" },
                                    modifiedPrice
                                )
                            } else {
                                onConfirm(
                                    remarks.ifEmpty { "Approved" },
                                    null
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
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
internal fun InfoItem(label: String, value: String) {  // ✅ Changed from private to internal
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