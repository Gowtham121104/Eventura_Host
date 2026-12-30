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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.organizer.Vendor
import com.eventura.app.data.models.organizer.VendorCategory
import com.eventura.app.data.models.organizer.AvailabilityStatus
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions

/**
 * Total Vendors Screen - Shows all registered vendors
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TotalVendorsScreen(
    onBackPressed: () -> Unit = {},
    onVendorClick: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<VendorCategory?>(null) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    
    val vendors = remember { getSampleVendors() }
    val filteredVendors = vendors.filter { vendor ->
        // Search filter
        (searchQuery.isEmpty() || 
         vendor.businessName.contains(searchQuery, ignoreCase = true) ||
         vendor.category.name.contains(searchQuery, ignoreCase = true) ||
         vendor.location.contains(searchQuery, ignoreCase = true)) &&
        // Category filter
        (selectedCategory == null || vendor.category == selectedCategory) &&
        // Status filter
        (selectedStatus == null || getVendorStatusText(vendor.availabilityStatus) == selectedStatus)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "All Vendors",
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
                    label = { Text("Search vendors...") },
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
                        items(VendorCategory.values()) { category ->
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
                    
                    // Status Chips
                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val statuses = listOf("Active", "On Hold", "Inactive")
                        items(statuses) { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = {
                                    selectedStatus = if (selectedStatus == status) null else status
                                },
                                label = {
                                    Text(
                                        text = status,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OrganizerColors.Info,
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
                VendorListItem(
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
                                Icons.Filled.People,
                                contentDescription = null,
                                tint = OrganizerColors.TextSecondary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "No vendors found",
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
 * Vendor List Item - Simplified view without ratings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorListItem(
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
            
            // Status and Events Count
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge
                val (statusColor, statusText) = when (vendor.availabilityStatus) {
                    AvailabilityStatus.AVAILABLE -> OrganizerColors.EventUpcoming to "Active"
                    AvailabilityStatus.BUSY -> OrganizerColors.EventCancelled to "On Hold"
                    AvailabilityStatus.ON_REQUEST -> OrganizerColors.Warning to "Documents Pending"
                }
                
                Surface(
                    color = statusColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = statusColor,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                
                // Events Count
                Text(
                    text = "Events: ${vendor.eventsCompleted}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
            }
        }
    }
}

// Helper function to get status text
fun getVendorStatusText(status: AvailabilityStatus): String {
    return when (status) {
        AvailabilityStatus.AVAILABLE -> "Active"
        AvailabilityStatus.BUSY -> "On Hold"
        AvailabilityStatus.ON_REQUEST -> "Documents Pending"
    }
}

// Sample data
fun getSampleVendors(): List<Vendor> {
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
            specializationKeywords = listOf(),
            contactPhone = "+91-9876543210",
            contactEmail = "info@elitecatering.com",
            location = "Mumbai",
            tags = listOf()
        ),
        Vendor(
            id = "v2",
            businessName = "Capture Moments Photography",
            category = VendorCategory.PHOTOGRAPHY,
            profileImageUrl = "https://example.com/vendors/vendor_default.jpg",
            rating = 4.9,
            reviewCount = 156,
            yearsOfExperience = 6,
            minPrice = 30000.0,
            maxPrice = 80000.0,
            availabilityStatus = AvailabilityStatus.BUSY,
            eventsCompleted = 89,
            portfolioImages = listOf(),
            description = "",
            specializationKeywords = listOf(),
            contactPhone = "+91-9876543211",
            contactEmail = "hello@capturemoments.com",
            location = "Delhi",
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
            specializationKeywords = listOf(),
            contactPhone = "+91-9876543212",
            contactEmail = "contact@royaldecorators.com",
            location = "Bangalore",
            tags = listOf()
        ),
        Vendor(
            id = "v4",
            businessName = "Sound Wave DJs",
            category = VendorCategory.DJ,
            profileImageUrl = "https://example.com/vendors/vendor_default.jpg",
            rating = 4.8,
            reviewCount = 92,
            yearsOfExperience = 7,
            minPrice = 15000.0,
            maxPrice = 45000.0,
            availabilityStatus = AvailabilityStatus.ON_REQUEST,
            eventsCompleted = 142,
            portfolioImages = listOf(),
            description = "",
            specializationKeywords = listOf(),
            contactPhone = "+91-9876543213",
            contactEmail = "bookings@soundwavedj.com",
            location = "Chennai",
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
            specializationKeywords = listOf(),
            contactPhone = "+91-9876543214",
            contactEmail = "appointments@glamourmakeup.com",
            location = "Hyderabad",
            tags = listOf()
        )
    )
}