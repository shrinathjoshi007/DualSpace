package com.dualspace.app.presentation.ui.theme

import android.graphics.Typeface
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.dualspace.app.R

// Note: For XML layouts, we'll use system fonts (Inter/SF Pro/Poppins equivalent)
// This file is for Compose if needed, but we're using XML

val InterFontFamily = FontFamily.Default // Will use system font in XML

val ScreenTitle = TextStyle(
    fontSize = 22.sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = InterFontFamily
)

val SectionHeader = TextStyle(
    fontSize = 18.sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = InterFontFamily
)

val CardTitle = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = InterFontFamily
)

val BodyText = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    fontFamily = InterFontFamily
)

val MetaText = TextStyle(
    fontSize = 12.sp,
    fontWeight = FontWeight.Medium,
    fontFamily = InterFontFamily
)

val ButtonText = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.SemiBold,
    fontFamily = InterFontFamily
)
