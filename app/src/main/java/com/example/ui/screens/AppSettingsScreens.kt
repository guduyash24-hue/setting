package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.model.IosSettingsState
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDivider
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel

@Composable
fun AppSettingsDetailScreen(
    appId: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val app = state.appConfigs.firstOrNull { it.appId == appId } ?: return
    var showClearSafari by remember { mutableStateOf(false) }

    IosNavigationScaffold(
        title = app.appName,
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        // Common Permissions section for every System & Third-party app
        item {
            IosInsetGroupedSection(header = "Allow ${app.appName} to Access") {
                IosRow(
                    title = "Location",
                    value = app.locationAccess,
                    showChevron = true,
                    onClick = {
                        val next = when (app.locationAccess) {
                            "Never" -> "Ask Next Time"
                            "Ask Next Time" -> "While Using"
                            else -> "Never"
                        }
                        viewModel.updateAppConfig(appId) { it.copy(locationAccess = next) }
                    }
                )
                IosDivider()
                IosToggleRow("Photos", app.photosAccess, { v -> viewModel.updateAppConfig(appId) { it.copy(photosAccess = v) } })
                IosDivider()
                IosToggleRow("Camera", app.cameraAccess, { v -> viewModel.updateAppConfig(appId) { it.copy(cameraAccess = v) } })
                IosDivider()
                IosToggleRow("Microphone", app.microphoneAccess, { v -> viewModel.updateAppConfig(appId) { it.copy(microphoneAccess = v) } })
                IosDivider()
                IosToggleRow("Notifications", app.notificationsEnabled, { v -> viewModel.updateAppConfig(appId) { it.copy(notificationsEnabled = v) } })
                IosDivider()
                IosToggleRow("Background App Refresh", app.backgroundRefresh, { v -> viewModel.updateAppConfig(appId) { it.copy(backgroundRefresh = v) } })
                IosDivider()
                IosToggleRow("Mobile Data", app.mobileDataEnabled, { v -> viewModel.updateAppConfig(appId) { it.copy(mobileDataEnabled = v) } })
            }
        }

        // App-Specific Deep Settings
        when (appId) {
            "safari" -> {
                item {
                    IosInsetGroupedSection(header = "Search & General") {
                        IosRow(
                            title = "Search Engine",
                            value = app.safariSearchEngine,
                            showChevron = true,
                            onClick = {
                                val engines = listOf("Google", "DuckDuckGo", "Bing", "Ecosia", "Yahoo")
                                val next = engines[(engines.indexOf(app.safariSearchEngine) + 1) % engines.size]
                                viewModel.updateAppConfig(appId) { it.copy(safariSearchEngine = next) }
                            }
                        )
                        IosDivider()
                        IosToggleRow("Block Pop-ups", app.safariBlockPopups, { v -> viewModel.updateAppConfig(appId) { it.copy(safariBlockPopups = v) } })
                    }
                }
                item {
                    IosInsetGroupedSection(header = "Privacy & Security") {
                        IosToggleRow("Prevent Cross-Site Tracking", app.safariPreventTracking, { v -> viewModel.updateAppConfig(appId) { it.copy(safariPreventTracking = v) } })
                        IosDivider()
                        IosRow(
                            title = "Clear History and Website Data",
                            titleColor = colors.accent,
                            onClick = { showClearSafari = true }
                        )
                    }
                }
            }
            "camera" -> {
                item {
                    IosInsetGroupedSection(header = "Capture Settings") {
                        IosRow(
                            title = "Formats",
                            value = app.cameraFormat,
                            showChevron = true,
                            onClick = {
                                val next = if (app.cameraFormat == "High Efficiency") "Most Compatible" else "High Efficiency"
                                viewModel.updateAppConfig(appId) { it.copy(cameraFormat = next) }
                            }
                        )
                        IosDivider()
                        IosRow(
                            title = "Record Video",
                            value = app.cameraVideoRes,
                            showChevron = true,
                            onClick = {
                                val options = listOf("1080p HD at 30 fps", "1080p HD at 60 fps", "4K at 30 fps", "4K at 60 fps")
                                val next = options[(options.indexOf(app.cameraVideoRes) + 1) % options.size]
                                viewModel.updateAppConfig(appId) { it.copy(cameraVideoRes = next) }
                            }
                        )
                        IosDivider()
                        IosToggleRow("Grid", app.cameraGrid, { v -> viewModel.updateAppConfig(appId) { it.copy(cameraGrid = v) } })
                        IosDivider()
                        IosToggleRow("Mirror Front Camera", app.cameraMirrorFront, { v -> viewModel.updateAppConfig(appId) { it.copy(cameraMirrorFront = v) } })
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection(header = "Preferred Language") {
                IosRow(
                    title = "Language",
                    value = app.preferredLanguage,
                    showChevron = true,
                    onClick = {
                        val langs = listOf("English", "Spanish", "French", "German", "Japanese")
                        val next = langs[(langs.indexOf(app.preferredLanguage) + 1) % langs.size]
                        viewModel.updateAppConfig(appId) { it.copy(preferredLanguage = next) }
                    }
                )
            }
        }
    }

    if (showClearSafari) {
        IosAlertDialog(
            title = "Clear History and Data?",
            message = "Clearing will remove history, cookies, and other browsing data.",
            confirmText = "Clear History",
            isDestructive = true,
            onDismiss = { showClearSafari = false },
            onConfirm = {
                showClearSafari = false
                viewModel.showHud("Safari", "History and website data cleared")
            }
        )
    }
}

@Composable
fun InstalledAppDetailScreen(
    packageName: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val app = state.realDevice?.installedApps?.firstOrNull { it.packageName == packageName }

    IosNavigationScaffold(
        title = app?.appName ?: packageName,
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Application Details") {
                IosRow("App Name", value = app?.appName ?: "Unknown")
                IosDivider()
                IosRow("Package ID", subtitle = packageName)
                IosDivider()
                IosRow("Version", value = app?.versionName ?: "—")
                IosDivider()
                IosRow("App Size", value = "${app?.apkSizeMb ?: 0} MB")
                IosDivider()
                IosRow("Category", value = if (app?.isSystemApp == true) "System App" else "Installed App")
            }
        }

        item {
            IosInsetGroupedSection(
                header = "Device Controls",
                footer = "Opens real Android system controls for permissions, storage, cache, notifications, or launches the app directly."
            ) {
                IosRow(
                    title = "Launch ${app?.appName ?: "App"}",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
                        if (launchIntent != null) {
                            launchIntent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                            runCatching { context.startActivity(launchIntent) }
                        } else {
                            viewModel.showHud("Cannot Launch", "This system package has no launcher screen")
                        }
                    }
                )
                IosDivider()
                IosRow(
                    title = "App Permissions, Storage & Uninstall",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openAppSystemDetails(packageName) }
                )
                IosDivider()
                IosRow(
                    title = "App Notification Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openAppSystemNotifications(packageName) }
                )
            }
        }
    }
}

