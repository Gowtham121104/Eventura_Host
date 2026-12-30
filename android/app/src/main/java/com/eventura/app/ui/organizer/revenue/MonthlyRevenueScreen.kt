package com.eventura.app.ui.organizer.revenue

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.config.ImageConfig
import com.eventura.app.ui.theme.organizer.OrganizerColors
import com.eventura.app.ui.theme.organizer.OrganizerDimensions
import java.text.SimpleDateFormat
import java.util.*

/**
 * Monthly Revenue Screen - Comprehensive financial analytics dashboard
 * 
 * Features:
 * - Total monthly revenue with growth indicators
 * - Payment breakdown and category analysis
 * - Revenue trends and charts
 * - Export capabilities (PDF/CSV)
 * - Top performing events and services
 * - Payment reminders
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyRevenueScreen(
    onBackPressed: () -> Unit = {},
    onViewFullReport: () -> Unit = {},
    onExportPDF: () -> Unit = {},
    onExportCSV: () -> Unit = {},
    onViewRequests: () -> Unit = {},
    onEventClick: (String) -> Unit = {}
) {
    val revenueData = remember { getSampleMonthlyRevenue() }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "This Month Revenue",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = getCurrentMonthYear(),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                    }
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
                actions = {
                    IconButton(onClick = onExportPDF) {
                        Icon(
                            Icons.Filled.PictureAsPdf,
                            contentDescription = "Export PDF",
                            tint = OrganizerColors.EventCancelled
                        )
                    }
                    IconButton(onClick = onExportCSV) {
                        Icon(
                            Icons.Filled.TableChart,
                            contentDescription = "Export CSV",
                            tint = OrganizerColors.EventUpcoming
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        if (revenueData.totalRevenue == 0.0) {
            EmptyRevenueState(onViewRequests = onViewRequests)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrganizerColors.BackgroundDark)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Main Revenue Card
                item {
                    MainRevenueCard(revenueData)
                }
                
                // Payment Summary
                item {
                    PaymentSummaryCard(revenueData)
                }
                
                // Revenue by Category
                item {
                    RevenueByCategoryCard(revenueData.revenueByCategory)
                }
                
                // Payment Methods Distribution
                item {
                    PaymentMethodsCard(revenueData.paymentMethods)
                }
                
                // Top Earning Event
                item {
                    TopEarningEventCard(
                        event = revenueData.topEarningEvent,
                        onEventClick = onEventClick
                    )
                }
                
                // Revenue Trend Chart
                item {
                    RevenueTrendCard(revenueData.last6MonthsTrend)
                }
                
                // Upcoming Payment Reminders
                item {
                    UpcomingPaymentsCard(revenueData.upcomingPayments)
                }
                
                // Performance Insights
                item {
                    PerformanceInsightsCard(revenueData)
                }
                
                // Action Buttons
                item {
                    ActionButtonsRow(
                        onViewFullReport = onViewFullReport,
                        onExportPDF = onExportPDF,
                        onExportCSV = onExportCSV
                    )
                }
            }
        }
    }
}

/**
 * Main Revenue Card - Large highlighted total revenue
 */
@Composable
fun MainRevenueCard(revenue: MonthlyRevenueData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            OrganizerColors.Primary.copy(alpha = 0.3f),
                            OrganizerColors.SurfaceDark
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Revenue",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    
                    GrowthIndicator(
                        growthPercentage = revenue.growthPercentage,
                        isPositive = revenue.isGrowthPositive
                    )
                }
                
                // Main Amount
                Text(
                    text = "₹${formatRevenue(revenue.totalRevenue)}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.Accent,
                        fontSize = 48.sp
                    )
                )
                
                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    RevenueStatItem(
                        icon = Icons.Filled.EventAvailable,
                        label = "Events Completed",
                        value = revenue.eventsCompleted.toString()
                    )
                    RevenueStatItem(
                        icon = Icons.Filled.BookmarkAdded,
                        label = "Active Bookings",
                        value = revenue.activeBookings.toString()
                    )
                    RevenueStatItem(
                        icon = Icons.Filled.TrendingUp,
                        label = "Avg per Event",
                        value = "₹${formatRevenue(revenue.averagePerEvent)}"
                    )
                }
            }
        }
    }
}

