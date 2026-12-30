# Eventura Organizer Dashboard - Quick Start Guide

This guide will help you integrate and use the Organizer Dashboard in your Eventura app in under 10 minutes.

## ⚡ Quick Setup (5 Steps)

### Step 1: Initialize Configuration

In your `EventuraApp.kt` or `MainActivity.kt`, initialize the configuration:

```kotlin
import com.eventura.app.config.AppConfig

class EventuraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize app configuration
        AppConfig.initialize(this)
    }
}
```

### Step 2: Add to .gitignore

**IMPORTANT**: Add credentials file to `.gitignore`:

```gitignore
# Add this line to your .gitignore
app/src/main/assets/config/credentials.json
```

### Step 3: Configure Your API URLs

Edit `app/src/main/assets/config/credentials.json`:

```json
{
  "api": {
    "developmentUrl": "http://YOUR-DEV-SERVER:8080/api/v1",
    "productionUrl": "https://YOUR-PRODUCTION-API.com/v1"
  },
  "support": {
    "supportEmail": "YOUR-SUPPORT@email.com"
  }
}
```

### Step 4: Replace Placeholder Images (Optional)

Edit `app/src/main/java/com/eventura/app/config/ImageConfig.kt`:

```kotlin
object ImageConfig {
    // Replace Unsplash URLs with your CDN URLs
    const val DASHBOARD_BANNER = "https://YOUR-CDN.com/dashboard-banner.jpg"
    
    object EventImages {
        const val WEDDING = "https://YOUR-CDN.com/events/wedding.jpg"
        // ... update other URLs
    }
}
```

### Step 5: Navigate to Dashboard

In your navigation setup:

```kotlin
import com.eventura.app.ui.organizer.dashboard.OrganizerDashboardScreen

// In your NavHost
composable("organizer_dashboard") {
    OrganizerDashboardScreen(
        onCreateEvent = { navController.navigate("create_event") },
        onViewAllBookings = { navController.navigate("bookings") },
        onViewAnalytics = { navController.navigate("analytics") },
        onViewEvent = { eventId ->
            navController.navigate("event_detail/$eventId")
        },
        onViewNotifications = { navController.navigate("notifications") }
    )
}
```

## 🎯 Using the Components

### Display Dashboard

```kotlin
@Composable
fun OrganizerHome() {
    OrganizerDashboardScreen(
        onCreateEvent = { /* Navigate to create event */ },
        onViewAllBookings = { /* Navigate to bookings */ },
        onViewAnalytics = { /* Navigate to analytics */ },
        onViewEvent = { eventId -> /* Navigate to event detail */ },
        onViewNotifications = { /* Navigate to notifications */ }
    )
}
```

### Display Events List

```kotlin
import com.eventura.app.ui.organizer.events.EventsListScreen

@Composable
fun EventsList(navController: NavController) {
    EventsListScreen(
        onNavigateBack = { navController.popBackStack() },
        onCreateEvent = { navController.navigate("create_event") },
        onEventClick = { eventId ->
            navController.navigate("event_detail/$eventId")
        },
        onEditEvent = { eventId ->
            navController.navigate("edit_event/$eventId")
        },
        onDuplicateEvent = { eventId -> /* Handle duplicate */ }
    )
}
```

### Display Event Details

```kotlin
import com.eventura.app.ui.organizer.events.EventDetailScreen

@Composable
fun EventDetail(
    eventId: String,
    navController: NavController
) {
    EventDetailScreen(
        eventId = eventId,
        onNavigateBack = { navController.popBackStack() },
        onEditEvent = { navController.navigate("edit_event/$eventId") },
        onMessageClient = { navController.navigate("chat/$eventId") },
        onAddTeamMember = { navController.navigate("team_assign/$eventId") },
        onViewPayments = { navController.navigate("payments/$eventId") }
    )
}
```

## 🎨 Customizing the Look

### Change Primary Color

Edit `OrganizerColors.kt`:

```kotlin
object OrganizerColors {
    // Change from purple to blue
    val Primary = Color(0xFF1976D2)  // Material Blue
    val PrimaryDark = Color(0xFF0D47A1)
    val PrimaryLight = Color(0xFF42A5F5)
}
```

### Change Accent Color

```kotlin
object OrganizerColors {
    // Change from gold to teal
    val Accent = Color(0xFF00BCD4)  // Material Cyan
    val AccentLight = Color(0xFF4DD0E1)
    val AccentDark = Color(0xFF0097A7)
}
```

### Adjust Spacing

Edit `OrganizerDimensions.kt`:

```kotlin
object OrganizerDimensions {
    // Make cards more spacious
    val CardPadding = 20.dp  // Was 16.dp
    val SpaceMedium = 20.dp  // Was 16.dp
}
```

### Increase Card Corner Radius

```kotlin
object OrganizerDimensions {
    // More rounded corners
    val CardCornerRadius = 16.dp  // Was 12.dp
}
```

## 🖼️ Working with Images

### Using ImageConfig Helper Functions

