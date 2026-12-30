package com.eventura.app.ui.organizer.services

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.viewmodel.EditServiceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditServiceScreen(
    serviceId: Int,
    viewModel: EditServiceViewModel = hiltViewModel(),
    onBackClick: () -> Unit,
    onServiceUpdated: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(serviceId) {
        viewModel.loadService(serviceId)
    }

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            onServiceUpdated()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Service", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1976D2),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoadingService -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.service != null -> {
                EditServiceForm(
                    service = uiState.service!!,
                    isUpdating = uiState.isUpdating,
                    error = uiState.error,
                    paddingValues = paddingValues,
                    onUpdate = { name, description, category, basePrice, features ->
                        viewModel.updateService(
                            serviceId = serviceId,
                            name = name,
                            description = description,
                            category = category,
                            basePrice = basePrice,
                            features = features
                        )
                    }
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = uiState.error ?: "Service not found",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onBackClick) {
                            Text("Go Back")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditServiceForm(
    service: com.eventura.app.data.models.organizer.OrganizerService,
    isUpdating: Boolean,
    error: String?,
    paddingValues: PaddingValues,
    onUpdate: (String, String, String, Double, List<String>) -> Unit
) {
    var name by remember { mutableStateOf(service.name) }
    var description by remember { mutableStateOf(service.description ?: "") }
    var category by remember { mutableStateOf(service.category) }
    var basePrice by remember { mutableStateOf(service.basePrice.toString()) }
    var features by remember { mutableStateOf(service.features) }
    var newFeature by remember { mutableStateOf("") }
    var showCategoryDropdown by remember { mutableStateOf(false) }

    val categories = listOf(
        "CATERING",
        "DECORATION",
        "DJ",
        "PHOTOGRAPHY",
        "VIDEOGRAPHY",
        "VENUE",
        "ENTERTAINMENT"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Error message
        error?.let { errorMsg ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = errorMsg,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Service Name
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Service Name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !isUpdating
        )

        // Category Dropdown
        ExposedDropdownMenuBox(
            expanded = showCategoryDropdown,
            onExpandedChange = { showCategoryDropdown = !showCategoryDropdown }
        ) {
            OutlinedTextField(
                value = category,
                onValueChange = {},
                readOnly = true,
                label = { Text("Category *") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showCategoryDropdown) },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(),
                enabled = !isUpdating
            )
            ExposedDropdownMenu(
                expanded = showCategoryDropdown,
                onDismissRequest = { showCategoryDropdown = false }
            ) {
                categories.forEach { cat ->
                    DropdownMenuItem(
                        text = { Text(cat) },
                        onClick = {
                            category = cat
                            showCategoryDropdown = false
                        }
                    )
                }
            }
        }

        // Description
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description *") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 6,
            enabled = !isUpdating
        )

        // Base Price
        OutlinedTextField(
            value = basePrice,
            onValueChange = { if (it.isEmpty() || it.matches(Regex("^\\d*\\.?\\d*$"))) basePrice = it },
            label = { Text("Base Price (₹) *") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            prefix = { Text("₹") },
            singleLine = true,
            enabled = !isUpdating
        )

        // Features Section
        Text(
            text = "Features",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        // Add Feature Input
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newFeature,
                onValueChange = { newFeature = it },
                label = { Text("Add Feature") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                enabled = !isUpdating
            )

            IconButton(
                onClick = {
                    if (newFeature.isNotBlank()) {
                        features = features + newFeature.trim()
                        newFeature = ""
                    }
                },
                enabled = !isUpdating && newFeature.isNotBlank()
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Feature")
            }
        }

        // Features List
        features.forEach { feature ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF5F5F5)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "• $feature",
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { features = features.filter { it != feature } },
                        modifier = Modifier.size(24.dp),
                        enabled = !isUpdating
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Remove",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Update Button
        Button(
            onClick = {
                if (name.isNotBlank() && description.isNotBlank() && basePrice.isNotBlank()) {
                    onUpdate(
                        name.trim(),
                        description.trim(),
                        category,
                        basePrice.toDoubleOrNull() ?: 0.0,
                        features
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            enabled = !isUpdating &&
                    name.isNotBlank() &&
                    description.isNotBlank() &&
                    basePrice.isNotBlank(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1976D2)
            )
        ) {
            if (isUpdating) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White
                )
            } else {
                Text("Update Service")
            }
        }

        Text(
            text = "* Required fields",
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
    }
}