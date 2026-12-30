package com.eventura.app.config

/**
 * Centralized configuration for all image URLs used in the Organizer Dashboard
 * 
 * IMPORTANT: All image URLs are stored here for easy modification.
 * You can replace these with actual URLs from your image hosting service
 * (e.g., AWS S3, Firebase Storage, Cloudinary, or free services like Unsplash/Pexels)
 * 
 * Usage:
 * - Update URLs in this file to change images throughout the app
 * - Use placeholder URLs during development
 * - Replace with production URLs before release
 */
object ImageConfig {
    
    // ==================== DASHBOARD IMAGES ====================
    
    /**
     * Main dashboard banner/hero image
     * Suggested: Elegant event hall, lights, or classy venue
     */
    const val DASHBOARD_BANNER = "https://images.unsplash.com/photo-1519167758481-83f29da8c561?w=1200"
    
    /**
     * Empty state when no data is available
     */
    const val EMPTY_STATE_NO_EVENTS = "https://images.unsplash.com/photo-1534536281715-e28d76689b4d?w=800"
    const val EMPTY_STATE_NO_BOOKINGS = "https://images.unsplash.com/photo-1484480974693-6ca0a78fb36b?w=800"
    const val EMPTY_STATE_NO_REVIEWS = "https://images.unsplash.com/photo-1552664730-d307ca884978?w=800"
    const val EMPTY_STATE_NO_PAYMENTS = "https://images.unsplash.com/photo-1554224155-6726b3ff858f?w=800"
    
    // ==================== EVENT TYPE IMAGES ====================
    
    /**
     * Event category thumbnails and headers
     */
    object EventImages {
        const val WEDDING = "https://images.unsplash.com/photo-1519741497674-611481863552?w=800"
        const val WEDDING_HEADER = "https://images.unsplash.com/photo-1606800052052-a08af7148866?w=1200"
        
        const val BIRTHDAY = "https://images.unsplash.com/photo-1530103862676-de8c9debad1d?w=800"
        const val BIRTHDAY_HEADER = "https://images.unsplash.com/photo-1464347744102-11db6282f854?w=1200"
        
        const val CORPORATE = "https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=800"
        const val CORPORATE_HEADER = "https://images.unsplash.com/photo-1505373877841-8d25f7d46678?w=1200"
        
        const val CONFERENCE = "https://images.unsplash.com/photo-1475721027785-f74eccf877e2?w=800"
        const val CONFERENCE_HEADER = "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04?w=1200"
        
        const val EXHIBITION = "https://images.unsplash.com/photo-1560439514-4e9645039924?w=800"
        const val EXHIBITION_HEADER = "https://images.unsplash.com/photo-1558403194-611308249627?w=1200"
        
        const val CONCERT = "https://images.unsplash.com/photo-1514320291840-2e0a9bf2a9ae?w=800"
        const val CONCERT_HEADER = "https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3?w=1200"
        
        const val PARTY = "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?w=800"
        const val PARTY_HEADER = "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=1200"
        
        const val FESTIVAL = "https://images.unsplash.com/photo-1533174072545-7a4b6ad7a6c3?w=800"
        const val FESTIVAL_HEADER = "https://images.unsplash.com/photo-1501281668745-f7f57925c3b4?w=1200"
        
        const val CHARITY = "https://images.unsplash.com/photo-1469571486292-0ba58a3f068b?w=800"
        const val CHARITY_HEADER = "https://images.unsplash.com/photo-1488521787991-ed7bbaae773c?w=1200"
        
        const val OTHER = "https://images.unsplash.com/photo-1511578314322-379afb476865?w=800"
        const val OTHER_HEADER = "https://images.unsplash.com/photo-1511795409834-ef04bbd61622?w=1200"
    }
    
    // ==================== SERVICE/VENDOR IMAGES ====================
    
    /**
     * Service type images for vendors and bookings
     */
    object ServiceImages {
        const val PHOTOGRAPHY = "https://images.unsplash.com/photo-1542038784456-1ea8e935640e?w=800"
        const val VIDEOGRAPHY = "https://images.unsplash.com/photo-1492619375914-88005aa9e8fb?w=800"
        const val CATERING = "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800"
        const val DECORATION = "https://images.unsplash.com/photo-1478146896981-b80fe463b330?w=800"
        const val DJ_MUSIC = "https://images.unsplash.com/photo-1571330735066-03aaa9429d89?w=800"
        const val VENUE = "https://images.unsplash.com/photo-1519167758481-83f29da8c561?w=800"
        const val LIGHTING = "https://images.unsplash.com/photo-1518893063132-36e46dbe2428?w=800"
        const val ENTERTAINMENT = "https://images.unsplash.com/photo-1516450360452-9312f5e86fc7?w=800"
        const val TRANSPORTATION = "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2?w=800"
        const val SECURITY = "https://images.unsplash.com/photo-1504439468489-c8920d796a29?w=800"
        const val OTHER = "https://images.unsplash.com/photo-1556761175-4b46a572b786?w=800"
    }
    
