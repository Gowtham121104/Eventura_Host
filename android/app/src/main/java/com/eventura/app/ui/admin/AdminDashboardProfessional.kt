package com.eventura.app.ui.admin

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.eventura.app.config.ImageConfig
import com.eventura.app.data.models.admin.AdminService
import com.eventura.app.viewmodel.AdminServicesViewModel
import com.eventura.app.viewmodel.NotificationsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

// Rename the enum to avoid conflicts
enum class ProfessionalDashboardTab(val label: String) {
    Dashboard("Dashboard"),
    Users("Users"),
    Vendors("Vendors"),
    Events("Events"),
    Revenue("Revenue"),
    Settings("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfessionalAdminDashboard(
    onLogout: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToVendors: () -> Unit,
    onNavigateToEvents: () -> Unit,
    onNavigateToRevenue: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableStateOf(ProfessionalDashboardTab.Dashboard) }
    val context = LocalContext.current

    // Real unread notifications — new bookings, approvals and cancellations
    // land here for the signed-in admin instead of a fixed badge number.
    val notificationsViewModel: NotificationsViewModel = hiltViewModel()
    val unreadNotifications by notificationsViewModel.unreadCount.collectAsState()

    LaunchedEffect(Unit) {
        notificationsViewModel.load()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "Admin Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Eventura Admin",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            context.startActivity(
                                Intent(context, AdminNotificationsActivity::class.java)
                            )
                        }
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifications > 0) {
                                    Badge { Text("$unreadNotifications") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                        }
                    }
                    IconButton(onClick = { /* Handle settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar {
                ProfessionalDashboardTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { 
                            Icon(
                                imageVector = getIconForTab(tab),
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (selectedTab) {
                ProfessionalDashboardTab.Dashboard -> DashboardHome()
                ProfessionalDashboardTab.Users -> UserManagementScreen(onBackPressed = {})
                ProfessionalDashboardTab.Vendors -> VendorManagementScreen(onBackPressed = {})
                ProfessionalDashboardTab.Events -> EventManagementScreen(onBackPressed = {})
                ProfessionalDashboardTab.Revenue -> RevenueManagementScreen(onBackPressed = {})
                ProfessionalDashboardTab.Settings -> SettingsScreen(onBackPressed = {})
            }
        }
    }
}

@Composable
fun getIconForTab(tab: ProfessionalDashboardTab): ImageVector {
    return when (tab) {
        ProfessionalDashboardTab.Dashboard -> Icons.Default.Home
        ProfessionalDashboardTab.Users -> Icons.Default.People
        ProfessionalDashboardTab.Vendors -> Icons.Default.Store
        ProfessionalDashboardTab.Events -> Icons.Default.Event
        ProfessionalDashboardTab.Revenue -> Icons.Default.AttachMoney
        ProfessionalDashboardTab.Settings -> Icons.Default.Settings
    }
}

@Composable
fun DashboardHome() {
    val scrollState = rememberScrollState()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Gradient Header Banner
        GradientHeaderBanner()
        
        // Enhanced KPI Cards with all required metrics
        EnhancedKPICards()
        
        // Event Status Cards
        EventStatusCards()
        
        // Charts Row
        ChartsRow()
        
        // Upcoming Events Carousel
        UpcomingEventsCarousel()
        
        // Recent Activities
        RecentActivitiesList()
        
        // Top Organizers
        TopOrganizersList()
        
        // AI Suggestions
        AISuggestionsPanel()
    }
}

@Composable
fun EventStatusCards() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.Upcoming,
                        contentDescription = "Upcoming",
                        tint = Color(0xFF4CAF50),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "142",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Upcoming",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = "Ongoing",
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "28",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ongoing",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.EventBusy,
                        contentDescription = "Completed",
                        tint = Color(0xFF9C27B0),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "89",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Completed",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        
        Card(
            modifier = Modifier
                .weight(1f)
                .height(100.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Cancelled",
                        tint = Color(0xFFF44336),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "12",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cancelled",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun GradientHeaderBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.secondary
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Welcome back, Admin!",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Platform Overview & Management",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Today is ${Date().toString().substring(0, 10)}",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun EnhancedKPICards() {
    // First row of KPI cards
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KPICard(
                title = "Total Users",
                value = "12,482",
                change = "+12.5%",
                icon = Icons.Default.People,
                color = Color(0xFF4CAF50)
            )
        }
        item {
            KPICard(
                title = "Total Events",
                value = "3,241",
                change = "+8.2%",
                icon = Icons.Default.Event,
                color = Color(0xFF2196F3)
            )
        }
        item {
            KPICard(
                title = "Total Revenue",
                value = "₹24.8M",
                change = "+15.7%",
                icon = Icons.Default.AttachMoney,
                color = Color(0xFFFF9800)
            )
        }
        item {
            KPICard(
                title = "Active Vendors",
                value = "1,842",
                change = "+5.3%",
                icon = Icons.Default.Store,
                color = Color(0xFF9C27B0)
            )
        }
    }
    
    Spacer(modifier = Modifier.height(12.dp))
    
    // Second row of KPI cards
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            KPICard(
                title = "Organizers",
                value = "842",
                change = "+7.2%",
                icon = Icons.Default.Business,
                color = Color(0xFF03DAC6)
            )
        }
        item {
            KPICard(
                title = "Avg. Rating",
                value = "4.7/5",
                change = "+0.2%",
                icon = Icons.Default.Star,
                color = Color(0xFFFFC107)
            )
        }
        item {
            KPICard(
                title = "Pending Approvals",
                value = "24",
                change = "-3",
                icon = Icons.Default.PendingActions,
                color = Color(0xFFFF5722)
            )
        }
        item {
            KPICard(
                title = "Support Tickets",
                value = "18",
                change = "-5",
                icon = Icons.Default.SupportAgent,
                color = Color(0xFF607D8B)
            )
        }
    }
}

@Composable
fun KPICard(
    title: String,
    value: String,
    change: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                color.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(24.dp)
                    )
                    
                    Text(
                        text = change,
                        color = if (change.startsWith("+")) Color(0xFF4CAF50) else Color(0xFFF44336),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Column {
                    Text(
                        text = value,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ChartsRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Revenue Trend Chart
        Card(
            modifier = Modifier
                .weight(1f)
                .height(200.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Revenue Trend",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Last 6 months",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Simple bar chart representation
                SimpleBarChart()
            }
        }
        
        // Payment Status Pie Chart
        Card(
            modifier = Modifier
                .weight(1f)
                .height(200.dp)
                .shadow(4.dp, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Payment Status",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "This month",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Simple pie chart representation
                SimplePieChart()
            }
        }
    }
}

@Composable
fun SimpleBarChart() {
    val dataPoints = listOf(120f, 180f, 150f, 200f, 250f, 300f)
    val maxValue = dataPoints.maxOrNull() ?: 1f
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Bottom
    ) {
        dataPoints.forEach { value ->
            val heightRatio = value / maxValue
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Simplified bar representation without custom drawing
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height((100 * heightRatio).dp)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${value.toInt()}K",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SimplePieChart() {
    val pieData = listOf(
        PieSlice("Paid", 65f, Color(0xFF4CAF50)),
        PieSlice("Pending", 20f, Color(0xFFFFC107)),
        PieSlice("Overdue", 15f, Color(0xFFF44336))
    )
    
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Pie chart visualization - simplified version without custom Canvas
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(Color.LightGray, CircleShape)
        ) {
            // Simple colored sections to represent the pie chart
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.sweepGradient(
                            listOf(
                                Color(0xFF4CAF50),
                                Color(0xFFFFC107),
                                Color(0xFFF44336),
                                Color(0xFF4CAF50)
                            )
                        ),
                        CircleShape
                    )
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Legend
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pieData.forEach { slice ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(slice.color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${slice.label}: ${slice.percentage.toInt()}%",
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

data class PieSlice(
    val label: String,
    val percentage: Float,
    val color: Color
)

fun DrawScope.drawPieChart(slices: List<PieSlice>) {
    val total = slices.sumOf { it.percentage.toDouble() }
    var startAngle = -90f
    
    slices.forEach { slice ->
        val sweepAngle = (slice.percentage / total.toFloat()) * 360f
        drawArc(
            color = slice.color,
            startAngle = startAngle,
            sweepAngle = sweepAngle,
            useCenter = true,
            size = Size(100.dp.toPx(), 100.dp.toPx()),
            topLeft = Offset.Zero
        )
        startAngle += sweepAngle
    }
}

@Composable
fun UpcomingEventsCarousel() {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Upcoming Events",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            TextButton(onClick = { /* See all events */ }) {
                Text("See All")
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        val eventBanners = listOf(
            ImageConfig.EventImages.WEDDING_HEADER,
            ImageConfig.EventImages.CORPORATE_HEADER,
            ImageConfig.EventImages.BIRTHDAY_HEADER,
            ImageConfig.EventImages.CONCERT_HEADER
        )
        
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(eventBanners) { bannerUrl ->
                EventBannerCard(bannerUrl)
            }
        }
    }
}

