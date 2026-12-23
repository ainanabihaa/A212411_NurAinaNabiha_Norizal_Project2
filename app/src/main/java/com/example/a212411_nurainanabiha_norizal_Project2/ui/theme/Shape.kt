package com.example.a212411_nurainanabiha_norizal_Project2.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ============================================================
// MATERIAL 3 SHAPES
// ============================================================

val AppShapes = Shapes(

    extraSmall = RoundedCornerShape(4.dp),

    small = RoundedCornerShape(6.dp),

    medium = RoundedCornerShape(10.dp),

    large = RoundedCornerShape(14.dp),

    extraLarge = RoundedCornerShape(20.dp)
)

// ============================================================
// SHARED STAYMATE COMPONENT SHAPES
// ============================================================

object StayMateShapes {

    val RentalCard = RoundedCornerShape(14.dp)

    val Card = RoundedCornerShape(12.dp)

    val SmallCard = RoundedCornerShape(10.dp)

    val Button = RoundedCornerShape(10.dp)

    val TextField = RoundedCornerShape(10.dp)

    val Badge = RoundedCornerShape(6.dp)

    val Image = RoundedCornerShape(14.dp)

    val Dialog = RoundedCornerShape(20.dp)

    val MessageBubble = RoundedCornerShape(14.dp)

    val ProgressBar = RoundedCornerShape(50)

    val Circle = CircleShape
}