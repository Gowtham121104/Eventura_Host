package com.eventura.app.ui.client.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.viewmodel.IBookingViewModel

@Composable
fun CustomizationScreen(
    viewModel: IBookingViewModel,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    val serviceNameState by viewModel.serviceName.observeAsState()
    val serviceName = serviceNameState ?: "Service"

    var specialRequirements by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Customize Your Service",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Add any special requests or requirements",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }

        // Service-specific tips
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFF3E5F5)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "💡 Tips for $serviceName",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    when {
                        serviceName.contains("Photography", ignoreCase = true) -> {
                            Text("• Mention if you need pre-wedding shoot")
                            Text("• Specify preferred photography style")
                            Text("• List must-have shots")
                            Text("• Mention if drone coverage is needed")
                        }
                        serviceName.contains("Catering", ignoreCase = true) -> {
                            Text("• Mention dietary restrictions")
                            Text("• Specify vegetarian/non-vegetarian preferences")
                            Text("• List any allergies")
                            Text("• Mention if live counters are needed")
                        }
                        serviceName.contains("Decoration", ignoreCase = true) -> {
                            Text("• Specify color theme preferences")
                            Text("• Mention specific decoration style")
                            Text("• List any props you want included")
                            Text("• Mention if you have a reference image")
                        }
                        serviceName.contains("DJ", ignoreCase = true) ||
                                serviceName.contains("Music", ignoreCase = true) -> {
                            Text("• List must-play songs")
                            Text("• Mention genre preferences")
                            Text("• Specify if MC services are needed")
                            Text("• List songs to avoid")
                        }
                        else -> {
                            Text("• Mention any specific requirements")
                            Text("• List preferences or restrictions")
                            Text("• Add any special requests")
                        }
                    }
                }
            }
        }

        // Special Requirements Text Field
        item {
            OutlinedTextField(
                value = specialRequirements,
                onValueChange = { specialRequirements = it },
                label = { Text("Special Requirements (Optional)") },
                placeholder = {
                    Text("Share any special requests for your event")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                maxLines = 10
            )
        }

        // Character count
        item {
            Text(
                text = "${specialRequirements.length} / 500 characters",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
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
                        viewModel.updateSpecialRequirements(
                            specialRequirements.ifEmpty { null }
                        )
                        onNext()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Next: Contact Info")
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
        }
    }
}