@Composable
fun EventBannerCard(imageUrl: String) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Event Banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = "Grand Wedding Ceremony",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "June 15, 2024 • Mumbai",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun RecentActivitiesList() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Recent Activities",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val activities = listOf(
                ActivityItem("New user registered", "John Smith joined as a client", "2 min ago"),
                ActivityItem("Event approved", "Corporate summit approved by admin", "15 min ago"),
                ActivityItem("Payment received", "₹45,000 received for wedding booking", "1 hour ago"),
                ActivityItem("Vendor suspended", "Elite Catering suspended for violations", "3 hours ago")
            )
            
            activities.forEachIndexed { index, activity ->
                ActivityRow(activity)
                if (index < activities.size - 1) {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }
}

data class ActivityItem(
    val title: String,
    val description: String,
    val time: String
)

@Composable
fun ActivityRow(activity: ActivityItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = activity.title,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = activity.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = activity.time,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TopOrganizersList() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Top Performing Organizers",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val organizers = listOf(
                OrganizerItem("Elite Events Co.", 4.9f, 124, "Mumbai"),
                OrganizerItem("Premium Planners", 4.8f, 98, "Delhi"),
                OrganizerItem("Grand Celebrations", 4.7f, 87, "Bangalore"),
                OrganizerItem("Luxury Affairs", 4.6f, 76, "Chennai"),
                OrganizerItem("Perfect Moments", 4.5f, 65, "Hyderabad")
            )
            
            organizers.forEachIndexed { index, organizer ->
                OrganizerRow(organizer)
                if (index < organizers.size - 1) {
                    Divider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                }
            }
        }
    }
}