@Composable
fun GrowthIndicator(growthPercentage: Double, isPositive: Boolean) {
    val color = if (isPositive) OrganizerColors.EventUpcoming else OrganizerColors.EventCancelled
    val icon = if (isPositive) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown
    
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "${if (isPositive) "+" else ""}${String.format("%.1f", growthPercentage)}%",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun RevenueStatItem(icon: ImageVector, label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = OrganizerColors.Accent,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextSecondary,
                fontSize = 11.sp
            )
        )
    }
}

/**
 * Payment Summary Card
 */
@Composable
fun PaymentSummaryCard(revenue: MonthlyRevenueData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Payment Summary",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PaymentSummaryColumn(
                    label = "Received",
                    amount = revenue.amountReceived,
                    color = OrganizerColors.EventUpcoming,
                    icon = Icons.Filled.CheckCircle
                )
                PaymentSummaryColumn(
                    label = "Pending",
                    amount = revenue.amountPending,
                    color = OrganizerColors.EventOnHold,
                    icon = Icons.Filled.Schedule
                )
                PaymentSummaryColumn(
                    label = "Overdue",
                    amount = revenue.amountOverdue,
                    color = OrganizerColors.EventCancelled,
                    icon = Icons.Filled.Warning
                )
            }
        }
    }
}

@Composable
fun PaymentSummaryColumn(label: String, amount: Double, color: Color, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = "₹${formatRevenue(amount)}",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextSecondary
            )
        )
    }
}

/**
 * Revenue by Category Card
 */
@Composable
fun RevenueByCategoryCard(categories: List<CategoryRevenue>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Revenue by Service",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                
                Surface(
                    color = OrganizerColors.Accent.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Best: ${categories.firstOrNull()?.category ?: "N/A"}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.Accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            
            categories.forEach { category ->
                CategoryRevenueBar(category)
            }
        }
    }
}

@Composable
fun CategoryRevenueBar(category: CategoryRevenue) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    getCategoryIcon(category.category),
                    contentDescription = null,
                    tint = category.color,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = category.category,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = "₹${formatRevenue(category.amount)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.Accent,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        
        LinearProgressIndicator(
            progress = { (category.percentage / 100.0).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = category.color,
            trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
        )
    }
}

/**
 * Payment Methods Card
 */
@Composable
fun PaymentMethodsCard(methods: List<PaymentMethod>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Payment Methods",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                methods.forEach { method ->
                    PaymentMethodColumn(method)
                }
            }
        }
    }
}

@Composable
fun PaymentMethodColumn(method: PaymentMethod) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .background(method.color.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                method.icon,
                contentDescription = null,
                tint = method.color,
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = "${method.percentage.toInt()}%",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        Text(
            text = method.name,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextSecondary
            )
        )
    }
}

/**
 * Top Earning Event Card
 */
@Composable
fun TopEarningEventCard(event: TopEvent?, onEventClick: (String) -> Unit) {
    if (event == null) return
    
    Card(
        onClick = { onEventClick(event.id) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(event.imageUrl),
                    contentDescription = event.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    OrganizerColors.BackgroundDark.copy(alpha = 0.9f)
                                )
                            )
                        )
                )
                
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    color = OrganizerColors.Accent,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = OrganizerColors.BackgroundDark,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Top Earner",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.BackgroundDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
            
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = event.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = event.type,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                    Text(
                        text = "₹${formatRevenue(event.revenue)}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = OrganizerColors.Accent,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

/**
 * Revenue Trend Chart Card
 */
@Composable
fun RevenueTrendCard(trends: List<MonthTrend>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Revenue Trend (Last 6 Months)",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            // Simple Bar Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                val maxRevenue = trends.maxOfOrNull { it.revenue } ?: 1.0
                
                trends.forEach { trend ->
                    TrendBar(
                        trend = trend,
                        maxRevenue = maxRevenue
                    )
                }
            }
        }
    }
}

