package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.service.AssistiveAccessibilityService
import com.example.ui.overlay.AssistiveTouchOverlay
import com.example.ui.overlay.LockedGestureAnchorState
import com.example.ui.overlay.NewGestureModalSheet
import com.example.ui.overlay.passiveLockedGestureObserver
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AccessibilityRootScreen
import com.example.ui.screens.AccessibilitySubScreens
import com.example.ui.screens.AppNotificationDetailScreen
import com.example.ui.screens.AppSettingsDetailScreen
import com.example.ui.screens.AppStoreScreen
import com.example.ui.screens.InstalledAppDetailScreen
import com.example.ui.screens.AppleAccountDetailScreen
import com.example.ui.screens.AppleAccountScreen
import com.example.ui.screens.AssistiveTouchScreen
import com.example.ui.screens.AutoLockScreen
import com.example.ui.screens.BatteryHealthScreen
import com.example.ui.screens.BatterySettingsScreen
import com.example.ui.screens.BluetoothSettingsScreen
import com.example.ui.screens.ControlCentreScreen
import com.example.ui.screens.CustomActionPickerScreen
import com.example.ui.screens.CustomiseTopLevelMenuScreen
import com.example.ui.screens.DisplayAndBrightnessScreen
import com.example.ui.screens.DisplayAndTextSizeScreen
import com.example.ui.screens.EmergencySosScreen
import com.example.ui.screens.ExposureNotificationsScreen
import com.example.ui.screens.FaceIdAndPasscodeScreen
import com.example.ui.screens.FocusDetailScreen
import com.example.ui.screens.FocusListScreen
import com.example.ui.screens.GeneralRootScreen
import com.example.ui.screens.GeneralSubScreens
import com.example.ui.screens.HomeScreenAppLibraryScreen
import com.example.ui.screens.ICloudScreen
import com.example.ui.screens.IPhoneStorageScreen
import com.example.ui.screens.IdleOpacityScreen
import com.example.ui.screens.LocationServicesScreen
import com.example.ui.screens.MobileServiceScreen
import com.example.ui.screens.NightShiftScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PasswordsScreen
import com.example.ui.screens.PermissionCategoryScreen
import com.example.ui.screens.PersonalHotspotScreen
import com.example.ui.screens.PrivacyAndSecurityScreen
import com.example.ui.screens.ScreenTimeScreen
import com.example.ui.screens.SettingsRootScreen
import com.example.ui.screens.SiriAndSearchScreen
import com.example.ui.screens.SoftwareUpdateScreen
import com.example.ui.screens.SoundsAndHapticsScreen
import com.example.ui.screens.StandByScreen
import com.example.ui.screens.TextSizeScreen
import com.example.ui.screens.TonePickerScreen
import com.example.ui.screens.TouchSettingsScreen
import com.example.ui.screens.TrackingScreen
import com.example.ui.screens.VpnSettingsScreen
import com.example.ui.screens.WalletAndApplePayScreen
import com.example.ui.screens.WallpaperScreen
import com.example.ui.screens.WiFiSettingsScreen
import com.example.ui.theme.AccessibilityVisualSettings
import com.example.ui.theme.IosSettingsTheme
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.NavigationState
import com.example.viewmodel.SettingsViewModel

