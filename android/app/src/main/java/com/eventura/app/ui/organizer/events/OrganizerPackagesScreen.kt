@file:OptIn(ExperimentalMaterial3Api::class)

package com.eventura.app.ui.organizer.events
import androidx.navigation.NavController

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.data.models.organizer.OrganizerPackage
import com.eventura.app.viewmodel.PackagesUiState
import androidx.compose.material.icons.filled.ArrowBack
import com.eventura.app.viewmodel.PackagesViewModel

@Composable
fun OrganizerPackagesScreen(
    navController: NavController,
    viewModel: PackagesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val packages by viewModel.packages.collectAsState()

    var selectedEventType by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        viewModel.loadPackages(eventType = null)
    }
    Column(modifier = Modifier.fillMaxSize()) {

        // 🔷 Header + Filters
        PackagesHeader(
            selectedEventType = selectedEventType,
            onSelect = {
                selectedEventType = it
                viewModel.loadPackages(eventType = it)
            }

        )

        // 🔷 Content
        when (uiState) {

            is PackagesUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is PackagesUiState.Success -> {
                if (packages.isEmpty()) {
                    EmptyPackagesView()
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = 96.dp   // 🔥 IMPORTANT
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    )
                    {


                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "All Packages (${packages.size})",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                IconButton(onClick = { viewModel.refresh() }) {
                                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                                }
                            }
                        }

                        items(packages) { pkg ->
                            PackageCard(
                                package_ = pkg,
                                navController = navController
                            )
                        }

                    }
                }
            }

            is PackagesUiState.Error -> {
                ErrorView(
                    message = (uiState as PackagesUiState.Error).message,
                    onRetry = { viewModel.refresh() }
                )
            }
        }
    }
}

@Composable
private fun PackagesHeader(
    selectedEventType: String?,
    onSelect: (String?) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.primaryContainer
                    )
                )
            )
            .padding(20.dp)
    ) {

        Text(
            text = "Event Packages",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Manage & explore all event packages",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )



        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val tabs = listOf(
                "All",
                "Wedding",
                "Birthday",
                "Corporate Event",
                "Party",
                "Other"
            )

            tabs.forEach { type ->
                FilterChip(
                    selected = selectedEventType == if (type == "All") null else type,
                    onClick = { onSelect(if (type == "All") null else type) },
                    label = { Text(type) },
                    leadingIcon = {
                        if (selectedEventType == type) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun PackageCard(package_: OrganizerPackage,navController: NavController) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    package_.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                AssistChip(
                    onClick = {},
                    label = { Text(package_.event_type) }
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                package_.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${String.format("%,.0f", package_.price)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                FilledTonalButton(
                    onClick = {
                        navController.navigate("edit_package/${package_.id}")
                    }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Edit")
                }

            }
        }
    }
}

@Composable
private fun EmptyPackagesView() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.Inventory2,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "No packages found",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Try changing the filter or add a new package",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(message)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) {
            Text("Retry")
        }
    }
}
