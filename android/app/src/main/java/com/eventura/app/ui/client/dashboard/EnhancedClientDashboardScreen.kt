package com.eventura.app.ui.client.dashboard

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Schedule
import com.eventura.app.data.models.SpecialOffer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.automirrored.filled.Logout
import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.livedata.observeAsState
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import android.net.Uri
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import java.io.File
import com.eventura.app.viewmodel.ClientDashboardViewModel
import com.eventura.app.viewmodel.NotificationsViewModel
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.rememberAsyncImagePainter
import com.eventura.app.data.models.client.*
import com.eventura.app.data.models.organizer.EventCategory
import com.eventura.app.data.models.organizer.VendorCategory
import com.eventura.app.ui.client.services.BookingDetailActivity
import com.eventura.app.ui.client.notifications.ClientNotificationsActivity
import com.eventura.app.ui.client.services.ServiceDetailActivity
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import java.util.*
import com.eventura.app.ui.client.profile.ProfileScreen
import com.eventura.app.viewmodel.ProfileViewModel
import com.eventura.app.network.UserData





@Composable
private fun getDrawableId(imageUrl: String): Int {
    val context = LocalContext.current
    return context.resources.getIdentifier(imageUrl, "drawable", context.packageName)
}

/**
 * Dark mode on this screen is an in-app toggle that swaps the whole
 * MaterialTheme color scheme, so the scheme itself is the source of truth.
 * The helpers below keep the hard-coded light-only colors (gray body text,
 * purple accents, light avatar disc) readable on dark surfaces — light mode
 * keeps its exact original values, only dark mode changes.
 */
@Composable
private fun isDarkTheme(): Boolean =
    MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Body/secondary text: the original light-mode gray, lifted for dark mode. */
@Composable
private fun softText(light: Color): Color =
    if (isDarkTheme()) Color(0xFFB3B3B3) else light

/** Purple accent: the original light-mode purple, lightened for dark mode. */
@Composable
private fun accentText(light: Color): Color =
    if (isDarkTheme()) Color(0xFFB388FF) else light

/**
 * Content color for text/icons sitting straight on the page background
 * (section titles, greeting, bell…). Material3 only sets a content color
 * inside a Surface, so these fall back to black — invisible on the dark
 * background. Light mode keeps the original black.
 */
@Composable
private fun pageText(): Color =
    if (isDarkTheme()) Color.White else Color.Black

/**
 * Search Results Data Class
 */
data class SearchResults(
    val events: List<EventType>,
    val services: List<Service>,
    val packages: List<EventPackage>
)

