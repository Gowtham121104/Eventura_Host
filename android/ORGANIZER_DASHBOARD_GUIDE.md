# Eventura - Organizer Dashboard

## Overview

This document describes the complete Organizer Dashboard implementation for the Eventura event management application. The dashboard is designed with a **modern, minimal, and premium UI** featuring deep purple/navy colors with gold accents.

## 🎨 Design Philosophy

- **Style**: Modern, elegant, and professional
- **Color Scheme**: Deep purple (#5E35B1) + Navy (#283593) + Gold accent (#FFB300)
- **Theme**: Dark theme with light sections for readability
- **Typography**: Clean sans-serif with clear hierarchy
- **Layout**: Card-based dashboard with graphs, lists, and quick stats

## 📁 Project Structure

```
app/src/main/
├── java/com/eventura/app/
│   ├── config/
│   │   ├── ImageConfig.kt           # Centralized image URL management
│   │   └── AppConfig.kt             # App configuration & credentials reader
│   ├── data/models/organizer/
│   │   ├── OrganizerEvent.kt        # Event data model
│   │   ├── BookingRequest.kt        # Booking/lead data model
│   │   ├── TeamMember.kt            # Team/vendor data model
│   │   ├── Payment.kt               # Payment & invoice data models
│   │   ├── Analytics.kt             # Analytics & statistics models
│   │   ├── Communication.kt         # Reviews, chat, notifications
│   │   └── OrganizerProfile.kt      # Organizer profile & marketing
│   ├── ui/
│   │   ├── theme/organizer/
│   │   │   ├── OrganizerColors.kt   # Color palette
│   │   │   └── OrganizerDimensions.kt # Spacing, sizes, typography
│   │   └── organizer/
│   │       ├── dashboard/
│   │       │   └── OrganizerDashboardScreen.kt  # Main dashboard
│   │       ├── events/              # Event management screens
│   │       ├── bookings/            # Booking request screens
│   │       ├── team/                # Team management screens
│   │       ├── payments/            # Payments & earnings screens
│   │       ├── calendar/            # Calendar/planner screens
│   │       ├── analytics/           # Analytics & reports screens
│   │       ├── communication/       # Chat & messaging screens
│   │       ├── marketing/           # Marketing tools screens
│   │       ├── reviews/             # Reviews & ratings screens
│   │       ├── profile/             # Profile & settings screens
│   │       ├── notifications/       # Notification center
│   │       └── support/             # Support & help screens
└── assets/
    └── config/
        └── credentials.json         # API keys & credentials (DO NOT COMMIT)
```

## 🧩 Key Components

### 1. Data Models

#### OrganizerEvent
- Complete event information
- Category, status, venue, dates
- Client details, team assignments
- Budget and revenue tracking
- Tasks and notes

#### BookingRequest
- Lead/booking request from clients
- Status tracking (New → In Review → Approved)
- Quotation management
- Priority levels

#### TeamMember
- Vendor/staff profiles
- Role, skills, availability
- Portfolio images
- Rating and experience

#### Payment
- Transaction records
- Invoice generation
- Payment methods and status
- Revenue summaries

#### Analytics
- Dashboard statistics
- Event type and service popularity
- Revenue trends
- Team performance

#### Communication
- Reviews and ratings
- Chat messages and conversations
- Notifications with priorities

#### OrganizerProfile
- Business information
- Working hours
- Social media links
- Marketing content
- Promotional offers

### 2. Configuration System

#### ImageConfig.kt
All image URLs are centralized here for easy modification:

```kotlin
// Usage in code:
val eventImage = ImageConfig.EventImages.WEDDING
val serviceImage = ImageConfig.ServiceImages.PHOTOGRAPHY
val thumbnail = ImageConfig.getEventThumbnail("WEDDING")
```

**Categories**:
- Dashboard images (banners, empty states)
- Event type images (thumbnails + headers)
- Service/vendor images
- Background images
- Profile defaults
- Icons & illustrations
- Marketing assets

**To update images**: Simply modify the URLs in `ImageConfig.kt`

#### credentials.json
Stores all sensitive configuration:

```json
{
  "api": {
    "baseUrl": "https://api.eventura.com/v1",
    "developmentUrl": "http://localhost:8080/api/v1"
  },
  "firebase": { ... },
  "payment": { ... },
  "support": {
    "supportEmail": "support@eventura.com"
  }
}
```

**Security**: Add `credentials.json` to `.gitignore`

#### AppConfig.kt
Reads credentials.json and provides easy access:

```kotlin
// Usage:
AppConfig.initialize(context)
val apiUrl = AppConfig.getApiBaseUrl(isDevelopment = true)
val supportEmail = AppConfig.getSupportEmail()
val isFeatureEnabled = AppConfig.isFeatureEnabled("analytics")
```

### 3. Theme System

#### OrganizerColors.kt
Complete color palette:
- Primary colors (purple, navy)
- Accent colors (gold, pastel)
- Background colors (dark + light)
- Text colors
- Status colors (success, warning, error, info)
- Event status colors
- Booking status colors
- Payment status colors
- Chart colors
- Utility colors (dividers, shadows)
- Gradient colors

#### OrganizerDimensions.kt
Consistent sizing:
- Spacing (4dp to 48dp)
- Padding
- Card & button sizes
- Icon sizes
- Image sizes
- Chart dimensions
- Typography sizes
- Animation durations

### 4. Dashboard Features

#### Dashboard Overview Screen
Located in: `OrganizerDashboardScreen.kt`

**Components**:
1. **Hero Banner** - Welcome message with background image
2. **Stats Cards** - 4 key metrics (events, bookings, requests, revenue)
3. **Quick Actions** - Create Event, View Bookings, Analytics
4. **Revenue Chart** - 6-month revenue trend with bar chart
5. **Upcoming Events List** - Next 5 events with thumbnails

**Features**:
- Pull-to-refresh capability
- Click handlers for navigation
- Empty states with friendly images
- Status badges for events
- Real-time notifications badge

## 🚀 Module Descriptions

### 3.1 Event Management
**Purpose**: Create, edit, and manage events

**Features**:
- Event list (filtered by status)
- Create/edit event forms
- Event detail view with:
  - Header image banner
  - Basic information
  - Assigned team members
  - Booked services
  - Tasks & notes
- Duplicate events
- Change event status

### 3.2 Booking Requests
**Purpose**: Handle incoming client booking requests

**Features**:
- List of booking requests (filtered by status)
- Request details view
- Approve/decline actions
- Send quotations
- Convert to event
- Client communication

### 3.3 Vendor & Team Management
**Purpose**: Manage team members and vendors

**Features**:
- Team member list
- Add/edit profiles
- View portfolios
- Track availability
- Assign to events
- Rating & performance

### 3.4 Calendar/Planner
**Purpose**: Schedule and plan events

**Features**:
- Monthly/weekly view
- Event timeline
- Task deadlines
- Reminders
- Filter by type/team member

### 3.5 Payments & Earnings
**Purpose**: Track finances

**Features**:
- Payment history
- Invoice generation
- Revenue charts
- Pending payments
- Payment method tracking

### 3.6 Client Communication
**Purpose**: Chat with clients

**Features**:
- Conversation list
- Real-time messaging
- File attachments (contracts, PDFs)
- Message notifications

### 3.7 Analytics & Reports
**Purpose**: Business insights

**Features**:
- Revenue by month/year
- Popular event types
- Service statistics
- Client ratings
- Export capability (placeholder)

### 3.8 Marketing Tools
**Purpose**: Promote events

**Features**:
- Upload highlight media
- Create discount codes
- Share event links
- Social media integration (placeholder)

### 3.9 Reviews & Ratings
**Purpose**: Manage client feedback

**Features**:
- Review list
- Rating summary
- Respond to reviews
- Average rating display

### 3.10 Profile & Settings
**Purpose**: Business configuration

**Features**:
- Business information
- Logo and cover image
- Service categories
- Working hours
- Social media links
- Bank details
- Change password

### 3.11 Notifications
**Purpose**: Alert center

**Features**:
- Notification list
- Type-based filtering
- Priority indicators
- Mark as read
- Navigate to related items

### 3.12 Support & Help
**Purpose**: User assistance

**Features**:
- FAQ list
- Contact support
- Help documentation
- Feedback form (placeholder)

## 🎯 Usage Guide

### Initializing Configuration

In your `Application` class or `MainActivity`:

```kotlin
override fun onCreate() {
    super.onCreate()
    AppConfig.initialize(this)
}
```

### Using ImageConfig

```kotlin
// Get event image
val weddingImage = ImageConfig.EventImages.WEDDING

// Get service image
val photographyImage = ImageConfig.ServiceImages.PHOTOGRAPHY

// Dynamic image selection
val eventImage = ImageConfig.getEventThumbnail(event.category.name)
val serviceImage = ImageConfig.getServiceImage(service.type.name)
```

### Using Theme Colors

```kotlin
@Composable
fun MyComponent() {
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

### Status Badge Usage

```kotlin
// Event status
StatusBadge(status = event.status) // Green/Blue/Gray/Red/Orange

// Custom status colors defined in OrganizerColors.kt
```

## 🔧 Customization Guide

### Changing Colors

Edit `OrganizerColors.kt`:

```kotlin
object OrganizerColors {
    val Primary = Color(0xFFYOUR_COLOR)  // Change primary color
    val Accent = Color(0xFFYOUR_ACCENT)  // Change accent
    // ...
}
```

### Changing Images

Edit `ImageConfig.kt`:

```kotlin
object EventImages {
    const val WEDDING = "https://your-cdn.com/wedding.jpg"
    // Update all URLs here
}
```

### Changing Spacing/Sizes

Edit `OrganizerDimensions.kt`:

```kotlin
object OrganizerDimensions {
    val CardPadding = 20.dp  // Increase padding
    val CardCornerRadius = 16.dp  // More rounded corners
    // ...
}
```

### Updating API Configuration

Edit `credentials.json`:

```json
{
  "api": {
    "productionUrl": "https://your-api.com/v1"
  }
}
```

## 🔐 Security Notes

### Credentials File
**IMPORTANT**: Add to `.gitignore`:

```gitignore
# Add this line
app/src/main/assets/config/credentials.json
```

### Storing Secrets
- Never commit real API keys
- Use environment-specific configuration
- Consider using Android's `BuildConfig` for keys
- Use encrypted SharedPreferences for tokens

## 📱 Screen Flow

```
Dashboard (Home)
├── Create Event → Event Form → Event Detail
├── View Bookings → Booking List → Booking Detail → Quotation
├── View Analytics → Analytics Dashboard → Reports
├── Notifications → Notification List → Related Item
├── Profile → Edit Profile → Settings
└── Support → FAQ / Contact Form
```

## 🎨 UI Patterns

### Card Design
- Rounded corners (12dp)
- Elevation (4dp)
- Dark background (#2C2C2C)
- Consistent padding (16dp)

### Text Hierarchy
- Headlines: 24-34sp, Bold
- Titles: 18-26sp, Bold
- Body: 14-16sp, Regular
- Captions: 10-12sp, Regular

### Status Indicators
- Color-coded badges
- Icon + text combination
- Alpha transparency for background

### Empty States
- Friendly illustration
- Short message
- Call-to-action button

## 🚦 Next Steps

To complete the implementation:

1. ✅ Data models created
2. ✅ Configuration system setup
3. ✅ Theme system implemented
4. ✅ Dashboard overview completed
5. ⏳ Implement remaining screens:
   - Event Management screens
   - Booking Request screens
   - Team Management screens
   - Payment screens
   - Calendar view
   - Analytics screens
   - Communication screens
   - Marketing tools
   - Reviews screens
   - Profile screens
   - Notification center
   - Support screens

6. ⏳ Add ViewModels and state management
7. ⏳ Integrate with backend API
8. ⏳ Add navigation graph
9. ⏳ Implement data persistence (Room)
10. ⏳ Add unit tests

## 📞 Support

For questions or issues:
- Email: support@eventura.com (configured in credentials.json)
- Documentation: See inline code comments
- Updates: Check ImageConfig.kt and AppConfig.kt for URLs

## 📝 Code Quality

### Conventions Used
- Clear naming (descriptive function/variable names)
- Modular structure (separated by feature)
- Commented code (explaining major sections)
- Type-safe (using sealed classes and enums)
- Null-safe (using nullable types appropriately)

### Maintainability
- Centralized configuration (ImageConfig, AppConfig)
- Reusable components (StatCard, StatusBadge, etc.)
- Consistent theming (OrganizerColors, OrganizerDimensions)
- Clear separation of concerns (UI, data, config)

---

**Version**: 0.1.0  
**Last Updated**: December 2024  
**Author**: Eventura Development Team
