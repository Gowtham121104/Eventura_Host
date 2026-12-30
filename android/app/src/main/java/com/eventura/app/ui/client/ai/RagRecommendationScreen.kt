package com.eventura.app.ui.client.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.data.models.rag.RagPackage
import com.eventura.app.data.models.rag.RagService
import com.eventura.app.viewmodel.RagRecommendationViewModel
import com.eventura.app.viewmodel.RagUiState

/**
 * RAG Smart Recommendations Screen - With Event Type Selection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RagRecommendationScreen(
    eventType: String = "wedding", // Default value
    budget: Double? = null,
    onNavigateBack: () -> Unit = {},
    onPackageClick: (String) -> Unit = {},
    viewModel: RagRecommendationViewModel = hiltViewModel()
) {
    // ✅ Make event type selectable by user
    // The launcher passes full ids ("event_wedding") — normalise to the bare
    // name the chips and query builder work with.
    var selectedEventType by remember {
        mutableStateOf(normaliseEventType(eventType))
    }
    var searchQuery by remember { mutableStateOf("") }
    // 0.0 means "no budget" (route default) — don't prefill a fake amount
    var currentBudget by remember {
        mutableStateOf(budget?.takeIf { it > 0 }?.toString() ?: "")
    }
    var recommendedOnly by remember { mutableStateOf(true) }

    val uiState by viewModel.uiState.collectAsState()
    val packages by viewModel.recommendedPackages.collectAsState()
    val services by viewModel.recommendedServices.collectAsState()

    // ✅ Only trigger search when user clicks "Get Recommendations"
    // Remove auto-trigger on load
    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("AI Smart Recommendations")
                        Text(
                            text = "Powered by RAG",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                viewModel.getRecommendations(
                                    query = searchQuery,
                                    eventType = selectedEventType,
                                    budget = currentBudget.toDoubleOrNull(),
                                    recommendedPackagesOnly = recommendedOnly
                                )
                            }
                        }
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // ✅ NEW: Event Type Selector Card
            EventTypeSelectorCard(
                selectedEventType = selectedEventType,
                onEventTypeChange = {
                    selectedEventType = it
                    searchQuery = getDefaultSearchQuery(it) // Update search query when event changes
                },
                modifier = Modifier.padding(16.dp)
            )

            // Event Info Card (Budget)
            BudgetCard(
                budget = currentBudget.toDoubleOrNull(),
                onBudgetChange = { newBudget ->
                    currentBudget = newBudget
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Search Section
            SearchSection(
                searchQuery = searchQuery,
                onQueryChange = { searchQuery = it },
                recommendedOnly = recommendedOnly,
                onRecommendedOnlyChange = { recommendedOnly = it },
                onSearch = {
                    val query = if (searchQuery.isBlank()) {
                        getDefaultSearchQuery(selectedEventType)
                    } else {
                        searchQuery
                    }

                    viewModel.getRecommendations(
                        query = query,
                        eventType = selectedEventType,
                        budget = currentBudget.toDoubleOrNull(),
                        recommendedPackagesOnly = recommendedOnly
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Results
            when (val state = uiState) {
                is RagUiState.Initial -> {
                    InitialView(
                        selectedEventType = selectedEventType,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
                is RagUiState.Loading -> {
                    LoadingView(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
                is RagUiState.Success -> {
                    RecommendationsContent(
                        packages = packages,
                        services = services,
                        query = state.query,
                        onPackageClick = onPackageClick,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp)
                    )
                }
                is RagUiState.Error -> {
                    ErrorView(
                        message = state.message,
                        onRetry = {
                            val query = if (searchQuery.isBlank()) {
                                getDefaultSearchQuery(selectedEventType)
                            } else {
                                searchQuery
                            }

                            viewModel.getRecommendations(
                                query = query,
                                eventType = selectedEventType,
                                budget = currentBudget.toDoubleOrNull(),
                                recommendedPackagesOnly = recommendedOnly
                            )
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * ✅ NEW: Event Type Selector Card
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EventTypeSelectorCard(
    selectedEventType: String,
    onEventTypeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val eventTypes = listOf(
        "Wedding" to "💍",
        "Birthday" to "🎂",
        "Corporate" to "💼",
        "Party" to "🎉",
        "Anniversary" to "💞",
        "Graduation" to "🎓"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Select Event Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Event type chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                eventTypes.take(3).forEach { (type, emoji) ->
                    FilterChip(
                        selected = selectedEventType.equals(type, ignoreCase = true),
                        onClick = { onEventTypeChange(type.lowercase()) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(emoji)
                                Spacer(Modifier.width(4.dp))
                                Text(type)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                eventTypes.drop(3).forEach { (type, emoji) ->
                    FilterChip(
                        selected = selectedEventType.equals(type, ignoreCase = true),
                        onClick = { onEventTypeChange(type.lowercase()) },
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(emoji)
                                Spacer(Modifier.width(4.dp))
                                Text(type)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }
    }
}

/**
 * ✅ NEW: Separate Budget Card
 */
