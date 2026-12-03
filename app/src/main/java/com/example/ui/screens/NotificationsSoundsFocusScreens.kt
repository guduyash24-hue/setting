package com.example.ui.screens

import android.provider.Settings
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.ui.components.IosDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosSliderRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.IosIndigoLight
import com.example.ui.theme.IosOrangeLight
import com.example.ui.theme.IosPurpleLight
import com.example.ui.theme.IosTealLight
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun NotificationsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    IosNavigationScaffold(
        title = "Notifications",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Display As") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf("Count", "Stack", "List").forEach { mode ->
                        val selected = state.notificationDisplayAs == mode
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.updateState { it.copy(notificationDisplayAs = mode) } }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 64.dp, height = 94.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.background)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) colors.accent else colors.separator,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(6.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                when (mode) {
                                    "Count" -> Text("3", style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                                    "Stack" -> Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(16.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(colors.accent.copy(alpha = 0.45f))
                                    )
                                    else -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        repeat(3) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(10.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .background(colors.accent.copy(alpha = 0.4f))
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = mode,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) colors.accent else colors.primaryText
                            )
                        }
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection {
                IosToggleRow(
                    title = "Scheduled Summary",
                    checked = state.scheduledSummary,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(scheduledSummary = v) } }
                )
                IosDivider()
                IosToggleRow(
                    title = "Siri Suggestions",
                    checked = state.siriNotificationSuggestions,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(siriNotificationSuggestions = v) } }
                )
            }
        }

        item {
            val realApps = state.realDevice?.installedApps?.take(20) ?: emptyList()
            IosInsetGroupedSection(
                header = "Device App Notifications",
                footer = "Tap any installed app to open its real Android notification settings."
            ) {
                IosRow(
                    title = "Open Android Notification Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "android.settings.ALL_APPS_NOTIFICATION_SETTINGS",
                            Settings.ACTION_SETTINGS
                        )
                    }
                )
                if (realApps.isNotEmpty()) {
                    IosDivider()
                }
                realApps.forEachIndexed { idx, app ->
                    IosRow(
                        title = app.appName,
                        subtitle = app.packageName,
                        showChevron = true,
                        onClick = { viewModel.openAppSystemNotifications(app.packageName) }
                    )
                    if (idx < realApps.lastIndex) IosDivider()
                }
            }
        }
    }
}

@Composable
fun AppNotificationDetailScreen(
    appId: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val app = state.appNotifications.firstOrNull { it.appId == appId } ?: return

    fun updateApp(block: (com.example.model.AppNotificationSetting) -> com.example.model.AppNotificationSetting) {
        viewModel.updateState { s ->
            s.copy(appNotifications = s.appNotifications.map { if (it.appId == appId) block(it) else it })
        }
    }

    IosNavigationScaffold(
        title = app.appName,
        backLabel = "Notifications",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection {
                IosToggleRow(
                    title = "Allow Notifications",
                    checked = app.allowNotifications,
                    onCheckedChange = { v -> updateApp { it.copy(allowNotifications = v) } }
                )
            }
        }

        if (app.allowNotifications) {
            item {
                IosInsetGroupedSection(header = "Alerts") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AlertStyleCheck("Lock Screen", app.lockScreen) { updateApp { it.copy(lockScreen = !it.lockScreen) } }
                        AlertStyleCheck("Notification Centre", app.notificationCentre) { updateApp { it.copy(notificationCentre = !it.notificationCentre) } }
                        AlertStyleCheck("Banners", app.banners) { updateApp { it.copy(banners = !it.banners) } }
                    }
                    IosDivider()
                    IosToggleRow("Sounds", app.sounds, { v -> updateApp { it.copy(sounds = v) } })
                    IosDivider()
                    IosToggleRow("Badges", app.badges, { v -> updateApp { it.copy(badges = v) } })
                }
            }
        }
    }
}

