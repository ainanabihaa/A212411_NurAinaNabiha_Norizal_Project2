package com.example.a212411_nurainanabiha_norizal_Project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import com.example.a212411_nurainanabiha_norizal_Project2.R

// ============================================================
// FONT FAMILIES
// ============================================================

val Actor = FontFamily(
    Font(R.font.actor_regular)
)

val SupermercadoOne = FontFamily(
    Font(R.font.supermercadoone_regular)
)

val Merriweather = FontFamily(
    Font(R.font.merriweather_36pt_regular)
)

val Inter = FontFamily(
    Font(R.font.inter_24pt_regular)
)

// ============================================================
// SHARED TEXT STYLE FACTORY
// ============================================================

private fun stayMateTextStyle(
    size: Int,
    height: Int,
    weight: FontWeight = FontWeight.Normal
): TextStyle {

    return TextStyle(
        fontFamily = Inter,
        fontSize = size.sp,
        lineHeight = height.sp,
        fontWeight = weight,
        letterSpacing = 0.sp
    )
}

// ============================================================
// MATERIAL 3 TYPOGRAPHY
// ============================================================

val AppTypography = Typography(

    // DISPLAY

    displayLarge = stayMateTextStyle(
        size = 32,
        height = 38,
        weight = FontWeight.Bold
    ),

    displayMedium = stayMateTextStyle(
        size = 28,
        height = 34,
        weight = FontWeight.Bold
    ),

    displaySmall = stayMateTextStyle(
        size = 26,
        height = 32,
        weight = FontWeight.Bold
    ),

    // HEADINGS

    headlineLarge = stayMateTextStyle(
        size = 24,
        height = 30,
        weight = FontWeight.Bold
    ),

    headlineMedium = stayMateTextStyle(
        size = 22,
        height = 27,
        weight = FontWeight.Bold
    ),

    headlineSmall = stayMateTextStyle(
        size = 19,
        height = 24,
        weight = FontWeight.Bold
    ),

    // TITLES

    titleLarge = stayMateTextStyle(
        size = 19,
        height = 24,
        weight = FontWeight.Bold
    ),

    titleMedium = stayMateTextStyle(
        size = 17,
        height = 21,
        weight = FontWeight.Bold
    ),

    titleSmall = stayMateTextStyle(
        size = 16,
        height = 20,
        weight = FontWeight.SemiBold
    ),

    // BODY TEXT

    bodyLarge = stayMateTextStyle(
        size = 16,
        height = 21
    ),

    bodyMedium = stayMateTextStyle(
        size = 15,
        height = 19
    ),

    bodySmall = stayMateTextStyle(
        size = 14,
        height = 18
    ),

    // LABELS AND BUTTONS

    labelLarge = stayMateTextStyle(
        size = 15,
        height = 19,
        weight = FontWeight.SemiBold
    ),

    labelMedium = stayMateTextStyle(
        size = 14,
        height = 18,
        weight = FontWeight.Medium
    ),

    labelSmall = stayMateTextStyle(
        size = 13,
        height = 16,
        weight = FontWeight.SemiBold
    )
)

// ============================================================
// SEMANTIC STAYMATE TYPOGRAPHY
// ============================================================

object StayMateTypography {

    // SCREEN HEADINGS

    val ScreenTitle = stayMateTextStyle(
        size = 24,
        height = 30,
        weight = FontWeight.Bold
    )

    val RentalTitle = stayMateTextStyle(
        size = 22,
        height = 27,
        weight = FontWeight.Bold
    )

    val SectionTitle = stayMateTextStyle(
        size = 19,
        height = 24,
        weight = FontWeight.Bold
    )

    val CardTitle = stayMateTextStyle(
        size = 17,
        height = 20,
        weight = FontWeight.Bold
    )

    val SmallTitle = stayMateTextStyle(
        size = 16,
        height = 20,
        weight = FontWeight.SemiBold
    )

    // BODY TEXT

    val Body = stayMateTextStyle(
        size = 15,
        height = 19
    )

    val BodyMedium = stayMateTextStyle(
        size = 15,
        height = 19,
        weight = FontWeight.Medium
    )

    val BodySemiBold = stayMateTextStyle(
        size = 15,
        height = 19,
        weight = FontWeight.SemiBold
    )

    val Supporting = stayMateTextStyle(
        size = 14,
        height = 18
    )

    val SupportingSemiBold = stayMateTextStyle(
        size = 14,
        height = 18,
        weight = FontWeight.SemiBold
    )

    // LOCATION INFORMATION

    val Distance = stayMateTextStyle(
        size = 15,
        height = 18,
        weight = FontWeight.Medium
    )

    val UserDistance = stayMateTextStyle(
        size = 15,
        height = 18,
        weight = FontWeight.SemiBold
    )

    // PRICES

    val RentalPrice = stayMateTextStyle(
        size = 24,
        height = 28,
        weight = FontWeight.Bold
    )

