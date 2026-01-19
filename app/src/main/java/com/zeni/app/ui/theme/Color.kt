package com.zeni.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val PurpleStart = Color(0xFF7B2CBF)
val PurpleEnd = Color(0xFFA66AF9)
val Pink80 = Color(0xFFEFB8C8) // Added missing color

val ZeniPurplePrimary = PurpleStart
val ZeniBackground = Color(0xFF121212)
val ZeniSurface = Color(0xFF1E1E1E)
val ZeniCardSurface = Color(0xFF2C2C2C)
val ZeniWhite = Color(0xFFFFFFFF)
val ZeniGrey = Color(0xFFAAAAAA)

val ZeniPrimaryGradient = Brush.verticalGradient(
    colors = listOf(PurpleStart, PurpleEnd)
)
val ZeniPrimaryHorizontalGradient = Brush.horizontalGradient(
    colors = listOf(PurpleStart, PurpleEnd)
)
