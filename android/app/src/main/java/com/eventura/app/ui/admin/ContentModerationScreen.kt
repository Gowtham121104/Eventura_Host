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
fun ContentModerationScreen(
    onBackPressed: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) } // 0: Reviews, 1: Media, 2: Reports
    
    val reviews = remember { getSampleReviews() }
    val mediaItems = remember { getSampleMediaItems() }
    val reports = remember { getSampleReports() }
    
    val filteredReviews = reviews.filter { review ->
        searchQuery.isEmpty() || 
        review.userName.contains(searchQuery, ignoreCase = true) ||
        review.eventTitle.contains(searchQuery, ignoreCase = true)
    }
    
    val filteredMediaItems = mediaItems.filter { media ->
        searchQuery.isEmpty() || 
        media.eventTitle.contains(searchQuery, ignoreCase = true) ||
        media.uploadedBy.contains(searchQuery, ignoreCase = true)
    }
    
    val filteredReports = reports.filter { report ->
        searchQuery.isEmpty() || 
        report.reportedBy.contains(searchQuery, ignoreCase = true) ||
        report.reason.contains(searchQuery, ignoreCase = true)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Content Moderation",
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
                        title = "Pending Reviews",
                        value = reviews.count { it.status == "Pending" }.toString(),
                        subtitle = "Awaiting moderation",
                        icon = Icons.Filled.Reviews,
                        color = AdminColors.Warning
                    )
                    
                    StatCard(
                        modifier = Modifier.weight(1f),
                        title = "Reported Content",
                        value = reports.size.toString(),
                        subtitle = "Needs investigation",
                        icon = Icons.Filled.Report,
                        color = AdminColors.Danger
                    )
                }
            }
            
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search...") },
                    placeholder = { Text("Search by user, event or reason") },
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
                                    text = "Reviews",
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
                                    text = "Media Gallery",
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
                                    text = "Reports",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (selectedTab == 2) AdminColors.Primary else AdminColors.TextSecondary
                                    )
                                )
                            }
                        )
                    }
                    
                    // Tab Content
                    when (selectedTab) {
                        0 -> ReviewsTab(filteredReviews)
                        1 -> MediaGalleryTab(filteredMediaItems)
                        2 -> ReportsTab(filteredReports)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewsTab(reviews: List<Review>) {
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
                    text = "User",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Event",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Rating",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
            
            // Review Rows
            if (reviews.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No reviews found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                reviews.forEachIndexed { index, review ->
                    ReviewRow(review = review)
                    if (index < reviews.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewRow(review: Review) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // User Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = review.userName,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = review.userEmail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Event
        Text(
            text = review.eventTitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Rating
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = if (review.rating >= 1) AdminColors.Warning else AdminColors.Divider,
                    modifier = Modifier.size(AdminDimensions.IconSizeSmall)
                )
                Text(
                    text = review.rating.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.padding(start = AdminDimensions.SpaceExtraSmall)
                )
            }
        }
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (review.status) {
                "Pending" -> AdminColors.Warning to "Pending"
                "Approved" -> AdminColors.Success to "Approved"
                "Hidden" -> AdminColors.Danger to "Hidden"
                "Flagged" -> AdminColors.Info to "Flagged"
                else -> AdminColors.TextSecondary to review.status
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
                onClick = { /* Handle hide */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.VisibilityOff,
                    contentDescription = "Hide",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun MediaGalleryTab(mediaItems: List<MediaItem>) {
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
                    text = "Uploaded By",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Event",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Type",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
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
            
            // Media Rows
            if (mediaItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No media items found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                mediaItems.forEachIndexed { index, media ->
                    MediaRow(mediaItem = media)
                    if (index < mediaItems.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun MediaRow(mediaItem: MediaItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Uploader Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = mediaItem.uploadedBy,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mediaItem.uploaderEmail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Event
        Text(
            text = mediaItem.eventTitle,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Type
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (icon, typeColor) = when (mediaItem.mediaType) {
                "Image" -> Icons.Filled.Image to AdminColors.Primary
                "Video" -> Icons.Filled.VideoLibrary to AdminColors.Secondary
                else -> Icons.Filled.InsertDriveFile to AdminColors.Info
            }
            
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = typeColor,
                    modifier = Modifier.size(AdminDimensions.IconSizeSmall)
                )
                Text(
                    text = mediaItem.mediaType,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AdminColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    ),
                    modifier = Modifier.padding(start = AdminDimensions.SpaceExtraSmall)
                )
            }
        }
        
        // Status
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            val (statusColor, statusText) = when (mediaItem.status) {
                "Visible" -> AdminColors.Success to "Visible"
                "Hidden" -> AdminColors.Danger to "Hidden"
                "Flagged" -> AdminColors.Warning to "Flagged"
                "Pending" -> AdminColors.Info to "Pending"
                else -> AdminColors.TextSecondary to mediaItem.status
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
                onClick = { /* Handle view media */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = "View Media",
                    tint = AdminColors.Info
                )
            }
            
            Spacer(modifier = Modifier.width(AdminDimensions.SpaceSmall))
            
            IconButton(
                onClick = { /* Handle hide */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.VisibilityOff,
                    contentDescription = "Hide",
                    tint = AdminColors.Danger
                )
            }
        }
    }
}

@Composable
fun ReportsTab(reports: List<Report>) {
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
                    text = "Reported By",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Reason",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = AdminColors.TextPrimary
                    ),
                    modifier = Modifier.weight(1.5f)
                )
                Text(
                    text = "Date",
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
            
            // Report Rows
            if (reports.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AdminDimensions.SpaceLarge),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No reports found",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = AdminColors.TextSecondary
                        )
                    )
                }
            } else {
                reports.forEachIndexed { index, report ->
                    ReportRow(report = report)
                    if (index < reports.size - 1) {
                        Divider(color = AdminColors.Divider)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportRow(report: Report) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AdminDimensions.CardPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Reporter Info
        Column(
            modifier = Modifier.weight(2f)
        ) {
            Text(
                text = report.reportedBy,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = AdminColors.TextPrimary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = report.reporterEmail,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AdminColors.TextSecondary
                )
            )
        }
        
        // Reason
        Text(
            text = report.reason,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = AdminColors.TextSecondary
            ),
            modifier = Modifier.weight(1.5f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Date
        Text(
            text = report.reportDate,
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
            val (statusColor, statusText) = when (report.status) {
                "Pending" -> AdminColors.Warning to "Pending"
                "Resolved" -> AdminColors.Success to "Resolved"
                "Dismissed" -> AdminColors.Danger to "Dismissed"
                "Under Investigation" -> AdminColors.Info to "Investigating"
                else -> AdminColors.TextSecondary to report.status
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
                onClick = { /* Handle resolve */ },
                modifier = Modifier.size(AdminDimensions.IconSizeMedium)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Resolve",
                    tint = AdminColors.Success
                )
            }
        }
    }
}

