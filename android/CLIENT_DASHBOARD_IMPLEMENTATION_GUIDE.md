# Client Dashboard Implementation Guide

## Overview

This guide provides implementation-level guidance for the enhanced client dashboard in the Eventura app. The dashboard consists of three main tabs: Home, Packages, and Profile, each with specific sections and functionality.

## Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── assets/
│   │   │   ├── images.json                 # Image metadata
│   │   │   ├── services.json               # Service pricing data
│   │   │   ├── users.json                  # User data
│   │   │   └── vendors.json                # Vendor data
│   │   ├── java/com/eventura/app/
│   │   │   ├── data/
│   │   │   │   ├── models/
│   │   │   │   │   └── client/
│   │   │   │   │       └── ClientDashboardModels.kt  # Client data models
│   │   │   │   └── repository/
│   │   │   ├── ui/
│   │   │   │   ├── client/
│   │   │   │   │   ├── dashboard/
│   │   │   │   │   │   ├── EnhancedClientDashboardScreen.kt  # Main dashboard
│   │   │   │   │   │   └── Components.kt              # Reusable components
│   │   │   │   │   ├── events/
│   │   │   │   │   └── services/
│   │   │   ├── utils/
│   │   │   │   └── ImageManager.kt         # Image handling utility
│   │   │   └── viewmodel/
│   │   │       └── ClientDashboardViewModel.kt  # Dashboard ViewModel
```

## Key Components

### 1. Data Models

Located in `data/models/client/ClientDashboardModels.kt`:
- `EventType` - Represents different event types for booking
- `Service` - Service offerings with associated vendors
- `EventPackage` - Predefined event packages
- `UserProfile` - User profile information
- `RecentBooking` - Recent event bookings
- Supporting enums and data classes

### 2. Image Management

The `ImageManager` utility handles all image loading through JSON metadata:
- Reads `images.json` from assets
- Provides methods to retrieve image metadata by ID, category, etc.
- Supports dynamic image loading in UI components

### 3. UI Components

The main dashboard screen `EnhancedClientDashboardScreen.kt` contains:
- Bottom navigation between Home, Packages, and Profile tabs
- Home tab with sections for event booking, services, packages, and recent bookings
- Packages tab with event-type filtering and package listings
- Profile tab with user details, upcoming/completed events, and theme settings

## Implementation Details

### 1. Home Tab Implementation

#### Book Events Section
- Displays horizontal scrollable list of event types
- Each event card shows:
  - Image from ImageManager
  - Event name and description
  - Custom "Book Now" or "Customize & Book" button based on `isPrePlanned` flag
- Clicking an event navigates to appropriate booking flow

#### Services Section
- Grid layout of service icons
- Each service item shows:
  - Service icon/image
  - Service name
- Clicking a service navigates to service detail screen

#### Recommended Packages Section
- Horizontal scrollable list of featured packages
- Each package card shows:
  - Package image
  - Name and description
  - Price and rating
  - "View Details" button

#### Recent Bookings Section
- Vertical list of recent bookings
- Each booking card shows:
  - Event name and type
  - Date, time, and venue
  - Status indicator
  - "Review" button for completed events

### 2. Packages Tab Implementation

#### Event-Type Filters
- Horizontal scrollable chips for event categories
- Tapping a chip filters displayed packages

#### Package Listings
- Vertical list/grid of packages for selected event type
- Each package shows:
  - Hero image
  - Name and description
  - Detailed inclusions
  - Price and rating
  - "Details" and "Book Event" buttons

### 3. Profile Tab Implementation

#### User Profile Section
- User avatar (loaded via ImageManager)
- Name and membership information
- Contact details
- "Edit Profile" button

#### Theme Settings
- Dark mode toggle
- Accent color selection
- Settings persisted in user preferences

#### Event Lists
- Upcoming events section
- Completed events section with review capability

## Image Handling Implementation

### JSON Structure
The `images.json` file contains metadata for all images:
```json
{
  "id": "unique_identifier",
  "category": "event|service|package|profile|vendor",
  "type": "specific_type",
  "service": "service_category", 
  "fileName": "image_file.png",
  "description": "Image description",
  "tags": ["tag1", "tag2"]
}
```

### Loading Images in UI
```kotlin
// Get image metadata
val imageMetadata = ImageManager.getInstance().getImageMetadataById(imageId)

// In a real implementation, you would load the actual image file
// For now, using placeholder service with seed
val imageUrl = "https://picsum.photos/seed/${imageId}/400/240"
```

## Data Flow

### ViewModel Architecture
The `ClientDashboardViewModel` should:
1. Load data from repositories
2. Expose StateFlow/LiveData for UI consumption
3. Handle user interactions and business logic
4. Manage loading/error states

### Repository Pattern
Repositories should:
1. Fetch data from local assets (JSON files)
2. Cache data for performance
3. Provide methods for data manipulation
4. Handle data transformations

## Navigation Flow

### Home Tab Navigation
```
Home Tab
├── Book Events Section
│   ├── Wedding/Birthday/Corporate Events
│   │   └── Detailed Booking Flow
│   └── DJ Night
│       └── Simple Confirmation Flow
├── Services Section
│   └── Service Detail Screen
├── Recommended Packages Section
│   └── Package Detail Screen
└── Recent Bookings Section
    └── Review Dialog (for completed events)
```

### Packages Tab Navigation
```
Packages Tab
├── Event-Type Filters
└── Package Listings
    └── Package Detail Screen
        └── Booking Flow
```

### Profile Tab Navigation
```
Profile Tab
├── User Profile
├── Theme Settings
├── Upcoming Events
└── Completed Events
    └── Review Dialog
```

## Performance Considerations

1. **Image Loading**: Use Coil library for efficient image loading with caching
2. **Data Loading**: Implement pagination for large datasets
3. **Caching**: Cache frequently accessed data in memory
4. **Lazy Loading**: Use LazyColumn/LazyRow for efficient list rendering
5. **State Management**: Use ViewModel with StateFlow for reactive UI updates

## Testing Strategy

### Unit Tests
- Test data models and business logic
- Test ImageManager functionality
- Test repository data fetching

### UI Tests
- Test navigation between tabs
- Test interaction with UI components
- Test error/loading states

### Integration Tests
- Test data flow from repository to UI
- Test image loading and display
- Test booking flows

## Future Enhancements

1. **Offline Support**: Implement Room database for offline data persistence
2. **Push Notifications**: Add Firebase Cloud Messaging for event reminders
3. **Social Features**: Add ability to share events/packages
4. **Advanced Filtering**: Implement more sophisticated filtering for services/packages
5. **Analytics**: Add user behavior tracking

## Dependencies

Ensure the following dependencies are in `build.gradle.kts`:
```kotlin
dependencies {
    implementation("io.coil-kt:coil-compose:2.4.0")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    implementation("androidx.navigation:navigation-compose:2.7.4")
}
```

## Getting Started

1. Add the new files to your project:
   - `data/models/client/ClientDashboardModels.kt`
   - `utils/ImageManager.kt`
   - `ui/client/dashboard/EnhancedClientDashboardScreen.kt`

2. Update your `MainActivity` to use the new dashboard screen

3. Ensure all required dependencies are added to `build.gradle.kts`

4. Add sample images to your assets folder (or use placeholder services during development)

5. Test each section of the dashboard thoroughly