    // ==================== UI BACKGROUNDS ====================
    
    /**
     * Background images for various sections
     */
    object Backgrounds {
        const val ANALYTICS_SECTION = "https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=1200"
        const val PAYMENTS_SECTION = "https://images.unsplash.com/photo-1554224155-8d04cb21cd6c?w=1200"
        const val CALENDAR_SECTION = "https://images.unsplash.com/photo-1506784983877-45594efa4cbe?w=1200"
        const val PROFILE_COVER = "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=1200"
    }
    
    // ==================== TEAM/VENDOR PROFILES ====================
    
    /**
     * Default profile images for team members/vendors
     */
    object ProfileDefaults {
        const val MALE_AVATAR = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=400"
        const val FEMALE_AVATAR = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=400"
        const val BUSINESS_LOGO = "https://images.unsplash.com/photo-1599305445671-ac291c95aaa9?w=400"
        const val TEAM_DEFAULT = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?w=400"
    }
    
    // ==================== ICONS & ILLUSTRATIONS ====================
    
    /**
     * Custom illustrations and icons
     */
    object Illustrations {
        const val SUCCESS = "https://images.unsplash.com/photo-1621274403997-37aac5a9ae93?w=600"
        const val ERROR = "https://images.unsplash.com/photo-1584438784894-089d6a62b8fa?w=600"
        const val LOADING = "https://images.unsplash.com/photo-1618004652321-13a63e576b80?w=600"
        const val NO_CONNECTION = "https://images.unsplash.com/photo-1615843868515-0a5e1c6f7f15?w=600"
    }
    
    // ==================== MARKETING & PROMOTIONAL ====================
    
    /**
     * Marketing content placeholders
     */
    object Marketing {
        const val PROMOTIONAL_BANNER = "https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=1200"
        const val DISCOUNT_OFFER = "https://images.unsplash.com/photo-1607083206968-13611e3d76db?w=800"
        const val SOCIAL_MEDIA_POST = "https://images.unsplash.com/photo-1611162617474-5b21e879e113?w=800"
    }
    
    // ==================== HELPER FUNCTIONS ====================
    
    /**
     * Get event thumbnail URL based on event category
     */
    fun getEventThumbnail(eventCategory: String): String {
        return when (eventCategory.uppercase()) {
            "WEDDING" -> EventImages.WEDDING
            "BIRTHDAY" -> EventImages.BIRTHDAY
            "CORPORATE" -> EventImages.CORPORATE
            "CONFERENCE" -> EventImages.CONFERENCE
            "EXHIBITION" -> EventImages.EXHIBITION
            "CONCERT" -> EventImages.CONCERT
            "PARTY" -> EventImages.PARTY
            "FESTIVAL" -> EventImages.FESTIVAL
            "CHARITY" -> EventImages.CHARITY
            else -> EventImages.OTHER
        }
    }
    
    /**
     * Get event header URL based on event category
     */
    fun getEventHeader(eventCategory: String): String {
        return when (eventCategory.uppercase()) {
            "WEDDING" -> EventImages.WEDDING_HEADER
            "BIRTHDAY" -> EventImages.BIRTHDAY_HEADER
            "CORPORATE" -> EventImages.CORPORATE_HEADER
            "CONFERENCE" -> EventImages.CONFERENCE_HEADER
            "EXHIBITION" -> EventImages.EXHIBITION_HEADER
            "CONCERT" -> EventImages.CONCERT_HEADER
            "PARTY" -> EventImages.PARTY_HEADER
            "FESTIVAL" -> EventImages.FESTIVAL_HEADER
            "CHARITY" -> EventImages.CHARITY_HEADER
            else -> EventImages.OTHER_HEADER
        }
    }
    
    /**
     * Get service image URL based on service type
     */
    fun getServiceImage(serviceType: String): String {
        return when (serviceType.uppercase()) {
            "PHOTOGRAPHY" -> ServiceImages.PHOTOGRAPHY
            "VIDEOGRAPHY" -> ServiceImages.VIDEOGRAPHY
            "CATERING" -> ServiceImages.CATERING
            "DECORATION" -> ServiceImages.DECORATION
            "DJ_MUSIC" -> ServiceImages.DJ_MUSIC
            "VENUE" -> ServiceImages.VENUE
            "LIGHTING" -> ServiceImages.LIGHTING
            "ENTERTAINMENT" -> ServiceImages.ENTERTAINMENT
            "TRANSPORTATION" -> ServiceImages.TRANSPORTATION
            "SECURITY" -> ServiceImages.SECURITY
            else -> ServiceImages.OTHER
        }
    }
}
