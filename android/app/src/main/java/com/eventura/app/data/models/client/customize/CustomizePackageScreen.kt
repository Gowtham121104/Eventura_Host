package com.eventura.app.ui.client.customize

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.client.EventPackage
import com.eventura.app.data.models.client.PackageInclusion
import com.eventura.app.ui.client.dashboard.getSamplePackages

/**
 * Data class to track selected state of each inclusion
 */
data class SelectableInclusion(
    val inclusion: PackageInclusion,
    val isSelected: Boolean,
    val priceContribution: Double // How much this service contributes to total price
)

/**
 * Customize Package Screen - Allows users to select/deselect services
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizePackageScreen(
    packageId: String,
    onBackClick: () -> Unit,
    onReviewBooking: (String, List<PackageInclusion>, Double) -> Unit
) {
    // Look up the package
    val eventPackage = getSamplePackages().find { it.id == packageId } ?: return

    // Calculate price per inclusion (divide total price by number of inclusions)
    val pricePerInclusion = eventPackage.price / eventPackage.inclusions.size

    // Initialize all inclusions as selected
    var selectableInclusions by remember {
        mutableStateOf(
            eventPackage.inclusions.map { inclusion ->
                SelectableInclusion(
                    inclusion = inclusion,
                    isSelected = true,
                    priceContribution = pricePerInclusion
                )
            }
        )
    }

    // Calculate current total price based on selected items
    val currentTotal = selectableInclusions
        .filter { it.isSelected }
        .sumOf { it.priceContribution }

    // Get selected inclusions
    val selectedInclusions = selectableInclusions
        .filter { it.isSelected }
        .map { it.inclusion }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customize Package") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Package Info Header
            PackageInfoHeader(eventPackage = eventPackage)

            // Instructions
            InstructionsCard()

            // Customizable Services List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Select Services",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(selectableInclusions.size) { index ->
                    CustomizableServiceItem(
                        selectableInclusion = selectableInclusions[index],
                        onToggle = { isSelected ->
                            selectableInclusions = selectableInclusions.toMutableList().apply {
                                this[index] = this[index].copy(isSelected = isSelected)
                            }
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }

            // Bottom Price Summary and Review Button
            PriceSummarySection(
                originalPrice = eventPackage.price,
                currentPrice = currentTotal,
                selectedCount = selectedInclusions.size,
                totalCount = eventPackage.inclusions.size,
                onReviewClick = {
                    onReviewBooking(packageId, selectedInclusions, currentTotal)
                },
                isValid = selectedInclusions.isNotEmpty()
            )
        }
    }
}

@Composable
private fun PackageInfoHeader(eventPackage: EventPackage) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = eventPackage.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = eventPackage.eventType.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun InstructionsCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = Color(0xFF1976D2),
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Select or deselect services to customize your package. The price will adjust automatically based on your selection.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0)
            )
        }
    }
}

@Composable
private fun CustomizableServiceItem(
    selectableInclusion: SelectableInclusion,
    onToggle: (Boolean) -> Unit
) {
    val inclusion = selectableInclusion.inclusion

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selectableInclusion.isSelected) {
                MaterialTheme.colorScheme.surface
            } else {
                Color(0xFFF5F5F5)
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (selectableInclusion.isSelected) 4.dp else 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Checkbox
            Checkbox(
                checked = selectableInclusion.isSelected,
                onCheckedChange = onToggle,
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Service details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = inclusion.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectableInclusion.isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            Color.Gray
                        }
                    )

                    if (inclusion.isCustomizable) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFFFEBEE)
                        ) {
                            Text(
                                text = "Customizable",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC62828)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = inclusion.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectableInclusion.isSelected) {
                        Color(0xFF666666)
                    } else {
                        Color.Gray
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Price contribution
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Money,
                        contentDescription = null,
                        tint = if (selectableInclusion.isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Gray
                        },
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "₹${selectableInclusion.priceContribution.toInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selectableInclusion.isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Gray
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceSummarySection(
    originalPrice: Double,
    currentPrice: Double,
    selectedCount: Int,
    totalCount: Int,
    onReviewClick: () -> Unit,
    isValid: Boolean
) {
    val discount = originalPrice - currentPrice
    val discountPercentage = ((discount / originalPrice) * 100).toInt()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            // Price summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Selected Services",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                    Text(
                        text = "$selectedCount of $totalCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    if (discount > 0) {
                        Text(
                            text = "₹${originalPrice.toInt()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                    }
                    Text(
                        text = "₹${currentPrice.toInt()}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (discount > 0) {
                        Text(
                            text = "Save $discountPercentage%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Review button
            Button(
                onClick = onReviewClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = isValid
            ) {
                Icon(
                    imageVector = Icons.Filled.RateReview,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Review Booking",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (!isValid) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFFA000),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Please select at least one service",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFA000)
                    )
                }
            }
        }
    }
}