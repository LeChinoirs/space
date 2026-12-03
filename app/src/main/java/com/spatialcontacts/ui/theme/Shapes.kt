package com.spatialcontacts.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

val Shapes = androidx.compose.material3.Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
    // Custom shapes for liquid glass
    full = RoundedCornerShape(999.dp),
    card = RoundedCornerShape(20.dp),
    sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    node = RoundedCornerShape(999.dp), // circular nodes
)