data class OrganizerItem(
    val name: String,
    val rating: Float,
    val events: Int,
    val location: String
)

@Composable
fun OrganizerRow(organizer: OrganizerItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Organizer avatar
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = organizer.name.take(1),
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = organizer.name,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "${organizer.rating} (${organizer.events} events)",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Text(
            text = organizer.location,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AISuggestionsPanel() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "AI",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Suggestions",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val suggestions = listOf(
                "High demand period detected in June - Increase marketing efforts",
                "Reduce vendor response time by implementing automated notifications",
                "Consider offering seasonal discounts for upcoming festivals",
                "Improve client onboarding process to reduce drop-offs"
            )
            
            suggestions.forEach { suggestion ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = "Suggestion",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = suggestion,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

// Placeholder screens for other tabs
@Composable
fun UserManagementScreen(onBackPressed: () -> Unit) {
    var selectedTab by remember { mutableStateOf(UserTab.Clients) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab selector
        TabRow(
            selectedTabIndex = when (selectedTab) {
                UserTab.Clients -> 0
                UserTab.Organizers -> 1
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            UserTab.values().forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content based on selected tab
        when (selectedTab) {
            UserTab.Clients -> ClientsList()
            UserTab.Organizers -> OrganizersList()
        }
    }
}

enum class UserTab(val label: String) {
    Clients("Clients"),
    Organizers("Organizers")
}

@Composable
fun ClientsList() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Search and filter bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text("Search clients") },
                modifier = Modifier.weight(1f),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                }
            )
            
            Button(onClick = { /* Apply filters */ }) {
                Text("Filter")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Clients table
        ClientsTable()
    }
}

@Composable
fun ClientsTable() {
    // Header
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Name", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Email", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Phone", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Bookings", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        Text("Status", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        Text("Actions", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
    }
    
    Divider()
    
    // Sample client data
    val clients = listOf(
        Client("John Smith", "john@example.com", "+1234567890", 5, "Active"),
        Client("Emma Johnson", "emma@example.com", "+1234567891", 3, "Active"),
        Client("Michael Brown", "michael@example.com", "+1234567892", 7, "Suspended"),
        Client("Sarah Davis", "sarah@example.com", "+1234567893", 2, "Active"),
        Client("Robert Wilson", "robert@example.com", "+1234567894", 4, "Active")
    )
    
    LazyColumn {
        items(clients) { client ->
            ClientRow(client)
            Divider()
        }
    }
}

data class Client(
    val name: String,
    val email: String,
    val phone: String,
    val bookings: Int,
    val status: String
)

@Composable
fun ClientRow(client: Client) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(client.name, modifier = Modifier.weight(1f))
        Text(client.email, modifier = Modifier.weight(1f))
        Text(client.phone, modifier = Modifier.weight(1f))
        Text(client.bookings.toString(), modifier = Modifier.weight(0.5f))
        Text(
            client.status,
            modifier = Modifier.weight(0.5f),
            color = if (client.status == "Active") Color.Green else Color.Red
        )
        IconButton(onClick = { /* Show client details */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions")
        }
    }
}

@Composable
fun OrganizersList() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Search and filter bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = "",
                onValueChange = {},
                label = { Text("Search organizers") },
                modifier = Modifier.weight(1f),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search"
                    )
                }
            )
            
            Button(onClick = { /* Apply filters */ }) {
                Text("Filter")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Organizers table
        OrganizersTable()
    }
}

@Composable
fun OrganizersTable() {
    // Header
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Business", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Contact", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Location", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("KYC", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        Text("Events", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        Text("Rating", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        Text("Actions", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
    }
    
    Divider()
    
    // Sample organizer data
    val organizers = listOf(
        Organizer("Elite Events Co.", "John Manager", "Mumbai", "Verified", 24, 4.8f),
        Organizer("Premium Planners", "Emma Director", "Delhi", "Pending", 18, 4.6f),
        Organizer("Grand Celebrations", "Michael Owner", "Bangalore", "Rejected", 15, 4.2f),
        Organizer("Luxury Affairs", "Sarah Planner", "Chennai", "Verified", 12, 4.9f),
        Organizer("Perfect Moments", "Robert Coordinator", "Hyderabad", "Pending", 9, 4.5f)
    )
    
    LazyColumn {
        items(organizers) { organizer ->
            OrganizerRow(organizer)
            Divider()
        }
    }
}

data class Organizer(
    val businessName: String,
    val contactPerson: String,
    val location: String,
    val kycStatus: String,
    val events: Int,
    val rating: Float
)

