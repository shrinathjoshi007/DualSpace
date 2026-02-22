package com.dualspace.app.presentation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Shape definitions for Material 3
val CardShape = RoundedCornerShape(16.dp)
val ButtonShape = RoundedCornerShape(12.dp)
val BadgeShape = RoundedCornerShape(999.dp)

val DualSpaceShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = CardShape,
    large = RoundedCornerShape(24.dp)
)
