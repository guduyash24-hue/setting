package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.model.WallpaperPreset
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDivider
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosSliderRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosRedDark
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun ControlCentreScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val included = state.controlCentreItems.filter { it.included }
    val more = state.controlCentreItems.filter { !it.included }

    IosNavigationScaffold(
        title = "Control Centre",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Included Controls") {
                included.forEachIndexed { idx, item ->
                    IosRow(
                        title = item.name,
                        leading = {
                            Icon(
                                imageVector = Icons.Rounded.RemoveCircle,
                                contentDescription = "Remove ${item.name}",
                                tint = colors.red,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { viewModel.toggleControlCentreItem(item.id, false) }
                            )
                        },
                        trailing = {
                            Row {
                                if (idx > 0) {
                                    Icon(
                                        Icons.Rounded.ArrowUpward,
                                        "Move Up",
                                        tint = colors.secondaryText,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.moveControlCentreItem(item.id, true) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                if (idx < included.lastIndex) {
                                    Icon(
                                        Icons.Rounded.ArrowDownward,
                                        "Move Down",
                                        tint = colors.secondaryText,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.moveControlCentreItem(item.id, false) }
                                    )
                                }
                            }
                        }
                    )
                    if (idx < included.lastIndex) IosDivider(52.dp)
                }
            }
        }

        item {
            IosInsetGroupedSection(header = "More Controls") {
                more.forEachIndexed { idx, item ->
                    IosRow(
                        title = item.name,
                        leading = {
                            Icon(
                                imageVector = Icons.Rounded.AddCircle,
                                contentDescription = "Add ${item.name}",
                                tint = colors.green,
                                modifier = Modifier
                                    .size(24.dp)
                                    .clickable { viewModel.toggleControlCentreItem(item.id, true) }
                            )
                        },
                        onClick = { viewModel.toggleControlCentreItem(item.id, true) }
                    )
                    if (idx < more.lastIndex) IosDivider(52.dp)
                }
            }
        }
    }
}

