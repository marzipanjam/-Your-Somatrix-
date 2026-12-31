package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SilkscreenFamily = FontFamily(Font(R.font.silkscreen, FontWeight.Normal))
val SpaceGroteskFamily = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
val JetBrainsMonoFamily = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
val LexendFamily = FontFamily(Font(R.font.lexend, FontWeight.Normal))

fun createSomatrixTypography(dyslexiaFriendly: Boolean): Typography {
    val display = if (dyslexiaFriendly) LexendFamily else SpaceGroteskFamily
    val body = if (dyslexiaFriendly) LexendFamily else SpaceGroteskFamily
    val mono = if (dyslexiaFriendly) LexendFamily else JetBrainsMonoFamily
    val lineBoost = if (dyslexiaFriendly) 1.22f else 1.0f
    val trackBoost = if (dyslexiaFriendly) 0.4f else 0f

    return Typography(
        displaySmall = TextStyle(
            fontFamily = if (dyslexiaFriendly) LexendFamily else SilkscreenFamily,
            fontWeight = FontWeight.Normal,
            fontSize = if (dyslexiaFriendly) 26.sp else 24.sp,
            lineHeight = (30f * lineBoost).sp,
            letterSpacing = (0.5f + trackBoost).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = (28f * lineBoost).sp,
            letterSpacing = (-0.2f + trackBoost).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = (24f * lineBoost).sp,
            letterSpacing = trackBoost.sp
        ),
        titleMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = (22f * lineBoost).sp,
            letterSpacing = (0.1f + trackBoost).sp
        ),
        titleSmall = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = (18f * lineBoost).sp,
            letterSpacing = (0.6f + trackBoost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = (22f * lineBoost).sp,
            letterSpacing = (0.15f + trackBoost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = (19f * lineBoost).sp,
            letterSpacing = (0.15f + trackBoost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = (16f * lineBoost).sp,
            letterSpacing = (0.25f + trackBoost).sp
        ),
        labelLarge = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = (18f * lineBoost).sp,
            letterSpacing = (0.4f + trackBoost).sp
        ),
        labelMedium = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = (15f * lineBoost).sp,
            letterSpacing = (0.6f + trackBoost).sp
        ),
        labelSmall = TextStyle(
            fontFamily = mono,
            fontWeight = FontWeight.Normal,
            fontSize = 10.sp,
            lineHeight = (13f * lineBoost).sp,
            letterSpacing = (0.7f + trackBoost).sp
        )
    )
}
