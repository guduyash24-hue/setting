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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Subscriptions
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BluetoothDevice
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.model.WifiNetwork
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDialogTextField
import com.example.ui.components.IosDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.IosOrangeLight
import com.example.ui.theme.IosPurpleLight
import com.example.ui.theme.IosRedLight
import com.example.ui.theme.IosTealLight
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun AppleAccountScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    var showSignOutAlert by remember { mutableStateOf(false) }

    IosNavigationScaffold(
        title = "Apple Account",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF5E5CE6), Color(0xFF0A84FF)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.appleAccountName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString(""),
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 32.sp),
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = state.appleAccountName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.primaryText
                )
                Text(
                    text = state.appleAccountEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.secondaryText
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Sign-In & Security",
                    leading = { IosIconBadge(Icons.Rounded.Security, IosBlueLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AppleAccountDetail("Sign-In & Security")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Payment & Shipping",
                    leading = { IosIconBadge(Icons.Rounded.CreditCard, IosOrangeLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AppleAccountDetail("Payment & Shipping")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Subscriptions",
                    value = "3 Active",
                    leading = { IosIconBadge(Icons.Rounded.Subscriptions, IosPurpleLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AppleAccountDetail("Subscriptions")) }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "iCloud",
                    value = "200 GB",
                    leading = { IosIconBadge(Icons.Rounded.Cloud, IosTealLight) },
                    showChevron = true,
                    testTagName = "apple_account_icloud",
                    onClick = { viewModel.push(SettingsRoute.ICloud) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Find My",
                    value = if (state.findMyIphone) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.LocationOn, IosGreenLight) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AppleAccountDetail("Find My")) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Family Sharing",
                    value = "Set Up",
                    leading = { IosIconBadge(Icons.Rounded.Group, IosBlueDark) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.AppleAccountDetail("Family Sharing")) }
                )
            }
        }

        item {
            val dev = state.realDevice
            IosInsetGroupedSection(header = "This Device") {
                IosRow(
                    title = dev?.deviceName ?: state.deviceName,
                    subtitle = "${dev?.manufacturerModel ?: "Android Device"} • ${dev?.osVersion ?: state.iosVersion}",
                    leading = { Icon(Icons.Rounded.PhoneIphone, null, tint = colors.secondaryText) },
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.About) }
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Android Accounts & Sync",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_SYNC_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun ICloudScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    IosNavigationScaffold(
        title = "iCloud",
        backLabel = "Apple Account",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Storage") {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("iCloud+", style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                        Text("118.4 GB of 200 GB Used", style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.separator)
                    ) {
                        Box(modifier = Modifier.weight(0.32f).height(12.dp).background(IosOrangeLight))
                        Box(modifier = Modifier.weight(0.16f).height(12.dp).background(IosBlueLight))
                        Box(modifier = Modifier.weight(0.11f).height(12.dp).background(IosGreenLight))
                        Box(modifier = Modifier.weight(0.41f).height(12.dp).background(Color.Transparent))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        StorageLegendDot("Photos", IosOrangeLight)
                        StorageLegendDot("Backups", IosBlueLight)
                        StorageLegendDot("Docs", IosGreenLight)
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection(header = "Saved to iCloud") {
                IosToggleRow(
                    title = "iCloud Drive",
                    checked = state.icloudDrive,
                    leading = { IosIconBadge(Icons.Rounded.Folder, IosBlueLight) },
                    onCheckedChange = { v -> viewModel.updateState { it.copy(icloudDrive = v) } }
                )
                IosDivider(58.dp)
                IosToggleRow(
                    title = "Photos",
                    checked = state.icloudPhotos,
                    leading = { IosIconBadge(Icons.Rounded.PhotoLibrary, IosOrangeLight) },
                    onCheckedChange = { v -> viewModel.updateState { it.copy(icloudPhotos = v) } }
                )
                IosDivider(58.dp)
                IosToggleRow(
                    title = "iCloud Backup",
                    checked = state.icloudBackup,
                    leading = { IosIconBadge(Icons.Rounded.Backup, IosGreenLight) },
                    onCheckedChange = { v -> viewModel.updateState { it.copy(icloudBackup = v) } }
                )
                IosDivider()
                IosRow(
                    title = "Back Up Now",
                    titleColor = colors.accent,
                    onClick = { viewModel.showHud("iCloud Backup", "Last successful backup: Just now") }
                )
            }
        }
    }
}

