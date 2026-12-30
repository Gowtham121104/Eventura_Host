package com.eventura.app.ui.admin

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.eventura.app.ui.theme.admin.AdminColors
import com.eventura.app.ui.theme.admin.AdminDimensions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationComplianceScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0: Organizer KYC, 1: Vendor KYC, 2: Compliance
    
    val organizerKYCs = remember { getSampleOrganizerKYCs() }
    val vendorKYCs = remember { getSampleVendorKYCs() }
    val complianceRecords = remember { getSampleComplianceRecords() }
    
    val filteredOrganizerKYCs = organizerKYCs.filter { kyc ->
        searchQuery.isEmpty() || 
        kyc.businessName.contains(searchQuery, ignoreCase = true) ||
        kyc.ownerName.contains(searchQuery, ignoreCase = true)
    }
    
    val filteredVendorKYCs = vendorKYCs.filter { kyc ->
        searchQuery.isEmpty() || 
        kyc.businessName.contains(searchQuery, ignoreCase = true) ||
        kyc.ownerName.contains(searchQuery, ignoreCase = true)
    }
    
    val filteredComplianceRecords = complianceRecords.filter { record ->
        searchQuery.isEmpty() || 
        record.entityName.contains(searchQuery, ignoreCase = true) ||
        record.policyName.contains(searchQuery, ignoreCase = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Verification & Compliance",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = AdminColors.TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = AdminColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AdminColors.Surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AdminColors.Background)
                .padding(paddingValues),
            contentPadding = PaddingValues(AdminDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceMedium)
        ) {
            // Stats Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AdminDimensions.SpaceSmall)
                ) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Pending KYC",
                        value = (organizerKYCs.count { it.status == "Pending" } + 
                                vendorKYCs.count { it.status == "Pending" }).toString(),
                        subtitle = "Awaiting review",
                        icon = Icons.Filled.Pending,
                        color = AdminColors.Warning
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Verified Entities",
                        value = (organizerKYCs.count { it.status == "Verified" } + 
                                vendorKYCs.count { it.status == "Verified" }).toString(),
                        subtitle = "Successfully verified",
                        icon = Icons.Filled.Verified,
                        color = AdminColors.Success
                    )
                }
            }
            
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search...") },
                    placeholder = { Text("Search by business or owner name") },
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
                    shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
                )
            }
            
            // Tabbed Content
            item {
                Column {
                    // Tab Row
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = AdminColors.Surface
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Text(
                                    text = "Organizer KYC",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 0) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                        
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Text(
                                    text = "Vendor KYC",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 1) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                        
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = {
                                Text(
                                    text = "Compliance",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 2) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                    }
                    
                    // Tab Content
                    when (selectedTab) {
                        0 -> OrganizerKYCTab(filteredOrganizerKYCs)
                        1 -> VendorKYCTab(filteredVendorKYCs)
                        2 -> ComplianceTab(filteredComplianceRecords)
                    }
                }
            }
        }
    }
}

