package com.eventura.app.ui.client.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.eventura.app.ui.theme.EventuraTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * AI connection check — verifies the RAG service is reachable and shows what
 * it returns for a query. Kept out of the launcher; opened from inside the app.
 */
@AndroidEntryPoint
class RagTestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EventuraTheme {
                RagTestScreen()
            }
        }
    }
}

@Composable
fun RagTestScreen(
    viewModel: com.eventura.app.viewmodel.RagRecommendationViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    var eventType by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }

    val uiState by viewModel.uiState.collectAsState()
    val packages by viewModel.recommendedPackages.collectAsState()
    val services by viewModel.recommendedServices.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("AI Connection Check", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Confirm the recommendation service is running and responding.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("What are you planning?") },
            placeholder = { Text("Describe your event and requirements") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = eventType,
            onValueChange = { eventType = it },
            label = { Text("Event type") },
            placeholder = { Text("wedding, birthday, corporate…") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Budget (₹)") },
            placeholder = { Text("Enter your budget") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                viewModel.getRecommendations(
                    query = query,
                    eventType = eventType,
                    budget = budget.toDoubleOrNull()
                )
            },
            enabled = query.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Check Connection")
        }

        Spacer(Modifier.height(16.dp))

        when (val state = uiState) {
            is com.eventura.app.viewmodel.RagUiState.Loading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(8.dp))
                Text("Contacting the AI service…")
            }
            is com.eventura.app.viewmodel.RagUiState.Success -> {
                Text(
                    "Connected — ${packages.size} package(s), ${services.size} service(s) found",
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(8.dp))

                packages.forEach { pkg ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(pkg.name, style = MaterialTheme.typography.titleSmall)
                            Text("₹${pkg.price}")
                            Text("Rating: ${pkg.rating}")
                        }
                    }
                }
            }
            is com.eventura.app.viewmodel.RagUiState.Error -> {
                Text(
                    state.message,
                    color = MaterialTheme.colorScheme.error
                )
            }
            else -> {
                Text(
                    "Enter a description of your event to run a check.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