// Data Models
data class Review(
    val id: String,
    val userName: String,
    val userEmail: String,
    val eventTitle: String,
    val rating: Int,
    val comment: String,
    val status: String, // Pending, Approved, Hidden, Flagged
    val submissionDate: String
)

data class MediaItem(
    val id: String,
    val uploadedBy: String,
    val uploaderEmail: String,
    val eventTitle: String,
    val mediaType: String, // Image, Video
    val status: String, // Visible, Hidden, Flagged, Pending
    val uploadDate: String
)

data class Report(
    val id: String,
    val reportedBy: String,
    val reporterEmail: String,
    val reason: String,
    val description: String,
    val status: String, // Pending, Resolved, Dismissed, Under Investigation
    val reportDate: String
)

// Sample Data
fun getSampleReviews(): List<Review> {
    return listOf(
        Review(
            id = "REV-001",
            userName = "Priya Sharma",
            userEmail = "priya.sharma@example.com",
            eventTitle = "Corporate Annual Gala",
            rating = 5,
            comment = "Exceptional service and attention to detail!",
            status = "Pending",
            submissionDate = "2024-05-16"
        ),
        Review(
            id = "REV-002",
            userName = "Rahul Verma",
            userEmail = "rahul.verma@example.com",
            eventTitle = "Wedding Anniversary Celebration",
            rating = 4,
            comment = "Good experience overall, minor issues with timing.",
            status = "Approved",
            submissionDate = "2024-05-12"
        ),
        Review(
            id = "REV-003",
            userName = "Anjali Mehta",
            userEmail = "anjali.mehta@example.com",
            eventTitle = "Product Launch Conference",
            rating = 2,
            comment = "Poor organization and vendor delays.",
            status = "Flagged",
            submissionDate = "2024-05-10"
        ),
        Review(
            id = "REV-004",
            userName = "Vikram Singh",
            userEmail = "vikram.singh@example.com",
            eventTitle = "Music Festival",
            rating = 5,
            comment = "Amazing event! Everything was perfect.",
            status = "Approved",
            submissionDate = "2024-05-18"
        )
    )
}

fun getSampleMediaItems(): List<MediaItem> {
    return listOf(
        MediaItem(
            id = "MEDIA-001",
            uploadedBy = "EventCraft Solutions",
            uploaderEmail = "info@eventcraft.com",
            eventTitle = "Corporate Annual Gala",
            mediaType = "Image",
            status = "Visible",
            uploadDate = "2024-05-15"
        ),
        MediaItem(
            id = "MEDIA-002",
            uploadedBy = "Royal Events",
            uploaderEmail = "contact@royalevents.com",
            eventTitle = "Wedding Anniversary Celebration",
            mediaType = "Video",
            status = "Flagged",
            uploadDate = "2024-05-13"
        ),
        MediaItem(
            id = "MEDIA-003",
            uploadedBy = "SoundWave Productions",
            uploaderEmail = "info@soundwave.com",
            eventTitle = "Music Festival",
            mediaType = "Image",
            status = "Pending",
            uploadDate = "2024-05-17"
        ),
        MediaItem(
            id = "MEDIA-004",
            uploadedBy = "Noble Affairs",
            uploaderEmail = "hello@nobleaffairs.com",
            eventTitle = "Charity Fundraising Dinner",
            mediaType = "Image",
            status = "Visible",
            uploadDate = "2024-05-08"
        )
    )
}

fun getSampleReports(): List<Report> {
    return listOf(
        Report(
            id = "REPORT-001",
            reportedBy = "Client User",
            reporterEmail = "client@example.com",
            reason = "Inappropriate Content",
            description = "Media contains inappropriate content that violates community guidelines.",
            status = "Pending",
            reportDate = "2024-05-16"
        ),
        Report(
            id = "REPORT-002",
            reportedBy = "Organizer User",
            reporterEmail = "organizer@example.com",
            reason = "Spam Review",
            description = "Review appears to be fake or spam content.",
            status = "Under Investigation",
            reportDate = "2024-05-14"
        ),
        Report(
            id = "REPORT-003",
            reportedBy = "Vendor User",
            reporterEmail = "vendor@example.com",
            reason = "Harassment",
            description = "User is posting harassing comments on vendor profile.",
            status = "Resolved",
            reportDate = "2024-05-10"
        ),
        Report(
            id = "REPORT-004",
            reportedBy = "Admin User",
            reporterEmail = "admin@example.com",
            reason = "Policy Violation",
            description = "Content violates platform terms of service.",
            status = "Dismissed",
            reportDate = "2024-05-05"
        )
    )
}