@Composable
private fun BudgetCard(
    budget: Double?,
    onBudgetChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Budget (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Set your preferred budget range",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
            }

            var budgetText by remember { mutableStateOf(budget?.toString() ?: "") }

            OutlinedTextField(
                value = budgetText,
                onValueChange = {
                    budgetText = it
                    onBudgetChange(it)
                },
                modifier = Modifier.width(150.dp),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                placeholder = { Text("Enter amount") },
                prefix = { Text("₹") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}

/**
 * ✅ NEW: Initial state view prompting user to search
 */
@Composable
private fun InitialView(
    selectedEventType: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🤖",
                    style = MaterialTheme.typography.displayLarge
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "AI Ready to Help!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Selected: ${selectedEventType.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Click 'Get Smart Recommendations' to find the best packages and services for your ${selectedEventType} event",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}

/**
 * Reduce whatever arrived on the route ("event_wedding", "event_baby_shower",
 * "Corporate Event") to the bare lower-case name the chips compare against.
 */
private fun normaliseEventType(raw: String): String {
    val base = raw.removePrefix("event_").replace('_', ' ').trim().lowercase()
    return when (base) {
        "corporate event" -> "corporate"
        "private party" -> "party"
        else -> base
    }
}

/**
 * Generate smart default search query based on event type
 */
private fun getDefaultSearchQuery(eventType: String): String {
    return when (eventType.lowercase()) {
        "wedding" -> "wedding packages decoration venue catering photography"
        "birthday" -> "birthday celebration entertainment decoration cake"
        "corporate", "corporate event" -> "corporate event venue audio visual catering team building"
        "party", "private party" -> "party music dj decoration entertainment"
        "conference" -> "conference hall projector sound system catering"
        "other", "celebration" -> "celebration decoration music catering photography"
        else -> "$eventType event packages and services"
    }
}

@Composable
private fun SearchSection(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    recommendedOnly: Boolean,
    onRecommendedOnlyChange: (Boolean) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Describe your requirements...") },
            leadingIcon = { Icon(Icons.Default.Search, "Search") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = recommendedOnly,
                onCheckedChange = onRecommendedOnlyChange
            )
            Text("Show Recommended Only", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSearch,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Search, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Get Smart Recommendations")
        }
    }
}

// ... Keep all other composables (RecommendationsContent, SectionHeader, etc.) exactly as they were

@Composable
private fun RecommendationsContent(
    packages: List<RagPackage>,
    services: List<RagService>,
    query: String,
    onPackageClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "AI Results for: \"$query\"",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (packages.isNotEmpty()) {
            item {
                SectionHeader("Recommended Packages", packages.size)
            }

            items(packages) { pkg ->
                PackageRecommendationCard(pkg) {
                    onPackageClick(pkg.packageId)
                }
            }
        }

        if (services.isNotEmpty()) {
            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Suggested Services", services.size)
            }

            items(services) { service ->
                ServiceRecommendationCard(service)
            }
        }

        if (packages.isEmpty() && services.isEmpty()) {
            item {
                NoResultsCard()
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = MaterialTheme.shapes.small
        ) {
            Text(
                text = count.toString(),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PackageRecommendationCard(
    package_: RagPackage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (package_.recommended)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        package_.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (package_.recommended) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            "✨ TOP PICK",
                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
                Text("${package_.rating}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(4.dp))
                Text("(${package_.reviewCount} reviews)", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Price", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "₹${String.format("%,.0f", package_.price)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Button(onClick = onClick) {
                    Text("View Details")
                }
            }
        }
    }
}

@Composable
private fun ServiceRecommendationCard(service: RagService) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(service.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            service.category,
                            Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("From", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "₹${String.format("%,.0f", service.basePrice)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${service.rating} (${service.reviewCount})", style = MaterialTheme.typography.bodySmall)
                }

                if (service.vendorIds.isNotEmpty()) {
                    Text(
                        "${service.vendorIds.size} vendors available",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun NoResultsCard() {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🔍", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(8.dp))
            Text("No recommendations found", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Try adjusting your search query or budget", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("🤖 AI is analyzing...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text("Finding the best packages and services for you", style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("⚠️", style = MaterialTheme.typography.displayMedium)
                Spacer(Modifier.height(16.dp))
                Text("Unable to fetch recommendations", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Icon(Icons.Default.Refresh, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Try Again")
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Check if RAG server is running on port 8000",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}