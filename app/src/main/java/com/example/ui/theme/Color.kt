package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Authentic Apple iOS System Palette
val IosBlueDark = Color(0xFF0A84FF)
val IosBlueLight = Color(0xFF007AFF)
val IosGreenDark = Color(0xFF30D158)
val IosGreenLight = Color(0xFF34C759)
val IosRedDark = Color(0xFFFF453A)
val IosRedLight = Color(0xFFFF3B30)
val IosOrangeDark = Color(0xFFFF9F0A)
val IosOrangeLight = Color(0xFFFF9500)
val IosYellowDark = Color(0xFFFFD60A)
val IosYellowLight = Color(0xFFFFCC00)
val IosIndigoDark = Color(0xFF5E5CE6)
val IosIndigoLight = Color(0xFF5856D6)
val IosPurpleDark = Color(0xFFBF5AF2)
val IosPurpleLight = Color(0xFFAF52DE)
val IosPinkDark = Color(0xFFFF375F)
val IosPinkLight = Color(0xFFFF2D55)
val IosTealDark = Color(0xFF64D2FF)
val IosTealLight = Color(0xFF5AC8FA)
val IosCyanDark = Color(0xFF32ADE6)
val IosGrayIcon = Color(0xFF8E8E93)
val IosDarkGrayIcon = Color(0xFF636366)
val IosMidnightBlue = Color(0xFF1A2A6C)

data class IosColorPalette(
    val isDark: Boolean,
    val background: Color,
    val groupedSurface: Color,
    val elevatedSurface: Color,
    val navBarBackground: Color,
    val searchBarBackground: Color,
    val separator: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val accent: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val switchOffTrack: Color,
    val chevron: Color,
    val rowPressHighlight: Color,
    val modalScrim: Color,
    val alertSurface: Color
)

fun iosDarkPalette(increaseContrast: Boolean, reduceTransparency: Boolean): IosColorPalette =
    IosColorPalette(
        isDark = true,
        background = Color(0xFF000000),
        groupedSurface = if (increaseContrast) Color(0xFF242426) else Color(0xFF1C1C1E),
        elevatedSurface = Color(0xFF2C2C2E),
        navBarBackground = if (reduceTransparency) Color(0xFF121214) else Color(0xE0101012),
        searchBarBackground = Color(0xFF1C1C1E),
        separator = if (increaseContrast) Color(0xFF545458) else Color(0xFF38383A),
        primaryText = Color(0xFFFFFFFF),
        secondaryText = if (increaseContrast) Color(0xFFAEAEB2) else Color(0xFF8E8E93),
        tertiaryText = Color(0xFF636366),
        accent = if (increaseContrast) Color(0xFF409CFF) else IosBlueDark,
        green = IosGreenDark,
        red = IosRedDark,
        orange = IosOrangeDark,
        switchOffTrack = Color(0xFF39393D),
        chevron = if (increaseContrast) Color(0xFF8E8E93) else Color(0xFF5A5A5E),
        rowPressHighlight = Color(0xFF2C2C2E),
        modalScrim = Color(0x99000000),
        alertSurface = Color(0xF2252527)
    )

fun iosLightPalette(increaseContrast: Boolean, reduceTransparency: Boolean): IosColorPalette =
    IosColorPalette(
        isDark = false,
        background = Color(0xFFF2F2F7),
        groupedSurface = Color(0xFFFFFFFF),
        elevatedSurface = Color(0xFFFFFFFF),
        navBarBackground = if (reduceTransparency) Color(0xFFF9F9FB) else Color(0xE6F2F2F7),
        searchBarBackground = Color(0xFFE3E3E8),
        separator = if (increaseContrast) Color(0xFF98989D) else Color(0xFFC6C6C8),
        primaryText = Color(0xFF000000),
        secondaryText = if (increaseContrast) Color(0xFF48484A) else Color(0xFF6C6C70),
        tertiaryText = Color(0xFF8E8E93),
        accent = if (increaseContrast) Color(0xFF0040DD) else IosBlueLight,
        green = IosGreenLight,
        red = IosRedLight,
        orange = IosOrangeLight,
        switchOffTrack = Color(0xFFE9E9EB),
        chevron = if (increaseContrast) Color(0xFF8E8E93) else Color(0xFFC4C4C6),
        rowPressHighlight = Color(0xFFE5E5EA),
        modalScrim = Color(0x66000000),
        alertSurface = Color(0xF5F7F7F7)
    )
