
package com.example.a212411_nurainanabiha_norizal_Project2.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

import com.example.a212411_nurainanabiha_norizal_Project2.R

// =====================================
// FONT FAMILIES
// =====================================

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

// =====================================
// EXISTING MATERIAL 3 TYPOGRAPHY
// =====================================

val AppTypography = Typography(

    displayLarge = TextStyle(
        fontFamily = Merriweather,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp
    ),

    displayMedium = TextStyle(
        fontFamily = Actor,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),

    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),

    labelLarge = TextStyle(
        fontFamily = Merriweather,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),

    labelMedium = TextStyle(
        fontFamily = Actor,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    ),

    labelSmall = TextStyle(
        fontFamily = Actor,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp
    ),

    bodyMedium = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp
    ),

    bodySmall = TextStyle(
        fontFamily = Actor,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),

    headlineSmall = TextStyle(
        fontFamily = Actor,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    ),

    headlineLarge = TextStyle(
        fontFamily = Merriweather,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    ),

    headlineMedium = TextStyle(
        fontFamily = Merriweather,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    )
)

// =====================================
// SHARED STAYMATE TEXT STYLES
// Based on existing screen typography.
// Unspecified font families and weights
// remain unspecified intentionally.
// =====================================

// Text without explicit fontWeight

val StayMateText11 = TextStyle(
    fontSize = 11.sp
)

val StayMateText12 = TextStyle(
    fontSize = 12.sp
)

val StayMateText13 = TextStyle(
    fontSize = 13.sp
)

val StayMateText15 = TextStyle(
    fontSize = 15.sp
)

val StayMateText18 = TextStyle(
    fontSize = 18.sp
)

// Medium weight

val StayMateMedium13 = TextStyle(
    fontSize = 13.sp,
    fontWeight = FontWeight.Medium
)

val StayMateMedium14 = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.Medium
)

// SemiBold weight

val StayMateSemiBold11 = TextStyle(
    fontSize = 11.sp,
    fontWeight = FontWeight.SemiBold
)

val StayMateSemiBold12 = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.SemiBold
)

val StayMateSemiBold14 = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.SemiBold
)

val StayMateSemiBold15 = TextStyle(
    fontSize = 15.sp,
    fontWeight = FontWeight.SemiBold
)

val StayMateSemiBold16 = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.SemiBold
)

val StayMateSemiBold18 = TextStyle(
    fontSize = 18.sp,
    fontWeight = FontWeight.SemiBold
)

// Bold weight

val StayMateBold16 = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold17 = TextStyle(
    fontSize = 17.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold18 = TextStyle(
    fontSize = 18.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold19 = TextStyle(
    fontSize = 19.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold20 = TextStyle(
    fontSize = 20.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold21 = TextStyle(
    fontSize = 21.sp,
    fontWeight = FontWeight.Bold
)

val StayMateBold30 = TextStyle(
    fontSize = 30.sp,
    fontWeight = FontWeight.Bold
)

// ExtraBold weight

val StayMateExtraBold22 = TextStyle(
    fontSize = 22.sp,
    fontWeight = FontWeight.ExtraBold
)

// Rental Details heading:
// 24.sp Bold with a specific line height

val StayMateRentalHeading = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 30.sp
)

// Shared typography overrides
fun TextStyle.stayMateSemiBold(): TextStyle =
    copy(fontWeight = FontWeight.SemiBold)

fun TextStyle.stayMateBold(): TextStyle =
    copy(fontWeight = FontWeight.Bold)

fun TextStyle.stayMateWelcomeSpacing(): TextStyle =
    copy(letterSpacing = 2.sp)

fun TextStyle.stayMateUsernameStyle(): TextStyle =
    copy(
        letterSpacing = 2.sp,
        fontFamily = FontFamily.Cursive
    )
