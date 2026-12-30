package com.eventura.app.ui.organizer.analytics

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.ui.theme.organizer.OrganizerColors
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Analytics Screen - Professional performance insights dashboard
 * 
 * Features:
 * - KPI Cards for revenue, bookings, ratings
 * - Financial analytics with charts
 * - Event performance metrics
 * - Team/vendor performance tracking
 * - AI forecasts and insights
 * - Export functionality
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onBackPressed: () -> Unit = {},
    onViewFullReport: () -> Unit = {},
    onExportPDF: () -> Unit = {},
    onExportCSV: () -> Unit = {},
    onShareInsights: () -> Unit = {},
    onViewBookings: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Performance Analytics",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = OrganizerColors.TextPrimary
                            )
                        )
                        Text(
                            text = "Business insights and performance metrics",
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
                    IconButton(onClick = onShareInsights) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = "Share",
                            tint = OrganizerColors.Accent
                        )
                    }
                    IconButton(onClick = { /* Show menu */ }) {
                        Icon(
                            Icons.Filled.MoreVert,
                            contentDescription = "More Options",
                            tint = OrganizerColors.Accent
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = OrganizerColors.SurfaceDark
                )
            )
        }
    ) { paddingValues ->
        val analyticsData = remember { getSampleAnalyticsData() }
        
        if (analyticsData.totalRevenue == 0.0) {
            EmptyAnalyticsView(onViewBookings = onViewBookings)
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrganizerColors.BackgroundDark)
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // KPI Cards Section
                item {
                    KPICardsSection(analyticsData)
                }
                
                // Financial Analytics Section
                item {
                    FinancialAnalyticsSection(analyticsData)
                }
                
                // Event Analytics Section
                item {
                    EventAnalyticsSection(analyticsData)
                }
                
                // Team Performance Section
                item {
                    TeamPerformanceSection(analyticsData)
                }
                
                // Forecast & Insights Section
                item {
                    ForecastInsightsSection(analyticsData)
                }
                
                // Action Buttons
                item {
                    ActionButtonsRow(
                        onViewFullReport = onViewFullReport,
                        onExportPDF = onExportPDF,
                        onExportCSV = onExportCSV
                    )
                }
                
                // Bottom Spacing
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

/**
 * KPI Cards Section
 */
@Composable
fun KPICardsSection(data: AnalyticsData) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Key Performance Indicators",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = OrganizerColors.TextPrimary
            )
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Revenue Card
            KPIStatCard(
                title = "Total Revenue",
                value = "₹${formatCurrency(data.totalRevenue)}",
                icon = Icons.Filled.AttachMoney,
                color = OrganizerColors.EventUpcoming,
                modifier = Modifier.weight(1f)
            )
            
            // Revenue Growth Card
            KPIStatCard(
                title = "Growth",
                value = "${data.revenueGrowthPercent}%",
                icon = if (data.revenueGrowthPercent >= 0) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                color = if (data.revenueGrowthPercent >= 0) OrganizerColors.EventUpcoming else OrganizerColors.EventCancelled,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Total Bookings Card
            KPIStatCard(
                title = "Total Bookings",
                value = "${data.totalBookings}",
                icon = Icons.Filled.Event,
                color = OrganizerColors.Secondary,
                modifier = Modifier.weight(1f)
            )
            
            // Average Rating Card
            KPIStatCard(
                title = "Avg Rating",
                value = "${data.averageRating}",
                icon = Icons.Filled.Star,
                color = OrganizerColors.EventCompleted,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Conversion Rate Card
            KPIStatCard(
                title = "Conversion",
                value = "${data.conversionRate}%",
                icon = Icons.Filled.Sync,
                color = OrganizerColors.Info,
                modifier = Modifier.weight(1f)
            )
            
            // Best Service Card
            KPIStatCard(
                title = "Best Service",
                value = data.bestPerformingService,
                icon = Icons.Filled.LocalOffer,
                color = OrganizerColors.Accent,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Financial Analytics Section
 */
@Composable
fun FinancialAnalyticsSection(data: AnalyticsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                text = "Financial Analytics",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            // Revenue Trend Chart
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Revenue Trend (Last 6 Months)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    OrganizerColors.Primary.copy(alpha = 0.1f),
                                    OrganizerColors.Secondary.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    // Placeholder for chart
                    Image(
                        painter = rememberAsyncImagePainter("https://example.com/images/charts/revenue_graph.png"),
                        contentDescription = "Revenue Trend Chart",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            
            // Payment Status Overview
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Payment Status Overview",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    OrganizerColors.Primary.copy(alpha = 0.1f),
                                    OrganizerColors.Secondary.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    // Placeholder for pie chart
                    Image(
                        painter = rememberAsyncImagePainter("https://example.com/images/charts/payment_status.png"),
                        contentDescription = "Payment Status Pie Chart",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }
            
            // Service-Based Revenue Breakdown
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Service Revenue Breakdown",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                
                data.serviceRevenueBreakdown.forEach { service ->
                    ServiceRevenueItem(service)
                }
            }
            
            // Top Earning Event
            if (data.topEarningEvent != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    OrganizerColors.Accent.copy(alpha = 0.1f),
                                    OrganizerColors.Secondary.copy(alpha = 0.1f)
                                )
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Top Earning Event",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = data.topEarningEvent!!.eventName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = OrganizerColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "₹${formatCurrency(data.topEarningEvent!!.revenue)}",
                        style = MaterialTheme.typography.bodyLarge.copy(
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
 * Event Analytics Section
 */
@Composable
fun EventAnalyticsSection(data: AnalyticsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                text = "Event Analytics",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            // Most Popular Event Types
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Popular Event Types",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                
                data.popularEventTypes.forEach { eventType ->
                    EventTypeRankingItem(eventType)
                }
            }
            
            // Peak Demand Calendar Note
            Surface(
                color = OrganizerColors.Primary.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = OrganizerColors.Info)
                    Text(
                        text = "Peak demand periods identified in March, June, and November",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.TextSecondary
                        )
                    )
                }
            }
        }
    }
}