/**
 * Enhanced Client Dashboard Screen with improved UI and data handling
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedClientDashboardScreen(
    userName: String,
    userEmail: String = "",
    onLogout: () -> Unit,
    onPackageClick: (EventPackage) -> Unit = {},
    onAiClick: () -> Unit = {},
    navController: NavHostController? = null,
    viewModel: ClientDashboardViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val selectedTab = remember { mutableStateOf(0) }
    val selectedEventCategory = remember { mutableStateOf<EventCategory?>(null) }
    val searchQuery = remember { mutableStateOf("") }

    // ✅ DARK MODE STATE WITH PERSISTENCE
    val sharedPrefs = context.getSharedPreferences("EventuraPrefs", Context.MODE_PRIVATE)
    var isDarkMode by remember {
        mutableStateOf(sharedPrefs.getBoolean("dark_mode", false))
    }

    // Function to save dark mode preference
    val saveDarkMode = { newValue: Boolean ->
        isDarkMode = newValue
        sharedPrefs.edit().putBoolean("dark_mode", newValue).apply()
    }

    // Sample data
    val eventTypes = remember { getSampleEventTypes() }
    val services = remember { getSampleServices() }
    val packages = remember { getSamplePackages() }
    val recentBookings = remember { getSampleRecentBookings() }
    val userProfile = remember { getSampleUserProfile() }

    // Search results
    val searchResults = remember(searchQuery.value) {
        if (searchQuery.value.isBlank()) {
            SearchResults(emptyList(), emptyList(), emptyList())
        } else {
            SearchResults(
                events = eventTypes.filter {
                    it.name.contains(searchQuery.value, ignoreCase = true) ||
                            it.description.contains(searchQuery.value, ignoreCase = true)
                },
                services = services.filter {
                    it.name.contains(searchQuery.value, ignoreCase = true) ||
                            it.description.contains(searchQuery.value, ignoreCase = true)
                },
                packages = packages.filter {
                    it.name.contains(searchQuery.value, ignoreCase = true) ||
                            it.description.contains(searchQuery.value, ignoreCase = true)
                }
            )
        }
    }

    // ✅ APPLY DARK MODE TO ENTIRE APP
    MaterialTheme(
        colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme()
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = "Eventura") },
                    actions = {
                        TextButton(onClick = onLogout) { Text("Logout") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDarkMode) Color(0xFF1E1E1E) else MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = if (isDarkMode) Color(0xFF1E1E1E) else MaterialTheme.colorScheme.surface
                ) {
                    NavigationBarItem(
                        selected = selectedTab.value == 0,
                        onClick = {
                            selectedTab.value = 0
                            searchQuery.value = ""
                        },
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = selectedTab.value == 1,
                        onClick = {
                            selectedTab.value = 1
                            searchQuery.value = ""
                        },
                        icon = { Icon(Icons.Filled.Collections, contentDescription = "Packages") },
                        label = { Text("Packages") }
                    )
                    NavigationBarItem(
                        selected = selectedTab.value == 2,
                        onClick = {
                            selectedTab.value = 2
                            searchQuery.value = ""
                        },
                        icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            },
            // ✅ ADD FLOATING ACTION BUTTON FOR RAG TEST
            floatingActionButton = {
                if (navController != null) {
                    FloatingActionButton(
                        onClick = {
                            // Open the single AI screen — it carries its own
                            // event picker and budget, so no launcher step.
                            navController.navigate("rag_recommendations/wedding/0.0")
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        elevation = FloatingActionButtonDefaults.elevation(
                            defaultElevation = 8.dp
                        )
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "RAG AI",
                                tint = Color.White
                            )
                            Text(
                                text = "RAG",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            },
            containerColor = if (isDarkMode) Color(0xFF121212) else MaterialTheme.colorScheme.background
        ) { innerPadding ->
            when (selectedTab.value) {
                0 -> HomeTab(
                    modifier = Modifier.padding(innerPadding),
                    userName = userName,
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    eventTypes = eventTypes,
                    services = services,
                    packages = packages,
                    recentBookings = recentBookings,
                    onPackageClick = onPackageClick,
                    onEventTypeClick = { eventCategory: EventCategory ->
                        selectedEventCategory.value = eventCategory
                        selectedTab.value = 1
                    },
                    onAiClick = onAiClick,
                    navController = navController,
                    viewModel = viewModel  // Add this line

                )
                1 -> PackagesTab(
                    modifier = Modifier.padding(innerPadding),
                    packages = packages,
                    onPackageClick = onPackageClick,
                    preSelectedCategory = selectedEventCategory.value,
                    onCategoryChanged = { selectedEventCategory.value = it }
                )
                2 -> ProfileScreen(
                    modifier = Modifier.padding(innerPadding),
                    userProfile = userProfile,
                    isDarkMode = isDarkMode,  // ✅ PASS DARK MODE STATE
                    onThemeChange = saveDarkMode,  // ✅ PASS SAVE FUNCTION
                    onLogout = onLogout,
                    navController = navController
                )
            }
        }
    }
}

@Composable
fun ClientDashboardScreen(
    userName: String,
    userEmail: String,
    onLogout: () -> Unit,
    onAiClick: () -> Unit = {},
    navController: NavHostController? = null,
    onPackageClick: (EventPackage) -> Unit = {}
) {
    EnhancedClientDashboardScreen(
        userName = userName,
        userEmail = userEmail,
        onLogout = onLogout,
        onAiClick = onAiClick,
        onPackageClick = onPackageClick,
        navController = navController
    )
}

@Composable
private fun HomeTab(
    modifier: Modifier = Modifier,
    userName: String,
    searchQuery: MutableState<String>,
    searchResults: SearchResults,
    eventTypes: List<EventType>,
    services: List<Service>,
    packages: List<EventPackage>,
    recentBookings: List<RecentBooking>,
    onPackageClick: (EventPackage) -> Unit = {},
    onEventTypeClick: (EventCategory) -> Unit = {},
    onAiClick: () -> Unit = {},
    navController: NavHostController? = null,
    viewModel: ClientDashboardViewModel? = null  // Add this parameter
) {
    val context = LocalContext.current

    // Add this to observe special offers
    val specialOffers by viewModel?.specialOffers?.collectAsState(initial = emptyList()) ?: remember { mutableStateOf(emptyList()) }

    // Real unread count for the header bell badge (was hardcoded to 5).
    // Reloaded on every resume so returning from the notifications screen
    // (a separate Activity) refreshes the count instead of going stale.
    val notificationsViewModel: NotificationsViewModel = hiltViewModel()
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) notificationsViewModel.load()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val unreadCount by notificationsViewModel.unreadCount.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                // Light mode keeps the original gray→white gradient; dark mode
                // gets a matching dark one instead of the old white wash that
                // made the whole page unreadable against dark cards.
                Brush.verticalGradient(
                    if (isDarkTheme()) listOf(Color(0xFF121212), Color(0xFF1E1E1E))
                    else listOf(Color(0xFFF7F7F7), Color(0xFFFFFFFF))
                )
            ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HeaderSection(userName = userName, unreadCount = unreadCount)
        }

        item {
            SearchSection(searchQuery = searchQuery)
        }

        // ✨ NEW: AI ASSISTANT BUTTON (only shows when not searching)
        if (searchQuery.value.isBlank()) {
            item {
                AIAssistantSection(onAiClick = onAiClick)
            }
        }

        if (searchQuery.value.isNotBlank()) {
            item {
                SearchResultsSection(
                    searchResults = searchResults,
                    onEventClick = { event: EventType ->
                        onEventTypeClick(event.category)
                    },
                    onServiceClick = { service: Service ->
                        val intent = Intent(context, ServiceDetailActivity::class.java)
                        intent.putExtra("service_id", service.id)
                        context.startActivity(intent)
                    },
                    onPackageClick = onPackageClick
                )
            }
        } else {
            item {
                BookEventsSection(
                    eventTypes = eventTypes,
                    onEventTypeClick = onEventTypeClick
                )
            }

            item {
                ServicesSection(services = services)
            }

            item {
                RecommendedPackagesSection(
                    packages = packages,
                    onPackageClick = onPackageClick
                )
            }

            item {
                SpecialOffersSection(
                    offers = specialOffers,
                    onViewOffer = { offer ->
                        offer.packageId?.let { packageId ->
                            packages.find { it.id == "package_wedding_gold" || it.id.contains(packageId.toString()) }?.let { pkg ->
                                onPackageClick(pkg)
                            }
                        }
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}


@Composable
private fun AIAssistantSection(
    onAiClick: () -> Unit = {}
) {
    val context = LocalContext.current

    // ✅ RAG AI Recommendations Card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF6C63FF)
        ),
        onClick = onAiClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(end = 12.dp)
                )

                Column {
                    Text(
                        text = "🤖 AI Smart Recommendations",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Powered by RAG Vector Search",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Go",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
@Composable
private fun HeaderSection(userName: String, unreadCount: Int) {
    val context = LocalContext.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (isDarkTheme()) Color(0xFF2C2C2C) else Color(0xFFECECEC)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = "Profile", tint = pageText())
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = "Hi, $userName 👋",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = pageText()
                )
                Text(
                    text = "Plan your next event easily",
                    style = MaterialTheme.typography.bodyMedium,
                    color = softText(Color(0xFF666666))
                )
            }
        }

        IconButton(onClick = {
            val intent = Intent(context, ClientNotificationsActivity::class.java)
            context.startActivity(intent)
        }) {
            BadgedBox(
                badge = {
                    if (unreadCount > 0) {
                        Badge {
                            Text(
                                text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            ) {
                Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = pageText())
            }
        }
    }
}

@Composable
private fun SearchSection(searchQuery: MutableState<String>) {
    OutlinedTextField(
        value = searchQuery.value,
        onValueChange = { searchQuery.value = it },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
        trailingIcon = {
            if (searchQuery.value.isNotBlank()) {
                IconButton(onClick = { searchQuery.value = "" }) {
                    Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                }
            }
        },
        placeholder = { Text("Search events, packages, services...") },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        singleLine = true
    )
}

// ==================== SEARCH RESULTS SECTION ====================

@Composable
private fun SearchResultsSection(
    searchResults: SearchResults,
    onEventClick: (EventType) -> Unit,
    onServiceClick: (Service) -> Unit,
    onPackageClick: (EventPackage) -> Unit
) {
    val totalResults = searchResults.events.size +
            searchResults.services.size +
            searchResults.packages.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Search Results ($totalResults found)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = pageText()
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (totalResults == 0) {
            NoSearchResultsSection()
        } else {
            if (searchResults.events.isNotEmpty()) {
                Text(
                    text = "Events (${searchResults.events.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = pageText(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                searchResults.events.forEach { event ->
                    SearchEventItem(
                        event = event,
                        onClick = { onEventClick(event) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (searchResults.services.isNotEmpty()) {
                Text(
                    text = "Services (${searchResults.services.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = pageText(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                searchResults.services.forEach { service ->
                    SearchServiceItem(
                        service = service,
                        onClick = { onServiceClick(service) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (searchResults.packages.isNotEmpty()) {
                Text(
                    text = "Packages (${searchResults.packages.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = pageText(),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                searchResults.packages.forEach { pkg ->
                    SearchPackageItem(
                        eventPackage = pkg,
                        onClick = { onPackageClick(pkg) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchEventItem(
    event: EventType,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val drawableId = getDrawableId(event.imageUrl)
            Image(
                painter = if (drawableId != 0) painterResource(drawableId)
                else rememberAsyncImagePainter("https://picsum.photos/100"),
                contentDescription = event.name,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = event.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = event.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF777777)),
                    maxLines = 1
                )
                Text(
                    text = "Event Type",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentText(Color(0xFF6200EE))
                )
            }

            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = "View",
                tint = accentText(Color(0xFF6200EE))
            )
        }
    }
}

@Composable
private fun SearchServiceItem(
    service: Service,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val drawableId = getDrawableId(service.imageUrl)
            Image(
                painter = if (drawableId != 0) painterResource(drawableId)
                else rememberAsyncImagePainter("https://picsum.photos/100"),
                contentDescription = service.name,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF777777)),
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " ${service.rating} • From ₹${service.basePrice.toInt()}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = "View",
                tint = accentText(Color(0xFF6200EE))
            )
        }
    }
}

@Composable
private fun SearchPackageItem(
    eventPackage: EventPackage,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val drawableId = getDrawableId(eventPackage.imageUrl)
            Image(
                painter = if (drawableId != 0) painterResource(drawableId)
                else rememberAsyncImagePainter("https://picsum.photos/100"),
                contentDescription = eventPackage.name,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = eventPackage.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = eventPackage.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF777777)),
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹${eventPackage.price.toInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accentText(Color(0xFF6200EE))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Rating",
                        tint = Color(0xFFFFC107),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = " ${eventPackage.rating}",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Icon(
                imageVector = Icons.Filled.ArrowForward,
                contentDescription = "View",
                tint = accentText(Color(0xFF6200EE))
            )
        }
    }
}

@Composable
private fun NoSearchResultsSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.SearchOff,
                contentDescription = "No results",
                modifier = Modifier.size(64.dp),
                tint = if (isDarkTheme()) Color(0xFF6E6E6E) else Color(0xFFBDBDBD)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No results found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Try searching with different keywords",
                style = MaterialTheme.typography.bodyMedium,
                color = softText(Color.Gray)
            )
        }
    }
}

@Composable
private fun BookEventsSection(
    eventTypes: List<EventType>,
    onEventTypeClick: (EventCategory) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Book Events",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = pageText()
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Explore events and book easily",
            style = MaterialTheme.typography.bodySmall,
            color = softText(Color(0xFF777777))
        )
        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(eventTypes) { eventType ->
                EventCard(
                    eventType = eventType,
                    onEventTypeClick = onEventTypeClick
                )
            }
        }
    }
}

@Composable
private fun EventCard(
    eventType: EventType,
    onEventTypeClick: (EventCategory) -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .width(240.dp)
                .height(200.dp)
                .clickable {
                    onEventTypeClick(eventType.category)
                }
        ) {
            val drawableId = getDrawableId(eventType.imageUrl)
            val imageUrl = "https://picsum.photos/seed/${eventType.id}/400/240"

            Image(
                painter = if (drawableId != 0) {
                    painterResource(id = drawableId)
                } else {
                    rememberAsyncImagePainter(imageUrl)
                },
                contentDescription = eventType.description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = eventType.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = eventType.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF777777)),
                    maxLines = 2
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onEventTypeClick(eventType.category) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    Text(
                        text = if (eventType.isPrePlanned) "Book Now" else "View Packages",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendedPackagesSection(
    packages: List<EventPackage>,
    onPackageClick: (EventPackage) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recommended Packages",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = pageText()
            )
            TextButton(onClick = { }) {
                Text("View All")
            }
        }
        Spacer(Modifier.height(12.dp))

        val recommendedPackages = buildList {
            packages.firstOrNull { it.id == "package_wedding_silver" }?.let { add(it) }
            packages.firstOrNull { it.id == "pkg_birthday_premium" }?.let { add(it) }
            packages.firstOrNull { it.id == "pkg_corporate_teambuilding" }?.let { add(it) }
            packages.firstOrNull { it.id == "pkg_party_house" }?.let { add(it) }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(recommendedPackages) { pkg ->
                RecommendedPackageCard(
                    eventPackage = pkg,
                    onDetailsClick = onPackageClick
                )
            }
        }
    }
}


@Composable
private fun ServicesSection(services: List<Service>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Services",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = pageText()
        )
        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(services) { service ->
                ServiceItem(service = service)
            }
        }
    }
}

@Composable
private fun ServiceItem(service: Service) {
    val context = LocalContext.current

    Card(
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier
                .width(160.dp)
                .padding(16.dp)
                .clickable {
                    val intent = Intent(context, ServiceDetailActivity::class.java)
                    intent.putExtra("service_id", service.id)
                    context.startActivity(intent)
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val drawableId = getDrawableId(service.imageUrl)
            val imageUrl = "https://picsum.photos/seed/${service.id}/200/200"

            Image(
                painter = if (drawableId != 0) {
                    painterResource(id = drawableId)
                } else {
                    rememberAsyncImagePainter(imageUrl)
                },
                contentDescription = service.description,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = service.name,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = "Rating",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    text = "${service.rating}",
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF666666))
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "From ₹${service.basePrice.toInt()}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = accentText(Color(0xFF6200EE))
            )
        }
    }
}

@Composable
private fun RecommendedPackageCard(
    eventPackage: EventPackage,
    onDetailsClick: (EventPackage) -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .width(240.dp)
                .height(250.dp)
                .clickable {
                    onDetailsClick(eventPackage)
                }
        ) {
            val drawableId = getDrawableId(eventPackage.imageUrl)
            val imageUrl = "https://picsum.photos/seed/${eventPackage.id}/400/240"

            Image(
                painter = if (drawableId != 0) {
                    painterResource(id = drawableId)
                } else {
                    rememberAsyncImagePainter(imageUrl)
                },
                contentDescription = eventPackage.description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = eventPackage.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = eventPackage.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = softText(Color(0xFF777777)),
                    maxLines = 2
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${eventPackage.price.toInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = " ${eventPackage.rating}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFC107)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onDetailsClick(eventPackage) },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Text(
                        text = "View Details",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentBookingsSection(
    bookings: List<RecentBooking>,
    context: android.content.Context
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = "Recent Bookings",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = pageText()
        )
        Spacer(Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            bookings.forEach { booking ->
                RecentBookingCard(booking = booking)
            }
        }
    }
}

@Composable
private fun RecentBookingCard(booking: RecentBooking) {
    val context = LocalContext.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            // Light mode stays the original white card; dark mode gets a dark
            // card so the theme-colored text inside it stays readable.
            containerColor = if (isDarkTheme()) Color(0xFF1E1E1E) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    // FIX: Handle nullable eventName
                    Text(
                        text = booking.eventName ?: "Untitled Event",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${booking.date} at ${booking.time}",
                        style = MaterialTheme.typography.bodySmall,
                        color = softText(Color.Gray)
                    )
                    Text(
                        text = booking.venue,
                        style = MaterialTheme.typography.bodySmall,
                        color = softText(Color.Gray)
                    )
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when (booking.status) {
                        BookingStatus.UPCOMING -> Color(0xFFE3F2FD)
                        BookingStatus.COMPLETED -> Color(0xFFE8F5E9)
                        BookingStatus.CANCELLED -> Color(0xFFFFEBEE)
                    }
                ) {
                    Text(
                        text = booking.status.name,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (booking.status) {
                            BookingStatus.UPCOMING -> Color(0xFF1976D2)
                            BookingStatus.COMPLETED -> Color(0xFF2E7D32)
                            BookingStatus.CANCELLED -> Color(0xFFD32F2F)
                        }
                    )
                }
            }

            // Package (with proper null handling)
            booking.packageName?.let { packageName ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Package: $packageName",
                    style = MaterialTheme.typography.bodySmall,
                    color = accentText(Color(0xFF6200EE))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Footer with View Details button only
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = {
                        val intent = Intent(context, BookingDetailActivity::class.java).apply {
                            putExtra("booking_id", booking.id)
                            // FIX: Handle nullable eventName when passing to intent
                            putExtra("event_name", booking.eventName ?: "")
                            putExtra("event_date", booking.date.toString())
                            putExtra("event_time", booking.time)
                            putExtra("event_venue", booking.venue)
                            putExtra("package_name", booking.packageName ?: "")
                            putExtra("booking_status", booking.status.name)
                            putExtra("total_price", booking.totalPrice)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("View Details")
                }
            }
        }
    }
}
@Composable
private fun ReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Leave a Review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Column {
                    Text(
                        text = "Rating",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { rating = i },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Filled.Star else Icons.Filled.StarBorder,
                                    contentDescription = "Rate $i stars",
                                    tint = if (i <= rating) Color(0xFFFFC107) else Color.Gray
                                )
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = "Comment",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        maxLines = 3
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSubmit(rating, comment) },
                        enabled = rating > 0
                    ) {
                        Text("Submit")
                    }
                }
            }
        }
    }
}

@Composable
private fun PackagesTab(
    modifier: Modifier = Modifier,
    packages: List<EventPackage>,
    onPackageClick: (EventPackage) -> Unit = {},
    preSelectedCategory: EventCategory? = null,
    onCategoryChanged: (EventCategory?) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf(preSelectedCategory) }

    LaunchedEffect(preSelectedCategory) {
        selectedCategory = preSelectedCategory
    }

    val filteredPackages = if (selectedCategory != null) {
        packages.filter { it.eventType == selectedCategory }
    } else {
        packages
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = {
                            selectedCategory = null
                            onCategoryChanged(null)
                        },
                        label = {
                            Text(
                                text = "All",
                                fontWeight = if (selectedCategory == null) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6200EE),
                            selectedLabelColor = Color.White,
                            containerColor = if (isDarkTheme()) Color(0xFF2C2C2C) else Color.LightGray,
                            labelColor = if (isDarkTheme()) Color(0xFFEEEEEE) else Color.Black
                        )
                    )
                }

                items(EventCategory.values()) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                            onCategoryChanged(category)
                        },
                        label = {
                            Text(
                                text = category.displayName,
                                fontWeight = if (selectedCategory == category) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF6200EE),
                            selectedLabelColor = Color.White,
                            containerColor = if (isDarkTheme()) Color(0xFF2C2C2C) else Color.LightGray,
                            labelColor = if (isDarkTheme()) Color(0xFFEEEEEE) else Color.Black
                        )
                    )
                }
            }
        }

        items(filteredPackages) { pkg ->
            PackageListItem(
                eventPackage = pkg,
                onDetailsClick = onPackageClick
            )
        }
    }
}

@Composable
private fun PackageListItem(
    eventPackage: EventPackage,
    onDetailsClick: (EventPackage) -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            val drawableId = getDrawableId(eventPackage.imageUrl)
            val imageUrl = "https://picsum.photos/seed/${eventPackage.id}/800/400"

            Image(
                painter = if (drawableId != 0) {
                    painterResource(id = drawableId)
                } else {
                    rememberAsyncImagePainter(imageUrl)
                },
                contentDescription = eventPackage.description,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = eventPackage.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = eventPackage.description,
                style = MaterialTheme.typography.bodyMedium,
                color = softText(Color(0xFF777777)),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Includes:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )

            eventPackage.inclusions.forEach { inclusion ->
                Text(
                    text = "• ${inclusion.description}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "₹${eventPackage.price.toInt()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${eventPackage.rating} (${eventPackage.reviewCount} reviews)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onDetailsClick(eventPackage) }) {
                        Text("Details")
                    }
                    Button(onClick = { onDetailsClick(eventPackage) }) {
                        Text("Book Event")
                    }
                }
            }
        }
    }
}



// ====================================================================================
// COMPLETE PROFILE TAB WITH WORKING EDIT PROFILE, DARK MODE & CHANGE PASSWORD
// ====================================================================================
// SAMPLE DATA FUNCTIONS (Updated with all 4 packages per event type)
// ====================================================================================

private fun getSampleEventTypes(): List<EventType> {
    return listOf(
        EventType(
            id = "event_wedding",
            name = "Wedding",
            description = "Plan your dream wedding with our comprehensive services",
            category = EventCategory.WEDDING,
            imageUrl = "package_wedding_gold",
            isPrePlanned = false,
            configurableOptions = listOf(
                EventOption("date", "Date", OptionType.DATE),
                EventOption("venue", "Venue", OptionType.VENUE),
                EventOption("guests", "Guest Count", OptionType.GUEST_COUNT)
            )
        ),
        EventType(
            id = "event_birthday",
            name = "Birthday",
            description = "Celebrate your special day with unforgettable memories",
            category = EventCategory.BIRTHDAY,
            imageUrl = "package_birthday_basic",
            isPrePlanned = false
        ),
        EventType(
            id = "event_corporate",
            name = "Corporate Events",
            description = "Professional events for your business needs",
            category = EventCategory.CORPORATE,
            imageUrl = "package_corporate_teambuilding",
            isPrePlanned = false
        ),
        EventType(
            id = "event_private_party",
            name = "Private Party",
            description = "Host an exclusive private party with premium entertainment",
            category = EventCategory.PARTY,
            imageUrl = "package_party_premium",
            isPrePlanned = true
        )
    )
}

internal fun getSampleServices(): List<Service> {
    return listOf(
        Service(
            id = "service_photography",
            name = "Photography",
            description = "Capture your special moments with professional photographers",
            category = VendorCategory.PHOTOGRAPHY,
            imageUrl = "service_photography_02",
            basePrice = 15000.0,
            rating = 4.7,
            reviewCount = 156,
            features = listOf(
                "Professional DSLR cameras",
                "High-resolution photos",
                "Online gallery delivery",
                "Basic photo editing included",
                "Multiple photographers available"
            ),
            duration = "4-8 hours",
            vendors = listOf(
                ServiceVendor(
                    id = "vendor_photo_1",
                    name = "Capture Moments Studio",
                    description = "Award-winning photography studio specializing in weddings and events",
                    email = "info@capturemoments.com",
                    phone = "+91 98765 43210",
                    rating = 4.9,
                    reviewCount = 89,
                    price = 25000.0,
                    imageUrl = "photographer_1",
                    portfolioImages = listOf(
                        "portfolio_photo_01",
                        "portfolio_photo_02",
                        "portfolio_photo_03"
                    ),
                    features = listOf(
                        "Cinematic photography",
                        "Drone shots included",
                        "Same-day highlights",
                        "Premium album design",
                        "Unlimited edited photos"
                    ),
                    experience = "12+ years",
                    location = "Mumbai, Maharashtra",
                    reviews = listOf(
                        VendorReview(
                            id = "review_1",
                            customerName = "Priya & Rahul",
                            eventType = "Wedding",
                            rating = 5.0,
                            comment = "Amazing work! Captured every moment beautifully. Highly professional team.",
                            date = Date(System.currentTimeMillis() - 86400000 * 30),
                            images = listOf()
                        ),
                        VendorReview(
                            id = "review_2",
                            customerName = "Anita Sharma",
                            eventType = "Birthday Party",
                            rating = 4.8,
                            comment = "Great photographer! Very friendly and creative with shots.",
                            date = Date(System.currentTimeMillis() - 86400000 * 45),
                            images = listOf()
                        )
                    )
                ),
                ServiceVendor(
                    id = "vendor_photo_2",
                    name = "Pixel Perfect Photography",
                    description = "Creative photography for all types of events",
                    email = "contact@pixelperfect.com",
                    phone = "+91 98765 43211",
                    rating = 4.6,
                    reviewCount = 67,
                    price = 18000.0,
                    imageUrl = "photographer_2",
                    portfolioImages = listOf(
                        "portfolio_photo_04",
                        "portfolio_photo_05"
                    ),
                    features = listOf(
                        "Traditional & candid shots",
                        "Digital album",
                        "200+ edited photos",
                        "Pre-wedding shoot available"
                    ),
                    experience = "8+ years",
                    location = "Delhi NCR",
                    reviews = listOf()
                )
            )
        ),
        Service(
            id = "service_catering",
            name = "Catering",
            description = "Delicious cuisine for your event with customizable menus",
            category = VendorCategory.CATERING,
            imageUrl = "service_catering_02",
            basePrice = 500.0,
            rating = 4.5,
            reviewCount = 203,
            features = listOf(
                "Customizable menu options",
                "Vegetarian & non-vegetarian",
                "Professional service staff",
                "Hygiene certified",
                "Tasting session available"
            ),
            duration = "As per event",
            vendors = listOf(
                ServiceVendor(
                    id = "vendor_catering_1",
                    name = "Royal Feast Caterers",
                    description = "Premium catering service with diverse cuisine options",
                    email = "info@royalfeast.com",
                    phone = "+91 98765 43212",
                    rating = 4.8,
                    reviewCount = 145,
                    price = 750.0,
                    imageUrl = "catering_1",
                    portfolioImages = listOf(
                        "portfolio_catering_01",
                        "portfolio_catering_02"
                    ),
                    features = listOf(
                        "Multi-cuisine options",
                        "Live food counters",
                        "Dessert bar included",
                        "Premium crockery & cutlery",
                        "Complimentary tasting for 4"
                    ),
                    experience = "15+ years",
                    location = "Bangalore, Karnataka",
                    reviews = listOf(
                        VendorReview(
                            id = "review_3",
                            customerName = "Vikram Patel",
                            eventType = "Wedding Reception",
                            rating = 4.9,
                            comment = "Exceptional food quality! Guests loved the variety. Service was impeccable.",
                            date = Date(System.currentTimeMillis() - 86400000 * 20),
                            images = listOf()
                        )
                    )
                ),
                ServiceVendor(
                    id = "vendor_catering_2",
                    name = "Spice & Delight Catering",
                    description = "Authentic Indian cuisine catering service",
                    email = "hello@spicedelight.com",
                    phone = "+91 98765 43213",
                    rating = 4.4,
                    reviewCount = 98,
                    price = 550.0,
                    imageUrl = "catering_2",
                    portfolioImages = listOf(
                        "portfolio_catering_03"
                    ),
                    features = listOf(
                        "North & South Indian cuisine",
                        "Buffet & plated options",
                        "Special dietary requirements",
                        "Setup & cleanup included"
                    ),
                    experience = "10+ years",
                    location = "Pune, Maharashtra",
                    reviews = listOf()
                )
            )
        ),
        Service(
            id = "service_decoration",
            name = "Decoration",
            description = "Beautiful decorations to transform your venue into a magical space",
            category = VendorCategory.DECORATION,
            imageUrl = "service_decoration_02",
            basePrice = 20000.0,
            rating = 4.6,
            reviewCount = 187,
            features = listOf(
                "Custom theme design",
                "Floral arrangements",
                "Lighting setup",
                "Stage decoration",
                "Setup & breakdown included"
            ),
            duration = "Full event day",
            vendors = listOf(
                ServiceVendor(
                    id = "vendor_decor_1",
                    name = "Elegant Events Decor",
                    description = "Premium event decoration and styling services",
                    email = "info@elegantevents.com",
                    phone = "+91 98765 43214",
                    rating = 4.8,
                    reviewCount = 134,
                    price = 35000.0,
                    imageUrl = "decoration_1",
                    portfolioImages = listOf(
                        "portfolio_decor_01",
                        "portfolio_decor_02",
                        "portfolio_decor_03"
                    ),
                    features = listOf(
                        "3D design preview",
                        "Premium flowers & drapes",
                        "LED & fairy lights",
                        "Themed props available",
                        "Customized entrance arch",
                        "Centerpiece arrangements"
                    ),
                    experience = "14+ years",
                    location = "Chennai, Tamil Nadu",
                    reviews = listOf(
                        VendorReview(
                            id = "review_4",
                            customerName = "Meera & Arjun",
                            eventType = "Wedding",
                            rating = 5.0,
                            comment = "Stunning decoration! Made our venue look like a dream. Very creative team.",
                            date = Date(System.currentTimeMillis() - 86400000 * 15),
                            images = listOf()
                        )
                    )
                ),
                ServiceVendor(
                    id = "vendor_decor_2",
                    name = "Bloom & Drape Decorators",
                    description = "Floral and fabric decoration specialists",
                    email = "contact@bloomdrape.com",
                    phone = "+91 98765 43215",
                    rating = 4.5,
                    reviewCount = 76,
                    price = 25000.0,
                    imageUrl = "decoration_2",
                    portfolioImages = listOf(
                        "portfolio_decor_04"
                    ),
                    features = listOf(
                        "Fresh floral arrangements",
                        "Fabric draping",
                        "Table centerpieces",
                        "Balloon decorations",
                        "Photo booth setup"
                    ),
                    experience = "9+ years",
                    location = "Hyderabad, Telangana",
                    reviews = listOf()
                )
            )
        ),
        Service(
            id = "service_dj",
            name = "DJ/Music",
            description = "Professional music entertainment to keep your guests dancing",
            category = VendorCategory.DJ,
            imageUrl = "service_dj_02",
            basePrice = 12000.0,
            rating = 4.4,
            reviewCount = 142,
            features = listOf(
                "Professional sound system",
                "LED lighting effects",
                "Wide music library",
                "Custom playlist creation",
                "MC services available"
            ),
            duration = "4-6 hours",
            vendors = listOf(
                ServiceVendor(
                    id = "vendor_dj_1",
                    name = "Beat Masters DJ",
                    description = "High-energy DJ services for all types of events",
                    email = "info@beatmasters.com",
                    phone = "+91 98765 43216",
                    rating = 4.7,
                    reviewCount = 89,
                    price = 18000.0,
                    imageUrl = "dj_1",
                    portfolioImages = listOf(
                        "portfolio_dj_01",
                        "portfolio_dj_02"
                    ),
                    features = listOf(
                        "Premium sound equipment",
                        "Wireless microphones",
                        "Fog machine & lasers",
                        "Bollywood & international hits",
                        "Karaoke setup available",
                        "Backup equipment"
                    ),
                    experience = "11+ years",
                    location = "Gurgaon, Haryana",
                    reviews = listOf(
                        VendorReview(
                            id = "review_5",
                            customerName = "Rohan Kapoor",
                            eventType = "Birthday Party",
                            rating = 4.8,
                            comment = "Amazing DJ! Kept everyone on the dance floor all night. Great music selection.",
                            date = Date(System.currentTimeMillis() - 86400000 * 25),
                            images = listOf()
                        )
                    )
                ),
                ServiceVendor(
                    id = "vendor_dj_2",
                    name = "Sound Wave Entertainment",
                    description = "Professional DJ and sound services",
                    email = "hello@soundwave.com",
                    phone = "+91 98765 43217",
                    rating = 4.3,
                    reviewCount = 65,
                    price = 15000.0,
                    imageUrl = "dj_2",
                    portfolioImages = listOf(
                        "portfolio_dj_03"
                    ),
                    features = listOf(
                        "Quality sound system",
                        "Party lighting",
                        "All genre music",
                        "Live mixing",
                        "Request-friendly"
                    ),
                    experience = "7+ years",
                    location = "Kolkata, West Bengal",
                    reviews = listOf()
                )
            )
        )
    )
}
@Composable
fun SpecialOffersSection(
    offers: List<SpecialOffer>,
    onViewOffer: (SpecialOffer) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(horizontal = 20.dp)) {
        Text(
            text = "Special Offers",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = pageText()
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (offers.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalOffer,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No offers available",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                offers.forEach { offer ->
                    SpecialOfferCard(
                        offer = offer,
                        onClick = { onViewOffer(offer) }
                    )
                }
            }
        }
    }
}

@Composable
fun SpecialOfferCard(
    offer: SpecialOffer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFF6B35),
                modifier = Modifier.size(60.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${offer.discountPercentage?.toInt() ?: 0}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D3748)
                )
                Spacer(modifier = Modifier.height(4.dp))

                offer.packageName?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF4A5568)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color(0xFF718096)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Valid until ${formatOfferDate(offer.validUntil)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF718096)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View Offer",
                tint = Color(0xFFFF6B35)
            )
        }
    }
}

fun formatOfferDate(dateString: String): String {
    return try {
        val inputFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val outputFormat = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
        val date = inputFormat.parse(dateString)
        outputFormat.format(date ?: java.util.Date())
    } catch (e: Exception) {
        dateString
    }
}
internal fun getSamplePackages(): List<EventPackage> {
    return listOf(
        // WEDDING PACKAGES (4 packages)
        EventPackage(
            id = "package_wedding_gold",
            name = "Classic Gold Wedding Package",
            description = "Complete wedding solution with premium services",
            eventType = EventCategory.WEDDING,
            inclusions = listOf(
                PackageInclusion("Venue Decoration", "Full venue decoration with flowers and drapes", true),
                PackageInclusion("Photography", "8 hours professional photography", false),
                PackageInclusion("Catering", "300 guests multi-cuisine buffet", true),
                PackageInclusion("DJ & Music", "5 hours entertainment", false)
            ),
            price = 250000.0,
            rating = 4.8,
            reviewCount = 45,
            imageUrl = "package_wedding_gold"
        ),
        EventPackage(
            id = "package_wedding_platinum",
            name = "Royal Platinum Wedding",
            description = "Luxury wedding with all premium amenities",
            eventType = EventCategory.WEDDING,
            inclusions = listOf(
                PackageInclusion("Premium Venue", "5-star hotel venue booking", false),
                PackageInclusion("Decoration", "Designer theme decoration", true),
                PackageInclusion("Photography & Video", "Complete coverage with drone", false),
                PackageInclusion("Catering", "500 guests premium buffet", true),
                PackageInclusion("Entertainment", "Live band & DJ", false)
            ),
            price = 500000.0,
            rating = 4.9,
            reviewCount = 28,
            imageUrl = "package_wedding_platinum"
        ),
        EventPackage(
            id = "package_wedding_silver", // This is the one that should appear in Recommended
            name = "Silver Elegance Wedding",
            description = "Elegant wedding package with essential services",
            eventType = EventCategory.WEDDING,
            inclusions = listOf(
                PackageInclusion("Venue Setup", "Beautiful ceremony setup", true),
                PackageInclusion("Photography", "6 hours coverage", false),
                PackageInclusion("Catering", "200 guests buffet", true),
                PackageInclusion("Basic Music", "Sound system and playlist", false)
            ),
            price = 180000.0,
            rating = 4.6,
            reviewCount = 37,
            imageUrl = "package_wedding_silver"
        ),
        EventPackage(
            id = "package_wedding_diamond",
            name = "Diamond Dream Wedding",
            description = "Ultimate luxury wedding experience",
            eventType = EventCategory.WEDDING,
            inclusions = listOf(
                PackageInclusion("Luxury Venue", "Premium resort booking", false),
                PackageInclusion("Designer Decor", "International designer decoration", true),
                PackageInclusion("Premium Photography", "2 photographers + videographer", false),
                PackageInclusion("Gourmet Catering", "5-star dining experience", true),
                PackageInclusion("Live Orchestra", "Classical music performance", false)
            ),
            price = 750000.0,
            rating = 4.9,
            reviewCount = 19,
            imageUrl = "package_wedding_deluxe"
        ),

        // BIRTHDAY PACKAGES (4 packages)
        EventPackage(
            id = "pkg_birthday_basic",
            name = "Kids Birthday Celebration",
            description = "Fun-filled birthday party for children",
            eventType = EventCategory.BIRTHDAY,
            inclusions = listOf(
                PackageInclusion("Decoration", "Cartoon theme decoration", true),
                PackageInclusion("Entertainment", "Magic show or games", false),
                PackageInclusion("Food", "Snacks and cake for 50 kids", true),
                PackageInclusion("Photography", "2 hours coverage", false)
            ),
            price = 25000.0,
            rating = 4.5,
            reviewCount = 67,
            imageUrl = "package_birthday_basic"
        ),
        EventPackage(
            id = "pkg_birthday_premium", // This is the one that should appear in Recommended
            name = "Premium Birthday Bash",
            description = "Grand birthday celebration with DJ and catering",
            eventType = EventCategory.BIRTHDAY,
            inclusions = listOf(
                PackageInclusion("Venue", "Party hall booking", false),
                PackageInclusion("Decoration", "Premium balloon & theme decor", true),
                PackageInclusion("DJ & Music", "4 hours entertainment", false),
                PackageInclusion("Catering", "Dinner for 100 guests", true),
                PackageInclusion("Photography", "4 hours professional coverage", false)
            ),
            price = 75000.0,
            rating = 4.7,
            reviewCount = 34,
            imageUrl = "package_birthday_premium"
        ),
        EventPackage(
            id = "pkg_birthday_family",
            name = "Family Birthday Gathering",
            description = "Intimate family birthday celebration",
            eventType = EventCategory.BIRTHDAY,
            inclusions = listOf(
                PackageInclusion("Home Decor", "Beautiful home decoration", true),
                PackageInclusion("Custom Cake", "Designer birthday cake", true),
                PackageInclusion("Catering", "Home-style meal for 30", true),
                PackageInclusion("Photography", "Family photoshoot", false)
            ),
            price = 40000.0,
            rating = 4.4,
            reviewCount = 42,
            imageUrl = "package_birthday_adult"
        ),
        EventPackage(
            id = "pkg_birthday_luxury",
            name = "Luxury Birthday Extravaganza",
            description = "Exclusive VIP birthday celebration",
            eventType = EventCategory.BIRTHDAY,
            inclusions = listOf(
                PackageInclusion("VIP Venue", "Private club or resort", false),
                PackageInclusion("Themed Decor", "Custom theme decoration", true),
                PackageInclusion("Live Band", "Professional music performance", false),
                PackageInclusion("Gourmet Buffet", "International cuisine", true),
                PackageInclusion("Photo Booth", "Fun photo memories", true)
            ),
            price = 120000.0,
            rating = 4.8,
            reviewCount = 28,
            imageUrl = "package_birthday_kids"
        ),

        // CORPORATE PACKAGES (4 packages)
        EventPackage(
            id = "pkg_corporate_conference",
            name = "Corporate Conference Package",
            description = "Professional setup for business conferences",
            eventType = EventCategory.CORPORATE,
            inclusions = listOf(
                PackageInclusion("Conference Hall", "AC hall with seating for 200", false),
                PackageInclusion("AV Equipment", "Projector, sound system, mics", false),
                PackageInclusion("Catering", "Tea/coffee and lunch buffet", true),
                PackageInclusion("Registration Desk", "Welcome desk setup", true)
            ),
            price = 150000.0,
            rating = 4.6,
            reviewCount = 52,
            imageUrl = "package_corporate_seminar"
        ),
        EventPackage(
            id = "pkg_corporate_teambuilding", // This is the one that should appear in Recommended
            name = "Team Building Event",
            description = "Engaging activities for team bonding",
            eventType = EventCategory.CORPORATE,
            inclusions = listOf(
                PackageInclusion("Outdoor Venue", "Resort or outdoor space", false),
                PackageInclusion("Activities", "Games and team exercises", false),
                PackageInclusion("Facilitator", "Professional team building expert", false),
                PackageInclusion("Meals", "Breakfast, lunch, snacks", true)
            ),
            price = 80000.0,
            rating = 4.5,
            reviewCount = 41,
            imageUrl = "package_corporate_teambuilding"
        ),
        EventPackage(
            id = "pkg_corporate_seminar",
            name = "Professional Seminar Package",
            description = "Complete seminar and workshop setup",
            eventType = EventCategory.CORPORATE,
            inclusions = listOf(
                PackageInclusion("Auditorium", "Lecture hall for 150", false),
                PackageInclusion("Presentation Setup", "Stage and podium", true),
                PackageInclusion("Workshop Materials", "Stationery and equipment", true),
                PackageInclusion("Refreshments", "Beverages throughout day", true)
            ),
            price = 120000.0,
            rating = 4.7,
            reviewCount = 38,
            imageUrl = "package_corporate_premium"
        ),
        EventPackage(
            id = "pkg_corporate_networking",
            name = "Corporate Networking Event",
            description = "Professional networking and social gathering",
            eventType = EventCategory.CORPORATE,
            inclusions = listOf(
                PackageInclusion("Lounge Venue", "Upscale networking space", false),
                PackageInclusion("Cocktail Setup", "Bar and appetizers", true),
                PackageInclusion("Networking Activities", "Icebreakers and games", false),
                PackageInclusion("Photography", "Event coverage", false)
            ),
            price = 90000.0,
            rating = 4.6,
            reviewCount = 31,
            imageUrl = "package_corporate_deluxe"
        ),

        // PARTY PACKAGES (4 packages)
        EventPackage(
            id = "pkg_party_premium",
            name = "Premium Party Package",
            description = "High-energy party with DJ and unlimited food",
            eventType = EventCategory.PARTY,
            inclusions = listOf(
                PackageInclusion("Venue", "Party space for 150", false),
                PackageInclusion("DJ & Lighting", "Professional DJ with LED lights", false),
                PackageInclusion("Catering", "Unlimited food and beverages", true),
                PackageInclusion("Decoration", "Party theme decoration", true)
            ),
            price = 100000.0,
            rating = 4.6,
            reviewCount = 38,
            imageUrl = "package_party_premium"
        ),
        EventPackage(
            id = "pkg_party_house", // This is the one that should appear in Recommended
            name = "House Party Package",
            description = "Complete setup for home parties",
            eventType = EventCategory.PARTY,
            inclusions = listOf(
                PackageInclusion("Sound System", "Premium audio setup", false),
                PackageInclusion("Lighting", "Party lights and effects", true),
                PackageInclusion("Snacks & Drinks", "Finger food and beverages", true),
                PackageInclusion("Cleanup Service", "Post-party cleanup", true)
            ),
            price = 50000.0,
            rating = 4.5,
            reviewCount = 45,
            imageUrl = "package_party_cocktail"
        ),
        EventPackage(
            id = "pkg_party_theme",
            name = "Themed Party Package",
            description = "Complete themed party experience",
            eventType = EventCategory.PARTY,
            inclusions = listOf(
                PackageInclusion("Theme Decor", "Full theme decoration", true),
                PackageInclusion("Costumes", "Theme costumes rental", false),
                PackageInclusion("Music", "Theme-appropriate playlist", false),
                PackageInclusion("Activities", "Theme games and activities", false)
            ),
            price = 85000.0,
            rating = 4.7,
            reviewCount = 29,
            imageUrl = "package_party_theme"
        ),
        EventPackage(
            id = "pkg_party_pool",
            name = "Pool Party Package",
            description = "Fun-filled pool party setup",
            eventType = EventCategory.PARTY,
            inclusions = listOf(
                PackageInclusion("Pool Access", "Private pool venue", false),
                PackageInclusion("Pool Decor", "Floats and pool toys", true),
                PackageInclusion("Barbeque", "Outdoor BBQ setup", true),
                PackageInclusion("Lifeguard", "Safety personnel", true)
            ),
            price = 120000.0,
            rating = 4.8,
            reviewCount = 34,
            imageUrl = "package_party_pool"
        ),

        // OTHER EVENT PACKAGES (4 packages)
        EventPackage(
            id = "pkg_other_anniversary",
            name = "Anniversary Celebration",
            description = "Romantic setup for anniversary celebrations",
            eventType = EventCategory.OTHER,
            inclusions = listOf(
                PackageInclusion("Decoration", "Romantic candles and flowers", true),
                PackageInclusion("Dining", "Private dinner for two", true),
                PackageInclusion("Photography", "1 hour couple photoshoot", false),
                PackageInclusion("Cake", "Customized anniversary cake", true)
            ),
            price = 15000.0,
            rating = 4.8,
            reviewCount = 56,
            imageUrl = "package_anniversary"
        ),
        EventPackage(
            id = "pkg_other_engagement",
            name = "Engagement Ceremony",
            description = "Traditional engagement setup with catering",
            eventType = EventCategory.OTHER,
            inclusions = listOf(
                PackageInclusion("Stage Decoration", "Elegant stage setup", true),
                PackageInclusion("Catering", "Dinner for 200 guests", true),
                PackageInclusion("Photography", "5 hours coverage", false),
                PackageInclusion("Music", "Traditional music setup", false)
            ),
            price = 120000.0,
            rating = 4.7,
            reviewCount = 29,
            imageUrl = "package_engagement"
        ),
        EventPackage(
            id = "pkg_other_baby_shower",
            name = "Baby Shower Package",
            description = "Joyful baby shower celebration",
            eventType = EventCategory.OTHER,
            inclusions = listOf(
                PackageInclusion("Baby Theme Decor", "Cute baby decorations", true),
                PackageInclusion("Games", "Baby shower games", false),
                PackageInclusion("Catering", "Light snacks and drinks", true),
                PackageInclusion("Gift Registry", "Gift management service", true)
            ),
            price = 45000.0,
            rating = 4.6,
            reviewCount = 41,
            imageUrl = "package_babyshower"
        ),
        EventPackage(
            id = "pkg_other_graduation",
            name = "Graduation Party Package",
            description = "Celebrate academic achievements",
            eventType = EventCategory.OTHER,
            inclusions = listOf(
                PackageInclusion("Academic Decor", "Graduation theme", true),
                PackageInclusion("Photo Backdrop", "Graduation photo setup", true),
                PackageInclusion("Catering", "Buffet for 100 guests", true),
                PackageInclusion("DJ", "Celebration music", false)
            ),
            price = 65000.0,
            rating = 4.5,
            reviewCount = 33,
            imageUrl = "package_graduation"
        )
    )
}

private fun getSampleRecentBookings(): List<RecentBooking> {
    return listOf(
        RecentBooking(
            id = "booking_1",
            eventType = EventCategory.WEDDING,
            eventName = "Wedding Reception",
            date = Date(),
            time = "19:00",
            venue = "Grand Ballroom, Marriott Hotel",
            packageName = "Classic Gold Wedding Package",
            keyServices = listOf("Venue", "Photography", "Catering"),
            status = BookingStatus.UPCOMING,
            totalPrice = 150000.0
        ),
        RecentBooking(
            id = "booking_2",
            eventType = EventCategory.BIRTHDAY,
            eventName = "Birthday Party",
            date = Date(System.currentTimeMillis() - 86400000 * 7),
            time = "18:00",
            venue = "Celebration Hall, Downtown",
            packageName = null,
            keyServices = listOf("Cake", "Decoration", "Music"),
            status = BookingStatus.COMPLETED,
            totalPrice = 35000.0
        )
    )
}

private fun getSampleUserProfile(): UserProfile {
    return UserProfile(
        id = "user_1",
        name = "Alex Johnson",
        email = "alex.johnson@email.com",
        phoneNumber = "+1 (555) 123-4567",
        profileImageUrl = "profile_user_default",
        memberSince = Date(System.currentTimeMillis() - 86400000 * 365),
        upcomingEvents = listOf(
            UpcomingEvent(
                id = "event_1",
                eventName = "Wedding Anniversary",
                eventType = EventCategory.OTHER,
                date = Date(System.currentTimeMillis() + 86400000 * 14),
                time = "17:00",
                venue = "Garden Pavilion, Central Park",
                packageName = "Romantic Anniversary Package",
                status = BookingStatus.UPCOMING
            )
        ),
        completedEvents = listOf(
            CompletedEvent(
                id = "event_2",
                eventName = "Corporate Annual Meeting",
                eventType = EventCategory.CORPORATE,
                date = Date(System.currentTimeMillis() - 86400000 * 30),
                venue = "Conference Center, Business District",
                packageName = "Executive Corporate Package",
                isReviewed = true,
                rating = 4.5
            )
        )
    )
}