@Composable
fun DisplayAndBrightnessScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current

    IosNavigationScaffold(
        title = "Display & Brightness",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Appearance") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AppearancePreviewCard(
                        label = "Light",
                        isDarkPreview = false,
                        selected = !state.darkMode,
                        testTagName = "appearance_light_card",
                        onClick = { viewModel.updateState { it.copy(darkMode = false) } }
                    )
                    AppearancePreviewCard(
                        label = "Dark",
                        isDarkPreview = true,
                        selected = state.darkMode,
                        testTagName = "appearance_dark_card",
                        onClick = { viewModel.updateState { it.copy(darkMode = true) } }
                    )
                }
            }
        }

        item {
            val realDev = state.realDevice
            val canWrite = realDev?.canWriteSystemSettings == true
            IosInsetGroupedSection(
                header = "Brightness",
                footer = if (canWrite) {
                    "Brightness slider directly adjusts your Android screen brightness."
                } else {
                    "Adjusts display brightness immediately inside Settings. Grant Modify System Settings below to control hardware brightness system-wide."
                }
            ) {
                IosSliderRow(
                    value = state.brightness,
                    onValueChange = { v -> viewModel.setRealBrightness(v) },
                    valueRange = 0.08f..1.0f,
                    leadingIcon = Icons.Rounded.BrightnessLow,
                    trailingIcon = Icons.Rounded.BrightnessHigh,
                    testTagName = "display_brightness_slider"
                )
                if (!canWrite) {
                    IosDivider()
                    IosRow(
                        title = "Allow System Brightness & Timeout Control",
                        value = "Allow",
                        titleColor = colors.accent,
                        showChevron = true,
                        testTagName = "display_write_settings_row",
                        onClick = { viewModel.openSystemSettings(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri = true) }
                    )
                }
                IosDivider()
                IosToggleRow(
                    title = "True Tone",
                    checked = state.trueTone,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(trueTone = v) } }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Night Shift",
                    value = if (state.nightShiftScheduled || state.nightShiftManualUntilTomorrow) "On" else "Off",
                    showChevron = true,
                    testTagName = "display_night_shift",
                    onClick = { viewModel.push(SettingsRoute.NightShift) }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Auto-Lock",
                    value = state.autoLock,
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AutoLock) }
                )
                IosDivider()
                IosToggleRow(
                    title = "Raise to Wake",
                    checked = state.raiseToWake,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(raiseToWake = v) } }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Text Size",
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.TextSize) }
                )
                IosDivider()
                IosToggleRow(
                    title = "Bold Text",
                    checked = state.boldText,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(boldText = v) } },
                    testTagName = "display_bold_text_switch"
                )
                IosDivider()
                IosRow(
                    title = "Open Android Display Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun AppearancePreviewCard(
    label: String,
    isDarkPreview: Boolean,
    selected: Boolean,
    testTagName: String,
    onClick: () -> Unit
) {
    val colors = LocalIosColors.current
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag(testTagName),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 74.dp, height = 136.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        if (isDarkPreview) listOf(Color(0xFF0A1633), Color(0xFF28204B), Color(0xFF0E0E14))
                        else listOf(Color(0xFF9CD4FF), Color(0xFFFFD1A9), Color(0xFFF6F6FA))
                    )
                )
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) colors.accent else colors.separator,
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(top = 18.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = "9:41",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isDarkPreview) Color.White else Color(0xFF1C1C1E)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = colors.primaryText)
        Spacer(modifier = Modifier.height(6.dp))
        Icon(
            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = label,
            tint = if (selected) colors.accent else colors.secondaryText,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
fun NightShiftScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "Night Shift",
        backLabel = "Display & Brightness",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(footer = "Night Shift automatically shifts the colours of your display to the warmer end of the colour spectrum after dark.") {
                IosToggleRow(
                    title = "Scheduled",
                    subtitle = "22:00 to 07:00",
                    checked = state.nightShiftScheduled,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(nightShiftScheduled = v) } }
                )
                IosDivider()
                IosToggleRow(
                    title = "Manually Enable Until Tomorrow",
                    checked = state.nightShiftManualUntilTomorrow,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(nightShiftManualUntilTomorrow = v) } },
                    testTagName = "night_shift_manual_switch"
                )
            }
        }
        item {
            IosInsetGroupedSection(header = "Colour Temperature") {
                IosSliderRow(
                    value = state.nightShiftWarmth,
                    onValueChange = { v -> viewModel.updateState { it.copy(nightShiftWarmth = v) } },
                    leadingLabel = "Less Warm",
                    trailingLabel = "More Warm"
                )
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Android Night Light Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "android.settings.NIGHT_DISPLAY_SETTINGS",
                            Settings.ACTION_DISPLAY_SETTINGS
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun AutoLockScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val options = listOf("15 Seconds", "30 Seconds", "1 Minute", "2 Minutes", "5 Minutes", "10 Minutes", "30 Minutes")
    IosNavigationScaffold(title = "Auto-Lock", backLabel = "Display & Brightness", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "Updates your Android device's actual screen sleep timeout.") {
                options.forEachIndexed { idx, opt ->
                    IosRow(
                        title = opt,
                        checked = state.autoLock == opt,
                        onClick = { viewModel.setRealAutoLock(opt) }
                    )
                    if (idx < options.lastIndex) IosDivider()
                }
            }
        }
    }
}

@Composable
fun TextSizeScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    IosNavigationScaffold(title = "Text Size", backLabel = "Back", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Apps that support Dynamic Type will adjust to your preferred reading size below.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.primaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        item {
            IosInsetGroupedSection {
                IosSliderRow(
                    value = state.textSizeScale,
                    onValueChange = { v -> viewModel.updateState { it.copy(textSizeScale = v) } },
                    onValueChangeFinished = { viewModel.setRealFontScale(state.textSizeScale) },
                    valueRange = 0.85f..1.25f,
                    leadingLabel = "A",
                    trailingLabel = "A+"
                )
                IosDivider()
                IosRow(
                    title = "Open Android Font & Display Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_DISPLAY_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun HomeScreenAppLibraryScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(title = "Home Screen & App Library", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Newly Downloaded Apps") {
                listOf("Add to Home Screen", "App Library Only").forEachIndexed { idx, opt ->
                    IosRow(
                        title = opt,
                        checked = state.newAppsDestination == opt,
                        onClick = { viewModel.updateState { it.copy(newAppsDestination = opt) } }
                    )
                    if (idx == 0) IosDivider()
                }
            }
        }
        item {
            IosInsetGroupedSection(header = "Notification Badges") {
                IosToggleRow("Show in App Library", state.showBadgesInAppLibrary, { v -> viewModel.updateState { it.copy(showBadgesInAppLibrary = v) } })
            }
        }
        item {
            IosInsetGroupedSection(header = "Search") {
                IosToggleRow("Show on Home Screen", state.showSearchOnHomeScreen, { v -> viewModel.updateState { it.copy(showSearchOnHomeScreen = v) } })
            }
        }
    }
}