    val CardPrice = stayMateTextStyle(
        size = 22,
        height = 26,
        weight = FontWeight.Bold
    )

    val PriceSuffix = stayMateTextStyle(
        size = 14,
        height = 17
    )

    // STATUS

    val StatusTitle = stayMateTextStyle(
        size = 21,
        height = 25,
        weight = FontWeight.Bold
    )

    val Badge = stayMateTextStyle(
        size = 13,
        height = 16,
        weight = FontWeight.SemiBold
    )

    // BUTTONS

    val Button = stayMateTextStyle(
        size = 15,
        height = 19,
        weight = FontWeight.SemiBold
    )

    val CompactButton = stayMateTextStyle(
        size = 14,
        height = 18,
        weight = FontWeight.SemiBold
    )

    // EMPTY STATES

    val EmptyStateTitle = stayMateTextStyle(
        size = 19,
        height = 24,
        weight = FontWeight.Bold
    )

    val EmptyStateDescription = stayMateTextStyle(
        size = 15,
        height = 20
    )

    // BRANDING

    val Brand = TextStyle(
        fontFamily = Inter,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    )

    val Welcome = TextStyle(
        fontFamily = Actor,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 2.sp
    )

    val Username = TextStyle(
        fontFamily = FontFamily.Cursive,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 2.sp
    )
}

// ============================================================
// EXISTING SHARED TEXT STYLES
// Retained for backward compatibility.
// ============================================================

// NORMAL WEIGHT

val StayMateText11 = stayMateTextStyle(11, 14)

val StayMateText12 = stayMateTextStyle(12, 15)

val StayMateText13 = stayMateTextStyle(13, 16)

val StayMateText14 = stayMateTextStyle(14, 18)

val StayMateText15 = stayMateTextStyle(15, 19)

val StayMateText18 = stayMateTextStyle(18, 23)

// MEDIUM WEIGHT

val StayMateMedium13 = stayMateTextStyle(
    13, 16, FontWeight.Medium
)

val StayMateMedium14 = stayMateTextStyle(
    14, 18, FontWeight.Medium
)

val StayMateMedium15 = stayMateTextStyle(
    15, 19, FontWeight.Medium
)

// SEMIBOLD WEIGHT

val StayMateSemiBold11 = stayMateTextStyle(
    11, 14, FontWeight.SemiBold
)

val StayMateSemiBold12 = stayMateTextStyle(
    12, 15, FontWeight.SemiBold
)

val StayMateSemiBold13 = stayMateTextStyle(
    13, 16, FontWeight.SemiBold
)

val StayMateSemiBold14 = stayMateTextStyle(
    14, 18, FontWeight.SemiBold
)

val StayMateSemiBold15 = stayMateTextStyle(
    15, 19, FontWeight.SemiBold
)

val StayMateSemiBold16 = stayMateTextStyle(
    16, 20, FontWeight.SemiBold
)

val StayMateSemiBold18 = stayMateTextStyle(
    18, 23, FontWeight.SemiBold
)

// BOLD WEIGHT

val StayMateBold16 = stayMateTextStyle(
    16, 20, FontWeight.Bold
)

val StayMateBold17 = stayMateTextStyle(
    17, 21, FontWeight.Bold
)

val StayMateBold18 = stayMateTextStyle(
    18, 23, FontWeight.Bold
)

val StayMateBold19 = stayMateTextStyle(
    19, 24, FontWeight.Bold
)

val StayMateBold20 = stayMateTextStyle(
    20, 25, FontWeight.Bold
)

val StayMateBold21 = stayMateTextStyle(
    21, 26, FontWeight.Bold
)

val StayMateBold22 = stayMateTextStyle(
    22, 27, FontWeight.Bold
)

val StayMateBold24 = stayMateTextStyle(
    24, 30, FontWeight.Bold
)

val StayMateBold30 = stayMateTextStyle(
    30, 36, FontWeight.Bold
)

// EXTRABOLD WEIGHT

val StayMateExtraBold22 = stayMateTextStyle(
    22, 27, FontWeight.ExtraBold
)

// RENTAL DETAILS HEADING

val StayMateRentalHeading = stayMateTextStyle(
    24, 30, FontWeight.Bold
)

// ============================================================
// EXISTING TYPOGRAPHY EXTENSIONS
// ============================================================

fun TextStyle.stayMateSemiBold(): TextStyle =
    copy(
        fontWeight = FontWeight.SemiBold
    )

fun TextStyle.stayMateBold(): TextStyle =
    copy(
        fontWeight = FontWeight.Bold
    )

fun TextStyle.stayMateWelcomeSpacing(): TextStyle =
    copy(
        letterSpacing = 2.sp
    )

fun TextStyle.stayMateUsernameStyle(): TextStyle =
    copy(
        letterSpacing = 2.sp,
        fontFamily = FontFamily.Cursive
    )