/**
 * Team Performance Section
 */
@Composable
fun TeamPerformanceSection(data: AnalyticsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                text = "Team Performance",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            if (data.topPerformingVendor != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Vendor Avatar
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(OrganizerColors.Accent)
                    ) {
                        Text(
                            text = data.topPerformingVendor!!.name.take(1),
                            modifier = Modifier.align(Alignment.Center),
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = OrganizerColors.BackgroundDark,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = data.topPerformingVendor!!.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = OrganizerColors.TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${data.topPerformingVendor!!.totalEvents} events • ${data.topPerformingVendor!!.rating}★ rating",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.TextSecondary
                            )
                        )
                    }
                    
                    Surface(
                        color = OrganizerColors.EventCompleted.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Top Performer",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = OrganizerColors.EventCompleted,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Forecast & Insights Section
 */
@Composable
fun ForecastInsightsSection(data: AnalyticsData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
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
                text = "Forecast & Insights",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = OrganizerColors.TextPrimary
                )
            )
            
            // AI Revenue Forecast
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                OrganizerColors.Primary.copy(alpha = 0.1f),
                                OrganizerColors.Secondary.copy(alpha = 0.1f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = OrganizerColors.Accent)
                    Text(
                        text = "AI Forecast",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Next month revenue predicted at ₹${formatCurrency(data.aiForecastRevenue)}",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary
                    )
                )
                if (data.forecastGrowthPercent >= 0) {
                    Text(
                        text = "↑ ${data.forecastGrowthPercent}% growth expected",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.EventUpcoming
                        )
                    )
                } else {
                    Text(
                        text = "↓ ${Math.abs(data.forecastGrowthPercent)}% decline expected",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = OrganizerColors.EventCancelled
                        )
                    )
                }
            }
            
            // Improvement Suggestions
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Improvement Tips",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
                
                data.improvementSuggestions.forEach { suggestion ->
                    SuggestionItem(suggestion)
                }
            }
            
            // Alerts
            if (data.hasAlerts) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Important Alerts",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = OrganizerColors.TextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    
                    data.alerts.forEach { alert ->
                        AlertItem(alert)
                    }
                }
            }
        }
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
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onViewFullReport,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = OrganizerColors.Info
            )
        ) {
            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Full Report", fontSize = 13.sp)
        }
        
        OutlinedButton(
            onClick = onExportPDF,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = OrganizerColors.Secondary
            )
        ) {
            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export PDF", fontSize = 13.sp)
        }
        
        OutlinedButton(
            onClick = onExportCSV,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = OrganizerColors.EventUpcoming
            )
        ) {
            Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export CSV", fontSize = 13.sp)
        }
    }
}

/**
 * Empty State View
 */
@Composable
fun EmptyAnalyticsView(onViewBookings: () -> Unit) {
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
            Icon(Icons.Filled.Analytics, contentDescription = null, modifier = Modifier.size(80.dp), tint = OrganizerColors.TextSecondary.copy(alpha = 0.3f))
            Text(
                text = "Analytics Data Unavailable",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Analytics data will appear once bookings and transactions are completed.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                ),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onViewBookings,
                colors = ButtonDefaults.buttonColors(
                    containerColor = OrganizerColors.Accent
                )
            ) {
                Icon(Icons.Filled.Event, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Bookings", color = OrganizerColors.BackgroundDark)
            }
        }
    }
}

// Helper Components
@Composable
fun KPIStatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.SurfaceDark
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = OrganizerColors.TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    color = color,
                    fontWeight = FontWeight.Bold
                )
            )
        }
    }
}