@Composable
fun IosSettingsApp(
    viewModel: SettingsViewModel = viewModel(),
    openNewGestureTrigger: Int = 0,
    onDarkThemeChanged: (Boolean) -> Unit = {},
    onBrightnessChanged: (Float) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val nav by viewModel.nav.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val systemServiceRunning by AssistiveAccessibilityService.isRunningFlow.collectAsStateWithLifecycle()
    val lockedGestureState = remember { LockedGestureAnchorState() }
    val localView = LocalView.current
    val gestureScope = rememberCoroutineScope()

    // Refresh real device telemetry (Wi-Fi, Bluetooth, Battery, Accessibility Service status, Storage)
    // every time user returns from Android System Settings!
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDeviceSnapshot()
    }

    androidx.compose.runtime.LaunchedEffect(openNewGestureTrigger) {
        if (openNewGestureTrigger > 0) {
            viewModel.navigateFromSearch(SettingsRoute.AssistiveTouch)
            viewModel.openNewGestureModal()
        }
    }

    val effectiveDark = if (state.smartInvert) !state.darkMode else state.darkMode
    androidx.compose.runtime.LaunchedEffect(effectiveDark) {
        onDarkThemeChanged(effectiveDark)
    }

    androidx.compose.runtime.LaunchedEffect(state.brightness) {
        onBrightnessChanged(state.brightness)
    }

    // System back button handling for nested screens, armed gestures, and gesture modal
    BackHandler(enabled = state.showNewGestureModal || state.armedCustomGesture != null || nav.stack.size > 1) {
        when {
            state.showNewGestureModal -> viewModel.closeNewGestureModal()
            state.armedCustomGesture != null -> viewModel.armCustomGesture(null)
            else -> viewModel.pop()
        }
    }

    IosSettingsTheme(
        darkTheme = state.darkMode,
        visuals = AccessibilityVisualSettings(
            boldText = state.boldText,
            textScale = state.textSizeScale,
            buttonShapes = state.buttonShapes,
            reduceTransparency = state.reduceTransparency,
            increaseContrast = state.increaseContrast,
            reduceMotion = state.reduceMotion,
            smartInvert = state.smartInvert
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalIosColors.current.background)
                .passiveLockedGestureObserver(
                    armedGesture = state.armedCustomGesture,
                    systemServiceRunning = systemServiceRunning,
                    lockedState = lockedGestureState,
                    localView = localView,
                    scope = gestureScope
                )
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 740.dp

                if (isExpanded) {
                    // iPadOS-style Two-Pane Split Layout on Tablets / Foldables
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .width(340.dp)
                                .fillMaxHeight()
                        ) {
                            SettingsRootScreen(
                                state = state,
                                searchQuery = searchQuery,
                                viewModel = viewModel,
                                onNavigate = { route -> viewModel.navigateFromSearch(route) }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(0.5.dp)
                                .fillMaxHeight()
                                .background(LocalIosColors.current.separator)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            val detailRoute = if (nav.current == SettingsRoute.Root) {
                                SettingsRoute.Accessibility
                            } else {
                                nav.current
                            }
                            SettingsAnimatedPane(
                                route = detailRoute,
                                nav = nav,
                                state = state,
                                searchQuery = searchQuery,
                                viewModel = viewModel
                            )
                        }
                    }
                } else {
                    // iPhone Single-Pane Horizontal Push/Pop Navigation
                    SettingsAnimatedPane(
                        route = nav.current,
                        nav = nav,
                        state = state,
                        searchQuery = searchQuery,
                        viewModel = viewModel
                    )
                }
            }

            // Live Night Shift Warm Amber Tint Overlay
            if (state.nightShiftManualUntilTomorrow || state.nightShiftScheduled) {
                val warmAlpha = (0.08f + state.nightShiftWarmth * 0.20f).coerceIn(0.06f, 0.28f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFF8C00).copy(alpha = warmAlpha))
                )
            }

            // Floating AssistiveTouch Button & 6-Icon Radial Menu Overlay
            // (Automatically yields to the real system-wide AssistiveAccessibilityService when active!)
            AssistiveTouchOverlay(
                state = state,
                systemServiceRunning = systemServiceRunning,
                lockedGestureState = lockedGestureState,
                onActionTriggered = { action -> viewModel.triggerAssistiveAction(action) },
                onArmCustomGesture = { gesture -> viewModel.armCustomGesture(gesture) },
                onCreateNewGesture = { viewModel.openNewGestureModal() },
                onHint = { title, sub -> viewModel.showHud(title, sub) }
            )

            // Full-Screen Interactive New Gesture Modal Sheet
            NewGestureModalSheet(
                visible = state.showNewGestureModal,
                recordedStrokes = state.draftGestureStrokes,
                onAddStroke = { stroke -> viewModel.addDraftGestureStroke(stroke) },
                onClearStrokes = { viewModel.clearDraftGestureStrokes() },
                onCancel = { viewModel.closeNewGestureModal() },
                onSaveGesture = { name, strokes -> viewModel.saveCustomGesture(name, strokes) }
            )

            // Dynamic Island Style Transient System Feedback HUD
            AnimatedVisibility(
                visible = state.hudBanner != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(tween(180)),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(tween(200)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 8.dp)
            ) {
                state.hudBanner?.let { hud ->
                    Column(
                        modifier = Modifier
                            .shadow(12.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color(0xF01C1C1E))
                            .border(0.75.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = hud.title,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                        if (hud.subtitle.isNotBlank()) {
                            Text(
                                text = hud.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFAEAEB2)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsAnimatedPane(
    route: SettingsRoute,
    nav: NavigationState,
    state: IosSettingsState,
    searchQuery: String,
    viewModel: SettingsViewModel
) {
    val duration = if (state.reduceMotion) 0 else 280
    AnimatedContent(
        targetState = route,
        transitionSpec = {
            if (state.reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else if (nav.isPopping) {
                (slideInHorizontally(tween(duration)) { width -> -width / 3 } + fadeIn(tween(duration))) togetherWith
                    slideOutHorizontally(tween(duration)) { width -> width }
            } else {
                slideInHorizontally(tween(duration)) { width -> width } togetherWith
                    (slideOutHorizontally(tween(duration)) { width -> -width / 3 } + fadeOut(tween(duration)))
            }
        },
        label = "iosPushPopNav"
    ) { activeRoute ->
        SettingsRouteHost(
            route = activeRoute,
            backLabel = nav.previous?.title ?: "Settings",
            state = state,
            searchQuery = searchQuery,
            viewModel = viewModel
        )
    }
}

@Composable
private fun SettingsRouteHost(
    route: SettingsRoute,
    backLabel: String,
    state: IosSettingsState,
    searchQuery: String,
    viewModel: SettingsViewModel
) {
    when (route) {
        SettingsRoute.Root -> SettingsRootScreen(
            state = state,
            searchQuery = searchQuery,
            viewModel = viewModel,
            onNavigate = { viewModel.push(it) }
        )

        // 1. Apple Account
        SettingsRoute.AppleAccount -> AppleAccountScreen(state, viewModel)
        SettingsRoute.ICloud -> ICloudScreen(state, viewModel)
        is SettingsRoute.AppleAccountDetail -> AppleAccountDetailScreen(route.section, state, viewModel)
        SettingsRoute.AppleAccountSub -> AppleAccountScreen(state, viewModel)

        // 2. Connectivity
        SettingsRoute.WiFi -> WiFiSettingsScreen(state, viewModel)
        SettingsRoute.Bluetooth -> BluetoothSettingsScreen(state, viewModel)
        SettingsRoute.MobileService -> MobileServiceScreen(state, viewModel)
        SettingsRoute.PersonalHotspot -> PersonalHotspotScreen(state, viewModel)
        SettingsRoute.Vpn -> VpnSettingsScreen(state, viewModel)

        // 3. Notifications, Sounds & Focus
        SettingsRoute.Notifications -> NotificationsScreen(state, viewModel)
        is SettingsRoute.AppNotificationDetail -> AppNotificationDetailScreen(route.appId, state, viewModel)
        SettingsRoute.SoundsAndHaptics -> SoundsAndHapticsScreen(state, viewModel)
        is SettingsRoute.TonePicker -> TonePickerScreen(route.isRingtone, state, viewModel)
        SettingsRoute.Focus -> FocusListScreen(state, viewModel)
        is SettingsRoute.FocusDetail -> FocusDetailScreen(route.focusId, state, viewModel)
        SettingsRoute.ScreenTime -> ScreenTimeScreen(state, viewModel)

        // 4. General & Customization
        SettingsRoute.General -> GeneralRootScreen(state, viewModel)
        SettingsRoute.About -> AboutScreen(state, viewModel)
        SettingsRoute.SoftwareUpdate -> SoftwareUpdateScreen(state, viewModel)
        SettingsRoute.IPhoneStorage -> IPhoneStorageScreen(state, viewModel)
        SettingsRoute.AirDrop,
        SettingsRoute.AirPlayContinuity,
        SettingsRoute.PictureInPicture,
        SettingsRoute.CarPlay,
        SettingsRoute.BackgroundAppRefresh,
        SettingsRoute.DateAndTime,
        SettingsRoute.Keyboard,
        SettingsRoute.Fonts,
        SettingsRoute.LanguageAndRegion,
        SettingsRoute.TransferOrReset -> GeneralSubScreens(route, state, viewModel)

        SettingsRoute.ControlCentre -> ControlCentreScreen(state, viewModel)
        SettingsRoute.DisplayAndBrightness -> DisplayAndBrightnessScreen(state, viewModel)
        SettingsRoute.NightShift -> NightShiftScreen(state, viewModel)
        SettingsRoute.AutoLock -> AutoLockScreen(state, viewModel)
        SettingsRoute.TextSize -> TextSizeScreen(state, viewModel)
        SettingsRoute.HomeScreenAndAppLibrary -> HomeScreenAppLibraryScreen(state, viewModel)

        // Accessibility (Exact Video Flow)
        SettingsRoute.Accessibility -> AccessibilityRootScreen(state, viewModel, backLabel)
        SettingsRoute.Touch -> TouchSettingsScreen(state, viewModel)
        SettingsRoute.AssistiveTouch -> AssistiveTouchScreen(state, viewModel)
        SettingsRoute.CustomiseTopLevelMenu -> CustomiseTopLevelMenuScreen(state, viewModel)
        is SettingsRoute.CustomActionPicker -> CustomActionPickerScreen(route.triggerType, state, viewModel)
        SettingsRoute.IdleOpacity -> IdleOpacityScreen(state, viewModel)
        SettingsRoute.DisplayAndTextSize -> DisplayAndTextSizeScreen(state, viewModel)
        SettingsRoute.Motion,
        SettingsRoute.VoiceOver,
        SettingsRoute.Zoom,
        SettingsRoute.SpokenContent,
        SettingsRoute.AudioDescriptions,
        SettingsRoute.HapticTouch,
        SettingsRoute.TouchAccommodations,
        SettingsRoute.FaceIdAndAttention,
        SettingsRoute.SwitchControl,
        SettingsRoute.VoiceControl,
        SettingsRoute.SideButton,
        SettingsRoute.ControlNearbyDevices -> AccessibilitySubScreens(route, state, viewModel)

        SettingsRoute.Wallpaper -> WallpaperScreen(state, viewModel)
        SettingsRoute.StandBy -> StandByScreen(state, viewModel)
        SettingsRoute.SiriAndSearch -> SiriAndSearchScreen(state, viewModel)
        SettingsRoute.FaceIdAndPasscode -> FaceIdAndPasscodeScreen(state, viewModel)
        SettingsRoute.EmergencySos -> EmergencySosScreen(state, viewModel)
        SettingsRoute.ExposureNotifications -> ExposureNotificationsScreen(state, viewModel)

        // 5. Battery & Privacy
        SettingsRoute.Battery -> BatterySettingsScreen(state, viewModel)
        SettingsRoute.BatteryHealth -> BatteryHealthScreen(state, viewModel)
        SettingsRoute.PrivacyAndSecurity -> PrivacyAndSecurityScreen(state, viewModel)
        SettingsRoute.LocationServices -> LocationServicesScreen(state, viewModel)
        SettingsRoute.Tracking -> TrackingScreen(state, viewModel)
        is SettingsRoute.PermissionCategory -> PermissionCategoryScreen(route.category, state, viewModel)

        // 6. App Store, Wallet & Passwords
        SettingsRoute.AppStore -> AppStoreScreen(state, viewModel)
        SettingsRoute.WalletAndApplePay -> WalletAndApplePayScreen(state, viewModel)
        SettingsRoute.Passwords -> PasswordsScreen(state, viewModel)

        // 7. System & Installed Apps
        is SettingsRoute.AppSettings -> AppSettingsDetailScreen(route.appId, state, viewModel)
        is SettingsRoute.InstalledAppDetail -> InstalledAppDetailScreen(route.packageName, state, viewModel)
    }
}
