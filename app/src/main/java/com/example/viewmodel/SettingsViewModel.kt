package com.example.viewmodel

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.IosSoundSynthesizer
import com.example.data.AssistiveConfigStore
import com.example.data.DeviceRepository
import com.example.data.PersistedAssistiveConfig
import com.example.model.AppSettingsConfig
import com.example.model.CustomGesture
import com.example.model.GesturePoint
import com.example.model.HudBanner
import com.example.model.IosSettingsState
import com.example.model.SavedPassword
import com.example.model.SearchEntry
import com.example.model.SettingsRoute
import com.example.model.WalletCard
import com.example.service.AssistiveAccessibilityService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class NavigationState(
    val stack: List<SettingsRoute> = listOf(SettingsRoute.Root),
    val isPopping: Boolean = false
) {
    val current: SettingsRoute get() = stack.last()
    val previous: SettingsRoute? get() = if (stack.size > 1) stack[stack.size - 2] else null
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext

    private val _state = MutableStateFlow(IosSettingsState())
    val state: StateFlow<IosSettingsState> = _state.asStateFlow()

    private val _nav = MutableStateFlow(NavigationState())
    val nav: StateFlow<NavigationState> = _nav.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var hudJob: Job? = null
    private var updateJob: Job? = null

    init {
        loadPersistedAssistiveConfig()
        refreshDeviceSnapshot()
    }

    private fun loadPersistedAssistiveConfig() {
        val current = _state.value
        val defaults = PersistedAssistiveConfig(
            enabled = current.assistiveTouchEnabled,
            idleOpacity = current.assistiveIdleOpacity,
            singleTapAction = current.assistiveSingleTapAction,
            doubleTapAction = current.assistiveDoubleTapAction,
            longPressAction = current.assistiveLongPressAction,
            topLevelIcons = current.assistiveTopLevelIcons,
            customGestures = current.customGestures
        )
        val loaded = AssistiveConfigStore.load(appContext, defaults)
        _state.update {
            it.copy(
                assistiveTouchEnabled = loaded.enabled,
                assistiveIdleOpacity = loaded.idleOpacity,
                assistiveSingleTapAction = loaded.singleTapAction,
                assistiveDoubleTapAction = loaded.doubleTapAction,
                assistiveLongPressAction = loaded.longPressAction,
                assistiveTopLevelIcons = loaded.topLevelIcons,
                customGestures = loaded.customGestures
            )
        }
    }

    private fun persistAssistiveConfig(s: IosSettingsState) {
        AssistiveConfigStore.save(
            appContext,
            PersistedAssistiveConfig(
                enabled = s.assistiveTouchEnabled,
                idleOpacity = s.assistiveIdleOpacity,
                singleTapAction = s.assistiveSingleTapAction,
                doubleTapAction = s.assistiveDoubleTapAction,
                longPressAction = s.assistiveLongPressAction,
                topLevelIcons = s.assistiveTopLevelIcons,
                customGestures = s.customGestures
            )
        )
    }

    fun refreshDeviceSnapshot() {
        val snap = DeviceRepository.readSnapshot(appContext)
        _state.update { s ->
            s.copy(
                realDevice = snap,
                deviceName = snap.deviceName,
                iosVersion = snap.osVersion,
                airplaneMode = snap.airplaneModeOn,
                wifiEnabled = snap.wifiEnabled,
                bluetoothEnabled = snap.bluetoothEnabled,
                bluetoothDevices = snap.pairedBluetoothDevices,
                mobileDataEnabled = snap.mobileConnected,
                vpnConnected = snap.vpnActive,
                brightness = snap.brightnessNorm,
                autoLock = DeviceRepository.formatTimeoutLabel(snap.screenTimeoutMs),
                ringerVolume = snap.ringerVolumeNorm,
                batteryPercent = snap.batteryPercent,
                lowPowerMode = snap.powerSaveMode,
                use24HourTime = snap.is24HourFormat,
                setDateTimeAutomatically = snap.autoTimeEnabled,
                preferredLanguage = snap.languageLabel,
                region = snap.regionLabel,
                locationServicesEnabled = snap.locationEnabled,
                focusModes = s.focusModes.map { fm ->
                    if (fm.id == "dnd") fm.copy(active = snap.dndActive) else fm
                }
            )
        }
    }

    // Real System Hardware Actions
    fun openSystemSettings(action: String, packageUri: Boolean = false) {
        DeviceRepository.openSystemSettings(appContext, action, packageUri)
    }

    fun openWifiSystemPanel() {
        DeviceRepository.openWifiPanel(appContext)
    }

    fun openAppSystemDetails(packageName: String) {
        DeviceRepository.openAppDetails(appContext, packageName)
    }

    fun openAppSystemNotifications(packageName: String) {
        DeviceRepository.openAppNotifications(appContext, packageName)
    }

    fun setRealBrightness(norm: Float) {
        _state.update { it.copy(brightness = norm) }
        val wrote = DeviceRepository.setRealScreenBrightness(appContext, norm)
        if (!wrote && _state.value.realDevice?.canWriteSystemSettings == false) {
            // App window brightness still updates immediately via MainActivity
        }
    }

    fun setRealAutoLock(label: String) {
        _state.update { it.copy(autoLock = label) }
        val ms = DeviceRepository.parseTimeoutMs(label)
        val wrote = DeviceRepository.setRealScreenTimeoutMs(appContext, ms)
        if (wrote) {
            showHud("Screen Timeout Updated", label)
            refreshDeviceSnapshot()
        } else {
            showHud("Permission Needed", "Grant Modify System Settings to change timeout")
            openSystemSettings(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri = true)
        }
    }

    fun setRealRingerVolume(norm: Float) {
        _state.update { it.copy(ringerVolume = norm) }
        DeviceRepository.setRealRingerVolume(appContext, norm)
    }

    fun cycleRealRingerMode() {
        val mode = DeviceRepository.cycleRealRingerMode(appContext)
        showHud("Sound Mode", mode)
        refreshDeviceSnapshot()
    }

    fun openBestSystemSettings(vararg actions: String) {
        DeviceRepository.openBestSystemSettings(appContext, *actions)
    }

    fun openPlayStore() {
        DeviceRepository.openPlayStore(appContext)
    }

    fun setRealSoundEffects(enabled: Boolean) {
        if (DeviceRepository.setRealSoundEffects(appContext, enabled)) {
            refreshDeviceSnapshot()
            showHud("Touch Sounds", if (enabled) "On" else "Off")
        } else {
            showHud("Permission Needed", "Allow Modify System Settings to toggle Touch Sounds")
            openSystemSettings(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri = true)
        }
    }

    fun setRealHapticFeedback(enabled: Boolean) {
        if (DeviceRepository.setRealHapticFeedback(appContext, enabled)) {
            refreshDeviceSnapshot()
            showHud("System Haptics", if (enabled) "On" else "Off")
        } else {
            showHud("Permission Needed", "Allow Modify System Settings to toggle Haptics")
            openSystemSettings(Settings.ACTION_MANAGE_WRITE_SETTINGS, packageUri = true)
        }
    }

    fun setRealFontScale(scale: Float) {
        _state.update { it.copy(textSizeScale = scale) }
        if (DeviceRepository.setRealFontScale(appContext, scale)) {
            refreshDeviceSnapshot()
            showHud("System Text Size", "${(scale * 100).toInt()}%")
        }
    }

    fun toggleRealDnd(enable: Boolean? = null) {
        val changed = DeviceRepository.toggleRealDnd(appContext, enable)
        if (changed) {
            refreshDeviceSnapshot()
            val active = _state.value.realDevice?.dndActive == true
            showHud("Do Not Disturb", if (active) "On" else "Off")
        } else {
            showHud("Permission Needed", "Allow Do Not Disturb access in Android Settings")
        }
    }

    val searchIndex: List<SearchEntry> = listOf(
        SearchEntry("Account & Profile", "Device Profile & Cloud Settings", listOf("apple", "id", "account", "profile", "icloud"), SettingsRoute.AppleAccount),
        SearchEntry("Cloud Backup", "Storage, Drive, Photos, Backup", listOf("icloud", "backup", "drive", "storage"), SettingsRoute.ICloud),
        SearchEntry("Airplane Mode", "System Connectivity", listOf("airplane", "flight", "offline"), SettingsRoute.Root),
        SearchEntry("Wi-Fi", "Real Device Wi-Fi & Networks", listOf("wifi", "wi-fi", "network", "internet"), SettingsRoute.WiFi),
        SearchEntry("Bluetooth", "Paired Bluetooth Devices", listOf("bluetooth", "airpods", "watch", "devices"), SettingsRoute.Bluetooth),
        SearchEntry("Mobile Service", "SIM, Carrier, Mobile Data, Roaming", listOf("mobile", "cellular", "5g", "4g", "sim", "data"), SettingsRoute.MobileService),
        SearchEntry("Personal Hotspot", "Tethering & Wi-Fi Hotspot", listOf("hotspot", "tether", "password"), SettingsRoute.PersonalHotspot),
        SearchEntry("VPN", "Active VPN & System VPN Settings", listOf("vpn", "wireguard", "network"), SettingsRoute.Vpn),
        SearchEntry("Notifications", "App Notifications & System Settings", listOf("notifications", "alerts", "banners", "badges"), SettingsRoute.Notifications),
        SearchEntry("Sounds & Haptics", "Real Ringer Volume, Ringtone, Sound Mode", listOf("sound", "ringtone", "haptics", "volume", "chime"), SettingsRoute.SoundsAndHaptics),
        SearchEntry("Ringtone", "Sounds & Haptics", listOf("ringtone", "reflection", "radial", "opening"), SettingsRoute.TonePicker(true)),
        SearchEntry("Text Tone", "Sounds & Haptics", listOf("text tone", "note", "tri-tone", "bamboo"), SettingsRoute.TonePicker(false)),
        SearchEntry("Focus", "Do Not Disturb, Personal, Sleep, Work", listOf("focus", "dnd", "do not disturb", "sleep", "work"), SettingsRoute.Focus),
        SearchEntry("Screen Time", "Digital Wellbeing & Usage", listOf("screen time", "usage", "downtime", "limits", "wellbeing"), SettingsRoute.ScreenTime),
        SearchEntry("General", "About, Storage, Date & Time, Language", listOf("general", "system", "reset"), SettingsRoute.General),
        SearchEntry("About", "Real Device Name, Model, OS, RAM, Storage", listOf("about", "serial", "model", "version", "name", "ram", "cpu"), SettingsRoute.About),
        SearchEntry("Software Update", "System OS Update", listOf("software", "update", "os", "install"), SettingsRoute.SoftwareUpdate),
        SearchEntry("AirDrop", "Nearby Share & Continuity", listOf("airdrop", "share", "nearby"), SettingsRoute.AirDrop),
        SearchEntry("Device Storage", "Real Storage Breakdown & Installed Apps", listOf("storage", "space", "offload", "delete"), SettingsRoute.IPhoneStorage),
        SearchEntry("Date & Time", "Real 24-Hour Time, Time Zone", listOf("date", "time", "clock", "24"), SettingsRoute.DateAndTime),
        SearchEntry("Keyboard", "System Keyboard & Input Settings", listOf("keyboard", "autocorrect", "predictive"), SettingsRoute.Keyboard),
        SearchEntry("Transfer or Reset", "Reset App Preferences or System Reset", listOf("reset", "transfer", "erase"), SettingsRoute.TransferOrReset),
        SearchEntry("Control Centre", "Quick Controls & Tiles", listOf("control", "centre", "center", "flashlight"), SettingsRoute.ControlCentre),
        SearchEntry("Display & Brightness", "Real Screen Brightness, Timeout, Dark Mode", listOf("display", "brightness", "dark mode", "light mode", "night shift"), SettingsRoute.DisplayAndBrightness),
        SearchEntry("Night Shift", "Warm Display Tint", listOf("night shift", "warm", "blue light"), SettingsRoute.NightShift),
        SearchEntry("Home Screen & App Library", "Launcher & Home Settings", listOf("home screen", "app library", "badges"), SettingsRoute.HomeScreenAndAppLibrary),
        SearchEntry("Accessibility", "Real System AssistiveTouch, Vision, Motor", listOf("accessibility", "vision", "motor", "talkback"), SettingsRoute.Accessibility),
        SearchEntry("VoiceOver / TalkBack", "Accessibility → Vision", listOf("voiceover", "talkback", "screen reader"), SettingsRoute.VoiceOver),
        SearchEntry("Zoom / Magnification", "Accessibility → Vision", listOf("zoom", "magnify"), SettingsRoute.Zoom),
        SearchEntry("Display & Text Size", "Bold Text, Larger Text, Contrast", listOf("bold text", "larger text", "button shapes", "contrast"), SettingsRoute.DisplayAndTextSize),
        SearchEntry("Motion", "Reduce Motion & Animations", listOf("motion", "reduce motion", "animation"), SettingsRoute.Motion),
        SearchEntry("Touch", "AssistiveTouch, Haptic Touch, Touch Settings", listOf("touch", "reachability", "haptic touch"), SettingsRoute.Touch),
        SearchEntry("AssistiveTouch", "System-Wide Floating Menu & Multi-Touch Gestures", listOf("assistivetouch", "assistive", "floating", "gesture", "panel", "macro", "idle opacity"), SettingsRoute.AssistiveTouch),
        SearchEntry("Customise Top Level Menu", "AssistiveTouch Floating Menu Icons", listOf("customise", "top level menu", "icons"), SettingsRoute.CustomiseTopLevelMenu),
        SearchEntry("Idle Opacity", "AssistiveTouch Button Transparency", listOf("idle", "opacity", "transparency"), SettingsRoute.IdleOpacity),
        SearchEntry("Wallpaper", "Wallpaper Previews & System Wallpaper Picker", listOf("wallpaper", "background", "lock screen"), SettingsRoute.Wallpaper),
        SearchEntry("StandBy", "Screen Saver & Charging Display", listOf("standby", "dock", "night mode"), SettingsRoute.StandBy),
        SearchEntry("Voice Assistant", "Siri / Voice Assistant & Search", listOf("siri", "assistant", "voice", "search"), SettingsRoute.SiriAndSearch),
        SearchEntry("Biometrics & Passcode", "Device Security & Passcode", listOf("face id", "fingerprint", "biometric", "passcode", "lock", "security"), SettingsRoute.FaceIdAndPasscode),
        SearchEntry("Emergency SOS", "Safety & Emergency Info", listOf("emergency", "sos", "crash", "medical id"), SettingsRoute.EmergencySos),
        SearchEntry("Battery", "Real Battery %, Health, Temperature, Voltage", listOf("battery", "low power", "charging", "health", "temperature"), SettingsRoute.Battery),
        SearchEntry("Battery Health & Charging", "Real Battery Health, Temp, Voltage", listOf("battery health", "capacity", "voltage"), SettingsRoute.BatteryHealth),
        SearchEntry("Privacy & Security", "Location, Permissions, App Privacy", listOf("privacy", "security", "location", "camera", "microphone"), SettingsRoute.PrivacyAndSecurity),
        SearchEntry("Location Services", "System GPS & Location Settings", listOf("location", "gps"), SettingsRoute.LocationServices),
        SearchEntry("App Store", "Download & Update Settings", listOf("app store", "play store", "downloads", "updates"), SettingsRoute.AppStore),
        SearchEntry("Wallet & NFC Payments", "Cards & System NFC Payment Settings", listOf("wallet", "apple pay", "nfc", "cards"), SettingsRoute.WalletAndApplePay),
        SearchEntry("Passwords", "Saved Credentials & System Autofill", listOf("passwords", "vault", "autofill", "credentials"), SettingsRoute.Passwords)
    )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun push(route: SettingsRoute) {
        _nav.update { current ->
            if (current.current == route) current
            else NavigationState(stack = current.stack + route, isPopping = false)
        }
    }

    fun navigateFromSearch(route: SettingsRoute) {
        _searchQuery.value = ""
        if (route == SettingsRoute.Root) {
            _nav.value = NavigationState(listOf(SettingsRoute.Root), isPopping = true)
            return
        }
        val breadcrumb: List<SettingsRoute> = when (route) {
            SettingsRoute.AssistiveTouch -> listOf(SettingsRoute.Root, SettingsRoute.Accessibility, SettingsRoute.Touch, SettingsRoute.AssistiveTouch)
            SettingsRoute.Touch -> listOf(SettingsRoute.Root, SettingsRoute.Accessibility, SettingsRoute.Touch)
            SettingsRoute.CustomiseTopLevelMenu -> listOf(SettingsRoute.Root, SettingsRoute.Accessibility, SettingsRoute.Touch, SettingsRoute.AssistiveTouch, route)
            SettingsRoute.IdleOpacity -> listOf(SettingsRoute.Root, SettingsRoute.Accessibility, SettingsRoute.Touch, SettingsRoute.AssistiveTouch, route)
            SettingsRoute.DisplayAndTextSize, SettingsRoute.Motion, SettingsRoute.VoiceOver, SettingsRoute.Zoom ->
                listOf(SettingsRoute.Root, SettingsRoute.Accessibility, route)
            SettingsRoute.About, SettingsRoute.SoftwareUpdate, SettingsRoute.AirDrop,
            SettingsRoute.IPhoneStorage, SettingsRoute.DateAndTime, SettingsRoute.Keyboard, SettingsRoute.TransferOrReset ->
                listOf(SettingsRoute.Root, SettingsRoute.General, route)
            SettingsRoute.NightShift -> listOf(SettingsRoute.Root, SettingsRoute.DisplayAndBrightness, route)
            SettingsRoute.BatteryHealth -> listOf(SettingsRoute.Root, SettingsRoute.Battery, route)
            SettingsRoute.LocationServices -> listOf(SettingsRoute.Root, SettingsRoute.PrivacyAndSecurity, route)
            SettingsRoute.ICloud -> listOf(SettingsRoute.Root, SettingsRoute.AppleAccount, route)
            SettingsRoute.PersonalHotspot -> listOf(SettingsRoute.Root, SettingsRoute.MobileService, route)
            is SettingsRoute.TonePicker -> listOf(SettingsRoute.Root, SettingsRoute.SoundsAndHaptics, route)
            else -> listOf(SettingsRoute.Root, route)
        }
        _nav.value = NavigationState(stack = breadcrumb, isPopping = false)
    }

    fun pop() {
        _nav.update { current ->
            if (current.stack.size > 1) {
                NavigationState(stack = current.stack.dropLast(1), isPopping = true)
            } else current
        }
    }

    fun popToRoot() {
        _nav.value = NavigationState(stack = listOf(SettingsRoute.Root), isPopping = true)
    }

    fun updateState(transform: (IosSettingsState) -> IosSettingsState) {
        _state.update { old ->
            val updated = transform(old)
            if (
                updated.assistiveTouchEnabled != old.assistiveTouchEnabled ||
                updated.assistiveIdleOpacity != old.assistiveIdleOpacity ||
                updated.assistiveSingleTapAction != old.assistiveSingleTapAction ||
                updated.assistiveDoubleTapAction != old.assistiveDoubleTapAction ||
                updated.assistiveLongPressAction != old.assistiveLongPressAction ||
                updated.assistiveTopLevelIcons != old.assistiveTopLevelIcons ||
                updated.customGestures != old.customGestures
            ) {
                persistAssistiveConfig(updated)
            }
            updated
        }
    }

    fun showHud(title: String, subtitle: String = "") {
        hudJob?.cancel()
        _state.update { it.copy(hudBanner = HudBanner(title, subtitle)) }
        hudJob = viewModelScope.launch {
            delay(2200)
            _state.update { it.copy(hudBanner = null) }
        }
    }

    fun toggleAirplaneMode(enabled: Boolean) {
        showHud("Airplane Mode", "Opening Android Airplane Mode settings")
        openSystemSettings(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    }

    fun connectWifi(ssid: String) {
        openWifiSystemPanel()
    }

    fun toggleBluetoothDevice(id: String) {
        openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun forgetBluetoothDevice(id: String) {
        openSystemSettings(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun playRingtonePreview(toneName: String, volume: Float = _state.value.ringerVolume) {
        IosSoundSynthesizer.playTone(toneName, volume)
    }

    fun checkAndInstallSoftwareUpdate() {
        openSystemSettings("android.settings.SYSTEM_UPDATE_SETTINGS")
    }

    fun startSoftwareUpdateInstall() {
        openSystemSettings("android.settings.SYSTEM_UPDATE_SETTINGS")
    }

    fun offloadApp(appId: String) {
        openAppSystemDetails(appId)
    }

    fun reinstallApp(appId: String) {
        openAppSystemDetails(appId)
    }

    fun deleteStorageApp(appId: String) {
        openAppSystemDetails(appId)
    }

    fun toggleControlCentreItem(id: String, included: Boolean) {
        _state.update { s ->
            s.copy(controlCentreItems = s.controlCentreItems.map { item ->
                if (item.id == id) item.copy(included = included) else item
            })
        }
    }

    fun moveControlCentreItem(id: String, moveUp: Boolean) {
        _state.update { s ->
            val included = s.controlCentreItems.filter { it.included }.toMutableList()
            val others = s.controlCentreItems.filter { !it.included }
            val idx = included.indexOfFirst { it.id == id }
            if (idx != -1) {
                val target = if (moveUp) idx - 1 else idx + 1
                if (target in included.indices) {
                    val item = included.removeAt(idx)
                    included.add(target, item)
                }
            }
            s.copy(controlCentreItems = included + others)
        }
    }

    // AssistiveTouch & Custom Gestures (Synced Live to System AccessibilityService!)
    fun openNewGestureModal() {
        _state.update { it.copy(showNewGestureModal = true, draftGestureStrokes = emptyList(), armedCustomGesture = null) }
    }

    fun closeNewGestureModal() {
        _state.update { it.copy(showNewGestureModal = false, draftGestureStrokes = emptyList()) }
    }

    fun addDraftGestureStroke(stroke: List<GesturePoint>) {
        if (stroke.isEmpty()) return
        _state.update { it.copy(draftGestureStrokes = it.draftGestureStrokes + listOf(stroke)) }
    }

    fun clearDraftGestureStrokes() {
        _state.update { it.copy(draftGestureStrokes = emptyList()) }
    }

    fun saveCustomGesture(name: String, strokes: List<List<GesturePoint>>) {
        val cleanName = name.trim().ifEmpty { "Custom Gesture ${_state.value.customGestures.size + 1}" }
        val newGesture = CustomGesture(
            id = "gesture_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            strokes = strokes
        )
        updateState { s ->
            s.copy(
                customGestures = s.customGestures + newGesture,
                showNewGestureModal = false,
                draftGestureStrokes = emptyList()
            )
        }
        showHud("Gesture Saved", "\"$cleanName\" synced to device AssistiveTouch")
    }

    fun deleteCustomGesture(id: String) {
        updateState { s ->
            s.copy(
                customGestures = s.customGestures.filterNot { it.id == id },
                armedCustomGesture = if (s.armedCustomGesture?.id == id) null else s.armedCustomGesture
            )
        }
    }

    fun moveCustomGesture(id: String, moveUp: Boolean) {
        updateState { s ->
            val list = s.customGestures.toMutableList()
            val idx = list.indexOfFirst { it.id == id }
            if (idx != -1) {
                val target = if (moveUp) idx - 1 else idx + 1
                if (target in list.indices) {
                    val g = list.removeAt(idx)
                    list.add(target, g)
                }
            }
            s.copy(customGestures = list)
        }
    }

    fun armCustomGesture(gesture: CustomGesture?) {
        val svc = AssistiveAccessibilityService.instance
        if (gesture == null) {
            svc?.armSystemGesture(null)
            _state.update { it.copy(armedCustomGesture = null, replayingGesture = null) }
            return
        }
        if (svc != null) {
            svc.armSystemGesture(gesture)
            _state.update { it.copy(armedCustomGesture = null, replayingGesture = null) }
            showHud("Gesture Target Ready", "Drag \"${gesture.name}\" to spot, tap to lock & hide")
        } else {
            _state.update { it.copy(armedCustomGesture = gesture, replayingGesture = null) }
            showHud("Gesture Target Ready", "Drag \"${gesture.name}\" to spot, tap to lock & hide")
        }
    }

    fun replayGestureOverlay(gesture: CustomGesture) {
        _state.update { it.copy(replayingGesture = gesture) }
        showHud("Custom Gesture", "Playing \"${gesture.name}\" (${gesture.strokes.size} points together)")
        val maxMs = gesture.strokes.maxOfOrNull { it.lastOrNull()?.timeMs ?: 0L }?.coerceIn(450L, 4000L) ?: 700L
        viewModelScope.launch {
            delay(maxMs + 350L)
            _state.update { it.copy(replayingGesture = null) }
        }
    }

    fun setTopLevelMenuCount(delta: Int) {
        val pool = listOf(
            "Notification Centre", "Custom", "Device", "Home", "Control Centre", "Siri",
            "Screenshot", "Lock Screen"
        )
        updateState { s ->
            val current = s.assistiveTopLevelIcons.toMutableList()
            if (delta > 0 && current.size < 8) {
                val next = pool.firstOrNull { it !in current } ?: "Screenshot"
                current.add(next)
            } else if (delta < 0 && current.size > 1) {
                current.removeAt(current.lastIndex)
            }
            s.copy(assistiveTopLevelIcons = current)
        }
    }

    fun replaceTopLevelIcon(index: Int, newAction: String) {
        updateState { s ->
            val list = s.assistiveTopLevelIcons.toMutableList()
            if (index in list.indices) {
                list[index] = newAction
            }
            s.copy(assistiveTopLevelIcons = list)
        }
    }

    fun resetTopLevelMenu() {
        updateState {
            it.copy(
                assistiveTopLevelIcons = listOf(
                    "Notification Centre", "Custom", "Device", "Home", "Control Centre", "Siri"
                )
            )
        }
    }

    fun triggerAssistiveAction(action: String) {
        val svc = AssistiveAccessibilityService.instance
        if (svc != null) {
            svc.executeSystemAction(action)
            return
        }
        when (action) {
            "None" -> Unit
            "Home" -> {
                popToRoot()
                showHud("Enable Accessibility Service", "Required for system-wide Home button")
            }
            "Screenshot" -> showHud("Enable Accessibility Service", "Required to take system screenshots")
            "Lock Screen" -> showHud("Enable Accessibility Service", "Required to lock device screen")
            "Siri" -> openSystemSettings(android.content.Intent.ACTION_VOICE_COMMAND)
            "Notification Centre" -> push(SettingsRoute.Notifications)
            "Control Centre" -> push(SettingsRoute.ControlCentre)
            "Device" -> push(SettingsRoute.About)
            else -> showHud("AssistiveTouch", action)
        }
    }

    fun addPassword(site: String, username: String, password: String) {
        if (site.isBlank() || username.isBlank()) return
        val entry = SavedPassword(
            id = "pw_${UUID.randomUUID().toString().take(6)}",
            site = site.trim(),
            username = username.trim(),
            password = password.ifBlank { "Auto#2026!" }
        )
        _state.update { it.copy(savedPasswords = listOf(entry) + it.savedPasswords) }
    }

    fun deletePassword(id: String) {
        _state.update { it.copy(savedPasswords = it.savedPasswords.filterNot { p -> p.id == id }) }
    }

    fun addWalletCard(title: String, lastFour: String, network: String) {
        if (title.isBlank()) return
        val card = WalletCard(
            id = "card_${UUID.randomUUID().toString().take(6)}",
            title = title.trim(),
            lastFour = lastFour.takeLast(4).padStart(4, '0'),
            network = network.ifBlank { "Mastercard" },
            startColor = 0xFF1F4037,
            endColor = 0xFF4E8D7C
        )
        _state.update { it.copy(walletCards = it.walletCards + card) }
    }

    fun updateAppConfig(appId: String, transform: (AppSettingsConfig) -> AppSettingsConfig) {
        _state.update { s ->
            s.copy(appConfigs = s.appConfigs.map { cfg ->
                if (cfg.appId == appId) transform(cfg) else cfg
            })
        }
    }

    fun resetAllSettings() {
        val fresh = IosSettingsState()
        _state.value = fresh
        persistAssistiveConfig(fresh)
        refreshDeviceSnapshot()
        showHud("Settings Reset", "App preferences restored to defaults")
    }
}