@Composable
fun OrganizerRow(organizer: Organizer) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(organizer.businessName, fontWeight = FontWeight.Medium)
            Text(organizer.contactPerson, style = MaterialTheme.typography.bodySmall)
        }
        Text(organizer.location, modifier = Modifier.weight(1f))
        Text(
            organizer.kycStatus,
            modifier = Modifier.weight(0.5f),
            color = when (organizer.kycStatus) {
                "Verified" -> Color.Green
                "Pending" -> Color.Yellow
                else -> Color.Red
            }
        )
        Text(organizer.events.toString(), modifier = Modifier.weight(0.5f))
        Row(
            modifier = Modifier.weight(0.5f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = "Rating",
                tint = Color.Yellow,
                modifier = Modifier.size(16.dp)
            )
            Text(organizer.rating.toString())
        }
        IconButton(onClick = { /* Show organizer details */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions")
        }
    }
}

/**
 * The admin's vendor-card model, populated from real catalog rows via
 * [AdminService.toVendorProfile].
 */
data class VendorProfile(
    val id: String,
    val name: String,
    val brandName: String,
    val serviceCategory: String,
    val profileImageUrl: String,
    val location: String,
    val rating: Float,
    val reviewCount: Int,
    val basePrice: String,
    val priceRange: String,
    val availability: String,
    val eventsCompleted: Int,
    val tagline: String,
    val description: String,
    val phone: String,
    val email: String,
    val website: String?,
    val status: String,
    val isFeatured: Boolean,
    val services: List<Service>,
    val previousEvents: List<PreviousEvent>,
    val reviews: List<VendorReview>
)

data class Service(
    val name: String,
    val price: String
)

data class PreviousEvent(
    val eventName: String,
    val eventType: String,
    val date: String,
    val city: String,
    val organizer: String,
    val imageUrl: String,
    val role: String,
    val tags: List<String>
)

data class VendorReview(
    val reviewerName: String,
    val rating: Float,
    val comment: String,
    val date: String
)

/**
 * Map one row of the real service catalog onto the admin's vendor-card model,
 * so the Vendors tab renders live database rows instead of sample data.
 */
private fun AdminService.toVendorProfile(): VendorProfile {
    val amount = basePrice?.toDoubleOrNull() ?: 0.0
    val formattedPrice = String.format(Locale.getDefault(), "%,.0f", amount)
    val priceText = if (priceUnit.equals("per_person", ignoreCase = true)) {
        "Rs. $formattedPrice/person"
    } else {
        "Rs. $formattedPrice"
    }

    val categoryLabel = category
        .lowercase()
        .split('_', ' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            if (word == "dj") "DJ" else word.replaceFirstChar { it.uppercaseChar() }
        }

    val descriptionText = description?.trim().orEmpty()
    val ratingValue = rating?.toFloatOrNull() ?: 0f
    // A service is only live when it is both published and switched on —
    // either flag being off means the admin should see it as suspended.
    val isAvailableNow = isAvailable == 1 && isActive == 1

    return VendorProfile(
        id = "S$id",
        name = serviceName,
        brandName = vendorName,
        serviceCategory = categoryLabel,
        profileImageUrl = ImageConfig.getServiceImage(category),
        location = vendorName,
        rating = ratingValue,
        reviewCount = reviewCount,
        basePrice = priceText,
        priceRange = priceText,
        availability = if (isAvailableNow) "Available" else "Unavailable",
        eventsCompleted = 0,
        tagline = descriptionText.ifBlank { categoryLabel },
        description = descriptionText,
        phone = "",
        email = "",
        website = null,
        status = if (isAvailableNow) "Active" else "Suspended",
        isFeatured = ratingValue >= 4.5f,
        services = listOf(Service(serviceName, priceText)),
        previousEvents = emptyList(),
        reviews = emptyList()
    )
}
@Composable
fun VendorKPICards(vendors: List<VendorProfile>) {
    val totalVendors = vendors.size
    val activeVendors = vendors.count { it.status == "Active" }
    val suspendedVendors = vendors.count { it.status == "Suspended" }
    val pendingVendors = vendors.count { it.status == "Pending" }
    val topRatedVendor = vendors.maxByOrNull { it.rating }
    
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            VendorKPICard(
                title = "Total Vendors",
                value = totalVendors.toString(),
                icon = Icons.Default.People,
                color = Color(0xFF4CAF50)
            )
        }
        item {
            VendorKPICard(
                title = "Active Vendors",
                value = activeVendors.toString(),
                icon = Icons.Default.CheckCircle,
                color = Color(0xFF2196F3)
            )
        }
        item {
            VendorKPICard(
                title = "Suspended Vendors",
                value = suspendedVendors.toString(),
                icon = Icons.Default.Warning,
                color = Color(0xFFFF9800)
            )
        }
        item {
            VendorKPICard(
                title = "Pending Verification",
                value = pendingVendors.toString(),
                icon = Icons.Default.Pending,
                color = Color(0xFF9C27B0)
            )
        }
        item {
            VendorKPICard(
                title = "Top Rated",
                value = topRatedVendor?.name ?: "N/A",
                icon = Icons.Default.Star,
                color = Color(0xFFFFC107)
            )
        }
    }
}

