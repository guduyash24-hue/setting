package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AppStorageItem
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDialogTextField
import com.example.ui.components.IosDivider
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.IosOrangeLight
import com.example.ui.theme.IosPurpleLight
import com.example.ui.theme.IosRedLight
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun GeneralRootScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "General",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection {
                IosRow("About", showChevron = true, testTagName = "general_about", onClick = { viewModel.push(SettingsRoute.About) })
                IosDivider()
                IosRow("Software Update", value = "iOS ${state.iosVersion}", showChevron = true, testTagName = "general_software_update", onClick = { viewModel.push(SettingsRoute.SoftwareUpdate) })
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow("AirDrop", value = state.airdropMode, showChevron = true, onClick = { viewModel.push(SettingsRoute.AirDrop) })
                IosDivider()
                IosRow("AirPlay & Continuity", showChevron = true, onClick = { viewModel.push(SettingsRoute.AirPlayContinuity) })
                IosDivider()
                IosRow("Picture in Picture", showChevron = true, onClick = { viewModel.push(SettingsRoute.PictureInPicture) })
                IosDivider()
                IosRow("CarPlay", showChevron = true, onClick = { viewModel.push(SettingsRoute.CarPlay) })
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow("iPhone Storage", showChevron = true, testTagName = "general_storage", onClick = { viewModel.push(SettingsRoute.IPhoneStorage) })
                IosDivider()
                IosRow("Background App Refresh", value = state.backgroundAppRefreshMode, showChevron = true, onClick = { viewModel.push(SettingsRoute.BackgroundAppRefresh) })
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow("Date & Time", showChevron = true, onClick = { viewModel.push(SettingsRoute.DateAndTime) })
                IosDivider()
                IosRow("Keyboard", showChevron = true, onClick = { viewModel.push(SettingsRoute.Keyboard) })
                IosDivider()
                IosRow("Fonts", showChevron = true, onClick = { viewModel.push(SettingsRoute.Fonts) })
                IosDivider()
                IosRow("Language & Region", value = state.region, showChevron = true, onClick = { viewModel.push(SettingsRoute.LanguageAndRegion) })
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow("Transfer or Reset iPhone", showChevron = true, testTagName = "general_reset", onClick = { viewModel.push(SettingsRoute.TransferOrReset) })
            }
        }
    }
}

@Composable
fun AboutScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice

    IosNavigationScaffold(
        title = "About",
        backLabel = "General",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "This Device") {
                IosRow(
                    title = "Name",
                    value = dev?.deviceName ?: state.deviceName,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS) }
                )
                IosDivider()
                IosRow("OS Version", value = dev?.let { "${it.osVersion} (API ${it.apiLevel})" } ?: state.iosVersion)
                IosDivider()
                IosRow("Model Name", value = dev?.manufacturerModel ?: "Android Device")
                IosDivider()
                IosRow("Model Code", value = dev?.modelCode ?: "Unknown")
                IosDivider()
                IosRow("Hardware / SoC", value = dev?.hardwareChip ?: "Unknown")
                IosDivider()
                IosRow("Security Patch", value = dev?.securityPatch?.ifBlank { "Standard" } ?: "Standard")
                IosDivider()
                IosRow("Build Number", value = dev?.buildDisplay ?: "Unknown")
            }
        }
        item {
            IosInsetGroupedSection(header = "Memory & Storage") {
                IosRow(
                    "RAM",
                    value = dev?.let { String.format("%.1f GB Free / %.1f GB", it.availRamGb, it.totalRamGb) } ?: "—"
                )
                IosDivider()
                IosRow("Installed Apps", value = "${dev?.installedApps?.size ?: 0}")
                IosDivider()
                IosRow("Capacity", value = dev?.let { String.format("%.1f GB", it.totalStorageGb) } ?: "—")
                IosDivider()
                IosRow("Available", value = dev?.let { String.format("%.1f GB", it.freeStorageGb) } ?: "—")
            }
        }
        item {
            IosInsetGroupedSection(header = "Network") {
                IosRow("Carrier", value = dev?.carrierName ?: "Unavailable")
                IosDivider()
                IosRow("Local IP Address", value = dev?.ipAddress ?: "Unavailable")
                IosDivider()
                IosRow(
                    title = "Open Android About Phone",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_DEVICE_INFO_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun SoftwareUpdateScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice

    IosNavigationScaffold(
        title = "Software Update",
        backLabel = "General",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Current System") {
                IosRow("OS Version", value = dev?.osVersion ?: state.iosVersion)
                IosDivider()
                IosRow("Security Patch", value = dev?.securityPatch ?: "Current")
                IosDivider()
                IosRow("Build", value = dev?.buildDisplay ?: "Unknown")
            }
        }

        item {
            IosInsetGroupedSection(footer = "Opens your device's native Android System Update screen to check for official OS updates.") {
                IosRow(
                    title = "Check for System Updates",
                    titleColor = colors.accent,
                    showChevron = true,
                    testTagName = "software_update_check",
                    onClick = { viewModel.checkAndInstallSoftwareUpdate() }
                )
            }
        }
    }
}

