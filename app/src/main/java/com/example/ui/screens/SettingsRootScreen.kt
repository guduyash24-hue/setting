package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.ui.components.IosSearchBar
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosDarkGrayIcon
import com.example.ui.theme.IosGrayIcon
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.IosIndigoLight
import com.example.ui.theme.IosOrangeLight
import com.example.ui.theme.IosPinkLight
import com.example.ui.theme.IosPurpleLight
import com.example.ui.theme.IosRedLight
import com.example.ui.theme.IosTealLight
import com.example.viewmodel.SettingsViewModel

@Composable
fun SettingsRootScreen(
    state: IosSettingsState,
    searchQuery: String,
    viewModel: SettingsViewModel,
    onNavigate: (SettingsRoute) -> Unit
) {
    val searchResults = if (searchQuery.isBlank()) {
        emptyList()
    } else {
        val q = searchQuery.trim().lowercase()
        viewModel.searchIndex.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.keywords.any { it.contains(q) }
        }
    }

    IosNavigationScaffold(
        title = "Settings",
        largeTitle = true
    ) {
        item(key = "root_search_bar") {
            IosSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearchQuery(it) }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (searchQuery.isNotBlank()) {
            item(key = "root_search_results") {
                IosInsetGroupedSection(header = "Top Hits (${searchResults.size})") {
                    if (searchResults.isEmpty()) {
                        IosRow(title = "No Results for \"$searchQuery\"", enabled = false)
                    } else {
                        searchResults.forEachIndexed { idx, hit ->
                            IosRow(
                                title = hit.title,
                                subtitle = hit.subtitle,
                                showChevron = true,
                                onClick = { viewModel.navigateFromSearch(hit.route) }
                            )
                            if (idx < searchResults.lastIndex) IosDivider()
                        }
                    }
                }
            }
            return@IosNavigationScaffold
        }

        // 1. Device & Account Top Profile Card (Real Device Name & OS)
        item(key = "group_apple_account") {
            val dev = state.realDevice
            val displayName = dev?.deviceName ?: state.deviceName
            val displaySub = if (dev != null) {
                "${dev.manufacturerModel} • ${dev.osVersion}"
            } else {
                "Device Profile, Storage, and more"
            }
            val initials = displayName.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .take(2)
                .joinToString("")
                .ifBlank { "MY" }
            IosInsetGroupedSection {
                IosRow(
                    title = displayName,
                    subtitle = displaySub,
                    leading = {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF5E5CE6), Color(0xFF0A84FF)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
                                color = Color.White
                            )
                        }
                    },
                    showChevron = true,
                    testTagName = "root_apple_account",
                    onClick = { onNavigate(SettingsRoute.AppleAccount) }
                )
            }
        }

        // 2. Connectivity Group
        item(key = "group_connectivity") {
            IosInsetGroupedSection {
                IosToggleRow(
                    title = "Airplane Mode",
                    checked = state.airplaneMode,
                    leading = { IosIconBadge(Icons.Rounded.AirplanemodeActive, IosOrangeLight) },
                    onCheckedChange = { viewModel.toggleAirplaneMode(it) },
                    testTagName = "root_airplane_mode_switch"
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Wi-Fi",
                    value = state.connectedWifiSsid,
                    leading = { IosIconBadge(Icons.Rounded.Wifi, IosBlueLight) },
                    showChevron = true,
                    testTagName = "root_wifi",
                    onClick = { onNavigate(SettingsRoute.WiFi) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Bluetooth",
                    value = state.bluetoothSummary,
                    leading = { IosIconBadge(Icons.Rounded.Bluetooth, IosBlueLight) },
                    showChevron = true,
                    testTagName = "root_bluetooth",
                    onClick = { onNavigate(SettingsRoute.Bluetooth) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Mobile Service",
                    value = state.mobileServiceSummary,
                    leading = { IosIconBadge(Icons.Rounded.CellTower, IosGreenLight) },
                    showChevron = true,
                    testTagName = "root_mobile_service",
                    onClick = { onNavigate(SettingsRoute.MobileService) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Personal Hotspot",
                    value = if (state.personalHotspotEnabled) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.WifiTethering, IosGreenLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.PersonalHotspot) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "VPN",
                    value = if (state.vpnConnected) "Connected" else "Not Connected",
                    leading = { IosIconBadge(Icons.Rounded.VpnKey, IosBlueDark) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.Vpn) }
                )
            }
        }

        // 3. Notifications, Sounds & Focus Group
        item(key = "group_notifications_focus") {
            IosInsetGroupedSection {
                IosRow(
                    title = "Notifications",
                    leading = { IosIconBadge(Icons.Rounded.Notifications, IosRedLight) },
                    showChevron = true,
                    testTagName = "root_notifications",
                    onClick = { onNavigate(SettingsRoute.Notifications) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Sounds & Haptics",
                    leading = { IosIconBadge(Icons.Rounded.VolumeUp, IosPinkLight) },
                    showChevron = true,
                    testTagName = "root_sounds",
                    onClick = { onNavigate(SettingsRoute.SoundsAndHaptics) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Focus",
                    value = state.activeFocusName,
                    leading = { IosIconBadge(Icons.Rounded.DarkMode, IosIndigoLight) },
                    showChevron = true,
                    testTagName = "root_focus",
                    onClick = { onNavigate(SettingsRoute.Focus) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Screen Time",
                    leading = { IosIconBadge(Icons.Rounded.HourglassTop, IosIndigoLight) },
                    showChevron = true,
                    testTagName = "root_screen_time",
                    onClick = { onNavigate(SettingsRoute.ScreenTime) }
                )
            }
        }

        // 4. Core System & Customization Group (exact ordering from video)
        item(key = "group_core_system") {
            IosInsetGroupedSection {
                IosRow(
                    title = "General",
                    leading = { IosIconBadge(Icons.Rounded.Settings, IosGrayIcon) },
                    showChevron = true,
                    testTagName = "root_general",
                    onClick = { onNavigate(SettingsRoute.General) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Control Centre",
                    leading = { IosIconBadge(Icons.Rounded.Tune, IosGrayIcon) },
                    showChevron = true,
                    testTagName = "root_control_centre",
                    onClick = { onNavigate(SettingsRoute.ControlCentre) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Display & Brightness",
                    leading = { IosIconBadge(Icons.Rounded.WbSunny, IosBlueLight) },
                    showChevron = true,
                    testTagName = "root_display",
                    onClick = { onNavigate(SettingsRoute.DisplayAndBrightness) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Home Screen & App Library",
                    leading = { IosIconBadge(Icons.Rounded.Apps, IosBlueDark) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.HomeScreenAndAppLibrary) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Accessibility",
                    leading = { IosIconBadge(Icons.Rounded.AccessibilityNew, IosBlueLight) },
                    showChevron = true,
                    testTagName = "root_accessibility",
                    onClick = { onNavigate(SettingsRoute.Accessibility) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Wallpaper",
                    leading = { IosIconBadge(Icons.Rounded.Wallpaper, IosTealLight, gradientEnd = IosBlueDark) },
                    showChevron = true,
                    testTagName = "root_wallpaper",
                    onClick = { onNavigate(SettingsRoute.Wallpaper) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "StandBy",
                    leading = { IosIconBadge(Icons.Rounded.Bedtime, Color(0xFF1C1C1E), iconTint = IosOrangeLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.StandBy) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Siri & Search",
                    leading = { IosIconBadge(Icons.Rounded.AutoAwesome, IosPurpleLight, gradientEnd = IosBlueLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.SiriAndSearch) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Face ID & Passcode",
                    leading = { IosIconBadge(Icons.Rounded.Face, IosGreenLight) },
                    showChevron = true,
                    testTagName = "root_face_id_passcode",
                    onClick = { onNavigate(SettingsRoute.FaceIdAndPasscode) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Emergency SOS",
                    leading = { IosIconBadge(Icons.Rounded.Sos, IosRedLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.EmergencySos) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Exposure Notifications",
                    leading = { IosIconBadge(Icons.Rounded.VerifiedUser, Color(0xFF2C2C2E), iconTint = IosRedLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.ExposureNotifications) }
                )
            }
        }

        // 5. Battery, Privacy & Security Group
        item(key = "group_battery_privacy") {
            IosInsetGroupedSection {
                IosRow(
                    title = "Battery",
                    value = if (state.showBatteryPercentage) "${state.batteryPercent}%" else null,
                    leading = { IosIconBadge(Icons.Rounded.BatteryFull, IosGreenLight) },
                    showChevron = true,
                    testTagName = "root_battery",
                    onClick = { onNavigate(SettingsRoute.Battery) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Privacy & Security",
                    leading = { IosIconBadge(Icons.Rounded.PanTool, IosBlueLight) },
                    showChevron = true,
                    testTagName = "root_privacy",
                    onClick = { onNavigate(SettingsRoute.PrivacyAndSecurity) }
                )
            }
        }

        // 6. App Store, Wallet & Passwords Group
        item(key = "group_store_wallet_passwords") {
            IosInsetGroupedSection {
                IosRow(
                    title = "App Store",
                    leading = { IosIconBadge(Icons.Rounded.Shop, IosBlueLight) },
                    showChevron = true,
                    onClick = { onNavigate(SettingsRoute.AppStore) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Wallet & Apple Pay",
                    leading = { IosIconBadge(Icons.Rounded.AccountBalanceWallet, Color(0xFF1C1C1E)) },
                    showChevron = true,
                    testTagName = "root_wallet",
                    onClick = { onNavigate(SettingsRoute.WalletAndApplePay) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Passwords",
                    leading = { IosIconBadge(Icons.Rounded.Key, IosGrayIcon) },
                    showChevron = true,
                    testTagName = "root_passwords",
                    onClick = { onNavigate(SettingsRoute.Passwords) }
                )
            }
        }

        // 7A. Real User Installed Apps on This Device
        item(key = "group_third_party_apps") {
            val allRealApps = state.realDevice?.installedApps ?: emptyList()
            val userApps = allRealApps.filter { !it.isSystemApp }.take(30)
            if (userApps.isNotEmpty()) {
                IosInsetGroupedSection(header = "Installed Apps (${userApps.size})") {
                    userApps.forEachIndexed { idx, app ->
                        val palette = listOf(IosBlueLight, IosGreenLight, IosOrangeLight, IosPurpleLight, IosTealLight, IosPinkLight, IosIndigoLight)
                        val badgeColor = palette[kotlin.math.abs(app.packageName.hashCode()) % palette.size]
                        IosRow(
                            title = app.appName,
                            value = "v${app.versionName}",
                            leading = { IosIconBadge(Icons.Rounded.Apps, badgeColor) },
                            showChevron = true,
                            onClick = { onNavigate(SettingsRoute.InstalledAppDetail(app.packageName, app.appName)) }
                        )
                        if (idx < userApps.lastIndex) IosDivider(58.dp)
                    }
                }
            }
        }

        // 7B. Real System Apps on This Device
        item(key = "group_system_apps") {
            val allRealApps = state.realDevice?.installedApps ?: emptyList()
            val sysApps = allRealApps.filter { it.isSystemApp }.take(25)
            if (sysApps.isNotEmpty()) {
                IosInsetGroupedSection(header = "System Apps (${sysApps.size})") {
                    sysApps.forEachIndexed { idx, app ->
                        IosRow(
                            title = app.appName,
                            value = "${app.apkSizeMb} MB",
                            leading = { IosIconBadge(Icons.Rounded.Settings, IosDarkGrayIcon) },
                            showChevron = true,
                            onClick = { onNavigate(SettingsRoute.InstalledAppDetail(app.packageName, app.appName)) }
                        )
                        if (idx < sysApps.lastIndex) IosDivider(58.dp)
                    }
                }
            }
        }
    }
}
