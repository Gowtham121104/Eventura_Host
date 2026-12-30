package com.eventura.app.ui.theme.organizer

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Dimension constants for Organizer Dashboard UI
 * Maintains consistent spacing throughout the application
 */
object OrganizerDimensions {
    
    // ==================== SPACING ====================
    
    val SpaceExtraSmall = 4.dp
    val SpaceSmall = 8.dp
    val SpaceMedium = 16.dp
    val SpaceLarge = 24.dp
    val SpaceExtraLarge = 32.dp
    val SpaceHuge = 48.dp
    
    // ==================== PADDING ====================
    
    val PaddingExtraSmall = 4.dp
    val PaddingSmall = 8.dp
    val PaddingMedium = 16.dp
    val PaddingLarge = 24.dp
    val PaddingExtraLarge = 32.dp
    
    val CardPadding = 16.dp
    val ScreenPadding = 16.dp
    val SectionPadding = 24.dp
    
    // ==================== CARD & CONTAINER SIZES ====================
    
    val CardCornerRadius = 12.dp
    val CardElevation = 4.dp
    val CardElevationHover = 8.dp
    
    val ButtonCornerRadius = 8.dp
    val ChipCornerRadius = 16.dp
    val InputCornerRadius = 8.dp
    
    // ==================== ICON SIZES ====================
    
    val IconSizeSmall = 16.dp
    val IconSizeMedium = 24.dp
    val IconSizeLarge = 32.dp
    val IconSizeExtraLarge = 48.dp
    
    // ==================== IMAGE SIZES ====================
    
    val ThumbnailSize = 80.dp
    val AvatarSizeSmall = 32.dp
    val AvatarSizeMedium = 48.dp
    val AvatarSizeLarge = 64.dp
    val AvatarSizeExtraLarge = 96.dp
    
    val EventCardHeight = 200.dp
    val EventHeaderHeight = 250.dp
    val DashboardBannerHeight = 200.dp
    
    // ==================== BUTTON SIZES ====================
    
    val ButtonHeightSmall = 36.dp
    val ButtonHeightMedium = 48.dp
    val ButtonHeightLarge = 56.dp
    
    val ButtonMinWidth = 100.dp
    
    // ==================== DIVIDER ====================
    
    val DividerThickness = 1.dp
    val DividerThicknessBold = 2.dp
    
    // ==================== LIST ITEM SIZES ====================
    
    val ListItemHeight = 72.dp
    val ListItemHeightSmall = 56.dp
    val ListItemHeightLarge = 88.dp
    
    // ==================== CHART DIMENSIONS ====================
    
    val ChartHeight = 250.dp
    val ChartHeightSmall = 180.dp
    val ChartHeightLarge = 300.dp
    
    // ==================== MODAL & DIALOG ====================
    
    val DialogWidth = 400.dp
    val BottomSheetPeekHeight = 80.dp
    
    // ==================== APP BAR ====================
    
    val TopAppBarHeight = 56.dp
    val BottomNavBarHeight = 64.dp
}

/**
 * Typography dimensions
 */
object OrganizerTypography {
    
    // ==================== FONT SIZES ====================
    
    val TextSizeExtraSmall = 10.sp
    val TextSizeSmall = 12.sp
    val TextSizeMedium = 14.sp
    val TextSizeNormal = 16.sp
    val TextSizeLarge = 18.sp
    val TextSizeExtraLarge = 20.sp
    
    val TitleSmall = 18.sp
    val TitleMedium = 22.sp
    val TitleLarge = 26.sp
    val TitleExtraLarge = 32.sp
    
    val HeadlineSmall = 24.sp
    val HeadlineMedium = 28.sp
    val HeadlineLarge = 34.sp
    
    // ==================== LINE HEIGHTS ====================
    
    val LineHeightSmall = 16.sp
    val LineHeightMedium = 20.sp
    val LineHeightNormal = 24.sp
    val LineHeightLarge = 28.sp
}

/**
 * Animation constants
 */
object OrganizerAnimation {
    const val DurationFast = 150
    const val DurationNormal = 300
    const val DurationSlow = 500
    
    const val DelayShort = 50
    const val DelayMedium = 100
    const val DelayLong = 200
}

/**
 * Alpha/Opacity values
 */
object OrganizerAlpha {
    const val Disabled = 0.38f
    const val Medium = 0.54f
    const val High = 0.87f
    const val Full = 1.0f
    
    const val Overlay = 0.5f
    const val Shadow = 0.2f
}
