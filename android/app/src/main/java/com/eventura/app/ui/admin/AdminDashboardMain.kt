@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.eventura.app.ui.admin

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.eventura.app.ui.theme.EventuraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import android.graphics.BitmapFactory
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@OptIn(ExperimentalMaterial3Api::class)
enum class AdminTab(val label: String) {
    Dashboard("Dashboard"),
    Users("Users"),
    Vendors("Vendors"),
    Events("Events"),
    Finance("Finance"),
    Settings("Settings")
}

@Composable
fun AdminDashboardMain(onLogout: () -> Unit) {
    val currentTab = rememberSaveable { mutableStateOf(AdminTab.Dashboard) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Eventura Admin", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { /* show notifications */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = { /* settings */ }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.Person, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                AdminTab.values().take(5).forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab.value == tab,
                        onClick = { currentTab.value = tab },
                        icon = { Icon(Icons.Default.BarChart, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {

            when (currentTab.value) {
                AdminTab.Dashboard -> HomeOverview()
                AdminTab.Users -> PlaceholderScreen("Users & Organizers Management")
                AdminTab.Vendors -> PlaceholderScreen("Vendors Management")
                AdminTab.Events -> PlaceholderScreen("Events & Bookings Control")
                AdminTab.Finance -> PlaceholderScreen("Finance & Revenue")
                AdminTab.Settings -> PlaceholderScreen("Settings & System Controls")
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(20.dp), verticalArrangement = Arrangement.Top) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text("Placeholder screen. Full management tools and lists will be added here.")
    }
}

@Composable
fun HomeOverview() {
    val sample = remember { SampleData.sampleOverview }
    val scroll = rememberScrollState()

    Column(modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scroll)
        .padding(16.dp)) {

        // Gradient header
        Card(modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .shadow(8.dp, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)) {
            Box(modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(listOf(Color(0xFF6A11CB), Color(0xFF2575FC))))
                .padding(16.dp)) {
                Column {
                    Text("Welcome back, Admin", color = Color.White, fontSize = 18.sp)
                    Text("Platform Overview", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // KPI cards (fixed width for stability)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KPI(item = "Users", value = sample.totalUsers.toString(), color = Color(0xFF4CAF50))
            KPI(item = "Events", value = sample.totalEvents.toString(), color = Color(0xFF2196F3))
            KPI(item = "Revenue MTD", value = "₹${sample.revenueMonth}", color = Color(0xFFFFC107))
            KPI(item = "Vendors", value = sample.totalVendors.toString(), color = Color(0xFF9C27B0))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Carousel banners
        Text("Upcoming Events", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier
            .horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            sample.banners.forEach { url ->
                RemoteImageCard(url = url)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Charts
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LineChart(modifier = Modifier.fillMaxWidth(0.5f), data = sample.revenueTrend)
            PieChart(modifier = Modifier.fillMaxWidth(0.5f), slices = sample.categoryEarnings)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recent activity and top organizers
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RecentActivity(modifier = Modifier.fillMaxWidth(0.5f), items = sample.recentActivity)
            TopOrganizers(modifier = Modifier.fillMaxWidth(0.5f), items = sample.topOrganizers)
        }

        Spacer(modifier = Modifier.height(24.dp))

        AISuggestions(listOf("High demand period detected for weekends","Reduce vendor response time","Promote top organizers for upcoming festival"))
    }
}

@Composable
fun KPI(item: String, value: String, color: Color) {
    Card(modifier = Modifier
        .width(160.dp)
        .padding(4.dp)
        .height(100.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Text(item, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun RemoteImageCard(url: String) {
    Card(shape = RoundedCornerShape(10.dp), modifier = Modifier
        .size(240.dp, 120.dp)) {
        RemoteImage(url = url, contentDescription = "event banner")
    }
}

@Composable
fun RemoteImage(url: String, contentDescription: String?) {
    val image = remember { mutableStateOf<ImageBitmap?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(url) {
        scope.launch {
            val bmp = loadImageBitmap(url)
            image.value = bmp
        }
    }

    if (image.value != null) {
        Image(bitmap = image.value!!, contentDescription = contentDescription, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
    } else {
        Box(modifier = Modifier
            .fillMaxSize()
            .background(Color.LightGray), contentAlignment = Alignment.Center) {
            Text("Loading...", color = Color.DarkGray)
        }
    }
}

suspend fun loadImageBitmap(urlString: String): ImageBitmap? = withContext(Dispatchers.IO) {
    try {
        val url = URL(urlString)
        val conn: HttpURLConnection = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 5000
        conn.readTimeout = 5000
        conn.doInput = true
        conn.requestMethod = "GET"
        conn.connect()
        val input: InputStream = conn.inputStream
        val bmp = BitmapFactory.decodeStream(input)
        bmp?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

@Composable
fun LineChart(modifier: Modifier = Modifier, data: List<Float>) {
    Card(modifier = modifier.padding(4.dp).height(180.dp), shape = RoundedCornerShape(12.dp)) {
        val max = (data.maxOrNull() ?: 1f)
        val animated = animateFloatAsState(targetValue = 1f)
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val w = size.width
            val h = size.height
            val step = w / (data.size - 1)
            var prev: Offset? = null
            data.forEachIndexed { i, v ->
                val x = i * step
                val y = h - (v / max) * h * animated.value
                if (prev != null) drawLine(color = Color(0xFF2575FC), start = prev!!, end = Offset(x, y), strokeWidth = 4f)
                prev = Offset(x, y)
            }
        }
    }
}

@Composable
fun PieChart(modifier: Modifier = Modifier, slices: Map<String, Float>) {
    Card(modifier = modifier.padding(4.dp).height(180.dp), shape = RoundedCornerShape(12.dp)) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val total = slices.values.sum().takeIf { it > 0f } ?: 1f
            var startAngle = -90f
            val colors = listOf(Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFFFFC107), Color(0xFF9C27B0))
            var idx = 0
            slices.forEach { (_, value) ->
                val sweep = value / total * 360f
                drawArc(color = colors[idx % colors.size], startAngle = startAngle, sweepAngle = sweep, useCenter = true, topLeft = androidx.compose.ui.geometry.Offset.Zero, size = androidx.compose.ui.geometry.Size(size.width, size.height))
                startAngle += sweep
                idx++
            }
        }
    }
}

@Composable
fun RecentActivity(modifier: Modifier = Modifier, items: List<String>) {
    Card(modifier = modifier.padding(4.dp).height(220.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Recent Activity", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            items.take(6).forEach { s ->
                Text("• $s", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun TopOrganizers(modifier: Modifier = Modifier, items: List<Pair<String, Int>>) {
    Card(modifier = modifier.padding(4.dp).height(220.dp), shape = RoundedCornerShape(12.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Top Organizers", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { (name, events) ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)).background(Color.Gray))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column { Text(name); Text("$events events", fontSize = 12.sp, color = Color.Gray) }
                }
            }
        }
    }
}

@Composable
fun AISuggestions(suggestions: List<String>) {
    Card(modifier = Modifier.fillMaxWidth().padding(4.dp), shape = RoundedCornerShape(10.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("AI Suggestions", fontWeight = FontWeight.Bold)
            suggestions.forEach { Text("• $it", fontSize = 12.sp, color = Color.DarkGray) }
        }
    }
}
