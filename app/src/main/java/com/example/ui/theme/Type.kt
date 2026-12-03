package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val SfProFallbackFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

fun buildIosTypography(scale: Float = 1f, boldText: Boolean = false): Typography {
    val bodyWeight = if (boldText) FontWeight.SemiBold else FontWeight.Normal
    val mediumWeight = if (boldText) FontWeight.Bold else FontWeight.Medium
    val semiBoldWeight = if (boldText) FontWeight.ExtraBold else FontWeight.SemiBold

    return Typography(
        displayLarge = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (34f * scale).sp,
            lineHeight = (41f * scale).sp,
            letterSpacing = (-0.4).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = semiBoldWeight,
            fontSize = (22f * scale).sp,
            lineHeight = (28f * scale).sp,
            letterSpacing = (-0.25).sp
        ),
        titleMedium = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = semiBoldWeight,
            fontSize = (17f * scale).sp,
            lineHeight = (22f * scale).sp,
            letterSpacing = (-0.4).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = bodyWeight,
            fontSize = (17f * scale).sp,
            lineHeight = (22f * scale).sp,
            letterSpacing = (-0.35).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = bodyWeight,
            fontSize = (15f * scale).sp,
            lineHeight = (20f * scale).sp,
            letterSpacing = (-0.2).sp
        ),
        bodySmall = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = bodyWeight,
            fontSize = (13f * scale).sp,
            lineHeight = (18f * scale).sp,
            letterSpacing = (-0.08).sp
        ),
        labelLarge = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = mediumWeight,
            fontSize = (16f * scale).sp,
            lineHeight = (21f * scale).sp,
            letterSpacing = (-0.2).sp
        ),
        labelMedium = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = mediumWeight,
            fontSize = (13f * scale).sp,
            lineHeight = (16f * scale).sp,
            letterSpacing = 0.2.sp
        ),
        labelSmall = TextStyle(
            fontFamily = SfProFallbackFamily,
            fontWeight = mediumWeight,
            fontSize = (11f * scale).sp,
            lineHeight = (13f * scale).sp,
            letterSpacing = 0.07.sp
        )
    )
}
