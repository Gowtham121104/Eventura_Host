package com.eventura.app.ui.organizer.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEventScreen(
    onBackPressed: () -> Unit,
    onCreateEvent: () -> Unit
) {
    var packageName by remember { mutableStateOf("") }
    var packageType by remember { mutableStateOf("Wedding") }
    var description by remember { mutableStateOf("") }
    var basePrice by remember { mutableStateOf("") }
    var guestCount by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }

    val packageTypes = listOf("Wedding", "Birthday", "Corporate", "Party", "Other")
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Event Package") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    // TODO: Validate and save to API
                    onCreateEvent()
                },
                icon = { Icon(Icons.Filled.Save, "Save") },
                text = { Text("Create Package") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Package Information Section
            item {
                Text(
                    "Package Information",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Package Name
            item {
                OutlinedTextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Package Name *") },
                    placeholder = { Text("Enter the event title") },
                    leadingIcon = { Icon(Icons.Filled.Event, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Package Type Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = packageType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Package Type *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        leadingIcon = { Icon(Icons.Filled.Category, null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        packageTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    packageType = type
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Description
            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description *") },
                    placeholder = { Text("Describe what's included in this package") },
                    leadingIcon = { Icon(Icons.Filled.Description, null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp),
                    maxLines = 5
                )
            }

            // Pricing Section
            item {
                Text(
                    "Pricing & Capacity",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Base Price
            item {
                OutlinedTextField(
                    value = basePrice,
                    onValueChange = { basePrice = it },
                    label = { Text("Base Price (₹) *") },
                    placeholder = { Text("Enter amount") },
                    leadingIcon = { Icon(Icons.Filled.CurrencyRupee, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Guest Count
            item {
                OutlinedTextField(
                    value = guestCount,
                    onValueChange = { guestCount = it },
                    label = { Text("Max Guest Count *") },
                    placeholder = { Text("Enter guest capacity") },
                    leadingIcon = { Icon(Icons.Filled.People, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Duration
            item {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (hours) *") },
                    placeholder = { Text("Enter hours") },
                    leadingIcon = { Icon(Icons.Filled.AccessTime, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Venue Details Section
            item {
                Text(
                    "Venue Details",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Venue
            item {
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue/Location") },
                    placeholder = { Text("Enter the venue name") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, null) },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // What's Included Section
            item {
                Text(
                    "What's Included",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Services (Coming Soon)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "You'll be able to add multiple services like Photography, Catering, DJ, etc.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}