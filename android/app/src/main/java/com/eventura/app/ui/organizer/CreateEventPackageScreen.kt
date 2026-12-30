package com.eventura.app.ui.organizer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventPackageScreen(
    onNavigateBack: () -> Unit,
    onSave: (EventPackage) -> Unit
) {
    var packageName by remember { mutableStateOf("") }
    var basePrice by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Wedding") }
    var description by remember { mutableStateOf("") }
    var idealGuestCount by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }

    // What's Included
    var includedServices by remember { mutableStateOf(listOf<IncludedService>()) }
    var showAddServiceDialog by remember { mutableStateOf(false) }

    // Pricing
    var premiumAddons by remember { mutableStateOf("") }
    var serviceCharges by remember { mutableStateOf("") }

    // Terms
    var advanceBookingDays by remember { mutableStateOf("30") }
    var advancePaymentPercent by remember { mutableStateOf("25") }
    var beforeEventPercent by remember { mutableStateOf("50") }
    var afterEventPercent by remember { mutableStateOf("25") }
    var cancellationDays by remember { mutableStateOf("15") }

    // Images
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        selectedImages = selectedImages + uris
    }

    var expanded by remember { mutableStateOf(false) }
    val categories = listOf("Wedding", "Birthday", "Corporate", "Party", "Other")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Event Package") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // Validate and save
                            if (packageName.isNotBlank() && basePrice.isNotBlank()) {
                                onSave(
                                    EventPackage(
                                        name = packageName,
                                        basePrice = basePrice.toDoubleOrNull() ?: 0.0,
                                        category = category,
                                        description = description,
                                        idealGuestCount = idealGuestCount,
                                        duration = duration,
                                        includedServices = includedServices,
                                        premiumAddons = premiumAddons.toDoubleOrNull() ?: 0.0,
                                        serviceCharges = serviceCharges.toDoubleOrNull() ?: 0.0,
                                        images = selectedImages.map { it.toString() }
                                    )
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Default.Check, "Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Package Name
            OutlinedTextField(
                value = packageName,
                onValueChange = { packageName = it },
                label = { Text("Package Name *") },
                placeholder = { Text("Enter the package name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Category
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Event Category *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                expanded = false
                            }
                        )
                    }
                }
            }

            // Base Price
            OutlinedTextField(
                value = basePrice,
                onValueChange = { basePrice = it.filter { char -> char.isDigit() } },
                label = { Text("Base Package Price *") },
                placeholder = { Text("Enter amount") },
                leadingIcon = { Text("₹", style = MaterialTheme.typography.bodyLarge) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("About This Package") },
                placeholder = { Text("Describe what this package includes") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5
            )

            // Guest Count
            OutlinedTextField(
                value = idealGuestCount,
                onValueChange = { idealGuestCount = it },
                label = { Text("Ideal Guest Count") },
                placeholder = { Text("Number of guests") },
                leadingIcon = { Icon(Icons.Default.Person, null) },
                modifier = Modifier.fillMaxWidth()
            )

            // Duration
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it },
                label = { Text("Duration") },
                placeholder = { Text("Full day coverage (8-12 hours)") },
                leadingIcon = { Icon(Icons.Default.DateRange, null) },
                modifier = Modifier.fillMaxWidth()
            )

            Divider()

            // What's Included Section
            Text(
                text = "What's Included",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            includedServices.forEach { service ->
                ServiceIncludedItem(
                    service = service,
                    onRemove = {
                        includedServices = includedServices.filter { it != service }
                    }
                )
            }

            OutlinedButton(
                onClick = { showAddServiceDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(Modifier.width(8.dp))
                Text("Add Service")
            }

            Divider()

            // Pricing Breakdown
            Text(
                text = "Pricing Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = premiumAddons,
                onValueChange = { premiumAddons = it.filter { char -> char.isDigit() } },
                label = { Text("Premium Add-ons") },
                placeholder = { Text("Enter amount") },
                leadingIcon = { Text("₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = serviceCharges,
                onValueChange = { serviceCharges = it.filter { char -> char.isDigit() } },
                label = { Text("Service Charges") },
                placeholder = { Text("Enter amount") },
                leadingIcon = { Text("₹") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            // Total Amount Display
            val totalAmount = (basePrice.toDoubleOrNull() ?: 0.0) +
                    (premiumAddons.toDoubleOrNull() ?: 0.0) +
                    (serviceCharges.toDoubleOrNull() ?: 0.0)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Amount", fontWeight = FontWeight.Bold)
                    Text(
                        "₹${String.format("%,.0f", totalAmount)}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Divider()

            // Gallery Section
            Text(
                text = "Package Gallery",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            .clickable { imagePickerLauncher.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Add, null)
                            Text("Add Image", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                items(selectedImages) { uri ->
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        AsyncImage(
                            model = uri,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        IconButton(
                            onClick = { selectedImages = selectedImages.filter { it != uri } },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                Icons.Default.Close,
                                null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Divider()

            // Terms & Conditions
            Text(
                text = "Terms & Conditions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = advanceBookingDays,
                onValueChange = { advanceBookingDays = it.filter { char -> char.isDigit() } },
                label = { Text("Advance Booking (days)") },
                placeholder = { Text("Enter days") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.DateRange, null) }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = advancePaymentPercent,
                    onValueChange = { advancePaymentPercent = it.filter { char -> char.isDigit() } },
                    label = { Text("Advance") },
                    placeholder = { Text("Share of total") },
                    trailingIcon = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = beforeEventPercent,
                    onValueChange = { beforeEventPercent = it.filter { char -> char.isDigit() } },
                    label = { Text("Before Event") },
                    placeholder = { Text("Percent") },
                    trailingIcon = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = afterEventPercent,
                    onValueChange = { afterEventPercent = it.filter { char -> char.isDigit() } },
                    label = { Text("After") },
                    placeholder = { Text("Percent") },
                    trailingIcon = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = cancellationDays,
                onValueChange = { cancellationDays = it.filter { char -> char.isDigit() } },
                label = { Text("Cancellation (days before event)") },
                placeholder = { Text("Enter days") },
                supportingText = { Text("Full refund if cancelled") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Info, null) }
            )

            Spacer(Modifier.height(32.dp))

            // Create Button
            Button(
                onClick = {
                    if (packageName.isNotBlank() && basePrice.isNotBlank()) {
                        onSave(
                            EventPackage(
                                name = packageName,
                                basePrice = basePrice.toDoubleOrNull() ?: 0.0,
                                category = category,
                                description = description,
                                idealGuestCount = idealGuestCount,
                                duration = duration,
                                includedServices = includedServices,
                                premiumAddons = premiumAddons.toDoubleOrNull() ?: 0.0,
                                serviceCharges = serviceCharges.toDoubleOrNull() ?: 0.0,
                                images = selectedImages.map { it.toString() }
                            )
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                enabled = packageName.isNotBlank() && basePrice.isNotBlank()
            ) {
                Icon(Icons.Default.Check, null)
                Spacer(Modifier.width(8.dp))
                Text("Create Package", style = MaterialTheme.typography.titleMedium)
            }
        }
    }

    // Add Service Dialog
    if (showAddServiceDialog) {
        AddServiceDialog(
            onDismiss = { showAddServiceDialog = false },
            onAdd = { service ->
                includedServices = includedServices + service
                showAddServiceDialog = false
            }
        )
    }
}

@Composable
fun ServiceIncludedItem(
    service: IncludedService,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF0F4F8)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Default.Check,
                    null,
                    tint = Color(0xFF4CAF50)
                )
                Column {
                    Text(
                        service.name,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        service.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    if (service.isCustomizable) {
                        Text(
                            "Customizable",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            IconButton(onClick = onRemove) {
                Icon(Icons.Default.Delete, null, tint = Color.Red)
            }
        }
    }
}

@Composable
fun AddServiceDialog(
    onDismiss: () -> Unit,
    onAdd: (IncludedService) -> Unit
) {
    var serviceName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isCustomizable by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Service") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = serviceName,
                    onValueChange = { serviceName = it },
                    label = { Text("Service Name") },
                    placeholder = { Text("Service name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    placeholder = { Text("Describe what this service covers") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isCustomizable,
                        onCheckedChange = { isCustomizable = it }
                    )
                    Text("Customizable")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (serviceName.isNotBlank()) {
                        onAdd(
                            IncludedService(
                                name = serviceName,
                                description = description,
                                isCustomizable = isCustomizable
                            )
                        )
                    }
                },
                enabled = serviceName.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Data Models
data class EventPackage(
    val name: String,
    val basePrice: Double,
    val category: String,
    val description: String,
    val idealGuestCount: String,
    val duration: String,
    val includedServices: List<IncludedService>,
    val premiumAddons: Double,
    val serviceCharges: Double,
    val images: List<String>
)

data class IncludedService(
    val name: String,
    val description: String,
    val isCustomizable: Boolean = false
)