@Composable
fun AppleAccountDetailScreen(
    section: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = section,
        backLabel = "Apple Account",
        onBack = { viewModel.pop() }
    ) {
        item {
            when (section) {
                "Sign-In & Security" -> {
                    IosInsetGroupedSection(header = "Email & Phone Numbers") {
                        IosRow("Apple Account", value = state.appleAccountEmail)
                        IosDivider()
                        IosRow("Two-Factor Authentication", value = "On")
                        IosDivider()
                        IosRow("Recovery Contact", value = "Configured")
                    }
                }
                "Payment & Shipping" -> {
                    IosInsetGroupedSection(header = "Payment Methods") {
                        IosRow("Apple Card •••• 4821", subtitle = "Default Payment Method")
                        IosDivider()
                        IosRow("Sapphire Reserve •••• 9042", subtitle = "Visa Infinite")
                    }
                }
                "Subscriptions" -> {
                    IosInsetGroupedSection(header = "Active") {
                        IosRow("iCloud+ 200 GB", subtitle = "Renews 15 Jan 2027", value = "£2.99/mo")
                        IosDivider()
                        IosRow("Apple Music", subtitle = "Individual Plan", value = "£10.99/mo")
                        IosDivider()
                        IosRow("Apple TV+", subtitle = "Monthly", value = "£8.99/mo")
                    }
                }
                "Find My" -> {
                    IosInsetGroupedSection {
                        IosToggleRow("Find My iPhone", state.findMyIphone, { v -> viewModel.updateState { it.copy(findMyIphone = v) } })
                        IosDivider()
                        IosToggleRow("Share My Location", state.shareMyLocation, { v -> viewModel.updateState { it.copy(shareMyLocation = v) } })
                    }
                }
                else -> {
                    IosInsetGroupedSection(footer = "Share Apple Music, Apple TV+, iCloud+ storage and App Store purchases with up to five family members.") {
                        IosRow("Set Up Your Family", titleColor = LocalIosColors.current.accent, onClick = {
                            viewModel.showHud("Family Sharing", "Invitation ready to send")
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun WiFiSettingsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice

    IosNavigationScaffold(
        title = "Wi-Fi",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                footer = "Android manages Wi-Fi radio switching through the system Wi-Fi panel. Tap below to toggle Wi-Fi or join a real network."
            ) {
                IosRow(
                    title = "Wi-Fi",
                    value = if (dev?.wifiEnabled == true) "On" else "Off",
                    showChevron = true,
                    testTagName = "wifi_master_switch",
                    onClick = { viewModel.openWifiSystemPanel() }
                )
                IosDivider()
                IosRow(
                    title = "Network",
                    value = dev?.wifiSsid ?: state.connectedWifiSsid,
                    checked = dev?.wifiConnected == true
                )
                IosDivider()
                IosRow(
                    title = "IP Address",
                    value = dev?.ipAddress ?: "Not Connected"
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "System Controls") {
                IosRow(
                    title = "Open Wi-Fi Network Picker",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openWifiSystemPanel() }
                )
                IosDivider()
                IosRow(
                    title = "Open Full Android Wi-Fi Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_WIFI_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun BluetoothSettingsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice
    val btPermLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshDeviceSnapshot()
    }

    IosNavigationScaffold(
        title = "Bluetooth",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                footer = "Device name: \"${dev?.deviceName ?: state.deviceName}\"."
            ) {
                IosRow(
                    title = "Bluetooth",
                    value = if (dev?.bluetoothEnabled == true) "On" else "Off",
                    showChevron = true,
                    testTagName = "bluetooth_master_switch",
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS) }
                )
            }
        }

        if (dev?.bluetoothPermissionGranted == false && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            item {
                IosInsetGroupedSection(footer = "Allow Nearby Devices permission to display your real paired Bluetooth devices.") {
                    IosRow(
                        title = "Show Real Paired Devices",
                        titleColor = colors.accent,
                        showChevron = true,
                        onClick = { btPermLauncher.launch(android.Manifest.permission.BLUETOOTH_CONNECT) }
                    )
                }
            }
        }

        item {
            val paired = dev?.pairedBluetoothDevices ?: emptyList()
            IosInsetGroupedSection(header = "My Paired Devices (${paired.size})") {
                if (paired.isEmpty()) {
                    IosRow(
                        title = if (dev?.bluetoothEnabled == true) "No paired devices found" else "Turn on Bluetooth to see paired devices",
                        enabled = false
                    )
                } else {
                    paired.forEachIndexed { idx, device ->
                        IosRow(
                            title = device.name,
                            subtitle = device.id,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS) }
                        )
                        if (idx < paired.lastIndex) IosDivider()
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Pair New Device in Android Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun MobileServiceScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice

    IosNavigationScaffold(
        title = "Mobile Service",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "SIM & Network") {
                IosRow("Carrier", value = dev?.carrierName ?: "Unavailable")
                IosDivider()
                IosRow("Mobile Data", value = if (dev?.mobileConnected == true) "Active" else "Standby")
                IosDivider()
                IosRow(
                    title = "Open Android Mobile Network Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS) }
                )
                IosDivider()
                IosRow(
                    title = "Personal Hotspot & Tethering",
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.PersonalHotspot) }
                )
            }
        }
    }
}

@Composable
fun PersonalHotspotScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    IosNavigationScaffold(
        title = "Personal Hotspot",
        backLabel = "Mobile Service",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(footer = "Opens your device's native Android Hotspot & Tethering settings.") {
                IosRow(
                    title = "Open Android Hotspot Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_WIRELESS_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun VpnSettingsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val dev = state.realDevice
    IosNavigationScaffold(
        title = "VPN",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Device VPN") {
                IosRow(
                    title = "VPN Status",
                    value = if (dev?.vpnActive == true) "Connected" else "Not Connected"
                )
                IosDivider()
                IosRow(
                    title = "Manage Android VPN Profiles",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_VPN_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun StorageLegendDot(label: String, color: Color) {
    val colors = LocalIosColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondaryText)
    }
}
