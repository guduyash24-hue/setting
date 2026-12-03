package com.example.model

import androidx.compose.ui.graphics.Color

data class GesturePoint(val xNorm: Float, val yNorm: Float, val timeMs: Long)

data class CustomGesture(
    val id: String,
    val name: String,
    val strokes: List<List<GesturePoint>>
)

data class WifiNetwork(
    val ssid: String,
    val secured: Boolean,
    val signalBars: Int,
    val connected: Boolean = false
)

data class BluetoothDevice(
    val id: String,
    val name: String,
    val connected: Boolean,
    val batteryPercent: Int? = null,
    val deviceType: String = "Audio"
)

data class VpnProfile(
    val id: String,
    val name: String,
    val protocol: String,
    val server: String,
    val selected: Boolean
)

data class AppNotificationSetting(
    val appId: String,
    val appName: String,
    val allowNotifications: Boolean = true,
    val lockScreen: Boolean = true,
    val notificationCentre: Boolean = true,
    val banners: Boolean = true,
    val sounds: Boolean = true,
    val badges: Boolean = true
)

data class FocusModeConfig(
    val id: String,
    val name: String,
    val active: Boolean = false,
    val allowedPeople: List<String> = listOf("Mom", "Alex", "Jordan"),
    val allowedApps: List<String> = listOf("Phone", "Messages", "Calendar"),
    val scheduleEnabled: Boolean = false,
    val scheduleSummary: String = "10:00 PM – 7:00 AM",
    val focusFilterDarkMode: Boolean = false
)

data class AppStorageItem(
    val id: String,
    val name: String,
    val category: String, // "Apps", "Photos", "Media", "Messages"
    val appSizeMb: Int,
    val dataSizeMb: Int,
    val offloaded: Boolean = false,
    val lastUsed: String = "Today"
)

data class ControlCentreItem(
    val id: String,
    val name: String,
    val included: Boolean
)

data class WallpaperPreset(
    val id: String,
    val name: String,
    val category: String,
    val startColor: Long,
    val midColor: Long,
    val endColor: Long,
    val clockStyle: String = "SF Pro Rounded"
)

data class SavedPassword(
    val id: String,
    val site: String,
    val username: String,
    val password: String,
    val lastUpdated: String = "Today"
)

data class WalletCard(
    val id: String,
    val title: String,
    val lastFour: String,
    val network: String,
    val startColor: Long,
    val endColor: Long,
    val isExpressTransit: Boolean = false
)

data class AppSettingsConfig(
    val appId: String,
    val appName: String,
    val isSystemApp: Boolean,
    val locationAccess: String = "While Using", // Never, Ask Next Time, While Using
    val photosAccess: Boolean = true,
    val cameraAccess: Boolean = true,
    val microphoneAccess: Boolean = true,
    val contactsAccess: Boolean = true,
    val bluetoothAccess: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val mobileDataEnabled: Boolean = true,
    val backgroundRefresh: Boolean = true,
    val preferredLanguage: String = "English",
    // Safari specific
    val safariSearchEngine: String = "Google",
    val safariBlockPopups: Boolean = true,
    val safariPreventTracking: Boolean = true,
    // Camera specific
    val cameraFormat: String = "High Efficiency",
    val cameraVideoRes: String = "4K at 60 fps",
    val cameraGrid: Boolean = true,
    val cameraMirrorFront: Boolean = true
)

data class SearchEntry(
    val title: String,
    val subtitle: String,
    val keywords: List<String>,
    val route: SettingsRoute
)