@Composable
fun VendorKPICard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .height(100.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            // Background gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                color.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Column {
                    Text(
                        text = value,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = title,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun VendorFiltersAndSearch(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategoryFilter: String,
    onCategoryFilterChange: (String) -> Unit,
    selectedCityFilter: String,
    onCityFilterChange: (String) -> Unit,
    selectedRatingFilter: String,
    onRatingFilterChange: (String) -> Unit,
    selectedStatusFilter: String,
    onStatusFilterChange: (String) -> Unit,
    sortBy: String,
    onSortByChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            label = { Text("Search vendors...") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            } else null
        )
        
        // Filters row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Category filter
            FilterChip(
                selected = selectedCategoryFilter != "All",
                onClick = { /* Show category filter dialog */ },
                label = { 
                    Text(
                        if (selectedCategoryFilter == "All") "Category" else selectedCategoryFilter
                    ) 
                }
            )
            
            // City filter
            FilterChip(
                selected = selectedCityFilter != "All",
                onClick = { /* Show city filter dialog */ },
                label = { 
                    Text(
                        if (selectedCityFilter == "All") "City" else selectedCityFilter
                    ) 
                }
            )
            
            // Rating filter
            FilterChip(
                selected = selectedRatingFilter != "All",
                onClick = { /* Show rating filter dialog */ },
                label = { 
                    Text(
                        if (selectedRatingFilter == "All") "Rating" else selectedRatingFilter
                    ) 
                }
            )
            
            // Status filter
            FilterChip(
                selected = selectedStatusFilter != "All",
                onClick = { /* Show status filter dialog */ },
                label = { 
                    Text(
                        if (selectedStatusFilter == "All") "Status" else selectedStatusFilter
                    ) 
                }
            )
            
            // Sort by
            FilterChip(
                selected = sortBy != "Highest Rated",
                onClick = { /* Show sort options dialog */ },
                label = { Text(sortBy) }
            )
        }
    }
}

@Composable
fun VendorList(vendors: List<VendorProfile>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(vendors) { vendor ->
            VendorCard(vendor)
        }
    }
}

@Composable
fun VendorCard(vendor: VendorProfile) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Vendor header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile image
                AsyncImage(
                    model = vendor.profileImageUrl,
                    contentDescription = "Vendor profile image",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentScale = ContentScale.Crop
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Vendor info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = vendor.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = vendor.serviceCategory,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = vendor.location,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                // Rating
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = vendor.rating.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "(${vendor.reviewCount})",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Tagline
            Text(
                text = vendor.tagline,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Pricing and availability
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Base Price",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = vendor.basePrice,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Availability",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = vendor.availability,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = when (vendor.availability) {
                            "Available" -> Color(0xFF4CAF50)
                            "Busy" -> Color(0xFFF44336)
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Events Done",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = vendor.eventsCompleted.toString(),
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { /* View profile */ },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "View Profile",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("View Profile", fontSize = 12.sp)
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(
                    onClick = { /* Call */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call", fontSize = 12.sp)
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Button(
                    onClick = { /* WhatsApp */ },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.QuestionAnswer,
                        contentDescription = "WhatsApp",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", fontSize = 12.sp)
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = { /* More options */ }
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "More Options"
                    )
                }
            }
        }
    }
}

