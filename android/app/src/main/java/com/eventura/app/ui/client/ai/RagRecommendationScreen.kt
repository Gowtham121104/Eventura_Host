package com.eventura.app.ui.client.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.data.models.rag.RagPackage
import com.eventura.app.data.models.rag.RagService
import com.eventura.app.viewmodel.RagRecommendationViewModel
import com.eventura.app.viewmodel.RagUiState

/**
 * AI Smart Recommendations — the app's single AI screen.
 *
 * The old "Choose Your Event" pre-selection screen was removed: this screen
 * now carries its own event picker (data-driven from `GET /rag/events`,
 * with an offline fallback), budget, requirements search and the AI results,
 * so the home-screen AI entry opens it directly.
 *
 * Layout is one scrollable list: hero header → event picker → budget &
 * requirements → results (initial / loading / error / recommendations).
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
    // The launcher (and route) may pass full ids ("event_wedding") — normalise
    // to the bare lower-case name the chips and query builder work with.
    var selectedEventType by remember {
        mutableStateOf(normaliseEventType(eventType).ifBlank { "wedding" })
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
    val remoteEvents by viewModel.eventCategories.collectAsState()

    val listState = rememberLazyListState()

    // Only trigger search when the user taps the CTA (or refresh after a search)
    DisposableEffect(Unit) {
        onDispose {
            viewModel.resetState()
        }
    }

    fun runSearch() {
        val query = searchQuery.ifBlank { getDefaultSearchQuery(selectedEventType) }
        viewModel.getRecommendations(
            query = query,
            eventType = selectedEventType,
            budget = currentBudget.toDoubleOrNull(),
            recommendedPackagesOnly = recommendedOnly
        )
    }

    // First result item sits right after the three filter cards (indices 0-2),
    // so jump there as soon as results arrive instead of hiding them below.
    LaunchedEffect(uiState) {
        if (uiState is RagUiState.Success) {
            listState.animateScrollToItem(RESULT_START_INDEX)
        }
    }

    // Real categories from the knowledge base when available; otherwise the
    // built-in list so the picker still works with the RAG server offline.
    val eventOptions = remember(remoteEvents) {
        if (remoteEvents.isNotEmpty()) {
            remoteEvents.map { cat -> normaliseEventType(cat.id.ifBlank { cat.name }) }
        } else {
            FALLBACK_EVENT_TYPES
        }
    }

    Scaffold { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AiHeroCard(
                    selectedEventType = selectedEventType,
                    onNavigateBack = onNavigateBack,
                    // Refresh only makes sense once a search has run
                    onRefresh = { if (searchQuery.isNotBlank()) runSearch() }
                )
            }

            item {
                EventPickerCard(
                    options = eventOptions,
                    selectedEventType = selectedEventType,
                    onEventTypeChange = { selectedEventType = it }
                )
            }

            item {
                SearchCard(
                    searchQuery = searchQuery,
                    onQueryChange = { searchQuery = it },
                    budget = currentBudget,
                    onBudgetChange = { currentBudget = it },
                    recommendedOnly = recommendedOnly,
                    onRecommendedOnlyChange = { recommendedOnly = it },
                    onSearch = ::runSearch
                )
            }

            when (val state = uiState) {
                is RagUiState.Initial -> {
                    item {
                        InitialView(
                            selectedEventType = selectedEventType,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                is RagUiState.Loading -> {
                    item {
                        LoadingView(modifier = Modifier.fillMaxWidth())
                    }
                }
                is RagUiState.Success -> {
                    item {
                        ResultsHeaderCard(query = state.query)
                    }

                    if (packages.isNotEmpty()) {
                        item { SectionHeader("Recommended Packages", packages.size) }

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
                        item { NoResultsCard() }
                    }
                }
                is RagUiState.Error -> {
                    item {
                        ErrorView(
                            message = state.message,
                            onRetry = ::runSearch,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/** Index of the first result item (hero, picker and search card precede it). */
