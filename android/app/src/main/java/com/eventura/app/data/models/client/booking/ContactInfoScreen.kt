package com.eventura.app.ui.client.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.util.Log
import com.eventura.app.data.models.client.ContactMethod
import com.eventura.app.data.models.client.CustomerInfo
import com.eventura.app.viewmodel.IBookingViewModel

@Composable
fun ContactInfoScreen(
    viewModel: IBookingViewModel,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var alternatePhone by remember { mutableStateOf("") }
    var selectedContactMethod by remember { mutableStateOf(ContactMethod.PHONE) }

    var showNameError by remember { mutableStateOf(false) }
    var showPhoneError by remember { mutableStateOf(false) }
    var showEmailError by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Contact Information",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "How can the vendor reach you?",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        // Full Name
        item {
            OutlinedTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    showNameError = false
                },
                label = { Text("Full Name *") },
                placeholder = { Text("Enter your full name") },
                leadingIcon = { Icon(Icons.Filled.Person, "Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = showNameError,
                supportingText = if (showNameError) {
                    { Text("Name is required") }
                } else null
            )
        }

        // Phone Number
        item {
            OutlinedTextField(
                value = phone,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        phone = it
                        showPhoneError = false
                    }
                },
                label = { Text("Phone Number *") },
                placeholder = { Text("Enter 10-digit phone number") },
                leadingIcon = { Icon(Icons.Filled.Phone, "Phone") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                isError = showPhoneError,
                supportingText = if (showPhoneError) {
                    { Text("Valid 10-digit phone number required") }
                } else {
                    { Text("${phone.length}/10 digits") }
                }
            )
        }

        // Email
        item {
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    showEmailError = false
                },
                label = { Text("Email Address *") },
                placeholder = { Text("Enter your email address") },
                leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                isError = showEmailError,
                supportingText = if (showEmailError) {
                    { Text("Valid email address required") }
                } else null
            )
        }

        // Alternate Phone (Optional)
        item {
            OutlinedTextField(
                value = alternatePhone,
                onValueChange = {
                    if (it.length <= 10 && (it.isEmpty() || it.all { char -> char.isDigit() })) {
                        alternatePhone = it
                    }
                },
                label = { Text("Alternate Phone (Optional)") },
                placeholder = { Text("Enter 10-digit phone number") },
                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, "Alternate Phone") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                supportingText = { Text("${alternatePhone.length}/10 digits") }
            )
        }

        // Preferred Contact Method
        item {
            Column {
                Text(
                    text = "Preferred Contact Method *",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedContactMethod == ContactMethod.PHONE,
                        onClick = { selectedContactMethod = ContactMethod.PHONE },
                        label = { Text("Phone") },
                        leadingIcon = { Icon(Icons.Filled.Phone, null, Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedContactMethod == ContactMethod.EMAIL,
                        onClick = { selectedContactMethod = ContactMethod.EMAIL },
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Filled.Email, null, Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = selectedContactMethod == ContactMethod.WHATSAPP,
                        onClick = { selectedContactMethod = ContactMethod.WHATSAPP },
                        label = { Text("WhatsApp") },
                        leadingIcon = { Icon(Icons.Filled.Message, null, Modifier.size(18.dp)) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Info Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        Icons.Filled.Info,
                        contentDescription = null,
                        tint = Color(0xFF1976D2)
                    )
                    Column {
                        Text(
                            text = "Your information is secure",
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1976D2)
                        )
                        Text(
                            text = "We'll only share your contact details with the selected vendor for this booking.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1976D2)
                        )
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
                        // Validate
                        showNameError = fullName.isEmpty()
                        showPhoneError = phone.length != 10
                        showEmailError = !email.contains("@") || !email.contains(".")

                        if (!showNameError && !showPhoneError && !showEmailError) {
                            // Create CustomerInfo object
                            val customerInfo = CustomerInfo(
                                name = fullName,
                                phone = phone,
                                email = email,
                                alternatePhone = alternatePhone.ifEmpty { null },
                                preferredContactMethod = selectedContactMethod
                            )

                            // Log the customer info
                            Log.d("ContactInfoScreen", "Customer info: $customerInfo")

                            // Save to ViewModel
                            viewModel.updateCustomerInfo(customerInfo)

                            // Log confirmation
                            Log.d("ContactInfoScreen", "Saved to ViewModel, calling onNext")

                            // Navigate to next screen
                            onNext()
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next: Review")
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}