@Composable
fun FeaturedVendorCard(vendor: VendorProfile) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(160.dp)
            .shadow(4.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            AsyncImage(
                model = vendor.profileImageUrl,
                contentDescription = "Vendor banner",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            
            // Gradient overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )
            
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Text(
                    text = vendor.name,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = vendor.serviceCategory,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = vendor.rating.toString(),
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Button(
                    onClick = { /* View profile */ },
                    modifier = Modifier.align(Alignment.Start),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("View Profile", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyVendorsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AsyncImage(
            model = ImageConfig.EventImages.OTHER,
            contentDescription = "Empty vendors illustration",
            modifier = Modifier
                .size(120.dp)
                .padding(bottom = 16.dp)
        )
        
        Text(
            text = "No vendors available yet",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Onboard vendors to start assigning them to events.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = { /* Add vendor */ }) {
            Icon(Icons.Default.Add, contentDescription = "Add Vendor")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Add Vendor")
        }
    }
}

@Composable
fun VendorManagementScreen(onBackPressed: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var selectedCityFilter by remember { mutableStateOf("All") }
    var selectedRatingFilter by remember { mutableStateOf("All") }
    var selectedStatusFilter by remember { mutableStateOf("All") }
    var sortBy by remember { mutableStateOf("Highest Rated") }
    
    // REAL catalog: every service in the system, straight from get_services.php.
    // The admin sees exactly what the database holds - no sample rows.
    val servicesViewModel: AdminServicesViewModel = hiltViewModel()
    val catalogServices by servicesViewModel.services.collectAsState()
    val servicesLoading by servicesViewModel.loading.collectAsState()
    val servicesError by servicesViewModel.error.collectAsState()

    LaunchedEffect(Unit) {
        servicesViewModel.load()
    }

    val vendors = remember(catalogServices) {
        catalogServices.map { it.toVendorProfile() }
    }
    // Filter vendors based on search and filters
    val filteredVendors = vendors.filter { vendor ->
        (searchQuery.isEmpty() || vendor.name.contains(searchQuery, ignoreCase = true) || 
         vendor.brandName.contains(searchQuery, ignoreCase = true)) &&
        (selectedCategoryFilter == "All" || vendor.serviceCategory == selectedCategoryFilter) &&
        (selectedCityFilter == "All" || vendor.location == selectedCityFilter) &&
        (selectedStatusFilter == "All" || vendor.status == selectedStatusFilter) &&
        (selectedRatingFilter == "All" || 
         (selectedRatingFilter == "4+ stars" && vendor.rating >= 4.0f) ||
         (selectedRatingFilter == "3+ stars" && vendor.rating >= 3.0f))
    }.sortedWith(
        when (sortBy) {
            "Highest Rated" -> compareByDescending<VendorProfile> { it.rating }
            "Most Events" -> compareByDescending<VendorProfile> { it.eventsCompleted }
            "Lowest Price" -> compareBy<VendorProfile> { it.basePrice }
            "Newest" -> compareByDescending<VendorProfile> { it.id }
            else -> compareByDescending<VendorProfile> { it.rating }
        }
    )
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vendor Management",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Button(onClick = { /* Add new vendor */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add Vendor")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Vendor")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // Load / error feedback for the real catalog fetch
        if (servicesLoading) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Loading services...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (!servicesLoading && servicesError != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = "Couldn't load services",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = servicesError ?: "",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { servicesViewModel.load() }) {
                        Text("Retry")
                    }
                }
            }
        }

        // KPI Cards
        VendorKPICards(vendors)

        Spacer(modifier = Modifier.height(16.dp))

        // Featured Vendors Section
        if (vendors.any { it.isFeatured }) {
            Text(
                text = "Featured Vendors",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val featuredVendors = vendors.filter { it.isFeatured }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredVendors) { vendor ->
                    FeaturedVendorCard(vendor)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        // Filters and Search
        VendorFiltersAndSearch(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            selectedCategoryFilter = selectedCategoryFilter,
            onCategoryFilterChange = { selectedCategoryFilter = it },
            selectedCityFilter = selectedCityFilter,
            onCityFilterChange = { selectedCityFilter = it },
            selectedRatingFilter = selectedRatingFilter,
            onRatingFilterChange = { selectedRatingFilter = it },
            selectedStatusFilter = selectedStatusFilter,
            onStatusFilterChange = { selectedStatusFilter = it },
            sortBy = sortBy,
            onSortByChange = { sortBy = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Vendor List
        if (filteredVendors.isEmpty()) {
            // While loading (or after a failed load) the list is legitimately
            // empty — don't tell the admin there is nothing on file yet.
            if (!servicesLoading && servicesError == null) {
                EmptyVendorsState()
            }
        } else {
            VendorList(filteredVendors)
        }
    }
}

@Composable
fun EventManagementScreen(onBackPressed: () -> Unit) {
    var selectedFilter by remember { mutableStateOf(EventFilter.All) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with title and actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Platform Events",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Button(onClick = { /* Create new event */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add Event")
                Spacer(modifier = Modifier.width(8.dp))
                Text("New Event")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Filter chips
        FilterChipRow(
            selectedFilter = selectedFilter,
            onFilterSelected = { selectedFilter = it }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Search bar
        OutlinedTextField(
            value = "",
            onValueChange = {},
            label = { Text("Search events") },
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search"
                )
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Events list
        EventsList(selectedFilter)
    }
}

enum class EventFilter(val label: String) {
    All("All"),
    Upcoming("Upcoming"),
    Ongoing("Ongoing"),
    Completed("Completed"),
    Cancelled("Cancelled")
}

@Composable
fun FilterChipRow(
    selectedFilter: EventFilter,
    onFilterSelected: (EventFilter) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EventFilter.values().forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = { Text(filter.label) }
            )
        }
    }
}

