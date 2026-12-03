package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.ui.components.IosDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosDarkGrayIcon
import com.example.ui.theme.IosGreenDark
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.IosOrangeDark
import com.example.ui.theme.IosOrangeLight
import com.example.ui.theme.IosRedLight
import com.example.ui.theme.IosYellowDark
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun BatterySettingsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice
    val pct = dev?.batteryPercent ?: state.batteryPercent
    val isCharging = dev?.isCharging == true
    val chargeSource = dev?.chargeSource ?: "Battery"
    val powerSave = dev?.powerSaveMode == true
    val tempStr = dev?.let { String.format("%.1f °C", it.batteryTempC) } ?: "—"
    val voltStr = dev?.let { "${it.batteryVoltageMv} mV" } ?: "—"

    IosNavigationScaffold(title = "Battery", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Current Battery Status") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.displayLarge,
                            color = colors.primaryText
                        )
                        Text(
                            text = if (isCharging) "Charging ($chargeSource)" else if (powerSave) "Battery Saver On" else "On Battery",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = if (isCharging) IosGreenDark else if (powerSave) IosYellowDark else colors.secondaryText
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (pct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = when {
                            powerSave -> IosYellowDark
                            pct <= 20 && !isCharging -> IosRedLight
                            else -> IosGreenDark
                        },
                        trackColor = colors.separator
                    )
                }
                IosDivider()
                IosToggleRow(
                    title = "Show Battery Percentage",
                    checked = state.showBatteryPercentage,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(showBatteryPercentage = v) } }
                )
                IosDivider()
                IosRow(
                    title = "Low Power Mode / Battery Saver",
                    value = if (powerSave) "On" else "Off",
                    showChevron = true,
                    testTagName = "battery_low_power_switch",
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Hardware Telemetry") {
                IosRow(
                    title = "Battery Health & Charging",
                    value = dev?.batteryHealthLabel ?: "Good",
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.BatteryHealth) }
                )
                IosDivider()
                IosRow(title = "Temperature", value = tempStr)
                IosDivider()
                IosRow(title = "Voltage", value = voltStr)
                IosDivider()
                IosRow(title = "Technology", value = dev?.batteryTech ?: "Li-ion")
                IosDivider()
                IosRow(title = "Power Source", value = chargeSource)
            }
        }

        item {
            IosInsetGroupedSection(footer = "Opens Android's live system Battery Usage breakdown by app.") {
                IosRow(
                    title = "Open Android Battery Usage",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Intent.ACTION_POWER_USAGE_SUMMARY) }
                )
                IosDivider()
                IosRow(
                    title = "Refresh Battery Reading",
                    titleColor = colors.accent,
                    onClick = {
                        viewModel.refreshDeviceSnapshot()
                        viewModel.showHud("Battery", "Live battery telemetry refreshed")
                    }
                )
            }
        }
    }
}

