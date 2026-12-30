package com.eventura.app.ui.client.ai

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.eventura.app.data.models.rag.RagEventCategory
import com.eventura.app.viewmodel.RagRecommendationViewModel

/**
 * AI launcher — pick an event type and an optional budget, then open the
 * recommendation list. Event chips come from `GET /rag/events` so they only
 * offer categories the knowledge base actually has packages for.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RagLauncherScreen(
    navController: NavHostController,
    onNavigateBack: () -> Unit = {},
    viewModel: RagRecommendationViewModel = hiltViewModel()
) {
    var selectedEvent by remember { mutableStateOf<RagEventCategory?>(null) }
    var budget by remember { mutableStateOf("") }

    val remoteEvents by viewModel.eventCategories.collectAsState()

    // Shown while loading, and as the offline fallback if the RAG service is
    // unreachable — ids match the ones used when the indexes were built.
    val fallbackEvents = remember {
        listOf(
            RagEventCategory("event_wedding", "Wedding", packageCount = 0),
            RagEventCategory("event_birthday", "Birthday", packageCount = 0),
            RagEventCategory("event_corporate", "Corporate Event", packageCount = 0),
            RagEventCategory("event_party", "Private Party", packageCount = 0),
            RagEventCategory("event_anniversary", "Anniversary", packageCount = 0),
            RagEventCategory("event_engagement", "Engagement", packageCount = 0)
        )
    }

    val events = if (remoteEvents.isNotEmpty()) remoteEvents else fallbackEvents

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose Your Event") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            "AI Smart Recommendations",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Powered by RAG Vector Search",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Event Type Selection
            Text(
                "Select Event Type",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            events.forEach { event ->
                EventTypeCard(
                    event = event,
                    isSelected = selectedEvent == event,
                    onClick = {
                        selectedEvent = event
                        // Never pre-fill the budget — an invented number would
                        // silently filter out packages the user could afford.
                        budget = ""
                    }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(24.dp))

            // Budget Input
            Text(
                "Budget (Optional)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = budget,
                onValueChange = { budget = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Budget") },
                prefix = { Text("₹") },
                placeholder = { Text("Enter amount") },
                singleLine = true
            )

            Spacer(Modifier.height(24.dp))

            // Continue Button
            Button(
                onClick = {
                    selectedEvent?.let { event ->
                        // 0 = no budget constraint (route requires an int).
                        val budgetValue = budget.toDoubleOrNull()?.takeIf { it > 0 } ?: 0.0
                        navController.navigate(
                            "rag_recommendations/${event.id}/$budgetValue"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedEvent != null
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Get Recommendations")
            }
        }
    }
}

@Composable
private fun EventTypeCard(
    event: RagEventCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = eventColor(event.id)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                color.copy(alpha = 0.2f)
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected)
            androidx.compose.foundation.BorderStroke(2.dp, color)
        else
            null,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    eventEmoji(event.id),
                    style = MaterialTheme.typography.displaySmall
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        event.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (event.packageCount > 0)
                            "${event.packageCount} package${if (event.packageCount == 1) "" else "s"} available"
                        else
                            "Browse matching packages",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            if (isSelected) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = "Selected",
                    tint = color
                )
            }
        }
    }
}

private fun eventEmoji(id: String): String = when (id) {
    "event_wedding" -> "💒"
    "event_birthday" -> "🎂"
    "event_corporate" -> "💼"
    "event_party" -> "🎉"
    "event_anniversary" -> "💞"
    "event_engagement" -> "💍"
    "event_graduation" -> "🎓"
    "event_baby_shower" -> "👶"
    else -> "✨"
}

private fun eventColor(id: String): Color = when (id) {
    "event_wedding" -> Color(0xFFE91E63)
    "event_birthday" -> Color(0xFF9C27B0)
    "event_corporate" -> Color(0xFF3F51B5)
    "event_party" -> Color(0xFFFF9800)
    "event_anniversary" -> Color(0xFFF44336)
    "event_engagement" -> Color(0xFF00BCD4)
    "event_graduation" -> Color(0xFF009688)
    "event_baby_shower" -> Color(0xFF8BC34A)
    else -> Color(0xFF4CAF50)
}
