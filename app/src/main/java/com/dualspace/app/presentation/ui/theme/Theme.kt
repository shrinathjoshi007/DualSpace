package com.dualspace.app.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    secondary = SecondaryAccent,
    background = PrimaryDark,
    surface = CardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = TextPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryAccent,
    secondary = SecondaryAccent,
    background = BackgroundLight,
    surface = CardBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun DualSpaceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val typography = androidx.compose.material3.Typography(
        headlineMedium = androidx.compose.material3.Typography().headlineMedium.copy(
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleLarge = androidx.compose.material3.Typography().titleLarge.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        ),
        titleMedium = androidx.compose.material3.Typography().titleMedium.copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        ),
        bodyLarge = androidx.compose.material3.Typography().bodyLarge.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal
        ),
        bodyMedium = androidx.compose.material3.Typography().bodyMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        ),
        labelLarge = androidx.compose.material3.Typography().labelLarge.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = DualSpaceShapes,
        content = content
    )
}
