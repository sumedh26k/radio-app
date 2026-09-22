package com.example.radioapp.ui.theme


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val RadioShapes = Shapes(

    // Small components
    extraSmall = RoundedCornerShape(6.dp),

    // Buttons, small cards
    small = RoundedCornerShape(8.dp),

    // Player / cards
    medium = RoundedCornerShape(12.dp),

    // Large surfaces
    large = RoundedCornerShape(16.dp),

    // Bottom sheets / expanded player
    extraLarge = RoundedCornerShape(24.dp)
)