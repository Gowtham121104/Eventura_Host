package com.eventura.app.ui.preview

import com.eventura.app.data.models.client.BookingStatus
import com.eventura.app.data.models.client.CompletedEvent
import com.eventura.app.data.models.client.EventOption
import com.eventura.app.data.models.client.EventPackage
import com.eventura.app.data.models.client.EventType
import com.eventura.app.data.models.client.OptionType
import com.eventura.app.data.models.client.PackageInclusion
import com.eventura.app.data.models.client.RecentBooking
import com.eventura.app.data.models.client.Service
import com.eventura.app.data.models.client.ServiceVendor
import com.eventura.app.data.models.client.UpcomingEvent
import com.eventura.app.data.models.client.UserProfile
import com.eventura.app.data.models.client.VendorReview
import com.eventura.app.data.models.organizer.EventCategory
import com.eventura.app.data.models.organizer.VendorCategory
import java.util.Date

class SampleDashboardData {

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
}