data class HudBanner(
    val title: String,
    val subtitle: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

data class IosSettingsState(
    // Appearance & Display
    val darkMode: Boolean = true, // Matches attached video dark mode by default
    val brightness: Float = 0.78f,
    val trueTone: Boolean = true,
    val nightShiftScheduled: Boolean = false,
    val nightShiftManualUntilTomorrow: Boolean = false,
    val nightShiftWarmth: Float = 0.45f,
    val autoLock: String = "1 Minute",
    val raiseToWake: Boolean = true,
    val textSizeScale: Float = 1.0f,
    val boldText: Boolean = false,

    // Apple Account & iCloud
    val appleAccountName: String = "Alex Rivera",
    val appleAccountEmail: String = "alex.rivera@icloud.com",
    val icloudDrive: Boolean = true,
    val icloudPhotos: Boolean = true,
    val icloudBackup: Boolean = true,
    val findMyIphone: Boolean = true,
    val shareMyLocation: Boolean = true,

    // Connectivity
    val airplaneMode: Boolean = false,
    val wifiEnabled: Boolean = true,
    val wifiNetworks: List<WifiNetwork> = listOf(
        WifiNetwork("ICC.49 Mahim;fizz", secured = true, signalBars = 3, connected = true),
        WifiNetwork("Apple Store 5G", secured = false, signalBars = 3, connected = false),
        WifiNetwork("Studio_Fiber_6E", secured = true, signalBars = 3, connected = false),
        WifiNetwork("HomeNet-5GHz", secured = true, signalBars = 2, connected = false),
        WifiNetwork("Cafe_Guest", secured = false, signalBars = 1, connected = false)
    ),
    val askToJoinNetworks: String = "Notify",
    val autoJoinHotspot: String = "Ask to Join",

    val bluetoothEnabled: Boolean = true,
    val bluetoothDevices: List<BluetoothDevice> = listOf(
        BluetoothDevice("airpods", "AirPods Pro (2nd Gen)", connected = false, batteryPercent = 92, deviceType = "Headphones"),
        BluetoothDevice("watch", "Apple Watch Ultra 2", connected = false, batteryPercent = 84, deviceType = "Watch"),
        BluetoothDevice("speaker", "HomePod mini", connected = false, batteryPercent = null, deviceType = "Speaker")
    ),

    val mobileDataEnabled: Boolean = false, // Matches video "Mobile Service Off"
    val mobileVoiceDataMode: String = "5G Auto",
    val dataRoaming: Boolean = false,
    val personalHotspotEnabled: Boolean = false,
    val personalHotspotPassword: String = "swift-ocean-8492",
    val simPinEnabled: Boolean = false,

    val vpnConnected: Boolean = false,
    val vpnProfiles: List<VpnProfile> = listOf(
        VpnProfile("wg_home", "WireGuard — Home", "WireGuard", "vpn.rivera.net", true),
        VpnProfile("ikev2_work", "Corporate IKEv2", "IKEv2", "gateway.studio.io", false)
    ),

    // Notifications, Sounds & Focus
    val notificationDisplayAs: String = "Stack", // Count, Stack, List
    val scheduledSummary: Boolean = false,
    val siriNotificationSuggestions: Boolean = true,
    val appNotifications: List<AppNotificationSetting> = listOf(
        AppNotificationSetting("messages", "Messages"),
        AppNotificationSetting("mail", "Mail"),
        AppNotificationSetting("whatsapp", "WhatsApp"),
        AppNotificationSetting("instagram", "Instagram"),
        AppNotificationSetting("youtube", "YouTube"),
        AppNotificationSetting("calendar", "Calendar")
    ),

    val ringerVolume: Float = 0.72f,
    val changeWithButtons: Boolean = true,
    val hapticsMode: String = "Always Play",
    val selectedRingtone: String = "Reflection",
    val selectedTextTone: String = "Note",
    val keyboardFeedbackSound: Boolean = true,
    val keyboardFeedbackHaptic: Boolean = true,
    val lockSound: Boolean = true,

    val focusModes: List<FocusModeConfig> = listOf(
        FocusModeConfig("dnd", "Do Not Disturb", active = false, scheduleSummary = "11:00 PM – 7:00 AM"),
        FocusModeConfig("personal", "Personal", active = false, scheduleSummary = "Weekends"),
        FocusModeConfig("sleep", "Sleep", active = false, scheduleSummary = "10:30 PM – 6:30 AM"),
        FocusModeConfig("work", "Work", active = false, scheduleSummary = "9:00 AM – 5:30 PM")
    ),

    val screenTimeEnabled: Boolean = true,
    val downtimeEnabled: Boolean = false,
    val appLimitsEnabled: Boolean = true,
    val communicationLimitsEnabled: Boolean = false,
    val contentPrivacyRestrictions: Boolean = false,

    // General
    val deviceName: String = "iPhone 16 Pro",
    val iosVersion: String = "18.3.1",
    val autoDownloadUpdates: Boolean = true,
    val autoInstallUpdates: Boolean = true,
    val securityResponses: Boolean = true,
    val updateStatus: String = "UpToDate", // Checking, Available, Downloading, Installing, UpToDate
    val updateProgress: Float = 0f,
    val airdropMode: String = "Contacts Only", // Receiving Off, Contacts Only, Everyone for 10 Minutes
    val autoAirPlay: String = "Ask",
    val handoffEnabled: Boolean = true,
    val startPipAutomatically: Boolean = true,
    val storageApps: List<AppStorageItem> = listOf(
        AppStorageItem("photos", "Photos", "Photos", 420, 28400, lastUsed = "Today"),
        AppStorageItem("youtube", "YouTube", "Apps", 380, 4620, lastUsed = "Today"),
        AppStorageItem("whatsapp", "WhatsApp", "Apps", 260, 6180, lastUsed = "Today"),
        AppStorageItem("instagram", "Instagram", "Apps", 310, 3840, lastUsed = "Today"),
        AppStorageItem("music", "Apple Music", "Media", 190, 9450, lastUsed = "Yesterday"),
        AppStorageItem("messages", "Messages", "Messages", 110, 5200, lastUsed = "Today"),
        AppStorageItem("safari", "Safari", "Apps", 95, 1140, lastUsed = "Today"),
        AppStorageItem("maps", "Maps", "Apps", 140, 2100, lastUsed = "2 days ago")
    ),
    val backgroundAppRefreshMode: String = "Wi-Fi & Mobile Data",
    val use24HourTime: Boolean = false,
    val setDateTimeAutomatically: Boolean = true,
    val autoCorrection: Boolean = true,
    val predictiveText: Boolean = true,
    val autoCapitalisation: Boolean = true,
    val smartPunctuation: Boolean = true,
    val installedKeyboards: List<String> = listOf("English (UK)", "Emoji"),
    val preferredLanguage: String = "English (UK)",
    val region: String = "United Kingdom",

    // Control Centre
    val controlCentreItems: List<ControlCentreItem> = listOf(
        ControlCentreItem("flashlight", "Flashlight", included = true),
        ControlCentreItem("timer", "Timer", included = true),
        ControlCentreItem("calculator", "Calculator", included = true),
        ControlCentreItem("camera", "Camera", included = true),
        ControlCentreItem("screen_rec", "Screen Recording", included = true),
        ControlCentreItem("dark_mode", "Dark Mode", included = false),
        ControlCentreItem("low_power", "Low Power Mode", included = false),
        ControlCentreItem("shazam", "Music Recognition", included = false),
        ControlCentreItem("wallet", "Wallet", included = false),
        ControlCentreItem("voice_memos", "Voice Memos", included = false),
        ControlCentreItem("notes", "Notes", included = false)
    ),

    // Home Screen & App Library
    val newAppsDestination: String = "Add to Home Screen",
    val showBadgesInAppLibrary: Boolean = true,
    val showSearchOnHomeScreen: Boolean = true,

    // Accessibility (Exact Video Structure)
    val voiceOverEnabled: Boolean = false,
    val zoomEnabled: Boolean = false,
    val buttonShapes: Boolean = false,
    val reduceTransparency: Boolean = false,
    val increaseContrast: Boolean = false,
    val smartInvert: Boolean = false,
    val reduceMotion: Boolean = false,
    val autoPlayVideoPreviews: Boolean = true,
    val speakSelection: Boolean = false,
    val speakScreen: Boolean = false,
    val audioDescriptions: Boolean = false,

    // Accessibility -> Touch & AssistiveTouch (Exact Video Defaults!)
    val assistiveTouchEnabled: Boolean = true, // Matches video "AssistiveTouch On" with floating dot!
    val reachabilityEnabled: Boolean = true,
    val hapticTouchDuration: String = "Default", // Fast, Default, Slow
    val touchAccommodationsEnabled: Boolean = false,
    val holdDurationEnabled: Boolean = false,
    val tapToWakeEnabled: Boolean = true,
    val shakeToUndoEnabled: Boolean = true,

    // AssistiveTouch Detail
    val assistiveTopLevelIcons: List<String> = listOf(
        "Notification Centre",
        "Custom",
        "Device",
        "Home",
        "Control Centre",
        "Siri"
    ),
    val assistiveSingleTapAction: String = "Open Menu",
    val assistiveDoubleTapAction: String = "None",
    val assistiveLongPressAction: String = "Open Menu",
    val assistiveIdleOpacity: Float = 0.40f, // Matches video "40%"!
    val customGestures: List<CustomGesture> = listOf(
        CustomGesture(
            id = "gesture_panel",
            name = "panel",
            strokes = listOf(
                listOf(
                    GesturePoint(0.72f, 0.78f, 0L),
                    GesturePoint(0.72f, 0.65f, 110L),
                    GesturePoint(0.72f, 0.51f, 220L),
                    GesturePoint(0.72f, 0.37f, 330L),
                    GesturePoint(0.72f, 0.24f, 440L)
                ),
                listOf(
                    GesturePoint(0.78f, 0.80f, 0L),
                    GesturePoint(0.78f, 0.67f, 110L),
                    GesturePoint(0.78f, 0.53f, 220L),
                    GesturePoint(0.78f, 0.39f, 330L),
                    GesturePoint(0.78f, 0.26f, 440L)
                ),
                listOf(
                    GesturePoint(0.84f, 0.79f, 0L),
                    GesturePoint(0.84f, 0.66f, 110L),
                    GesturePoint(0.84f, 0.52f, 220L),
                    GesturePoint(0.84f, 0.38f, 330L),
                    GesturePoint(0.84f, 0.25f, 440L)
                ),
                listOf(
                    GesturePoint(0.90f, 0.81f, 0L),
                    GesturePoint(0.90f, 0.68f, 110L),
                    GesturePoint(0.90f, 0.54f, 220L),
                    GesturePoint(0.90f, 0.40f, 330L),
                    GesturePoint(0.90f, 0.27f, 440L)
                )
            )
        )
    ),
    val draftGestureStrokes: List<List<GesturePoint>> = emptyList(),
    val showNewGestureModal: Boolean = false,
    val replayingGesture: CustomGesture? = null,
    val armedCustomGesture: CustomGesture? = null,

    // Other Physical & Motor
    val requireAttentionForFaceId: Boolean = true,
    val attentionAwareFeatures: Boolean = true,
    val switchControlEnabled: Boolean = false,
    val voiceControlEnabled: Boolean = false,
    val sideButtonClickSpeed: String = "Default", // Default, Slow, Slowest

    // Wallpaper
    val wallpapers: List<WallpaperPreset> = listOf(
        WallpaperPreset("desert_titanium", "Desert Titanium", "Collections", 0xFF1F1C2C, 0xFF928DAB, 0xFFD9A773),
        WallpaperPreset("midnight_aurora", "Midnight Aurora", "Weather & Astronomy", 0xFF06112B, 0xFF1B4F72, 0xFF48C9B0),
        WallpaperPreset("solar_flare", "Solar Flare", "Colour", 0xFF2B1055, 0xFFD9468F, 0xFFFF9F43),
        WallpaperPreset("ios_wave", "Ocean Depth", "Collections", 0xFF0A2463, 0xFF1E6091, 0xFF64D2FF),
        WallpaperPreset("obsidian_prism", "Obsidian Prism", "Unity", 0xFF0D0D0F, 0xFF2C2C34, 0xFF5E5CE6)
    ),
    val activeWallpaperId: String = "midnight_aurora",

    // StandBy
    val standByEnabled: Boolean = true,
    val standByNightMode: Boolean = true,
    val standByDisplayTurnOff: String = "Automatically",

    // Siri & Search
    val listenForSiri: String = "\"Siri\" or \"Hey Siri\"",
    val pressSideButtonForSiri: Boolean = true,
    val siriLanguage: String = "English (United Kingdom)",
    val siriVoice: String = "British (Voice 2)",
    val siriSuggestionsBeforeSearching: Boolean = true,
    val siriSuggestionsInLookUp: Boolean = true,

    // Face ID & Passcode
    val passcodeValue: String = "123456",
    val passcodeEnabled: Boolean = true,
    val faceIdUnlockIphone: Boolean = true,
    val faceIdItunesAppStore: Boolean = true,
    val faceIdWalletApplePay: Boolean = true,
    val faceIdPasswordAutoFill: Boolean = true,

    // Emergency SOS
    val sosHoldAndRelease: Boolean = true,
    val sosFiveButtonPresses: Boolean = true,
    val crashDetectionCall: Boolean = true,
    val exposureNotificationsActive: Boolean = false,

    // Battery
    val batteryPercent: Int = 84,
    val showBatteryPercentage: Boolean = true,
    val lowPowerMode: Boolean = false,
    val batteryMaxCapacity: Int = 97,
    val optimizedBatteryCharging: Boolean = true,
    val batteryChargeLimit: String = "Optimised Battery Charging",
    val batteryTab: String = "24 Hours", // 24 Hours, 10 Days

    // Privacy & Security
    val locationServicesEnabled: Boolean = true,
    val allowAppsToRequestTrack: Boolean = false,
    val lockdownModeEnabled: Boolean = false,

    // App Store
    val appStoreAutoApps: Boolean = true,
    val appStoreAutoUpdates: Boolean = true,
    val appStoreInAppContent: Boolean = true,
    val appStoreMobileDownloadRule: String = "Ask If Over 200 MB",
    val appStoreVideoAutoplay: String = "On",
    val appStoreInAppRatings: Boolean = true,

    // Wallet & Apple Pay
    val walletCards: List<WalletCard> = listOf(
        WalletCard("apple_card", "Apple Card", "4821", "Titanium", 0xFFE5E5EA, 0xFFB8B8C0),
        WalletCard("sapphire", "Sapphire Reserve", "9042", "Visa Infinite", 0xFF0D1B4C, 0xFF284B8C, isExpressTransit = true)
    ),
    val walletDoubleClickSideButton: Boolean = true,

    // Passwords
    val savedPasswords: List<SavedPassword> = listOf(
        SavedPassword("pw1", "apple.com", "alex.rivera@icloud.com", "Apl!94xK#2026"),
        SavedPassword("pw2", "github.com", "arivera-dev", "Gh$88mQ_71zP"),
        SavedPassword("pw3", "netflix.com", "alex.rivera@icloud.com", "Flix#2026Stream"),
        SavedPassword("pw4", "spotify.com", "alex.r", "Spt!Music904")
    ),

    // System & Third-party Apps
    val appConfigs: List<AppSettingsConfig> = listOf(
        AppSettingsConfig("safari", "Safari", isSystemApp = true),
        AppSettingsConfig("camera", "Camera", isSystemApp = true),
        AppSettingsConfig("photos", "Photos", isSystemApp = true),
        AppSettingsConfig("messages", "Messages", isSystemApp = true),
        AppSettingsConfig("phone", "Phone", isSystemApp = true),
        AppSettingsConfig("mail", "Mail", isSystemApp = true),
        AppSettingsConfig("maps", "Maps", isSystemApp = true),
        AppSettingsConfig("music", "Music", isSystemApp = true),
        AppSettingsConfig("whatsapp", "WhatsApp", isSystemApp = false),
        AppSettingsConfig("instagram", "Instagram", isSystemApp = false),
        AppSettingsConfig("youtube", "YouTube", isSystemApp = false)
    ),

    // Transient system HUD feedback (Screenshot, Siri, Lock Screen, Gesture Replay, etc.)
    val hudBanner: HudBanner? = null,

    // Real Android Device Telemetry Snapshot
    val realDevice: com.example.data.RealDeviceSnapshot? = null
) {
    val connectedWifiSsid: String
        get() = realDevice?.wifiSsid ?: if (airplaneMode || !wifiEnabled) "Off"
        else wifiNetworks.firstOrNull { it.connected }?.ssid ?: "Not Connected"

    val bluetoothSummary: String
        get() = realDevice?.let { d ->
            when {
                d.airplaneModeOn || !d.bluetoothEnabled -> "Off"
                d.pairedBluetoothDevices.isNotEmpty() -> "${d.pairedBluetoothDevices.size} Paired"
                else -> "On"
            }
        } ?: if (airplaneMode || !bluetoothEnabled) "Off" else "On"

    val mobileServiceSummary: String
        get() = realDevice?.let { d ->
            when {
                d.airplaneModeOn -> "Off"
                d.mobileConnected -> d.carrierName
                else -> d.carrierName
            }
        } ?: if (airplaneMode || !mobileDataEnabled) "Off" else mobileVoiceDataMode

    val activeFocusName: String?
        get() = focusModes.firstOrNull { it.active }?.name

    val activeWallpaper: WallpaperPreset
        get() = wallpapers.firstOrNull { it.id == activeWallpaperId } ?: wallpapers.first()
}