@Composable
fun IPhoneStorageScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice
    val totalGb = (dev?.totalStorageGb ?: 64f).coerceAtLeast(1f)
    val usedGb = (dev?.usedStorageGb ?: 16f).coerceIn(0f, totalGb)
    val freeGb = (dev?.freeStorageGb ?: (totalGb - usedGb)).coerceAtLeast(0f)
    val usedRatio = (usedGb / totalGb).coerceIn(0.02f, 0.99f)
    val realApps = dev?.installedApps ?: emptyList()

    IosNavigationScaffold(
        title = "Device Storage",
        backLabel = "General",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(dev?.deviceName ?: "Internal Storage", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text(String.format("%.1f GB of %.1f GB Used", usedGb, totalGb), style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(colors.separator)
                    ) {
                        Box(Modifier.weight(usedRatio * 0.55f).height(16.dp).background(IosRedLight))
                        Box(Modifier.weight(usedRatio * 0.25f).height(16.dp).background(IosOrangeLight))
                        Box(Modifier.weight(usedRatio * 0.20f).height(16.dp).background(Color(0xFF8E8E93)))
                        val freeWeight = (1f - usedRatio).coerceAtLeast(0.01f)
                        Box(Modifier.weight(freeWeight).height(16.dp).background(Color.Transparent))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StorageLegendDot("Apps & Data", IosRedLight)
                        StorageLegendDot("Media", IosOrangeLight)
                        StorageLegendDot("System", Color(0xFF8E8E93))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format("%.1f GB Available", freeGb),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondaryText
                    )
                }
                IosDivider()
                IosRow(
                    title = "Open Android Storage Manager",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                header = "Installed Apps (${realApps.size})",
                footer = "Tap any installed app to open its real Android App Info page to manage storage, clear cache, or uninstall."
            ) {
                realApps.sortedByDescending { it.apkSizeMb }.take(40).forEachIndexed { idx, app ->
                    IosRow(
                        title = app.appName,
                        subtitle = "v${app.versionName} • ${app.packageName}",
                        value = "${app.apkSizeMb} MB",
                        showChevron = true,
                        onClick = { viewModel.openAppSystemDetails(app.packageName) }
                    )
                    if (idx < minOf(realApps.size, 40) - 1) IosDivider()
                }
            }
        }
    }
}

