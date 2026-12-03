package com.example.data

import android.Manifest
import android.app.ActivityManager
import android.app.NotificationManager
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.Uri
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.Settings
import android.telephony.TelephonyManager
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.example.model.BluetoothDevice
import com.example.service.AssistiveAccessibilityService
import java.io.File
import java.net.Inet4Address
import java.util.Locale
import java.util.TimeZone

data class RealInstalledApp(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val isSystemApp: Boolean,
    val apkSizeMb: Int
)

data class RealDeviceSnapshot(
    // Hardware & OS (About)
    val deviceName: String,
    val manufacturerModel: String,
    val modelCode: String,
    val osVersion: String,
    val apiLevel: Int,
    val securityPatch: String,
    val buildDisplay: String,
    val hardwareChip: String,
    val totalRamGb: Float,
    val availRamGb: Float,
    val ipAddress: String,

    // Storage
    val totalStorageGb: Float,
    val usedStorageGb: Float,
    val freeStorageGb: Float,
    val installedApps: List<RealInstalledApp>,

    // Connectivity
    val airplaneModeOn: Boolean,
    val wifiEnabled: Boolean,
    val wifiConnected: Boolean,
    val wifiSsid: String,
    val bluetoothEnabled: Boolean,
    val bluetoothPermissionGranted: Boolean,
    val pairedBluetoothDevices: List<BluetoothDevice>,
    val mobileConnected: Boolean,
    val carrierName: String,
    val vpnActive: Boolean,

    // Display & Sound
    val brightnessNorm: Float,
    val screenTimeoutMs: Int,
    val canWriteSystemSettings: Boolean,
    val ringerVolumeNorm: Float,
    val ringerModeLabel: String,
    val soundEffectsEnabled: Boolean,
    val hapticFeedbackEnabled: Boolean,

    // Battery
    val batteryPercent: Int,
    val isCharging: Boolean,
    val chargeSource: String,
    val batteryTempC: Float,
    val batteryVoltageMv: Int,
    val batteryHealthLabel: String,
    val batteryTech: String,
    val powerSaveMode: Boolean,

    // Date, Time, Locale
    val is24HourFormat: Boolean,
    val autoTimeEnabled: Boolean,
    val timeZoneId: String,
    val languageLabel: String,
    val regionLabel: String,

    // System Accessibility & Overlay
    val accessibilityServiceEnabled: Boolean,
    val overlayPermissionGranted: Boolean,
    val systemFontScale: Float,

    // Focus/DND, Privacy & Hardware Sensors
    val dndPermissionGranted: Boolean,
    val dndActive: Boolean,
    val locationEnabled: Boolean,
    val nfcSupported: Boolean,
    val nfcEnabled: Boolean
)

/**
 * Reads genuine Android device telemetry and applies real hardware settings via Android SDK APIs.
 */
object DeviceRepository {

    fun readSnapshot(context: Context): RealDeviceSnapshot {
        val cr = context.contentResolver

        // 1. Hardware & OS
        val customDeviceName = runCatching {
            Settings.Global.getString(cr, Settings.Global.DEVICE_NAME)
        }.getOrNull()?.takeIf { it.isNotBlank() }
        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val modelFull = if (Build.MODEL.startsWith(manufacturer, ignoreCase = true)) {
            Build.MODEL
        } else {
            "$manufacturer ${Build.MODEL}"
        }
        val deviceName = customDeviceName ?: modelFull
        val hardwareChip = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && Build.SOC_MODEL.isNotBlank()) {
            "${Build.SOC_MANUFACTURER} ${Build.SOC_MODEL}".trim()
        } else {
            Build.HARDWARE
        }

        // RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availRamGb = memInfo.availMem / (1024f * 1024f * 1024f)

        // 2. Real Internal Storage (StatFs)
        val stat = StatFs(Environment.getDataDirectory().path)
        val totalBytes = stat.totalBytes
        val availBytes = stat.availableBytes
        val usedBytes = (totalBytes - availBytes).coerceAtLeast(0L)
        val gbDiv = 1024f * 1024f * 1024f

        // 3. Real Installed Launcher Apps
        val installedApps = queryInstalledLauncherApps(context)