```kotlin
import com.eventura.app.config.ImageConfig

@Composable
fun EventCard(event: OrganizerEvent) {
    // Get image URL dynamically based on event category
    val imageUrl = ImageConfig.getEventThumbnail(event.category.name)
    
    Image(
        painter = rememberAsyncImagePainter(imageUrl),
        contentDescription = null
    )
}
```

### Using Service Images

```kotlin
val serviceImageUrl = ImageConfig.getServiceImage(service.type.name)
```

### Using Static Images

```kotlin
val dashboardBanner = ImageConfig.DASHBOARD_BANNER
val emptyStateImage = ImageConfig.EMPTY_STATE_NO_EVENTS
```

## 🎨 Using Theme Colors

### In Composable Functions

```kotlin
@Composable
fun MyCard() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = OrganizerColors.CardDark
        )
    ) {
        Text(
            text = "Hello",
            color = OrganizerColors.TextPrimary,
            fontSize = OrganizerTypography.TextSizeLarge
        )
    }
}
```

### Status Colors

```kotlin
// Event status
val statusColor = when (event.status) {
    EventStatus.UPCOMING -> OrganizerColors.EventUpcoming
    EventStatus.ONGOING -> OrganizerColors.EventOngoing
    EventStatus.COMPLETED -> OrganizerColors.EventCompleted
    EventStatus.CANCELLED -> OrganizerColors.EventCancelled
    EventStatus.ON_HOLD -> OrganizerColors.EventOnHold
}

// Payment status
val paymentColor = when (payment.status) {
    PaymentStatus.PENDING -> OrganizerColors.PaymentPending
    PaymentStatus.COMPLETED -> OrganizerColors.PaymentCompleted
    PaymentStatus.FAILED -> OrganizerColors.PaymentFailed
    // ...
}
```

## 🔧 Accessing Configuration

### Get API URL

```kotlin
val apiUrl = AppConfig.getApiBaseUrl(isDevelopment = BuildConfig.DEBUG)
```

### Get Support Email

```kotlin
val supportEmail = AppConfig.getSupportEmail()
```

### Check Feature Flags

```kotlin
if (AppConfig.isFeatureEnabled("analytics")) {
    // Show analytics feature
}
```

### Get Full Credentials

```kotlin
val credentials = AppConfig.getCredentials()
val firebaseKey = credentials?.firebase?.apiKey
```

## 📊 Working with Data Models

### Creating an Event

```kotlin
import com.eventura.app.data.models.organizer.*

val newEvent = OrganizerEvent(
    id = UUID.randomUUID().toString(),
    title = "Summer Music Festival",
    category = EventCategory.FESTIVAL,
    description = "Annual summer music festival",
    startDate = Date(),
    endDate = Date(),
    venue = "Central Park",
    venueAddress = "New York, NY",
    status = EventStatus.UPCOMING,
    budget = 100000.0,
    clientId = "client123",
    clientName = "Music Events Inc",
    clientContact = "+1234567890",
    thumbnailImageUrl = ImageConfig.EventImages.FESTIVAL,
    headerImageUrl = ImageConfig.EventImages.FESTIVAL_HEADER,
    assignedTeamMembers = listOf(),
    bookedServices = listOf(),
    notes = "",
    tasks = listOf(),
    totalRevenue = 100000.0,
    paidAmount = 50000.0,
    remainingAmount = 50000.0,
    createdAt = Date(),
    updatedAt = Date()
)
```

### Creating a Booking Request

```kotlin
val booking = BookingRequest(
    id = UUID.randomUUID().toString(),
    clientId = "client456",
    clientName = "John Doe",
    clientEmail = "john@example.com",
    clientPhone = "+1234567890",
    eventType = EventCategory.WEDDING,
    preferredDate = Date(),
    alternateDate = null,
    estimatedBudget = 50000.0,
    guestCount = 200,
    venue = "Grand Hotel",
    description = "Wedding ceremony",
    requiredServices = listOf(
        ServiceType.PHOTOGRAPHY,
        ServiceType.CATERING,
        ServiceType.DECORATION
    ),
    status = BookingStatus.NEW,
    priority = BookingPriority.HIGH,
    createdAt = Date(),
    lastUpdated = Date(),
    notes = "",
    quotationSent = false,
    quotationAmount = null,
    assignedTo = null
)
```

## 🚀 Creating ViewModel (Recommended Next Step)

```kotlin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventura.app.data.models.organizer.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerDashboardViewModel @Inject constructor(
    // Inject your repository here
) : ViewModel() {
    
    private val _dashboardStats = MutableStateFlow<DashboardStats?>(null)
    val dashboardStats: StateFlow<DashboardStats?> = _dashboardStats
    
    private val _upcomingEvents = MutableStateFlow<List<OrganizerEvent>>(emptyList())
    val upcomingEvents: StateFlow<List<OrganizerEvent>> = _upcomingEvents
    
    private val _revenueData = MutableStateFlow<List<MonthlyRevenue>>(emptyList())
    val revenueData: StateFlow<List<MonthlyRevenue>> = _revenueData
    
    init {
        loadDashboardData()
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            // Load data from repository
            // _dashboardStats.value = repository.getDashboardStats()
            // _upcomingEvents.value = repository.getUpcomingEvents()
            // _revenueData.value = repository.getRevenueData()
        }
    }
    
    fun refreshDashboard() {
        loadDashboardData()
    }
}
```

