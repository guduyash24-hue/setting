package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AccessibilityVisualSettings(
    val boldText: Boolean = false,
    val textScale: Float = 1.0f,
    val buttonShapes: Boolean = false,
    val reduceTransparency: Boolean = false,
    val increaseContrast: Boolean = false,
    val reduceMotion: Boolean = false,
    val smartInvert: Boolean = false
)

val LocalIosColors = staticCompositionLocalOf {
    iosDarkPalette(increaseContrast = false, reduceTransparency = false)
}

val LocalAccessibilityVisuals = staticCompositionLocalOf {
    AccessibilityVisualSettings()
}

@Composable
fun IosSettingsTheme(
    darkTheme: Boolean = true,
    visuals: AccessibilityVisualSettings = AccessibilityVisualSettings(),
    content: @Composable () -> Unit
) {
    val effectiveDark = if (visuals.smartInvert) !darkTheme else darkTheme
    val palette = if (effectiveDark) {
        iosDarkPalette(
            increaseContrast = visuals.increaseContrast,
            reduceTransparency = visuals.reduceTransparency
        )
    } else {
        iosLightPalette(
            increaseContrast = visuals.increaseContrast,
            reduceTransparency = visuals.reduceTransparency
        )
    }

    val colorScheme = if (effectiveDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.green,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.groupedSurface,
            onSurface = palette.primaryText,
            surfaceVariant = palette.elevatedSurface,
            onSurfaceVariant = palette.secondaryText,
            error = palette.red,
            outline = palette.separator
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.green,
            background = palette.background,
            onBackground = palette.primaryText,
            surface = palette.groupedSurface,
            onSurface = palette.primaryText,
            surfaceVariant = palette.searchBarBackground,
            onSurfaceVariant = palette.secondaryText,
            error = palette.red,
            outline = palette.separator
        )
    }

    val typography = buildIosTypography(
        scale = visuals.textScale,
        boldText = visuals.boldText
    )

    CompositionLocalProvider(
        LocalIosColors provides palette,
        LocalAccessibilityVisuals provides visuals
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