@Composable
fun TrendBar(trend: MonthTrend, maxRevenue: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val heightFraction = (trend.revenue / maxRevenue).toFloat()
        
        Box(
            modifier = Modifier
                .width(40.dp)
                .height((150 * heightFraction).dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            OrganizerColors.Accent,
                            OrganizerColors.Primary
                        )
                    ),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
                )
        )
        
        Text(
            text = trend.month,
            style = MaterialTheme.typography.bodySmall.copy(
                color = OrganizerColors.TextSecondary,
                fontSize = 10.sp
            )
        )
    }
}

/**
 * Upcoming Payments Card
 */
@Composable
fun UpcomingPaymentsCard(payments: List<UpcomingPayment>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Upcoming Payments",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
                
                Surface(
                    color = OrganizerColors.EventOnHold.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "${payments.size} Due",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.EventOnHold,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
            
            payments.forEach { payment ->
                UpcomingPaymentItem(payment)
            }
        }
    }
}

@Composable
fun UpcomingPaymentItem(payment: UpcomingPayment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                OrganizerColors.TextSecondary.copy(alpha = 0.1f),
                RoundedCornerShape(10.dp)
            )
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Event,
                contentDescription = null,
                tint = OrganizerColors.Accent,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = payment.eventName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = OrganizerColors.TextPrimary
                    )
                )
                Text(
                    text = "Due: ${payment.dueDate}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary,
                        fontSize = 11.sp
                    )
                )
            }
        }
        
        Text(
            text = "₹${formatRevenue(payment.amount)}",
            style = MaterialTheme.typography.titleSmall.copy(
                color = OrganizerColors.Accent,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

/**
 * Performance Insights Card
 */
@Composable
fun PerformanceInsightsCard(revenue: MonthlyRevenueData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.Primary.copy(alpha = 0.1f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Lightbulb,
                    contentDescription = null,
                    tint = OrganizerColors.Accent,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "AI Insights & Forecast",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = OrganizerColors.TextPrimary
                    )
                )
            }
            
            InsightItem(
                icon = Icons.Filled.TrendingUp,
                text = revenue.forecast,
                color = OrganizerColors.EventUpcoming
            )
            
            InsightItem(
                icon = Icons.Filled.Insights,
                text = revenue.performanceNote,
                color = OrganizerColors.Info
            )
        }
    }
}

@Composable
fun InsightItem(icon: ImageVector, text: String, color: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextPrimary,
                lineHeight = 20.sp
            )
        )
    }
}

/**
 * Action Buttons Row
 */
@Composable
fun ActionButtonsRow(
    onViewFullReport: () -> Unit,
    onExportPDF: () -> Unit,
    onExportCSV: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Button(
            onClick = onViewFullReport,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrganizerColors.Accent
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Filled.Assessment, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Full Financial Report", color = OrganizerColors.BackgroundDark)
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onExportPDF,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = OrganizerColors.EventCancelled
                )
            ) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("PDF")
            }
            
            OutlinedButton(
                onClick = onExportCSV,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = OrganizerColors.EventUpcoming
                )
            ) {
                Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CSV")
            }
        }
    }
}

/**
 * Empty State
 */
@Composable
fun EmptyRevenueState(onViewRequests: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OrganizerColors.BackgroundDark)
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Filled.MoneyOff,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f)
            )
            Text(
                text = "No Revenue This Month",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "No revenue recorded for this month — start approving\nor accepting bookings to generate revenue.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onViewRequests,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Accent
                )
            ) {
                Icon(Icons.Filled.List, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Requests", color = OrganizerColors.BackgroundDark)
            }
        }
    }
}

// Helper Functions
fun formatRevenue(amount: Double): String {
    return when {
        amount >= 10000000 -> String.format("%.1fCr", amount / 10000000)
        amount >= 100000 -> String.format("%.1fL", amount / 100000)
        amount >= 1000 -> String.format("%.1fK", amount / 1000)
        else -> String.format("%.0f", amount)
    }
}

