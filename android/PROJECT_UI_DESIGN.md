# Enhanced Client Dashboard UI Design

## Overall Navigation Structure

The client dashboard will have 3 main bottom navigation tabs:
1. Home
2. Packages
3. Profile

Each tab will contain multiple sections as detailed below.

## HOME TAB - Sections & Behavior

### 1. BOOK EVENTS SECTION

#### UI Layout:
- Horizontal scrollable row of event type cards
- Each card contains:
  - Representative image (PNG)
  - Event type title
  - Short description
  - "Book Now" or "Customize & Book" CTA button

#### Event Types:
1. Wedding (Manual booking)
2. Birthday (Manual booking)
3. Corporate Events (Manual booking)
4. DJ Night (Pre-planned booking)

#### Navigation Flow:
- Manual Events (Wedding/Birthday/Corporate):
  Detailed Booking Screen → Venue Selection → Service Selection → Date/Time Selection → Confirmation
- Pre-planned Event (DJ Night):
  Event Details Screen → Confirm Booking → Success Screen

### 2. SERVICES SECTION

#### UI Layout:
- Grid layout (3 columns) of service icons with labels
- Tapping a service navigates to Service Detail Screen

#### Service Detail Screen:
- Service description
- List of vendors in card format:
  - Vendor name
  - Short description
  - Rating and review count
  - Starting price
  - Preview image
- Previous events media gallery (horizontal scroll)
- "BOOK" button leading to booking flow

### 3. RECOMMENDED PACKAGES SECTION

#### UI Layout:
- Section title with "View All" option
- Horizontal scrollable row of package cards
- Each card contains:
  - Package name
  - Detailed description
  - Price
  - User rating
  - "View Details" CTA

#### Package Detail Screen:
- Full package description
- Detailed inclusions list
- Vendor highlights
- User reviews and ratings
- "Book This Package" button

### 4. RECENT BOOKINGS SECTION

#### UI Layout:
- Vertical list of booking cards
- Each card contains:
  - Event type and name
  - Date and time
  - Venue
  - Status indicator
  - "Review" button (for completed events)

#### Review Flow:
- Modal dialog overlay
- Star rating selector
- Text review input
- Submit button

## PACKAGES TAB - Packages Navigation

### 1. EVENT-TYPE FILTERS

#### UI Layout:
- Horizontal scrollable chips for event types
- Selected filter highlighted

### 2. PACKAGE LISTING

#### UI Layout:
- Vertical grid/list of packages (4-6 per event type)
- Each package card contains:
  - Package name
  - Short description
  - Key inclusions list
  - Price
  - Rating and review count
  - "View Details" and "Book Event" buttons

### 3. PACKAGE DETAILS

#### UI Layout:
- Hero image section
- Package name and description
- Detailed inclusions with customization options
- Reviews section
- "Book Event" CTA button

## PROFILE TAB - User & Theme

### 1. USER DETAILS

#### UI Layout:
- Profile header with avatar
- User name and membership info
- Contact details (email, phone)
- "Edit Profile" button

### 2. UPCOMING EVENTS

#### UI Layout:
- Section with list of upcoming events
- Each event shows:
  - Name and type
  - Date and time
  - Venue
  - Status
  - "View Details" action

### 3. COMPLETED EVENTS

#### UI Layout:
- Section with list of completed events
- Each event shows:
  - Name and type
  - Date
  - Venue
  - "Review" button (if not reviewed)

### 4. THEME CHANGING

#### UI Layout:
- Theme selection section
- Toggle for Dark/Light mode
- Accent color options (if implemented)
- Settings saved to user preferences

## COMPONENT SPECIFICATIONS

### Event Type Card
```
+--------------------------------------------------+
| [          Image (4:3 aspect ratio)            ] |
|                                                  |
| Wedding                                          |
| Plan your dream wedding with our              | 
| comprehensive services                           |
|                                                  |
| [ Customize & Book ]                             |
+--------------------------------------------------+
```

### Service Item (Grid)
```
+-------------------+
|     [ Icon ]      |
|                   |
| Photography       |
+-------------------+
```

### Vendor Card
```
+--------------------------------------------------+
| [ Image ] Vendor Name                       ★ 4.7 |
| Professional wedding photographer with 5+ years  |
| experience                                       |
| Starting from ₹15,000                            |
|                                                  |
| [ Contact ] [ Book ]                             |
+--------------------------------------------------+
```

### Package Card
```
+--------------------------------------------------+
| [          Image (4:3 aspect ratio)            ] |
|                                                  |
| Classic Gold Wedding Package                     |
| All-inclusive wedding planning package           |
| ★★★★☆ (128)                                      |
|                                                  |
| Includes:                                        |
| • Venue Booking                                  |
| • Photography                                    |
| • Decoration                                     |
|                                                  |
| ₹85,000                                          |
|                                                  |
| [ View Details ] [ Book Event ]                  |
+--------------------------------------------------+
```

### Booking Card
```
+--------------------------------------------------+
| Wedding Reception                          UPCOMING |
| 15 Dec 2025, 7:00 PM                             |
| Grand Ballroom, Marriott Hotel                   |
| Package: Royal Platinum                          |
|                                                  |
| [ View Details ]                                 |
+--------------------------------------------------+
```

## COLOR SCHEME AND VISUAL DESIGN

### Primary Colors:
- Primary: #6200EE (Deep Purple)
- Secondary: #03DAC6 (Teal)
- Background: #FFFFFF (Light) / #121212 (Dark)
- Surface: #FFFFFF (Light) / #1E1E1E (Dark)
- Error: #B00020 (Red)

### Typography:
- Headlines: Roboto Bold, 24sp
- Titles: Roboto Medium, 20sp
- Body: Roboto Regular, 16sp
- Captions: Roboto Regular, 14sp

### Spacing:
- Default padding: 16dp
- Card spacing: 12dp
- Section spacing: 24dp

## RESPONSIVE CONSIDERATIONS

- All layouts designed for mobile-first approach
- Cards and grids adapt to different screen sizes
- Touch targets minimum 48dp x 48dp
- Text sizes adjust for accessibility