## 📱 Complete Navigation Example

```kotlin
@Composable
fun OrganizerNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = "organizer_dashboard"
    ) {
        // Dashboard
        composable("organizer_dashboard") {
            OrganizerDashboardScreen(
                onCreateEvent = { navController.navigate("create_event") },
                onViewAllBookings = { navController.navigate("bookings_list") },
                onViewAnalytics = { navController.navigate("analytics") },
                onViewEvent = { eventId ->
                    navController.navigate("event_detail/$eventId")
                },
                onViewNotifications = { navController.navigate("notifications") }
            )
        }
        
        // Events List
        composable("events_list") {
            EventsListScreen(
                onNavigateBack = { navController.popBackStack() },
                onCreateEvent = { navController.navigate("create_event") },
                onEventClick = { eventId ->
                    navController.navigate("event_detail/$eventId")
                },
                onEditEvent = { eventId ->
                    navController.navigate("edit_event/$eventId")
                },
                onDuplicateEvent = { eventId ->
                    // Handle duplicate
                }
            )
        }
        
        // Event Detail
        composable(
            route = "event_detail/{eventId}",
            arguments = listOf(navArgument("eventId") { type = NavType.StringType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getString("eventId") ?: ""
            EventDetailScreen(
                eventId = eventId,
                onNavigateBack = { navController.popBackStack() },
                onEditEvent = { navController.navigate("edit_event/$eventId") },
                onMessageClient = { navController.navigate("chat/$eventId") },
                onAddTeamMember = { navController.navigate("team_assign/$eventId") },
                onViewPayments = { navController.navigate("payments/$eventId") }
            )
        }
        
        // Add other routes as needed
    }
}
```

## 🎯 Common Use Cases

### 1. Display Dashboard with Real Data

```kotlin
@Composable
fun OrganizerDashboardWithViewModel(
    viewModel: OrganizerDashboardViewModel = hiltViewModel()
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val events by viewModel.upcomingEvents.collectAsState()
    val revenueData by viewModel.revenueData.collectAsState()
    
    if (stats != null) {
        OrganizerDashboardScreen(
            // Pass real data to dashboard
            // You'll need to modify the screen to accept parameters
        )
    } else {
        LoadingScreen()
    }
}
```

### 2. Filter Events by Status

```kotlin
val allEvents: List<OrganizerEvent> = // from ViewModel
val upcomingEvents = allEvents.filter { it.status == EventStatus.UPCOMING }
val completedEvents = allEvents.filter { it.status == EventStatus.COMPLETED }
```

### 3. Calculate Total Revenue

```kotlin
val totalRevenue = events.sumOf { it.totalRevenue }
val totalPaid = events.sumOf { it.paidAmount }
val totalRemaining = events.sumOf { it.remainingAmount }
```

### 4. Format Currency

```kotlin
fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

val formatted = formatCurrency(50000.0) // "$50,000.00"
```

### 5. Format Dates

```kotlin
fun formatDate(date: Date): String {
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return dateFormat.format(date)
}
```

## ⚠️ Important Notes

### 1. Security
- **Never commit credentials.json** with real API keys
- Add `credentials.json` to `.gitignore`
- Use environment variables for CI/CD
- Consider using Android's Secrets Gradle Plugin

### 2. Performance
- Use Coil for image loading (already configured in build.gradle)
- Implement pagination for large lists
- Use LazyColumn/LazyRow for scrollable lists (already implemented)
- Add proper loading states

### 3. Error Handling
- Wrap API calls in try-catch
- Show error messages to users
- Implement retry mechanisms
- Log errors for debugging

### 4. Testing
- Create ViewModels for business logic
- Use fake repositories for testing
- Test data models separately
- Add UI tests for critical flows

## 📚 Additional Resources

### Files to Reference
- `ORGANIZER_DASHBOARD_GUIDE.md` - Complete implementation guide
- `IMPLEMENTATION_SUMMARY.md` - What's been delivered
- Inline code comments in all files

### Key Files
- `ImageConfig.kt` - All image URLs
- `AppConfig.kt` - Configuration access
- `credentials.json` - API keys and settings
- `OrganizerColors.kt` - Color palette
- `OrganizerDimensions.kt` - Spacing and sizes

### Support
- Email: support@eventura.com (configured in credentials.json)
- Check AppConfig.kt for contact information

---

## 🎉 You're Ready!

You now have everything you need to:
1. ✅ Display the Organizer Dashboard
2. ✅ Show events list and details
3. ✅ Customize colors and images
4. ✅ Access configuration values
5. ✅ Work with data models

**Next Steps**: Implement the remaining 11 modules following the same patterns!

Good luck building an amazing event management app! 🚀