fun getCurrentMonthYear(): String {
    val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    return format.format(Date())
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.uppercase()) {
        "CATERING" -> Icons.Filled.Restaurant
        "PHOTOGRAPHY" -> Icons.Filled.CameraAlt
        "DJ", "MUSIC" -> Icons.Filled.MusicNote
        "DECORATION", "DECOR" -> Icons.Filled.Palette
        "VENUE" -> Icons.Filled.Place
        "LIGHTING" -> Icons.Filled.Lightbulb
        else -> Icons.Filled.AttachMoney
    }
}

// Data Models
data class MonthlyRevenueData(
    val totalRevenue: Double,
    val growthPercentage: Double,
    val isGrowthPositive: Boolean,
    val eventsCompleted: Int,
    val activeBookings: Int,
    val averagePerEvent: Double,
    val amountReceived: Double,
    val amountPending: Double,
    val amountOverdue: Double,
    val revenueByCategory: List<CategoryRevenue>,
    val paymentMethods: List<PaymentMethod>,
    val topEarningEvent: TopEvent?,
    val last6MonthsTrend: List<MonthTrend>,
    val upcomingPayments: List<UpcomingPayment>,
    val forecast: String,
    val performanceNote: String
)

data class CategoryRevenue(
    val category: String,
    val amount: Double,
    val percentage: Double,
    val color: Color
)

data class PaymentMethod(
    val name: String,
    val percentage: Double,
    val icon: ImageVector,
    val color: Color
)

data class TopEvent(
    val id: String,
    val name: String,
    val type: String,
    val revenue: Double,
    val imageUrl: String
)

data class MonthTrend(
    val month: String,
    val revenue: Double
)

data class UpcomingPayment(
    val eventName: String,
    val amount: Double,
    val dueDate: String
)

// Sample Data
fun getSampleMonthlyRevenue(): MonthlyRevenueData {
    return MonthlyRevenueData(
        totalRevenue = 4500000.0,
        growthPercentage = 18.5,
        isGrowthPositive = true,
        eventsCompleted = 12,
        activeBookings = 8,
        averagePerEvent = 375000.0,
        amountReceived = 3200000.0,
        amountPending = 1000000.0,
        amountOverdue = 300000.0,
        revenueByCategory = listOf(
            CategoryRevenue("Catering", 1500000.0, 33.3, Color(0xFF4CAF50)),
            CategoryRevenue("Photography", 1200000.0, 26.7, Color(0xFF2196F3)),
            CategoryRevenue("Decoration", 900000.0, 20.0, Color(0xFFE91E63)),
            CategoryRevenue("DJ & Music", 600000.0, 13.3, Color(0xFF9C27B0)),
            CategoryRevenue("Venue", 300000.0, 6.7, Color(0xFFFF9800))
        ),
        paymentMethods = listOf(
            PaymentMethod("UPI", 45.0, Icons.Filled.PhoneAndroid, Color(0xFF4CAF50)),
            PaymentMethod("Card", 30.0, Icons.Filled.CreditCard, Color(0xFF2196F3)),
            PaymentMethod("Cash", 15.0, Icons.Filled.Money, Color(0xFFFF9800)),
            PaymentMethod("Online", 10.0, Icons.Filled.Computer, Color(0xFF9C27B0))
        ),
        topEarningEvent = TopEvent(
            id = "evt_001",
            name = "Sharma-Patel Grand Wedding",
            type = "Wedding",
            revenue = 800000.0,
            imageUrl = ImageConfig.EventImages.WEDDING
        ),
        last6MonthsTrend = listOf(
            MonthTrend("Jul", 2800000.0),
            MonthTrend("Aug", 3200000.0),
            MonthTrend("Sep", 3500000.0),
            MonthTrend("Oct", 3800000.0),
            MonthTrend("Nov", 4000000.0),
            MonthTrend("Dec", 4500000.0)
        ),
        upcomingPayments = listOf(
            UpcomingPayment("Tech Summit 2024", 200000.0, "Dec 15, 2024"),
            UpcomingPayment("Birthday Party - Aarav", 50000.0, "Dec 18, 2024"),
            UpcomingPayment("College Fest", 150000.0, "Dec 20, 2024")
        ),
        forecast = "Based on current trends, next month revenue is projected at ₹5.2L with 15% growth.",
        performanceNote = "Excellent month! Revenue exceeded target by 22%. Catering services are your top performer."
    )
}