@Composable
fun EventsList(filter: EventFilter) {
    // Header
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("Event", modifier = Modifier.weight(2f), fontWeight = FontWeight.Bold)
        Text("Type", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Date", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Location", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Organizer", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Status", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Budget", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
        Text("Actions", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
    }
    
    Divider()
    
    // Sample event data
    val events = listOf(
        AdminEventData(
            id = "EV001",
            name = "Grand Wedding Ceremony",
            type = "Wedding",
            date = "2024-06-15",
            location = "Mumbai",
            organizer = "Elite Events Co.",
            client = "John Smith",
            status = "Upcoming",
            budget = "₹4,50,000",
            imageUrl = ImageConfig.EventImages.WEDDING_HEADER
        ),
        AdminEventData(
            id = "EV002",
            name = "Corporate Summit",
            type = "Corporate",
            date = "2024-06-10",
            location = "Delhi",
            organizer = "Premium Planners",
            client = "TechCorp Ltd",
            status = "Ongoing",
            budget = "₹2,80,000",
            imageUrl = ImageConfig.EventImages.CORPORATE_HEADER
        ),
        AdminEventData(
            id = "EV003",
            name = "Birthday Bash",
            type = "Birthday",
            date = "2024-06-05",
            location = "Bangalore",
            organizer = "Grand Celebrations",
            client = "Emma Johnson",
            status = "Completed",
            budget = "₹85,000",
            imageUrl = ImageConfig.EventImages.BIRTHDAY_HEADER
        ),
        AdminEventData(
            id = "EV004",
            name = "Music Concert",
            type = "Concert",
            date = "2024-06-20",
            location = "Chennai",
            organizer = "Luxury Affairs",
            client = "Music Society",
            status = "Upcoming",
            budget = "₹1,20,000",
            imageUrl = ImageConfig.EventImages.CONCERT_HEADER
        )
    )
    
    LazyColumn {
        items(events) { event ->
            AdminEventRowData(event)
            Divider()
        }
    }
}

data class AdminEventData(
    val id: String,
    val name: String,
    val type: String,
    val date: String,
    val location: String,
    val organizer: String,
    val client: String,
    val status: String,
    val budget: String,
    val imageUrl: String
)

data class AdminEvent(
    val id: String,
    val name: String,
    val type: String,
    val date: String,
    val location: String,
    val organizer: String,
    val client: String,
    val status: String,
    val budget: String,
    val imageUrl: String
)

@Composable
fun AdminEventRowData(event: AdminEventData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2f)) {
            Text(event.name, fontWeight = FontWeight.Medium)
            Text(event.id, style = MaterialTheme.typography.bodySmall)
        }
        Text(event.type, modifier = Modifier.weight(1f))
        Text(event.date, modifier = Modifier.weight(1f))
        Text(event.location, modifier = Modifier.weight(1f))
        Text(event.organizer, modifier = Modifier.weight(1f))
        Text(
            event.status,
            modifier = Modifier.weight(1f),
            color = when (event.status) {
                "Upcoming" -> Color(0xFF4CAF50)
                "Ongoing" -> Color(0xFF2196F3)
                "Completed" -> Color(0xFF9C27B0)
                "Cancelled" -> Color(0xFFF44336)
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
        Text(event.budget, modifier = Modifier.weight(1f))
        IconButton(onClick = { /* Show event details */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions")
        }
    }
}

@Composable
fun AdminEventRow(event: AdminEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(2f)) {
            Text(event.name, fontWeight = FontWeight.Medium)
            Text(event.id, style = MaterialTheme.typography.bodySmall)
        }
        Text(event.type, modifier = Modifier.weight(1f))
        Text(event.date, modifier = Modifier.weight(1f))
        Text(event.location, modifier = Modifier.weight(1f))
        Text(event.organizer, modifier = Modifier.weight(1f))
        Text(
            event.status,
            modifier = Modifier.weight(1f),
            color = when (event.status) {
                "Upcoming" -> Color(0xFF4CAF50)
                "Ongoing" -> Color(0xFF2196F3)
                "Completed" -> Color(0xFF9C27B0)
                "Cancelled" -> Color(0xFFF44336)
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
        Text(event.budget, modifier = Modifier.weight(1f))
        IconButton(onClick = { /* Show event details */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions")
        }
    }
}

@Composable
fun RevenueManagementScreen(onBackPressed: () -> Unit) {
    var selectedTab by remember { mutableStateOf(RevenueTab.Overview) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with title and actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Revenue Management",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { /* Export CSV */ }) {
                    Icon(Icons.Default.CloudDownload, contentDescription = "Export CSV")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export CSV")
                }
                Button(onClick = { /* Generate report */ }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "Generate Report")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Report")
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Tab selector
        TabRow(
            selectedTabIndex = when (selectedTab) {
                RevenueTab.Overview -> 0
                RevenueTab.Transactions -> 1
                RevenueTab.Invoices -> 2
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            RevenueTab.values().forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content based on selected tab
        when (selectedTab) {
            RevenueTab.Overview -> RevenueOverview()
            RevenueTab.Transactions -> RevenueTransactions()
            RevenueTab.Invoices -> RevenueInvoices()
        }
    }
}

enum class RevenueTab(val label: String) {
    Overview("Overview"),
    Transactions("Transactions"),
    Invoices("Invoices")
}

@Composable
fun RevenueOverview() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Placeholder content for Revenue Overview
        Text(
            text = "Revenue Overview",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "View revenue trends, top performers, and financial summaries",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun RevenueTransactions() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Placeholder content for Revenue Transactions
        Text(
            text = "Revenue Transactions",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Manage and track all revenue transactions",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun RevenueInvoices() {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Placeholder content for Revenue Invoices
        Text(
            text = "Revenue Invoices",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Generate, send, and manage invoices",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun FinanceManagementScreen(onBackPressed: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.AttachMoney,
            contentDescription = "Finance",
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Finance & Revenue Management",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Monitor revenue, manage payouts, and view financial reports",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun SettingsScreen(onBackPressed: () -> Unit) {
    var selectedSetting by remember { mutableStateOf(SettingsSection.Platform) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with title
        Text(
            text = "System Settings",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Settings navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Settings sidebar
            Column(
                modifier = Modifier
                    .width(250.dp)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp)
            ) {
                SettingsSection.values().forEach { section ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedSetting = section }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = getIconForSettingsSection(section),
                            contentDescription = section.label,
                            tint = if (selectedSetting == section) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = section.label,
                            color = if (selectedSetting == section) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            
            // Settings content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                when (selectedSetting) {
                    SettingsSection.Platform -> PlatformConfiguration()
                    SettingsSection.Categories -> CategoryManagement()
                    SettingsSection.Roles -> RoleManagement()
                    SettingsSection.Notifications -> NotificationSettings()
                    SettingsSection.Info -> SystemInfo()
                }
            }
        }
    }
}

enum class SettingsSection(val label: String) {
    Platform("Platform Configuration"),
    Categories("Category Management"),
    Roles("Roles & Permissions"),
    Notifications("Notification Settings"),
    Info("System Info")
}

@Composable
fun getIconForSettingsSection(section: SettingsSection): ImageVector {
    return when (section) {
        SettingsSection.Platform -> Icons.Default.Settings
        SettingsSection.Categories -> Icons.Default.Category
        SettingsSection.Roles -> Icons.Default.People
        SettingsSection.Notifications -> Icons.Default.Notifications
        SettingsSection.Info -> Icons.Default.Info
    }
}

@Composable
fun PlatformConfiguration() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Platform Configuration",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Commission settings
        SettingItem(
            title = "Commission Percentage",
            description = "Default platform commission for events"
        ) {
            OutlinedTextField(
                value = "15%",
                onValueChange = {},
                modifier = Modifier.width(120.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Tax settings
        SettingItem(
            title = "Tax/GST Percentage",
            description = "Tax rate applied to all transactions"
        ) {
            OutlinedTextField(
                value = "18%",
                onValueChange = {},
                modifier = Modifier.width(120.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Cancellation policy
        SettingItem(
            title = "Cancellation Policy",
            description = "Default cancellation and refund policy"
        ) {
            OutlinedTextField(
                value = "Standard cancellation policy applies. Full refund if cancelled 7 days prior, 50% refund if cancelled 3 days prior, no refund if cancelled less than 3 days prior.",
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = { /* Save settings */ }) {
            Text("Save Changes")
        }
    }
}

@Composable
fun CategoryManagement() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Category Management",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Button(onClick = { /* Add new category */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add Category")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Category")
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Event categories
        Text(
            text = "Event Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        val eventCategories = listOf("Wedding", "Corporate", "Birthday", "Conference", "Concert", "Party", "Festival", "Charity")
        
        LazyColumn {
            items(eventCategories) { category ->
                CategoryItem(
                    category = category,
                    type = "Event"
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Service categories
        Text(
            text = "Service Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        val serviceCategories = listOf("Photography", "Videography", "Catering", "Decoration", "DJ/Music", "Venue", "Lighting", "Entertainment", "Transportation", "Security")
        
        LazyColumn {
            items(serviceCategories) { category ->
                CategoryItem(
                    category = category,
                    type = "Service"
                )
            }
        }
    }
}

@Composable
fun CategoryItem(category: String, type: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(category, modifier = Modifier.weight(1f))
        Text(type, modifier = Modifier.weight(1f))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = { /* Edit category */ }) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            IconButton(onClick = { /* Delete category */ }) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@Composable
fun RoleManagement() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Roles & Permissions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Button(onClick = { /* Add new admin */ }) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Admin")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Admin")
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Admin users table
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Admin", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Text("Role", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Text("Email", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Text("Status", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
            Text("Actions", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.Bold)
        }
        
        Divider()
        
        val admins = listOf(
            Admin("John Admin", "Super Admin", "john.admin@eventura.com", "Active"),
            Admin("Sarah Manager", "Revenue Admin", "sarah.manager@eventura.com", "Active"),
            Admin("Mike Support", "Support Admin", "mike.support@eventura.com", "Active"),
            Admin("Lisa Moderator", "Moderator", "lisa.moderator@eventura.com", "Inactive")
        )
        
        LazyColumn {
            items(admins) { admin ->
                AdminRow(admin)
                Divider()
            }
        }
    }
}

data class Admin(
    val name: String,
    val role: String,
    val email: String,
    val status: String
)

@Composable
fun AdminRow(admin: Admin) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(admin.name, modifier = Modifier.weight(1f))
        Text(admin.role, modifier = Modifier.weight(1f))
        Text(admin.email, modifier = Modifier.weight(1f))
        Text(
            admin.status,
            modifier = Modifier.weight(1f),
            color = if (admin.status == "Active") Color.Green else Color.Red
        )
        IconButton(onClick = { /* Manage admin */ }) {
            Icon(Icons.Default.MoreVert, contentDescription = "Actions")
        }
    }
}

@Composable
fun NotificationSettings() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Notification Settings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Email notifications
        SettingItem(
            title = "Email Notifications",
            description = "Enable/disable email notifications"
        ) {
            Switch(
                checked = true,
                onCheckedChange = {}
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // SMS notifications
        SettingItem(
            title = "SMS Notifications",
            description = "Enable/disable SMS notifications"
        ) {
            Switch(
                checked = false,
                onCheckedChange = {}
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Push notifications
        SettingItem(
            title = "Push Notifications",
            description = "Enable/disable push notifications"
        ) {
            Switch(
                checked = true,
                onCheckedChange = {}
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = { /* Save notification settings */ }) {
            Text("Save Notification Settings")
        }
    }
}

@Composable
fun SystemInfo() {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "System Information",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Version info
        SettingItem(
            title = "App Version",
            description = "Current version of the Eventura Admin app"
        ) {
            Text("v1.2.0")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Build info
        SettingItem(
            title = "Build Number",
            description = "Internal build identifier"
        ) {
            Text("BUILD-20240610-001")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Maintenance mode
        SettingItem(
            title = "Maintenance Mode",
            description = "Enable maintenance mode for the platform"
        ) {
            Switch(
                checked = false,
                onCheckedChange = {}
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = { /* Check for updates */ }) {
            Text("Check for Updates")
        }
    }
}

@Composable
fun SettingItem(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        content()
    }
}