@Composable
fun WallpaperScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val active = state.activeWallpaper
    var showGallery by remember { mutableStateOf(false) }

    IosNavigationScaffold(title = "Wallpaper", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Current — ${active.name}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WallpaperPreviewPhone(preset = active, isLockScreen = true)
                    WallpaperPreviewPhone(preset = active, isLockScreen = false)
                }
                IosDivider()
                IosRow(
                    title = "+ Add New Wallpaper",
                    titleColor = colors.accent,
                    testTagName = "wallpaper_add_new",
                    onClick = { showGallery = true }
                )
                IosDivider()
                IosRow(
                    title = "Choose Device System Wallpaper",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Intent.ACTION_SET_WALLPAPER) }
                )
            }
        }
    }

    if (showGallery) {
        IosAlertDialog(
            title = "Wallpaper Gallery",
            message = "Choose a wallpaper pair for Lock Screen & Home Screen.",
            confirmText = "Done",
            onDismiss = { showGallery = false },
            onConfirm = { showGallery = false },
            bodyContent = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.wallpapers.forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(preset.startColor), Color(preset.midColor), Color(preset.endColor))
                                    )
                                )
                                .border(
                                    width = if (preset.id == state.activeWallpaperId) 2.dp else 0.dp,
                                    color = if (preset.id == state.activeWallpaperId) Color.White else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable {
                                    viewModel.updateState { it.copy(activeWallpaperId = preset.id) }
                                    showGallery = false
                                    viewModel.showHud("Wallpaper Updated", preset.name)
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(preset.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                Text(preset.category, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            }
                            if (preset.id == state.activeWallpaperId) {
                                Icon(Icons.Rounded.CheckCircle, "Selected", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun WallpaperPreviewPhone(preset: WallpaperPreset, isLockScreen: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(width = 112.dp, height = 210.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(preset.startColor), Color(preset.midColor), Color(preset.endColor))
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(22.dp))
                .padding(12.dp)
        ) {
            if (isLockScreen) {
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Wednesday, 2 Dec", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Color.White.copy(alpha = 0.85f))
                    Text("9:41", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp), color = Color.White)
                }
            } else {
                Column(
                    modifier = Modifier.align(Alignment.TopCenter).padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(3) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(4) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White.copy(alpha = 0.35f))
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isLockScreen) "Lock Screen" else "Home Screen",
            style = MaterialTheme.typography.labelSmall,
            color = LocalIosColors.current.secondaryText
        )
    }
}

