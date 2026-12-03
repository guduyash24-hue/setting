package com.example.model

sealed class SettingsRoute(val routeId: String, val title: String) {
    // Root
    data object Root : SettingsRoute("root", "Settings")

    // 1. Apple Account
    data object AppleAccount : SettingsRoute("apple_account", "Apple Account")
    data object ICloud : SettingsRoute("icloud", "iCloud")
    data object AppleAccountSub : SettingsRoute("apple_account_sub", "Account") {
        // Used for detail sub-pages via AppleAccountDetail
    }
    data class AppleAccountDetail(val section: String) : SettingsRoute("apple_account_$section", section)

    // 2. Connectivity
    data object WiFi : SettingsRoute("wifi", "Wi-Fi")
    data object Bluetooth : SettingsRoute("bluetooth", "Bluetooth")
    data object MobileService : SettingsRoute("mobile_service", "Mobile Service")
    data object PersonalHotspot : SettingsRoute("personal_hotspot", "Personal Hotspot")
    data object Vpn : SettingsRoute("vpn", "VPN")

    // 3. Notifications, Sounds & Focus
    data object Notifications : SettingsRoute("notifications", "Notifications")
    data class AppNotificationDetail(val appId: String, val appName: String) :
        SettingsRoute("notif_$appId", appName)
    data object SoundsAndHaptics : SettingsRoute("sounds_haptics", "Sounds & Haptics")
    data class TonePicker(val isRingtone: Boolean) :
        SettingsRoute(if (isRingtone) "ringtone_picker" else "text_tone_picker", if (isRingtone) "Ringtone" else "Text Tone")
    data object Focus : SettingsRoute("focus", "Focus")
    data class FocusDetail(val focusId: String, val focusName: String) :
        SettingsRoute("focus_$focusId", focusName)
    data object ScreenTime : SettingsRoute("screen_time", "Screen Time")

    // 4. Core System & Customization
    data object General : SettingsRoute("general", "General")
    data object About : SettingsRoute("about", "About")
    data object SoftwareUpdate : SettingsRoute("software_update", "Software Update")
    data object AirDrop : SettingsRoute("airdrop", "AirDrop")
    data object AirPlayContinuity : SettingsRoute("airplay", "AirPlay & Continuity")
    data object PictureInPicture : SettingsRoute("pip", "Picture in Picture")
    data object CarPlay : SettingsRoute("carplay", "CarPlay")
    data object IPhoneStorage : SettingsRoute("iphone_storage", "iPhone Storage")
    data object BackgroundAppRefresh : SettingsRoute("bg_refresh", "Background App Refresh")
    data object DateAndTime : SettingsRoute("date_time", "Date & Time")
    data object Keyboard : SettingsRoute("keyboard", "Keyboard")
    data object Fonts : SettingsRoute("fonts", "Fonts")
    data object LanguageAndRegion : SettingsRoute("language_region", "Language & Region")
    data object TransferOrReset : SettingsRoute("transfer_reset", "Transfer or Reset iPhone")

    data object ControlCentre : SettingsRoute("control_centre", "Control Centre")
    data object DisplayAndBrightness : SettingsRoute("display_brightness", "Display & Brightness")
    data object NightShift : SettingsRoute("night_shift", "Night Shift")
    data object AutoLock : SettingsRoute("auto_lock", "Auto-Lock")
    data object TextSize : SettingsRoute("text_size", "Text Size")
    data object HomeScreenAndAppLibrary : SettingsRoute("home_screen", "Home Screen & App Library")

    // Accessibility & Exact Video Multi-Level Tree
    data object Accessibility : SettingsRoute("accessibility", "Accessibility")
    data object VoiceOver : SettingsRoute("voiceover", "VoiceOver")
    data object Zoom : SettingsRoute("zoom", "Zoom")
    data object DisplayAndTextSize : SettingsRoute("display_text_size", "Display & Text Size")
    data object Motion : SettingsRoute("motion", "Motion")
    data object SpokenContent : SettingsRoute("spoken_content", "Spoken Content")
    data object AudioDescriptions : SettingsRoute("audio_descriptions", "Audio Descriptions")
    data object Touch : SettingsRoute("touch", "Touch")
    data object AssistiveTouch : SettingsRoute("assistive_touch", "AssistiveTouch")
    data object CustomiseTopLevelMenu : SettingsRoute("customise_top_menu", "Customise Top Level Menu")
    data class CustomActionPicker(val triggerType: String) :
        SettingsRoute("custom_action_$triggerType", triggerType)
    data object IdleOpacity : SettingsRoute("idle_opacity", "Idle Opacity")
    data object HapticTouch : SettingsRoute("haptic_touch", "Haptic Touch")
    data object TouchAccommodations : SettingsRoute("touch_accommodations", "Touch Accommodations")
    data object FaceIdAndAttention : SettingsRoute("face_id_attention", "Face ID & Attention")
    data object SwitchControl : SettingsRoute("switch_control", "Switch Control")
    data object VoiceControl : SettingsRoute("voice_control", "Voice Control")
    data object SideButton : SettingsRoute("side_button", "Side Button")
    data object ControlNearbyDevices : SettingsRoute("control_nearby", "Control Nearby Devices")

    data object Wallpaper : SettingsRoute("wallpaper", "Wallpaper")
    data object StandBy : SettingsRoute("standby", "StandBy")
    data object SiriAndSearch : SettingsRoute("siri_search", "Siri & Search")
    data object FaceIdAndPasscode : SettingsRoute("face_id_passcode", "Face ID & Passcode")
    data object EmergencySos : SettingsRoute("emergency_sos", "Emergency SOS")
    data object ExposureNotifications : SettingsRoute("exposure_notifications", "Exposure Notifications")

    // 5. Battery, Privacy & Security
    data object Battery : SettingsRoute("battery", "Battery")
    data object BatteryHealth : SettingsRoute("battery_health", "Battery Health & Charging")
    data object PrivacyAndSecurity : SettingsRoute("privacy_security", "Privacy & Security")
    data object LocationServices : SettingsRoute("location_services", "Location Services")
    data object Tracking : SettingsRoute("tracking", "Tracking")
    data class PermissionCategory(val category: String) : SettingsRoute("perm_$category", category)

    // 6. App Store, Wallet & Passwords
    data object AppStore : SettingsRoute("app_store", "App Store")
    data object WalletAndApplePay : SettingsRoute("wallet_apple_pay", "Wallet & Apple Pay")
    data object Passwords : SettingsRoute("passwords", "Passwords")

    // 7. System & Installed Apps
    data class AppSettings(val appId: String, val appName: String) :
        SettingsRoute("app_settings_$appId", appName)
    data class InstalledAppDetail(val packageName: String, val appName: String) :
        SettingsRoute("installed_app_$packageName", appName)
}
