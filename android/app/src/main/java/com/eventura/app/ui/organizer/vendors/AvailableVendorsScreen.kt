package com.eventura.app.ui.organizer.vendors

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.organizer.Vendor
import com.eventura.app.data.models.organizer.VendorCategory
import com.eventura.app.data.models.organizer.AvailabilityStatus
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*

/**
 * Available Vendors Screen - Shows only available vendors
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvailableVendorsScreen(
    onBackPressed: () -> Unit = {},
    onVendorClick: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VendorCategory?>(null) }
    
    val vendors = remember { getSampleVendors() }
    // Filter only available vendors
    val availableVendors = vendors.filter { it.availabilityStatus == AvailabilityStatus.AVAILABLE }
    
    val filteredVendors = availableVendors.filter { vendor ->
        // Search filter
        (searchQuery.isEmpty() || 
         vendor.businessName.contains(searchQuery, ignoreCase = true) ||
         vendor.category.name.contains(searchQuery, ignoreCase = true) ||
         vendor.location.contains(searchQuery, ignoreCase = true)) &&
        // Category filter
        (selectedCategory == null || vendor.category == selectedCategory)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Available Vendors",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = OrganizerColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(OrganizerColors.BackgroundDark)
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search available vendors...") },
                    placeholder = { Text("Search by name, service, or location") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                    } else null,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            // Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Service Type Chips
                    Text(
                        text = "Service Type",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Get unique categories from available vendors
                        val categories = availableVendors.map { it.category }.distinct()
                        items(categories) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = {
                                    selectedCategory = if (selectedCategory == category) null else category
                                },
                                label = {
                                    Text(
                                        text = category.name.replace("_", " "),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OrganizerColors.Accent,
                                    selectedLabelColor = OrganizerColors.BackgroundDark
                                )
                            )
                        }
                    }
                }
            }
            
            // Vendor List
            item {
                // Note: We need to use a separate LazyColumn for the vendor list
                // to avoid issues with nested scrolling
            }
            
            // Display vendors
            items(filteredVendors) { vendor ->
                AvailableVendorListItem(
                    vendor = vendor,
                    onClick = { onVendorClick(vendor.id) }
                )
            }
            
            // Empty State
            if (filteredVendors.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = OrganizerColors.TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "No available vendors found",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = OrganizerColors.TextPrimary
                                )
                            )
                            Text(
                                text = "Try adjusting your search or filters",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = OrganizerColors.TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Available Vendor List Item - Simplified view without ratings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvailableVendorListItem(
    vendor: Vendor,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Vendor Name and Service Type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = vendor.businessName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                Text(
                    text = vendor.category.name.replace("_", " "),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Location
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = OrganizerColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = vendor.location,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Contact Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Phone,
                        contentDescription = null,
                        tint = OrganizerColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = vendor.contactPhone,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Email,
                        contentDescription = null,
                        tint = OrganizerColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = vendor.contactEmail,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Availability Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Availability Badge
                Surface(
                    color = OrganizerColors.EventUpcoming.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Available",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.EventUpcoming,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                
                // Preferred Events Info
                Text(
                    text = "Preferred event size: Medium",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
            }
        }
    }
}

// Sample data for available vendors
fun getSampleAvailableVendors(): List<Vendor> {
    return listOf(
        Vendor(
            id = "v1",
            businessName = "Elite Catering Co.",
            category = VendorCategory.CATERING,
            profileImageUrl = "https://example.com/vendors/vendor_default.jpg",
            rating = 4.7,
            reviewCount = 89,
            yearsOfExperience = 8,
            minPrice = 25000.0,
            maxPrice = 75000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            eventsCompleted = 124,
            portfolioImages = listOf(),
            description = "",
            specializationKeywords = listOf("wedding", "corporate"),
            contactPhone = "+91-9876543210",
            contactEmail = "info@elitecatering.com",
            location = "Mumbai",
            tags = listOf()
        ),
        Vendor(
            id = "v3",
            businessName = "Royal Decorators",
            category = VendorCategory.DECORATION,
            profileImageUrl = "https://example.com/vendors/vendor_default.jpg",
            rating = 4.6,
            reviewCount = 78,
            yearsOfExperience = 10,
            minPrice = 40000.0,
            maxPrice = 120000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            eventsCompleted = 67,
            portfolioImages = listOf(),
            description = "",
            specializationKeywords = listOf("wedding", "birthday"),
            contactPhone = "+91-9876543212",
            contactEmail = "contact@royaldecorators.com",
            location = "Bangalore",
            tags = listOf()
        ),
        Vendor(
            id = "v5",
            businessName = "Glamour Makeup Studio",
            category = VendorCategory.MAKEUP,
            profileImageUrl = "https://example.com/vendors/vendor_default.jpg",
            rating = 4.9,
            reviewCount = 112,
            yearsOfExperience = 5,
            minPrice = 8000.0,
            maxPrice = 25000.0,
            availabilityStatus = AvailabilityStatus.AVAILABLE,
            eventsCompleted = 187,
            portfolioImages = listOf(),
            description = "",
            specializationKeywords = listOf("wedding", "corporate", "birthday"),
            contactPhone = "+91-9876543214",
            contactEmail = "appointments@glamourmakeup.com",
            location = "Hyderabad",
            tags = listOf()
        )
    )
}