@Composable
fun ServiceRevenueItem(service: ServiceRevenue) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = service.serviceName,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextPrimary
            )
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "₹${formatCurrency(service.revenue)}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextPrimary,
                    fontWeight = FontWeight.Medium
                )
            )
            LinearProgressIndicator(
                progress = { (service.percentage / 100.0).toFloat() },
                modifier = Modifier
                    .width(60.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = getServiceColor(service.serviceName),
                trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
fun EventTypeRankingItem(eventType: EventTypeRanking) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = eventType.eventTypeName,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = OrganizerColors.TextPrimary
            )
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${eventType.count}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
            LinearProgressIndicator(
                progress = { (eventType.percentage / 100.0).toFloat() },
                modifier = Modifier
                    .width(60.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = getEventTypeColor(eventType.eventTypeName),
                trackColor = OrganizerColors.TextSecondary.copy(alpha = 0.2f)
            )
        }
    }
}

@Composable
fun SuggestionItem(suggestion: String) {
    Surface(
        color = OrganizerColors.Info.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = OrganizerColors.Info, modifier = Modifier.size(18.dp))
            Text(
                text = suggestion,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = OrganizerColors.TextSecondary
                )
            )
        }
    }
}

@Composable
fun AlertItem(alert: AlertItem) {
    Surface(
        color = alert.typeColor.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(alert.icon, contentDescription = null, tint = alert.typeColor, modifier = Modifier.size(18.dp))
            Text(
                text = alert.message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = alert.typeColor
                )
            )
        }
    }
}

// Helper Functions
fun formatCurrency(amount: Double): String {
    val formatter = DecimalFormat("#,##,##,##0")
    return formatter.format(amount)
}

fun getServiceColor(serviceName: String): Color {
    return when (serviceName.lowercase()) {
        "photography" -> Color(0xFFE91E63)
        "dj" -> Color(0xFF9C27B0)
        "catering" -> Color(0xFFFF9800)
        "venue" -> Color(0xFF2196F3)
        "decor" -> Color(0xFF4CAF50)
        else -> OrganizerColors.Accent
    }
}

fun getEventTypeColor(eventType: String): Color {
    return when (eventType.lowercase()) {
        "wedding" -> Color(0xFFE91E63)
        "corporate" -> Color(0xFF2196F3)
        "birthday" -> Color(0xFFFF9800)
        "concert" -> Color(0xFF9C27B0)
        else -> OrganizerColors.Secondary
    }
}

// Data Models
data class AnalyticsData(
    val totalRevenue: Double,
    val revenueGrowthPercent: Double,
    val totalBookings: Int,
    val averageRating: Double,
    val conversionRate: Double,
    val bestPerformingService: String,
    val serviceRevenueBreakdown: List<ServiceRevenue>,
    val topEarningEvent: TopEarningEvent?,
    val popularEventTypes: List<EventTypeRanking>,
    val topPerformingVendor: TopVendor?,
    val aiForecastRevenue: Double,
    val forecastGrowthPercent: Double,
    val improvementSuggestions: List<String>,
    val hasAlerts: Boolean,
    val alerts: List<AlertItem>
)

data class ServiceRevenue(
    val serviceName: String,
    val revenue: Double,
    val percentage: Double
)

data class TopEarningEvent(
    val eventName: String,
    val revenue: Double
)

data class EventTypeRanking(
    val eventTypeName: String,
    val count: Int,
    val percentage: Double
)

data class TopVendor(
    val name: String,
    val totalEvents: Int,
    val rating: Double
)

data class AlertItem(
    val message: String,
    val typeColor: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// Sample Data
fun getSampleAnalyticsData(): AnalyticsData {
    return AnalyticsData(
        totalRevenue = 2450000.0,
        revenueGrowthPercent = 12.5,
        totalBookings = 42,
        averageRating = 4.7,
        conversionRate = 68.0,
        bestPerformingService = "Photography",
        serviceRevenueBreakdown = listOf(
            ServiceRevenue("Photography", 850000.0, 34.7),
            ServiceRevenue("DJ", 620000.0, 25.3),
            ServiceRevenue("Catering", 510000.0, 20.8),
            ServiceRevenue("Venue", 320000.0, 13.1),
            ServiceRevenue("Decor", 150000.0, 6.1)
        ),
        topEarningEvent = TopEarningEvent("Sharma Wedding", 450000.0),
        popularEventTypes = listOf(
            EventTypeRanking("Wedding", 18, 42.9),
            EventTypeRanking("Corporate", 12, 28.6),
            EventTypeRanking("Birthday", 8, 19.0),
            EventTypeRanking("Concert", 4, 9.5)
        ),
        topPerformingVendor = TopVendor("Amit Photography", 24, 4.9),
        aiForecastRevenue = 2780000.0,
        forecastGrowthPercent = 13.5,
        improvementSuggestions = listOf(
            "Consider offering package deals for peak seasons",
            "Expand marketing for corporate events in Q2",
            "Implement early bird discounts to boost conversions"
        ),
        hasAlerts = true,
        alerts = listOf(
            AlertItem("3 payments overdue by more than 15 days", OrganizerColors.EventCancelled, Icons.Filled.Warning),
            AlertItem("Team assignment needed for 2 upcoming events", OrganizerColors.EventOnHold, Icons.Filled.People)
        )
    )
}