        // 4. Connectivity
        val airplaneMode = Settings.Global.getInt(cr, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        val wifiMgr = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val wifiEnabled = runCatching { wifiMgr?.isWifiEnabled == true }.getOrDefault(false)

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNet = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNet)
        val wifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val mobileConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val vpnActive = caps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true

        val rawSsid = runCatching {
            @Suppress("DEPRECATION")
            wifiMgr?.connectionInfo?.ssid?.trim('"')
        }.getOrNull()
        val wifiSsid = when {
            airplaneMode || !wifiEnabled -> "Off"
            wifiConnected && !rawSsid.isNullOrBlank() && rawSsid != "<unknown ssid>" -> rawSsid
            wifiConnected -> "Connected (Wi-Fi)"
            else -> "Not Connected"
        }

        // Bluetooth
        val btMgr = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val btAdapter = btMgr?.adapter
        val btEnabled = runCatching { btAdapter?.isEnabled == true }.getOrDefault(false)
        val hasBtConnect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
        } else true
        val pairedBt = if (btEnabled && hasBtConnect) {
            runCatching {
                btAdapter?.bondedDevices?.map { dev ->
                    BluetoothDevice(
                        id = dev.address ?: dev.name ?: "bt",
                        name = dev.name ?: dev.address ?: "Bluetooth Device",
                        connected = false,
                        deviceType = "Paired Device"
                    )
                } ?: emptyList()
            }.getOrDefault(emptyList())
        } else emptyList()

        // Carrier
        val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
        val carrierName = runCatching {
            tm?.networkOperatorName?.takeIf { it.isNotBlank() }
                ?: tm?.simOperatorName?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: "No SIM / Carrier"

        // 5. Real Display Brightness & Timeout
        val rawBrightness = runCatching {
            Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 180)
        }.getOrDefault(180)
        val brightnessNorm = (rawBrightness / 255f).coerceIn(0.10f, 1.0f)
        val screenTimeoutMs = runCatching {
            Settings.System.getInt(cr, Settings.System.SCREEN_OFF_TIMEOUT, 60_000)
        }.getOrDefault(60_000)
        val canWriteSettings = Settings.System.canWrite(context)

        // 6. Real Audio Volume & Ringer Mode
        val audioMgr = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val maxRing = audioMgr?.getStreamMaxVolume(AudioManager.STREAM_RING)?.coerceAtLeast(1) ?: 7
        val curRing = audioMgr?.getStreamVolume(AudioManager.STREAM_RING) ?: 5
        val ringerVolNorm = (curRing.toFloat() / maxRing.toFloat()).coerceIn(0f, 1f)
        val ringerModeLabel = when (audioMgr?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate Only"
            else -> "Ring & Vibrate"
        }
        val soundEffects = runCatching {
            Settings.System.getInt(cr, Settings.System.SOUND_EFFECTS_ENABLED, 1) == 1
        }.getOrDefault(true)
        val hapticEnabled = runCatching {
            Settings.System.getInt(cr, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1) == 1
        }.getOrDefault(true)

        // 7. Real Battery Telemetry
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100)?.coerceAtLeast(1) ?: 100
        val batteryPct = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val chargeSource = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Adapter"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "Battery"
        }
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 300) ?: 300
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3900) ?: 3900
        val healthCode = batteryIntent?.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)
            ?: BatteryManager.BATTERY_HEALTH_GOOD
        val healthLabel = when (healthCode) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Degraded"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Normal"
        }
        val batteryTech = batteryIntent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)
            ?.takeIf { it.isNotBlank() } ?: "Li-ion"
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val powerSave = pm?.isPowerSaveMode == true

        // 8. Date, Time, Locale
        val is24h = DateFormat.is24HourFormat(context)
        val autoTime = Settings.Global.getInt(cr, Settings.Global.AUTO_TIME, 1) == 1
        val tzId = TimeZone.getDefault().id
        val locale = Locale.getDefault()

        // 9. Accessibility Service & Overlay Status
        val accEnabled = isAssistiveServiceEnabled(context)
        val overlayGranted = Settings.canDrawOverlays(context)
        val fontScale = context.resources.configuration.fontScale

        // 10. Focus (Do Not Disturb), Location & NFC
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val dndGranted = runCatching { nm?.isNotificationPolicyAccessGranted == true }.getOrDefault(false)
        val dndActive = runCatching {
            val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter != NotificationManager.INTERRUPTION_FILTER_ALL
        }.getOrDefault(false)
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val locationEnabled = lm?.let { runCatching { LocationManagerCompat.isLocationEnabled(it) }.getOrDefault(false) } ?: false
        val nfcAdapter = runCatching { NfcAdapter.getDefaultAdapter(context) }.getOrNull()
        val nfcSupported = nfcAdapter != null
        val nfcEnabled = nfcAdapter?.isEnabled == true

        return RealDeviceSnapshot(
            deviceName = deviceName,
            manufacturerModel = modelFull,
            modelCode = "${Build.DEVICE} (${Build.PRODUCT})",
            osVersion = "Android ${Build.VERSION.RELEASE}",
            apiLevel = Build.VERSION.SDK_INT,
            securityPatch = Build.VERSION.SECURITY_PATCH,
            buildDisplay = Build.DISPLAY,
            hardwareChip = hardwareChip,
            totalRamGb = totalRamGb,
            availRamGb = availRamGb,
            ipAddress = getLocalIpAddress(cm, activeNet),
            totalStorageGb = totalBytes / gbDiv,
            usedStorageGb = usedBytes / gbDiv,
            freeStorageGb = availBytes / gbDiv,
            installedApps = installedApps,
            airplaneModeOn = airplaneMode,
            wifiEnabled = wifiEnabled,
            wifiConnected = wifiConnected,
            wifiSsid = wifiSsid,
            bluetoothEnabled = btEnabled,
            bluetoothPermissionGranted = hasBtConnect,
            pairedBluetoothDevices = pairedBt,
            mobileConnected = mobileConnected,
            carrierName = carrierName,
            vpnActive = vpnActive,
            brightnessNorm = brightnessNorm,
            screenTimeoutMs = screenTimeoutMs,
            canWriteSystemSettings = canWriteSettings,
            ringerVolumeNorm = ringerVolNorm,
            ringerModeLabel = ringerModeLabel,
            soundEffectsEnabled = soundEffects,
            hapticFeedbackEnabled = hapticEnabled,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            chargeSource = chargeSource,
            batteryTempC = tempTenths / 10f,
            batteryVoltageMv = voltageMv,
            batteryHealthLabel = healthLabel,
            batteryTech = batteryTech,
            powerSaveMode = powerSave,
            is24HourFormat = is24h,
            autoTimeEnabled = autoTime,
            timeZoneId = tzId,
            languageLabel = locale.displayName,
            regionLabel = locale.displayCountry.ifBlank { locale.country },
            accessibilityServiceEnabled = accEnabled,
            overlayPermissionGranted = overlayGranted,
            systemFontScale = fontScale,
            dndPermissionGranted = dndGranted,
            dndActive = dndActive,
            locationEnabled = locationEnabled,
            nfcSupported = nfcSupported,
            nfcEnabled = nfcEnabled
        )
    }

    fun isAssistiveServiceEnabled(context: Context): Boolean {
        if (AssistiveAccessibilityService.isRunning) return true
        val expected = ComponentName(context, AssistiveAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.split(':').any { entry ->
            entry.equals(expected, ignoreCase = true) ||
                entry.endsWith("/${AssistiveAccessibilityService::class.java.name}", ignoreCase = true) ||
                entry.endsWith("/.service.AssistiveAccessibilityService", ignoreCase = true)
        }
    }

    fun setRealScreenBrightness(context: Context, norm: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val value = (norm.coerceIn(0.05f, 1f) * 255f).toInt().coerceIn(10, 255)
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun setRealScreenTimeoutMs(context: Context, timeoutMs: Int): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_OFF_TIMEOUT, timeoutMs)
            true
        }.getOrDefault(false)
    }

    fun setRealRingerVolume(context: Context, norm: Float) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1)
            val target = (norm.coerceIn(0f, 1f) * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_RING, target, 0)
        }
    }

    fun cycleRealRingerMode(context: Context): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return "Ring & Vibrate"
        val next = when (am.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
            AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_NORMAL
            else -> AudioManager.RINGER_MODE_NORMAL
        }
        runCatching { am.ringerMode = next }
        return when (am.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate Only"
            else -> "Ring & Vibrate"
        }
    }

    fun setRealSoundEffects(context: Context, enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.SOUND_EFFECTS_ENABLED, if (enabled) 1 else 0)
            true
        }.getOrDefault(false)
    }

    fun setRealHapticFeedback(context: Context, enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, if (enabled) 1 else 0)
            true
        }.getOrDefault(false)
    }

    fun setRealFontScale(context: Context, scale: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putFloat(context.contentResolver, Settings.System.FONT_SCALE, scale.coerceIn(0.85f, 1.35f))
            true
        }.getOrDefault(false)
    }

    fun toggleRealDnd(context: Context, enable: Boolean? = null): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        if (!nm.isNotificationPolicyAccessGranted) {
            openSystemSettings(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
            return false
        }
        val currentlyActive = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        val targetOn = enable ?: !currentlyActive
        return runCatching {
            nm.setInterruptionFilter(
                if (targetOn) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
            true
        }.getOrDefault(false)
    }

    fun openSystemSettings(context: Context, action: String, packageUri: Boolean = false) {
        val intent = Intent(action).apply {
            if (packageUri) {
                data = Uri.parse("package:${context.packageName}")
            }
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun openBestSystemSettings(context: Context, vararg actions: String) {
        for (action in actions) {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return
        }
        openSystemSettings(context, Settings.ACTION_SETTINGS)
    }

    fun openPlayStore(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage("com.android.vending")
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launch) }.onSuccess { return }
        }
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(market) }.onFailure {
            openSystemSettings(context, Settings.ACTION_APPLICATION_SETTINGS)
        }
    }

    fun openAppDetails(context: Context, packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openAppNotifications(context: Context, packageName: String) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWifiPanel(context: Context) {
        val action = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Settings.Panel.ACTION_WIFI
        } else {
            Settings.ACTION_WIFI_SETTINGS
        }
        openSystemSettings(context, action)
    }

    private fun queryInstalledLauncherApps(context: Context): List<RealInstalledApp> {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        return runCatching {
            val resolved = pm.queryIntentActivities(mainIntent, 0)
            resolved
                .distinctBy { it.activityInfo.packageName }
                .mapNotNull { ri ->
                    val pkg = ri.activityInfo.packageName
                    val label = ri.loadLabel(pm)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
                    val appInfo = ri.activityInfo.applicationInfo
                    val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                    val apkBytes = runCatching { File(appInfo.sourceDir).length() }.getOrDefault(0L)
                    val apkMb = (apkBytes / (1024 * 1024)).toInt().coerceAtLeast(1)
                    val ver = runCatching {
                        pm.getPackageInfo(pkg, 0).versionName ?: "1.0"
                    }.getOrDefault("1.0")
                    RealInstalledApp(
                        packageName = pkg,
                        appName = label,
                        versionName = ver,
                        isSystemApp = isSys,
                        apkSizeMb = apkMb
                    )
                }
                .sortedBy { it.appName.lowercase() }
        }.getOrDefault(emptyList())
    }

    private fun getLocalIpAddress(cm: ConnectivityManager?, activeNet: Network?): String {
        if (cm == null || activeNet == null) return "Not Connected"
        return runCatching {
            val linkAddresses = cm.getLinkProperties(activeNet)?.linkAddresses.orEmpty()
            val ipv4 = linkAddresses
                .mapNotNull { it.address }
                .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
            val fallback = linkAddresses
                .mapNotNull { it.address }
                .firstOrNull { !it.isLoopbackAddress }
            (ipv4 ?: fallback)?.hostAddress ?: "Not Connected"
        }.getOrDefault("Unavailable")
    }

    fun formatTimeoutLabel(ms: Int): String = when {
        ms <= 15_000 -> "15 Seconds"
        ms <= 30_000 -> "30 Seconds"
        ms <= 60_000 -> "1 Minute"
        ms <= 120_000 -> "2 Minutes"
        ms <= 300_000 -> "5 Minutes"
        ms <= 600_000 -> "10 Minutes"
        else -> "30 Minutes"
    }

    fun parseTimeoutMs(label: String): Int = when (label) {
        "15 Seconds" -> 15_000
        "30 Seconds" -> 30_000
        "1 Minute" -> 60_000
        "2 Minutes" -> 120_000
        "5 Minutes" -> 300_000
        "10 Minutes" -> 600_000
        else -> 1_800_000
    }
}
