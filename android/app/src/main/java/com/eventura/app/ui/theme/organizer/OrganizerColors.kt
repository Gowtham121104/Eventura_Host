package com.eventura.app.ui.theme.organizer

import androidx.compose.ui.graphics.Color

/**
 * Color palette for Organizer Dashboard
 * Modern, minimal, and premium theme with deep purple/navy and elegant accents
 */
object OrganizerColors {
    
    // ==================== PRIMARY COLORS ====================
    
    /** Deep purple - primary brand color */
    val Primary = Color(0xFF5E35B1)
    val PrimaryDark = Color(0xFF4527A0)
    val PrimaryLight = Color(0xFF7E57C2)
    val PrimaryVariant = Color(0xFF311B92)
    
    /** Navy blue - secondary color */
    val Secondary = Color(0xFF283593)
    val SecondaryDark = Color(0xFF1A237E)
    val SecondaryLight = Color(0xFF3949AB)
    
    /** Gold accent - premium touch */
    val Accent = Color(0xFFFFB300)
    val AccentLight = Color(0xFFFFCA28)
    val AccentDark = Color(0xFFFFA000)
    
    /** Pastel accent - soft highlights */
    val PastelAccent = Color(0xFFB39DDB)
    val PastelAccentLight = Color(0xFFD1C4E9)
    
    // ==================== BACKGROUND COLORS ====================
    
    /** Dark theme backgrounds */
    val BackgroundDark = Color(0xFF121212)
    val SurfaceDark = Color(0xFF1E1E1E)
    val CardDark = Color(0xFF2C2C2C)
    
    /** Light sections for readability */
    val BackgroundLight = Color(0xFFFAFAFA)
    val SurfaceLight = Color(0xFFFFFFFF)
    val CardLight = Color(0xFFF5F5F5)
    
    // ==================== TEXT COLORS ====================
    
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB0B0B0)
    val TextTertiary = Color(0xFF757575)
    val TextOnLight = Color(0xFF212121)
    val TextOnAccent = Color(0xFF000000)
    
    // ==================== STATUS COLORS ====================
    
    /** Success - green */
    val Success = Color(0xFF4CAF50)
    val SuccessLight = Color(0xFF81C784)
    val SuccessDark = Color(0xFF388E3C)
    
    /** Warning - orange */
    val Warning = Color(0xFFFF9800)
    val WarningLight = Color(0xFFFFB74D)
    val WarningDark = Color(0xFFF57C00)
    
    /** Error - red */
    val Error = Color(0xFFF44336)
    val ErrorLight = Color(0xFFE57373)
    val ErrorDark = Color(0xFFD32F2F)
    
    /** Info - blue */
    val Info = Color(0xFF2196F3)
    val InfoLight = Color(0xFF64B5F6)
    val InfoDark = Color(0xFF1976D2)
    
    // ==================== EVENT STATUS COLORS ====================
    
    val EventUpcoming = Color(0xFF4CAF50)
    val EventOngoing = Color(0xFF2196F3)
    val EventCompleted = Color(0xFF9E9E9E)
    val EventCancelled = Color(0xFFF44336)
    val EventOnHold = Color(0xFFFF9800)
    
    // ==================== BOOKING STATUS COLORS ====================
    
    val BookingNew = Color(0xFF4CAF50)
    val BookingInReview = Color(0xFF2196F3)
    val BookingQuotationSent = Color(0xFFFF9800)
    val BookingApproved = Color(0xFF8BC34A)
    val BookingRejected = Color(0xFFF44336)
    val BookingConverted = Color(0xFF9C27B0)
    
    // ==================== PAYMENT STATUS COLORS ====================
    
    val PaymentPending = Color(0xFFFF9800)
    val PaymentCompleted = Color(0xFF4CAF50)
    val PaymentFailed = Color(0xFFF44336)
    val PaymentRefunded = Color(0xFF9C27B0)
    val PaymentPartial = Color(0xFF2196F3)
    
    // ==================== CHART COLORS ====================
    
    val ChartColor1 = Color(0xFF5E35B1)
    val ChartColor2 = Color(0xFFFFB300)
    val ChartColor3 = Color(0xFF2196F3)
    val ChartColor4 = Color(0xFF4CAF50)
    val ChartColor5 = Color(0xFFFF9800)
    val ChartColor6 = Color(0xFFE91E63)
    
    // ==================== UTILITY COLORS ====================
    
    val Divider = Color(0xFF424242)
    val DividerLight = Color(0xFFE0E0E0)
    val Shadow = Color(0x33000000)
    val Overlay = Color(0x80000000)
    val Shimmer = Color(0xFF424242)
    
    // ==================== GRADIENT COLORS ====================
    
    val GradientStart = Color(0xFF5E35B1)
    val GradientEnd = Color(0xFF283593)
    val GradientAccentStart = Color(0xFFFFB300)
    val GradientAccentEnd = Color(0xFFFFA000)
}