@Composable
fun StandByScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "StandBy", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "StandBy turns on when iPhone is placed on its side while charging to show information like widgets, photo frames or clocks.") {
                IosToggleRow("StandBy", state.standByEnabled, { v -> viewModel.updateState { it.copy(standByEnabled = v) } })
                IosDivider()
                IosToggleRow("Night Mode", state.standByNightMode, { v -> viewModel.updateState { it.copy(standByNightMode = v) } })
                IosDivider()
                IosRow("Turn Display Off", value = state.standByDisplayTurnOff, showChevron = true, onClick = {
                    val next = when (state.standByDisplayTurnOff) {
                        "Automatically" -> "After 20 Seconds"
                        "After 20 Seconds" -> "Never"
                        else -> "Automatically"
                    }
                    viewModel.updateState { it.copy(standByDisplayTurnOff = next) }
                })
                IosDivider()
                IosRow(
                    title = "Open Android Screen Saver Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            Settings.ACTION_DREAM_SETTINGS,
                            Settings.ACTION_DISPLAY_SETTINGS
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun SiriAndSearchScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "Siri & Search", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Ask Siri") {
                IosRow(
                    title = "Listen for",
                    value = state.listenForSiri,
                    showChevron = true,
                    onClick = {
                        val next = when (state.listenForSiri) {
                            "\"Siri\" or \"Hey Siri\"" -> "\"Hey Siri\""
                            "\"Hey Siri\"" -> "Off"
                            else -> "\"Siri\" or \"Hey Siri\""
                        }
                        viewModel.updateState { it.copy(listenForSiri = next) }
                    }
                )
                IosDivider()
                IosToggleRow("Press Side Button for Siri", state.pressSideButtonForSiri, { v -> viewModel.updateState { it.copy(pressSideButtonForSiri = v) } })
                IosDivider()
                IosRow("Language", value = state.siriLanguage, showChevron = true, onClick = {
                    val next = if (state.siriLanguage.contains("UK")) "English (United States)" else "English (United Kingdom)"
                    viewModel.updateState { it.copy(siriLanguage = next) }
                })
                IosDivider()
                IosRow("Siri Voice", value = state.siriVoice, showChevron = true, onClick = {
                    val next = if (state.siriVoice.contains("Voice 2")) "American (Voice 4)" else "British (Voice 2)"
                    viewModel.updateState { it.copy(siriVoice = next) }
                    viewModel.playRingtonePreview("Aurora", 0.55f)
                })
            }
        }
        item {
            IosInsetGroupedSection(header = "Suggestions from Apple") {
                IosToggleRow("Show Suggestions Before Searching", state.siriSuggestionsBeforeSearching, { v -> viewModel.updateState { it.copy(siriSuggestionsBeforeSearching = v) } })
                IosDivider()
                IosToggleRow("Show in Look Up", state.siriSuggestionsInLookUp, { v -> viewModel.updateState { it.copy(siriSuggestionsInLookUp = v) } })
            }
        }
        item {
            IosInsetGroupedSection(header = "Device Assistant") {
                IosRow(
                    title = "Launch Device Voice Assistant",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            Intent.ACTION_VOICE_COMMAND,
                            Settings.ACTION_VOICE_INPUT_SETTINGS
                        )
                    }
                )
                IosDivider()
                IosRow(
                    title = "Open Android Voice Input Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_VOICE_INPUT_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun EmergencySosScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    val colors = LocalIosColors.current
    IosNavigationScaffold(title = "Emergency SOS", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection {
                IosToggleRow("Call with Hold and Release", state.sosHoldAndRelease, { v -> viewModel.updateState { it.copy(sosHoldAndRelease = v) } })
                IosDivider()
                IosToggleRow("Call with 5 Button Presses", state.sosFiveButtonPresses, { v -> viewModel.updateState { it.copy(sosFiveButtonPresses = v) } })
            }
        }
        item {
            IosInsetGroupedSection(header = "Crash Detection", footer = "If a severe car crash is detected, iPhone will sound an alarm and start a countdown before calling emergency services.") {
                IosToggleRow("Call After Severe Crash", state.crashDetectionCall, { v -> viewModel.updateState { it.copy(crashDetectionCall = v) } })
            }
        }
        item {
            IosInsetGroupedSection(header = "Medical ID") {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(IosRedDark.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Favorite, "Medical ID", tint = IosRedDark, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(state.appleAccountName, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text("Blood Type: O+ • Allergies: None", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                        Text("Emergency Contact: Jordan Rivera", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                }
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Phone Dialer",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Intent.ACTION_DIAL) }
                )
                IosDivider()
                IosRow(
                    title = "Open Android Safety & Emergency Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "com.android.settings.EMERGENCY_SETTINGS",
                            Settings.ACTION_SETTINGS
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun ExposureNotificationsScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "Exposure Notifications", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "Exposure Notifications allow public health authorities to notify you if you may have been exposed.") {
                IosToggleRow("Exposure Notifications", state.exposureNotificationsActive, { v -> viewModel.updateState { it.copy(exposureNotificationsActive = v) } })
            }
        }
    }
}