@Composable
fun GeneralSubScreens(
    route: SettingsRoute,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    var showResetConfirm by remember { mutableStateOf(false) }

    when (route) {
        SettingsRoute.AirDrop -> {
            IosNavigationScaffold(title = "AirDrop / Nearby Share", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "AirDrop lets you share instantly with people nearby.") {
                        listOf("Receiving Off", "Contacts Only", "Everyone for 10 Minutes").forEachIndexed { idx, opt ->
                            IosRow(
                                title = opt,
                                checked = state.airdropMode == opt,
                                onClick = { viewModel.updateState { it.copy(airdropMode = opt) } }
                            )
                            if (idx < 2) IosDivider()
                        }
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android Quick Share / Nearby",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    "com.google.android.gms.nearby.sharing.SETTINGS_ACTIVITY",
                                    android.provider.Settings.ACTION_BLUETOOTH_SETTINGS,
                                    android.provider.Settings.ACTION_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.AirPlayContinuity -> {
            IosNavigationScaffold(title = "AirPlay & Continuity", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Automatically AirPlay",
                            value = state.autoAirPlay,
                            showChevron = true,
                            onClick = {
                                val next = when (state.autoAirPlay) {
                                    "Never" -> "Ask"
                                    "Ask" -> "Automatic"
                                    else -> "Never"
                                }
                                viewModel.updateState { it.copy(autoAirPlay = next) }
                            }
                        )
                        IosDivider()
                        IosToggleRow("Handoff", state.handoffEnabled, { v -> viewModel.updateState { it.copy(handoffEnabled = v) } })
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android Cast / Wireless Display",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    android.provider.Settings.ACTION_CAST_SETTINGS,
                                    android.provider.Settings.ACTION_DISPLAY_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.PictureInPicture -> {
            IosNavigationScaffold(title = "Picture in Picture", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "When you swipe up to go Home or use other apps, videos will automatically continue in Picture in Picture.") {
                        IosToggleRow("Start PiP Automatically", state.startPipAutomatically, { v -> viewModel.updateState { it.copy(startPipAutomatically = v) } })
                        IosDivider()
                        IosRow(
                            title = "Open Android Picture-in-Picture Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    "android.settings.PICTURE_IN_PICTURE_SETTINGS",
                                    android.provider.Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.CarPlay -> {
            IosNavigationScaffold(title = "CarPlay / Android Auto", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(header = "Connected Vehicles", footer = "Connect your device via USB or wireless Bluetooth to use in-car navigation and media.") {
                        IosRow(
                            title = "Open Android Auto / Connected Devices",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    "android.settings.ANDROID_AUTO_SETTINGS",
                                    android.provider.Settings.ACTION_BLUETOOTH_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.BackgroundAppRefresh -> {
            IosNavigationScaffold(title = "Background App Refresh", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection {
                        listOf("Off", "Wi-Fi", "Wi-Fi & Mobile Data").forEachIndexed { idx, opt ->
                            IosRow(
                                title = opt,
                                checked = state.backgroundAppRefreshMode == opt,
                                onClick = { viewModel.updateState { it.copy(backgroundAppRefreshMode = opt) } }
                            )
                            if (idx < 2) IosDivider()
                        }
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android Background Battery & Data",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS,
                                    "android.settings.DATA_USAGE_SETTINGS",
                                    android.provider.Settings.ACTION_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.DateAndTime -> {
            val dev = state.realDevice
            IosNavigationScaffold(title = "Date & Time", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Live values from your Android system clock and timezone.") {
                        IosRow("24-Hour Time", value = if (dev?.is24HourFormat == true) "On" else "Off")
                        IosDivider()
                        IosRow("Set Automatically", value = if (dev?.autoTimeEnabled != false) "On" else "Off")
                        IosDivider()
                        IosRow("Time Zone", value = dev?.timeZoneId ?: "System Default")
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android Date & Time Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_DATE_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.Keyboard -> {
            IosNavigationScaffold(title = "Keyboard", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Manage installed Android keyboards, Gboard, and spell-check settings directly on your device.") {
                        IosRow(
                            title = "Open Android Keyboard & Input Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_INPUT_METHOD_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.Fonts -> {
            IosNavigationScaffold(title = "Fonts", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(header = "Device Font Scale") {
                        IosRow("System Font Scale", value = "${((state.realDevice?.systemFontScale ?: 1f) * 100).toInt()}%")
                        IosDivider()
                        IosRow("App UI Font", value = "Inter (SF Pro Style)")
                        IosDivider()
                        IosRow(
                            title = "Open Android Display & Font Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_DISPLAY_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.LanguageAndRegion -> {
            val dev = state.realDevice
            IosNavigationScaffold(title = "Language & Region", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(header = "Current Device Locale") {
                        IosRow("System Language", value = dev?.languageLabel ?: state.preferredLanguage)
                        IosDivider()
                        IosRow("Region", value = dev?.regionLabel ?: state.region)
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android Language Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_LOCALE_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.TransferOrReset -> {
            IosNavigationScaffold(title = "Transfer or Reset Device", backLabel = "General", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Restores all AssistiveTouch custom gestures and Settings app preferences to defaults.") {
                        IosRow(
                            title = "Reset App Preferences & Gestures",
                            titleColor = colors.red,
                            testTagName = "reset_all_settings_row",
                            onClick = { showResetConfirm = true }
                        )
                    }
                }
                item {
                    IosInsetGroupedSection {
                        IosRow(
                            title = "Open Android System Reset Options",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_PRIVACY_SETTINGS) }
                        )
                    }
                }
            }
        }
        else -> Unit
    }

    if (showResetConfirm) {
        IosAlertDialog(
            title = "Reset All Settings?",
            message = "All settings will be reset. No media or personal files will be deleted.",
            confirmText = "Reset All Settings",
            isDestructive = true,
            onDismiss = { showResetConfirm = false },
            onConfirm = {
                showResetConfirm = false
                viewModel.resetAllSettings()
            }
        )
    }
}
