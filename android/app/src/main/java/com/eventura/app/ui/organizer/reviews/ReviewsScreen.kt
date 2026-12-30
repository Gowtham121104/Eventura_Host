package com.eventura.app.ui.organizer.reviews

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eventura.app.data.models.organizer.Review
import com.eventura.app.data.models.organizer.ServiceType
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*

/**
 * Reviews & Ratings Screen - Manage client feedback
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    onNavigateBack: () -> Unit = {},
    onReplyToReview: (String) -> Unit = {}
) {
    val reviews = remember { getSampleReviews() }
    val averageRating = remember { reviews.map { it.rating }.average().toFloat() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Reviews & Ratings",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = OrganizerColors.Accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format("%.1f", averageRating),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.Accent
                                )
                            )
                            Text(
                                text = " (${reviews.size} reviews)",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = OrganizerColors.TextSecondary
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
                .padding(paddingValues),
            contentPadding = PaddingValues(OrganizerDimensions.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(OrganizerDimensions.SpaceMedium)
        ) {
            // Rating summary
            item {
                RatingSummaryCard(reviews, averageRating)
            }
            
            // Reviews list
            items(reviews) { review ->
                ReviewCard(
                    review = review,
                    onReply = { onReplyToReview(review.id) }
                )
            }
        }
    }
}

@Composable
fun RatingSummaryCard(reviews: List<Review>, averageRating: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = String.format("%.1f", averageRating),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = OrganizerColors.TextPrimary
                        )
                    )
                    RatingStars(averageRating, size = 20.dp)
                    Text(
                        text = "${reviews.size} total reviews",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                }
                
                // Rating distribution
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (star in 5 downTo 1) {
                        val count = reviews.count { it.rating.toInt() == star }
                        RatingBar(star, count, reviews.size)
                    }
                }
            }
        }
    }
}

@Composable
fun RatingBar(star: Int, count: Int, total: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "$star",
            style = MaterialTheme.typography.labelSmall.copy(
                color = OrganizerColors.TextSecondary
            )
        )
        Icon(
            Icons.Filled.Star,
            contentDescription = null,
            tint = OrganizerColors.Accent,
            modifier = Modifier.size(12.dp)
        )
        LinearProgressIndicator(
            progress = if (total > 0) count.toFloat() / total else 0f,
            modifier = Modifier.width(60.dp).height(4.dp),
            color = OrganizerColors.Accent,
            trackColor = OrganizerColors.Divider
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall.copy(
                color = OrganizerColors.TextSecondary
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewCard(
    review: Review,
    onReply: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        ),
        shape = RoundedCornerShape(OrganizerDimensions.CardCornerRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OrganizerDimensions.CardPadding)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Client avatar
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = OrganizerColors.Primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = review.clientName.first().toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = OrganizerColors.TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                    
                    Column {
                        Text(
                            text = review.clientName,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = formatDate(review.reviewDate),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                    }
                }
                
                RatingStars(review.rating, size = 16.dp)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Event title
            Text(
                text = review.eventTitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.Accent,
                    fontWeight = FontWeight.Medium
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Review text
            Text(
                text = review.reviewText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextPrimary
                )
            )
            
            // Organizer response
            if (review.organizerResponse != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = OrganizerColors.SurfaceDark,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Reply,
                                contentDescription = null,
                                tint = OrganizerColors.TextSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Your Response",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = OrganizerColors.TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = review.organizerResponse,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextPrimary
                            )
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(
                    onClick = onReply,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = OrganizerColors.Accent
                    )
                ) {
                    Icon(
                        Icons.Filled.Reply,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reply to Review")
                }
            }
        }
    }
}

@Composable
fun RatingStars(rating: Float, size: androidx.compose.ui.unit.Dp) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Icon(
                imageVector = if (index < rating.toInt()) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = null,
                tint = OrganizerColors.Accent,
                modifier = Modifier.size(size)
            )
        }
    }
}

fun formatDate(date: Date): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return dateFormat.format(date)
}

fun getSampleReviews(): List<Review> {
    return listOf(
        Review(
            id = "r1",
            eventId = "e1",
            eventTitle = "Smith Wedding Ceremony",
            clientId = "c1",
            clientName = "Jane Smith",
            clientProfileImageUrl = "",
            rating = 5f,
            reviewText = "Absolutely amazing service! The team was professional, attentive, and made our wedding day perfect. Every detail was handled with care. Highly recommend!",
            reviewDate = Date(),
            organizerResponse = "Thank you so much for the kind words! It was our pleasure to be part of your special day.",
            responseDate = Date(),
            serviceRatings = mapOf(
                ServiceType.PHOTOGRAPHY to 5f,
                ServiceType.CATERING to 5f,
                ServiceType.DECORATION to 5f
            ),
            wouldRecommend = true,
            isPublic = true,
            helpful = 12
        ),
        Review(
            id = "r2",
            eventId = "e2",
            eventTitle = "TechCorp Annual Conference",
            clientId = "c2",
            clientName = "Michael Johnson",
            clientProfileImageUrl = "",
            rating = 4f,
            reviewText = "Great event management! Everything was well-organized and ran smoothly. The only minor issue was the timing of lunch, but overall very satisfied.",
            reviewDate = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -2) }.time,
            organizerResponse = null,
            responseDate = null,
            serviceRatings = mapOf(
                ServiceType.VENUE to 5f,
                ServiceType.CATERING to 4f,
                ServiceType.ENTERTAINMENT to 4f
            ),
            wouldRecommend = true,
            isPublic = true,
            helpful = 8
        )
    )
}