@Composable
fun OrganizerKYCTab(kycs: List<KYCRecord>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AdminDimensions.CardPadding),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Business",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Owner",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Submitted",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
            
            Divider(color = AdminColors.Divider)
            
            // KYC Rows
            if (kycs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No organizer KYC records found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                kycs.forEachIndexed { index, kyc ->
                    KYCRow(kyc = kyc)
                    if (index < kycs.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun VendorKYCTab(kycs: List<KYCRecord>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AdminDimensions.CardPadding),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Business",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Owner",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Submitted",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
            
            Divider(color = AdminColors.Divider)
            
            // KYC Rows
            if (kycs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No vendor KYC records found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                kycs.forEachIndexed { index, kyc ->
                    KYCRow(kyc = kyc)
                    if (index < kycs.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun KYCRow(kyc: KYCRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Business Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = kyc.businessName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = kyc.businessType,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Owner
        Text(
            text = kyc.ownerName,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Submitted Date
        Text(
            text = kyc.submittedDate,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (kyc.status) {
                "Pending" -> AdminColors.Warning to "Pending"
                "Verified" -> AdminColors.Success to "Verified"
                "Rejected" -> AdminColors.Danger to "Rejected"
                "Re-upload" -> AdminColors.Info to "Re-upload"
                else -> AdminColors.TextSecondary to kyc.status
            }
            
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(
                        horizontal = AdminDimensions.SpaceSmall,
                        vertical = AdminDimensions.SpaceExtraSmall
                    )
                )
            }
        }
        
        // Actions
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = { /* Handle view documents */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "View Documents",
                    tint = AdminColors.Info
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle approve */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Approve",
                    tint = AdminColors.Success
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle reject */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Reject",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun ComplianceTab(records: List<ComplianceRecord>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = AdminColors.CardBackground
        ),
        shape = RoundedCornerShape(AdminDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AdminDimensions.CardPadding),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Entity",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Policy",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Last Checked",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Status",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = "Actions",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }
            
            Divider(color = AdminColors.Divider)
            
            // Compliance Rows
            if (records.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No compliance records found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                records.forEachIndexed { index, record ->
                    ComplianceRow(record = record)
                    if (index < records.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun ComplianceRow(record: ComplianceRecord) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Entity Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = record.entityName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = record.entityType,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Policy
        Text(
            text = record.policyName,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Last Checked Date
        Text(
            text = record.lastCheckedDate,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1f)
        )
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (record.status) {
                "Compliant" -> AdminColors.Success to "Compliant"
                "Non-compliant" -> AdminColors.Danger to "Non-compliant"
                "Pending Review" -> AdminColors.Warning to "Pending"
                "Under Review" -> AdminColors.Info to "Reviewing"
                else -> AdminColors.TextSecondary to record.status
            }
            
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = statusColor,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(
                        horizontal = AdminDimensions.SpaceSmall,
                        vertical = AdminDimensions.SpaceExtraSmall
                    )
                )
            }
        }
        
        // Actions
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(
                onClick = { /* Handle view details */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "View Details",
                    tint = AdminColors.Info
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle review */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Assessment,
                    contentDescription = "Review",
                    tint = AdminColors.Primary
                )
            }
        }
    }
}

// Data Models
data class KYCRecord(
    val id: String,
    val businessName: String,
    val businessType: String,
    val ownerName: String,
    val submittedDate: String,
    val status: String // Pending, Verified, Rejected, Re-upload
)

data class ComplianceRecord(
    val id: String,
    val entityName: String,
    val entityType: String, // Organizer or Vendor
    val policyName: String,
    val lastCheckedDate: String,
    val status: String // Compliant, Non-compliant, Pending Review, Under Review
)

// Sample Data
fun getSampleOrganizerKYCs(): List<KYCRecord> {
    return listOf(
        KYCRecord(
            id = "KYC-ORG-001",
            businessName = "EventCraft Solutions Pvt. Ltd.",
            businessType = "Event Organizer",
            ownerName = "John Smith",
            submittedDate = "2024-05-15",
            status = "Pending"
        ),
        KYCRecord(
            id = "KYC-ORG-002",
            businessName = "Royal Events",
            businessType = "Wedding Planner",
            ownerName = "Sarah Johnson",
            submittedDate = "2024-05-10",
            status = "Verified"
        ),
        KYCRecord(
            id = "KYC-ORG-003",
            businessName = "SoundWave Productions",
            businessType = "Entertainment",
            ownerName = "Michael Brown",
            submittedDate = "2024-05-05",
            status = "Rejected"
        ),
        KYCRecord(
            id = "KYC-ORG-004",
            businessName = "Noble Affairs",
            businessType = "Corporate Events",
            ownerName = "Emily Davis",
            submittedDate = "2024-05-18",
            status = "Re-upload"
        )
    )
}

fun getSampleVendorKYCs(): List<KYCRecord> {
    return listOf(
        KYCRecord(
            id = "KYC-VEN-001",
            businessName = "Elite Catering Co.",
            businessType = "Catering",
            ownerName = "Rajesh Kumar",
            submittedDate = "2024-05-12",
            status = "Verified"
        ),
        KYCRecord(
            id = "KYC-VEN-002",
            businessName = "Royal Decorators",
            businessType = "Decoration",
            ownerName = "Priya Sharma",
            submittedDate = "2024-05-14",
            status = "Pending"
        ),
        KYCRecord(
            id = "KYC-VEN-003",
            businessName = "StageCraft Rentals",
            businessType = "Equipment Rental",
            ownerName = "Amit Patel",
            submittedDate = "2024-05-08",
            status = "Verified"
        ),
        KYCRecord(
            id = "KYC-VEN-004",
            businessName = "Capture Moments Photography",
            businessType = "Photography",
            ownerName = "Sneha Reddy",
            submittedDate = "2024-05-16",
            status = "Re-upload"
        )
    )
}

fun getSampleComplianceRecords(): List<ComplianceRecord> {
    return listOf(
        ComplianceRecord(
            id = "COMP-001",
            entityName = "EventCraft Solutions Pvt. Ltd.",
            entityType = "Organizer",
            policyName = "Data Protection Policy",
            lastCheckedDate = "2024-05-10",
            status = "Compliant"
        ),
        ComplianceRecord(
            id = "COMP-002",
            entityName = "Elite Catering Co.",
            entityType = "Vendor",
            policyName = "Food Safety Standards",
            lastCheckedDate = "2024-05-12",
            status = "Non-compliant"
        ),
        ComplianceRecord(
            id = "COMP-003",
            entityName = "Royal Events",
            entityType = "Organizer",
            policyName = "Insurance Coverage",
            lastCheckedDate = "2024-05-05",
            status = "Under Review"
        ),
        ComplianceRecord(
            id = "COMP-004",
            entityName = "SoundWave Productions",
            entityType = "Organizer",
            policyName = "Copyright Compliance",
            lastCheckedDate = "2024-05-15",
            status = "Pending Review"
        )
    )
}