private const val RESULT_START_INDEX = 3

/** Offline fallback when `GET /rag/events` cannot be reached. */
private val FALLBACK_EVENT_TYPES = listOf(
    "wedding",
    "engagement",
    "birthday",
    "baby shower",
    "corporate",
    "party",
    "anniversary",
    "graduation"
)

/** Friendly emoji for an event type (data-driven ids included). */
private fun emojiFor(eventType: String): String = when (normaliseEventType(eventType)) {
    "wedding" -> "💍"
    "engagement" -> "🥂"
    "birthday" -> "🎂"
    "baby shower" -> "🍼"
    "corporate" -> "💼"
    "party" -> "🎉"
    "anniversary" -> "💞"
    "graduation" -> "🎓"
    "conference" -> "🎤"
    else -> "✨"
}

/**
 * Gradient hero header: back / refresh actions, title and the current
 * selection, so the screen reads as one cohesive AI experience.
 */
@Composable
private fun AiHeroCard(
    selectedEventType: String,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF6C63FF), Color(0xFF9B51E0))
                )
            )
    ) {
        Column(
            modifier = Modifier.padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
            }

            Text(
                text = "AI Smart Recommendations",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Personalised packages & services for your " +
                    "${selectedEventType.replaceFirstChar { it.uppercase() }} event, " +
                    "matched to your budget and requirements.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(Modifier.height(12.dp))

            Surface(
                color = Color.White.copy(alpha = 0.18f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "✨ Powered by Eventura RAG",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/**
 * Step 1 — event picker. Chips come from the knowledge base
 * (`GET /rag/events`) when reachable, otherwise the built-in list.
 */
@Composable
private fun EventPickerCard(
    options: List<String>,
    selectedEventType: String,
    onEventTypeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "1 · Choose your event",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${options.size} types",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(12.dp))

            options.chunked(2).forEach { rowEvents ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowEvents.forEach { type ->
                        FilterChip(
                            selected = selectedEventType.equals(type, ignoreCase = true),
                            onClick = { onEventTypeChange(type) },
                            label = {
                                Text(
                                    text = "${emojiFor(type)} ${type.replaceFirstChar { it.uppercase() }}",
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp
                                )
                            },
                            modifier = Modifier.weight(1f),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF6C63FF),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Step 2 — budget, requirements, the recommended-only toggle and the CTA.
 */
@Composable
private fun SearchCard(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    budget: String,
    onBudgetChange: (String) -> Unit,
    recommendedOnly: Boolean,
    onRecommendedOnlyChange: (Boolean) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "2 · Budget & requirements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. outdoor venue with catering") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = budget,
                onValueChange = onBudgetChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Any budget") },
                prefix = { Text("₹") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Show recommended only",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Top-rated AI picks only",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = recommendedOnly,
                    onCheckedChange = onRecommendedOnlyChange
                )
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF6C63FF), Color(0xFFA259FF))
                        )
                    )
                    .clickable(onClick = onSearch)
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Get Smart Recommendations",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/** Empty state: explains how the screen works before the first search. */
@Composable
private fun InitialView(
    selectedEventType: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "🤖", style = MaterialTheme.typography.displayMedium)

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Your AI shortlist starts here",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Tell me your event, budget and what matters to you — " +
                    "I'll rank the best packages and services for you.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            listOf(
                "Pick your event type above",
                "Add a budget and your requirements",
                "Tap Get Smart Recommendations"
            ).forEachIndexed { index, step ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Currently selected: " +
                    selectedEventType.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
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

// ==================== RESULTS ====================

@Composable
private fun ResultsHeaderCard(query: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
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
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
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
        modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("🤖 AI is analyzing...", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Finding the best packages and services for you",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorView(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("⚠️", style = MaterialTheme.typography.displayMedium)
            Spacer(Modifier.height(16.dp))
            Text("Unable to fetch recommendations", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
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