@Composable
private fun AlertStyleCheck(label: String, checked: Boolean, onToggle: () -> Unit) {
    val colors = LocalIosColors.current
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 78.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.background)
                .border(1.dp, if (checked) colors.accent else colors.separator, RoundedCornerShape(10.dp))
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.primaryText, maxLines = 1)
        Spacer(modifier = Modifier.height(4.dp))
        Icon(
            imageVector = if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = label,
            tint = if (checked) colors.accent else colors.secondaryText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun SoundsAndHapticsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val dev = state.realDevice
    val colors = LocalIosColors.current
    IosNavigationScaffold(
        title = "Sounds & Haptics",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                header = "Ringtone and Alerts",
                footer = "Directly adjusts your device's real Android ringtone volume and plays a preview chime."
            ) {
                IosSliderRow(
                    value = state.ringerVolume,
                    onValueChange = { v -> viewModel.setRealRingerVolume(v) },
                    onValueChangeFinished = { viewModel.playRingtonePreview(state.selectedRingtone, state.ringerVolume) },
                    leadingIcon = Icons.Rounded.VolumeDown,
                    trailingIcon = Icons.Rounded.VolumeUp,
                    testTagName = "ringer_volume_slider"
                )
                IosDivider()
                IosRow(
                    title = "Sound Mode",
                    value = dev?.ringerModeLabel ?: "Ring & Vibrate",
                    showChevron = true,
                    onClick = { viewModel.cycleRealRingerMode() }
                )
                IosDivider()
                IosToggleRow(
                    title = "System Touch Sounds",
                    checked = dev?.soundEffectsEnabled != false,
                    onCheckedChange = { v -> viewModel.setRealSoundEffects(v) }
                )
                IosDivider()
                IosToggleRow(
                    title = "System Haptic Feedback",
                    checked = dev?.hapticFeedbackEnabled != false,
                    onCheckedChange = { v -> viewModel.setRealHapticFeedback(v) }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Sounds and Haptic Patterns") {
                IosRow(
                    title = "Ringtone Preview",
                    value = state.selectedRingtone,
                    showChevron = true,
                    testTagName = "sounds_ringtone_row",
                    onClick = { viewModel.push(SettingsRoute.TonePicker(isRingtone = true)) }
                )
                IosDivider()
                IosRow(
                    title = "Text Tone Preview",
                    value = state.selectedTextTone,
                    showChevron = true,
                    testTagName = "sounds_text_tone_row",
                    onClick = { viewModel.push(SettingsRoute.TonePicker(isRingtone = false)) }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Android Sound & Vibration Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_SOUND_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun TonePickerScreen(
    isRingtone: Boolean,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val tones = if (isRingtone) {
        listOf("Reflection", "Radial", "Opening", "Beacon", "Chimes", "Apex", "Silk")
    } else {
        listOf("Note", "Tri-tone", "Aurora", "Bamboo", "Chord", "Pop")
    }
    val selected = if (isRingtone) state.selectedRingtone else state.selectedTextTone

    IosNavigationScaffold(
        title = if (isRingtone) "Ringtone" else "Text Tone",
        backLabel = "Sounds & Haptics",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                header = if (isRingtone) "Ringtones" else "Alert Tones",
                footer = "Tap any tone to play a synthesized chime preview."
            ) {
                tones.forEachIndexed { idx, tone ->
                    IosRow(
                        title = tone,
                        checked = selected == tone,
                        testTagName = "tone_item_${tone.lowercase()}",
                        onClick = {
                            viewModel.playRingtonePreview(tone, state.ringerVolume)
                            viewModel.updateState { s ->
                                if (isRingtone) s.copy(selectedRingtone = tone) else s.copy(selectedTextTone = tone)
                            }
                        }
                    )
                    if (idx < tones.lastIndex) IosDivider()
                }
            }
        }
    }
}

@Composable
fun FocusListScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "Focus",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(footer = "Focus lets you customise your devices and silence calls and notifications when you need to concentrate.") {
                state.focusModes.forEachIndexed { idx, focus ->
                    val (icon, bg) = when (focus.id) {
                        "dnd" -> Icons.Rounded.DarkMode to IosIndigoLight
                        "personal" -> Icons.Rounded.Person to IosPurpleLight
                        "sleep" -> Icons.Rounded.Bedtime to IosTealLight
                        else -> Icons.Rounded.Work to IosBlueLight
                    }
                    IosRow(
                        title = focus.name,
                        value = if (focus.active) "On" else "",
                        leading = { IosIconBadge(icon, bg) },
                        showChevron = true,
                        onClick = { viewModel.push(SettingsRoute.FocusDetail(focus.id, focus.name)) }
                    )
                    if (idx < state.focusModes.lastIndex) IosDivider(58.dp)
                }
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Android Do Not Disturb Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun FocusDetailScreen(
    focusId: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val focus = state.focusModes.firstOrNull { it.id == focusId } ?: return

    fun updateFocus(block: (com.example.model.FocusModeConfig) -> com.example.model.FocusModeConfig) {
        viewModel.updateState { s ->
            s.copy(focusModes = s.focusModes.map { if (it.id == focusId) block(it) else it })
        }
    }

    IosNavigationScaffold(
        title = focus.name,
        backLabel = "Focus",
        onBack = { viewModel.pop() }
    ) {
        item {
            val dndPerm = state.realDevice?.dndPermissionGranted == true
            val isDndRow = focusId == "dnd"
            val effectiveActive = if (isDndRow) state.realDevice?.dndActive ?: focus.active else focus.active
            IosInsetGroupedSection(
                footer = if (isDndRow) {
                    if (dndPerm) "Directly toggles your Android device's real Do Not Disturb mode."
                    else "Grant Do Not Disturb access when prompted to control system-wide DND."
                } else null
            ) {
                IosToggleRow(
                    title = "Enable ${focus.name}",
                    checked = effectiveActive,
                    onCheckedChange = { v ->
                        if (isDndRow) {
                            viewModel.toggleRealDnd(v)
                        } else {
                            viewModel.updateState { s ->
                                s.copy(focusModes = s.focusModes.map {
                                    if (it.id == focusId) it.copy(active = v)
                                    else if (v) it.copy(active = false) else it
                                })
                            }
                        }
                    }
                )
                if (isDndRow && !dndPerm) {
                    IosDivider()
                    IosRow(
                        title = "Allow Do Not Disturb Control",
                        titleColor = LocalIosColors.current.accent,
                        showChevron = true,
                        onClick = { viewModel.openSystemSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }
                    )
                }
            }
        }
        item {
            IosInsetGroupedSection(header = "Silence Notifications") {
                IosRow("Allowed People", value = "${focus.allowedPeople.size} People", subtitle = focus.allowedPeople.joinToString(", "))
                IosDivider()
                IosRow("Allowed Apps", value = "${focus.allowedApps.size} Apps", subtitle = focus.allowedApps.joinToString(", "))
            }
        }
        item {
            IosInsetGroupedSection(header = "Set a Schedule") {
                IosToggleRow(
                    title = "Scheduled",
                    subtitle = focus.scheduleSummary,
                    checked = focus.scheduleEnabled,
                    onCheckedChange = { v -> updateFocus { it.copy(scheduleEnabled = v) } }
                )
            }
        }
        item {
            IosInsetGroupedSection(header = "Focus Filters") {
                IosToggleRow(
                    title = "Appearance: Dark Mode",
                    checked = focus.focusFilterDarkMode,
                    onCheckedChange = { v ->
                        updateFocus { it.copy(focusFilterDarkMode = v) }
                        if (v) viewModel.updateState { it.copy(darkMode = true) }
                    }
                )
            }
        }
    }
}

@Composable
fun ScreenTimeScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dailyHours = listOf(3.8f, 4.6f, 3.2f, 5.1f, 4.4f, 4.9f, 3.5f)
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    IosNavigationScaffold(
        title = "Screen Time",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Daily Average") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("4h 12m", style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp), color = colors.primaryText)
                    Text("8% down from last week", style = MaterialTheme.typography.bodySmall, color = colors.green)
                    Spacer(modifier = Modifier.height(16.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val barCount = dailyHours.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.44f
                        val maxHours = 6f

                        // Avg dashed baseline
                        val avgY = size.height * (1f - 4.2f / maxHours)
                        drawLine(
                            color = colors.green.copy(alpha = 0.6f),
                            start = Offset(0f, avgY),
                            end = Offset(size.width, avgY),
                            strokeWidth = 2f
                        )

                        dailyHours.forEachIndexed { idx, hrs ->
                            val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val totalH = (hrs / maxHours) * size.height
                            val topY = size.height - totalH

                            val socialH = totalH * 0.48f
                            val prodH = totalH * 0.30f
                            val entH = totalH * 0.22f

                            drawRoundRect(
                                color = IosBlueLight,
                                topLeft = Offset(x, topY),
                                size = Size(barWidth, socialH),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRect(
                                color = IosTealLight,
                                topLeft = Offset(x, topY + socialH),
                                size = Size(barWidth, prodH)
                            )
                            drawRect(
                                color = IosOrangeLight,
                                topLeft = Offset(x, topY + socialH + prodH),
                                size = Size(barWidth, entH)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        days.forEach { d ->
                            Text(d, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        StorageLegendDot("Social", IosBlueLight)
                        StorageLegendDot("Productivity", IosTealLight)
                        StorageLegendDot("Entertainment", IosOrangeLight)
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection(header = "Limit Usage") {
                IosToggleRow("Downtime", state.downtimeEnabled, { v -> viewModel.updateState { it.copy(downtimeEnabled = v) } }, subtitle = "Schedule time away from the screen")
                IosDivider()
                IosToggleRow("App Limits", state.appLimitsEnabled, { v -> viewModel.updateState { it.copy(appLimitsEnabled = v) } }, subtitle = "Set time limits for apps")
                IosDivider()
                IosToggleRow("Communication Limits", state.communicationLimitsEnabled, { v -> viewModel.updateState { it.copy(communicationLimitsEnabled = v) } })
                IosDivider()
                IosToggleRow("Content & Privacy Restrictions", state.contentPrivacyRestrictions, { v -> viewModel.updateState { it.copy(contentPrivacyRestrictions = v) } })
            }
        }

        item {
            IosInsetGroupedSection(footer = "Opens your device's real Android Digital Wellbeing & App Usage controls.") {
                IosRow(
                    title = "Open Android Digital Wellbeing / Usage",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "com.google.android.apps.wellbeing.HOME",
                            Settings.ACTION_USAGE_ACCESS_SETTINGS,
                            Settings.ACTION_SETTINGS
                        )
                    }
                )
            }
        }
    }
}