@Composable
fun BatteryHealthScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    val dev = state.realDevice
    IosNavigationScaffold(title = "Battery Health & Charging", backLabel = "Battery", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "Live hardware readings reported by Android BatteryManager.") {
                IosRow("Battery Health", value = dev?.batteryHealthLabel ?: "Good")
                IosDivider()
                IosRow("Current Charge", value = "${dev?.batteryPercent ?: state.batteryPercent}%")
                IosDivider()
                IosRow("Temperature", value = dev?.let { String.format("%.1f °C", it.batteryTempC) } ?: "—")
                IosDivider()
                IosRow("Voltage", value = dev?.let { "${it.batteryVoltageMv} mV" } ?: "—")
                IosDivider()
                IosRow("Chemistry", value = dev?.batteryTech ?: "Li-ion")
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Android Battery Saver Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun PrivacyAndSecurityScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "Privacy & Security", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection {
                val locOn = state.realDevice?.locationEnabled ?: state.locationServicesEnabled
                IosRow(
                    title = "Location Services",
                    value = if (locOn) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.LocationOn, IosBlueLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.LocationServices) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Tracking",
                    value = if (state.allowAppsToRequestTrack) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.TrackChanges, IosOrangeLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.Tracking) }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Contacts",
                    value = "${state.appConfigs.count { it.contactsAccess }}",
                    leading = { IosIconBadge(Icons.Rounded.Contacts, IosDarkGrayIcon) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PermissionCategory("Contacts")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Photos",
                    value = "${state.appConfigs.count { it.photosAccess }}",
                    leading = { IosIconBadge(Icons.Rounded.PhotoLibrary, IosOrangeDark) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PermissionCategory("Photos")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Bluetooth",
                    value = "${state.appConfigs.count { it.bluetoothAccess }}",
                    leading = { IosIconBadge(Icons.Rounded.Bluetooth, IosBlueLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PermissionCategory("Bluetooth")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Microphone",
                    value = "${state.appConfigs.count { it.microphoneAccess }}",
                    leading = { IosIconBadge(Icons.Rounded.Mic, IosRedLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PermissionCategory("Microphone")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Camera",
                    value = "${state.appConfigs.count { it.cameraAccess }}",
                    leading = { IosIconBadge(Icons.Rounded.CameraAlt, IosGreenLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PermissionCategory("Camera")) }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Device System Privacy") {
                IosRow(
                    title = "Android Location Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS) }
                )
                IosDivider()
                IosRow(
                    title = "Android Privacy & Permissions",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_PRIVACY_SETTINGS) }
                )
                IosDivider()
                IosRow(
                    title = "Android Security Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_SECURITY_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun LocationServicesScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    val locOn = state.realDevice?.locationEnabled ?: state.locationServicesEnabled
    IosNavigationScaffold(title = "Location Services", backLabel = "Privacy & Security", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "Live GPS status from your device. Tap below to manage system location and per-app permissions.") {
                IosRow(
                    title = "Device Location / GPS",
                    value = if (locOn) "On" else "Off"
                )
                IosDivider()
                IosRow(
                    title = "Open Android Location Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_LOCATION_SOURCE_SETTINGS) }
                )
            }
        }
        if (locOn) {
            item {
                IosInsetGroupedSection(header = "Apps", footer = "Tap an app to cycle between Never, Ask Next Time, and While Using.") {
                    state.appConfigs.forEachIndexed { idx, app ->
                        IosRow(
                            title = app.appName,
                            value = app.locationAccess,
                            showChevron = true,
                            onClick = {
                                val next = when (app.locationAccess) {
                                    "Never" -> "Ask Next Time"
                                    "Ask Next Time" -> "While Using"
                                    else -> "Never"
                                }
                                viewModel.updateAppConfig(app.appId) { it.copy(locationAccess = next) }
                            }
                        )
                        if (idx < state.appConfigs.lastIndex) IosDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "Tracking", backLabel = "Privacy & Security", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(footer = "Allow apps to ask to track your activity across other companies' apps and websites.") {
                IosToggleRow(
                    title = "Allow Apps to Request to Track",
                    checked = state.allowAppsToRequestTrack,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(allowAppsToRequestTrack = v) } }
                )
            }
        }
    }
}

@Composable
fun PermissionCategoryScreen(category: String, state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = category, backLabel = "Privacy & Security", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Apps That Requested Access to $category") {
                state.appConfigs.forEachIndexed { idx, app ->
                    val granted = when (category) {
                        "Camera" -> app.cameraAccess
                        "Microphone" -> app.microphoneAccess
                        "Photos" -> app.photosAccess
                        "Contacts" -> app.contactsAccess
                        else -> app.bluetoothAccess
                    }
                    IosToggleRow(
                        title = app.appName,
                        checked = granted,
                        onCheckedChange = { v ->
                            viewModel.updateAppConfig(app.appId) { cfg ->
                                when (category) {
                                    "Camera" -> cfg.copy(cameraAccess = v)
                                    "Microphone" -> cfg.copy(microphoneAccess = v)
                                    "Photos" -> cfg.copy(photosAccess = v)
                                    "Contacts" -> cfg.copy(contactsAccess = v)
                                    else -> cfg.copy(bluetoothAccess = v)
                                }
                            }
                        }
                    )
                    if (idx < state.appConfigs.lastIndex) IosDivider()
                }
            }
        }
    }
}
