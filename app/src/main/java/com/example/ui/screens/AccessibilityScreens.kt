package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MotionPhotosOn
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ZoomIn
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IosSettingsState
import com.example.model.SettingsRoute
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDivider
import com.example.ui.components.IosIconBadge
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosSliderRow
import com.example.ui.components.IosToggleRow
import com.example.ui.overlay.assistiveIconFor
import com.example.ui.theme.IosBlueDark
import com.example.ui.theme.IosBlueLight
import com.example.ui.theme.IosDarkGrayIcon
import com.example.ui.theme.IosGreenLight
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AccessibilityRootScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel,
    backLabel: String
) {
    val accEnabled = state.realDevice?.accessibilityServiceEnabled == true
    val colors = LocalIosColors.current
    IosNavigationScaffold(
        title = "Accessibility",
        backLabel = backLabel,
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                header = "Android System Accessibility",
                footer = "Enable AssistiveTouch in Android Accessibility Settings to run the floating button and simultaneous multi-touch gestures over all apps and games."
            ) {
                IosRow(
                    title = "AssistiveTouch System Service",
                    value = if (accEnabled) "Active" else "Enable",
                    titleColor = if (accEnabled) colors.primaryText else colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Vision") {
                IosRow(
                    title = "VoiceOver",
                    value = if (state.voiceOverEnabled) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.RecordVoiceOver, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_voiceover",
                    onClick = { viewModel.push(SettingsRoute.VoiceOver) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Zoom",
                    value = if (state.zoomEnabled) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.ZoomIn, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_zoom",
                    onClick = { viewModel.push(SettingsRoute.Zoom) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Display & Text Size",
                    leading = { IosIconBadge(Icons.Rounded.FormatSize, IosBlueLight) },
                    showChevron = true,
                    testTagName = "acc_display_text_size",
                    onClick = { viewModel.push(SettingsRoute.DisplayAndTextSize) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Motion",
                    leading = { IosIconBadge(Icons.Rounded.MotionPhotosOn, IosGreenLight) },
                    showChevron = true,
                    testTagName = "acc_motion",
                    onClick = { viewModel.push(SettingsRoute.Motion) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Spoken Content",
                    leading = { IosIconBadge(Icons.Rounded.RecordVoiceOver, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_spoken_content",
                    onClick = { viewModel.push(SettingsRoute.SpokenContent) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Audio Descriptions",
                    value = if (state.audioDescriptions) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.ClosedCaption, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_audio_descriptions",
                    onClick = { viewModel.push(SettingsRoute.AudioDescriptions) }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Physical and Motor") {
                IosRow(
                    title = "Touch",
                    leading = { IosIconBadge(Icons.Rounded.TouchApp, IosBlueLight) },
                    showChevron = true,
                    testTagName = "acc_touch",
                    onClick = { viewModel.push(SettingsRoute.Touch) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Face ID & Attention",
                    leading = { IosIconBadge(Icons.Rounded.Face, IosGreenLight) },
                    showChevron = true,
                    testTagName = "acc_face_id_attention",
                    onClick = { viewModel.push(SettingsRoute.FaceIdAndAttention) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Switch Control",
                    value = if (state.switchControlEnabled) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.GridView, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_switch_control",
                    onClick = { viewModel.push(SettingsRoute.SwitchControl) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Voice Control",
                    value = if (state.voiceControlEnabled) "On" else "Off",
                    leading = { IosIconBadge(Icons.Rounded.GraphicEq, IosBlueLight) },
                    showChevron = true,
                    testTagName = "acc_voice_control",
                    onClick = { viewModel.push(SettingsRoute.VoiceControl) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Side Button",
                    leading = { IosIconBadge(Icons.Rounded.Smartphone, IosBlueLight) },
                    showChevron = true,
                    testTagName = "acc_side_button",
                    onClick = { viewModel.push(SettingsRoute.SideButton) }
                )
                IosDivider(58.dp)
                IosRow(
                    title = "Control Nearby Devices",
                    leading = { IosIconBadge(Icons.Rounded.Devices, IosDarkGrayIcon) },
                    showChevron = true,
                    testTagName = "acc_control_nearby",
                    onClick = { viewModel.push(SettingsRoute.ControlNearbyDevices) }
                )
            }
        }
    }
}

@Composable
fun TouchSettingsScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "Touch",
        backLabel = "Accessibility",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                footer = "AssistiveTouch allows you to use your iPhone if you have difficulty touching the screen or if you require an adaptive accessory."
            ) {
                IosRow(
                    title = "AssistiveTouch",
                    value = if (state.assistiveTouchEnabled) "On" else "Off",
                    showChevron = true,
                    testTagName = "touch_assistive_touch",
                    onClick = { viewModel.push(SettingsRoute.AssistiveTouch) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "Swipe down on the bottom edge of the screen to bring the top into reach."
            ) {
                IosToggleRow(
                    title = "Reachability",
                    checked = state.reachabilityEnabled,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(reachabilityEnabled = v) } },
                    testTagName = "touch_reachability_switch"
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "Press on the display using a different length of time to reveal content previews, actions and contextual menus."
            ) {
                IosRow(
                    title = "Haptic Touch",
                    value = state.hapticTouchDuration,
                    showChevron = true,
                    testTagName = "touch_haptic_touch",
                    onClick = { viewModel.push(SettingsRoute.HapticTouch) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "If you have trouble using the touchscreen, adjust the following settings to change how the screen will respond to touches."
            ) {
                IosRow(
                    title = "Touch Accommodations",
                    value = if (state.touchAccommodationsEnabled) "On" else "Off",
                    showChevron = true,
                    testTagName = "touch_accommodations",
                    onClick = { viewModel.push(SettingsRoute.TouchAccommodations) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "Wake the screen when you tap the display."
            ) {
                IosToggleRow(
                    title = "Tap to Wake",
                    checked = state.tapToWakeEnabled,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(tapToWakeEnabled = v) } },
                    testTagName = "touch_tap_to_wake_switch"
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "If you tend to shake your iPhone by accident, you can disable Shake to Undo to prevent the Undo alert from appearing."
            ) {
                IosToggleRow(
                    title = "Shake to Undo",
                    checked = state.shakeToUndoEnabled,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(shakeToUndoEnabled = v) } },
                    testTagName = "touch_shake_to_undo_switch"
                )
            }
        }
    }
}

@Composable
fun AssistiveTouchScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    var isEditing by remember { mutableStateOf(false) }

    IosNavigationScaffold(
        title = "AssistiveTouch",
        backLabel = "Touch",
        onBack = { viewModel.pop() },
        trailingActionLabel = if (isEditing) "Done" else "Edit",
        trailingActionTag = "assistive_edit_button",
        onTrailingAction = { isEditing = !isEditing }
    ) {
        item {
            val serviceActive = state.realDevice?.accessibilityServiceEnabled == true
            val overlayAllowed = state.realDevice?.overlayPermissionGranted == true
            IosInsetGroupedSection(
                header = "Device System Service (Works Over All Apps)",
                footer = if (serviceActive) {
                    "AssistiveTouch system service is ACTIVE. The floating button and multi-touch custom gestures work over every app and game on your device."
                } else {
                    "To use AssistiveTouch and custom multi-touch gestures across other apps and games on your device, enable 'AssistiveTouch' in Android Accessibility Settings."
                }
            ) {
                IosRow(
                    title = "Accessibility Service",
                    value = if (serviceActive) "Active" else "Enable",
                    titleColor = if (serviceActive) colors.green else colors.accent,
                    showChevron = true,
                    testTagName = "assistive_enable_service_row",
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                )
                IosDivider()
                IosRow(
                    title = "Display Over Other Apps",
                    value = if (overlayAllowed) "Allowed" else "Allow",
                    titleColor = if (overlayAllowed) colors.primaryText else colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openSystemSettings(
                            android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            packageUri = true
                        )
                    }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "AssistiveTouch allows you to use your device across all apps with an on-screen floating menu and simultaneous multi-touch custom gestures."
            ) {
                IosToggleRow(
                    title = "AssistiveTouch",
                    checked = state.assistiveTouchEnabled,
                    onCheckedChange = { v ->
                        viewModel.updateState { it.copy(assistiveTouchEnabled = v) }
                        if (v && state.realDevice?.accessibilityServiceEnabled != true) {
                            viewModel.showHud(
                                "Enable System Service",
                                "Tap Accessibility Service above for all-app overlay"
                            )
                        }
                    },
                    testTagName = "assistive_touch_master_switch"
                )
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Customise Top Level Menu",
                    showChevron = true,
                    testTagName = "assistive_customise_menu",
                    onClick = { viewModel.push(SettingsRoute.CustomiseTopLevelMenu) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                header = "Custom Actions",
                footer = "Custom actions allow you to interact directly with the AssistiveTouch icon without opening the menu."
            ) {
                IosRow(
                    title = "Single-Tap",
                    value = state.assistiveSingleTapAction,
                    showChevron = true,
                    testTagName = "assistive_single_tap",
                    onClick = { viewModel.push(SettingsRoute.CustomActionPicker("Single-Tap")) }
                )
                IosDivider()
                IosRow(
                    title = "Double-Tap",
                    value = state.assistiveDoubleTapAction,
                    showChevron = true,
                    testTagName = "assistive_double_tap",
                    onClick = { viewModel.push(SettingsRoute.CustomActionPicker("Double-Tap")) }
                )
                IosDivider()
                IosRow(
                    title = "Long Press",
                    value = state.assistiveLongPressAction,
                    showChevron = true,
                    testTagName = "assistive_long_press",
                    onClick = { viewModel.push(SettingsRoute.CustomActionPicker("Long Press")) }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                header = "Custom Gestures",
                footer = "Custom gestures allow you to record gestures that can be activated from Custom in the Menu."
            ) {
                state.customGestures.forEachIndexed { idx, gesture ->
                    IosRow(
                        title = gesture.name,
                        leading = if (isEditing) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.RemoveCircle,
                                    contentDescription = "Delete ${gesture.name}",
                                    tint = colors.red,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { viewModel.deleteCustomGesture(gesture.id) }
                                        .testTag("delete_gesture_${gesture.name}")
                                )
                            }
                        } else null,
                        trailing = if (isEditing) {
                            {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (idx > 0) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowUpward,
                                            contentDescription = "Move Up",
                                            tint = colors.secondaryText,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable { viewModel.moveCustomGesture(gesture.id, true) }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    if (idx < state.customGestures.lastIndex) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDownward,
                                            contentDescription = "Move Down",
                                            tint = colors.secondaryText,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable { viewModel.moveCustomGesture(gesture.id, false) }
                                        )
                                    }
                                }
                            }
                        } else {
                            {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(colors.accent.copy(alpha = 0.14f))
                                            .clickable { viewModel.armCustomGesture(gesture) }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                            .testTag("use_gesture_${gesture.name}")
                                    ) {
                                        Text(
                                            text = "Use",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.accent
                                        )
                                    }
                                }
                            }
                        },
                        onClick = if (!isEditing) {
                            { viewModel.replayGestureOverlay(gesture) }
                        } else null
                    )
                    IosDivider()
                }
                IosRow(
                    title = "Create New Gesture...",
                    showChevron = true,
                    testTagName = "create_new_gesture_row",
                    onClick = { viewModel.openNewGestureModal() }
                )
            }
        }

        item {
            IosInsetGroupedSection(
                footer = "Reduces the visibility of AssistiveTouch when not in use."
            ) {
                IosRow(
                    title = "Idle Opacity",
                    value = "${(state.assistiveIdleOpacity * 100).roundToInt()}%",
                    showChevron = true,
                    testTagName = "assistive_idle_opacity",
                    onClick = { viewModel.push(SettingsRoute.IdleOpacity) }
                )
            }
        }
    }
}

@Composable
fun CustomiseTopLevelMenuScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    var editingSlotIndex by remember { mutableStateOf<Int?>(null) }
    val availableActions = listOf(
        "Notification Centre", "Custom", "Device", "Home",
        "Control Centre", "Siri", "Screenshot", "Lock Screen"
    )

    IosNavigationScaffold(
        title = "Customise Top Level Menu",
        backLabel = "AssistiveTouch",
        onBack = { viewModel.pop() }
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Tap an icon to change its action.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Interactive radial preview
                Box(
                    modifier = Modifier
                        .size(280.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(colors.groupedSurface)
                        .border(0.75.dp, colors.separator, RoundedCornerShape(30.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val icons = state.assistiveTopLevelIcons
                    val count = icons.size.coerceAtLeast(1)
                    val radius = 90.dp
                    icons.forEachIndexed { idx, label ->
                        val angle = (-PI / 2.0) + (2.0 * PI * idx / count)
                        val xOff = (cos(angle) * radius.value).dp
                        val yOff = (sin(angle) * radius.value).dp
                        Column(
                            modifier = Modifier
                                .offset(x = xOff, y = yOff)
                                .width(80.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { editingSlotIndex = idx }
                                .padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.accent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = assistiveIconFor(label),
                                    contentDescription = label,
                                    tint = colors.primaryText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryText,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Stepper: [-] 6 Icons [+]
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.groupedSurface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.elevatedSurface)
                            .clickable(enabled = state.assistiveTopLevelIcons.size > 1) {
                                viewModel.setTopLevelMenuCount(-1)
                            }
                            .testTag("top_menu_minus"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Remove, "Remove Icon", tint = colors.primaryText)
                    }
                    Text(
                        text = "${state.assistiveTopLevelIcons.size} Icons",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = colors.primaryText
                    )
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(colors.elevatedSurface)
                            .clickable(enabled = state.assistiveTopLevelIcons.size < 8) {
                                viewModel.setTopLevelMenuCount(1)
                            }
                            .testTag("top_menu_plus"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, "Add Icon", tint = colors.primaryText)
                    }
                }
            }
        }

        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Reset...",
                    titleColor = colors.accent,
                    onClick = { viewModel.resetTopLevelMenu() }
                )
            }
        }
    }

    editingSlotIndex?.let { slotIdx ->
        IosAlertDialog(
            title = "Choose Icon Action",
            message = "Select an action for slot ${slotIdx + 1}.",
            confirmText = "Done",
            dismissText = "Cancel",
            onDismiss = { editingSlotIndex = null },
            onConfirm = { editingSlotIndex = null },
            bodyContent = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    availableActions.forEach { action ->
                        val selected = state.assistiveTopLevelIcons.getOrNull(slotIdx) == action
                        IosRow(
                            title = action,
                            checked = selected,
                            onClick = {
                                viewModel.replaceTopLevelIcon(slotIdx, action)
                                editingSlotIndex = null
                            }
                        )
                    }
                }
            }
        )
    }
}

@Composable
fun CustomActionPickerScreen(
    triggerType: String,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val currentSelection = when (triggerType) {
        "Single-Tap" -> state.assistiveSingleTapAction
        "Double-Tap" -> state.assistiveDoubleTapAction
        else -> state.assistiveLongPressAction
    }
    val actions = listOf(
        "None", "Open Menu", "Screenshot", "Lock Screen", "Home", "Siri",
        "Notification Centre", "Control Centre"
    )

    IosNavigationScaffold(
        title = triggerType,
        backLabel = "AssistiveTouch",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "System") {
                actions.forEachIndexed { idx, action ->
                    IosRow(
                        title = action,
                        checked = currentSelection == action,
                        testTagName = "action_option_${action.lowercase().replace(" ", "_")}",
                        onClick = {
                            viewModel.updateState { s ->
                                when (triggerType) {
                                    "Single-Tap" -> s.copy(assistiveSingleTapAction = action)
                                    "Double-Tap" -> s.copy(assistiveDoubleTapAction = action)
                                    else -> s.copy(assistiveLongPressAction = action)
                                }
                            }
                        }
                    )
                    if (idx < actions.lastIndex) IosDivider()
                }
            }
        }
    }
}

@Composable
fun IdleOpacityScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "Idle Opacity",
        backLabel = "AssistiveTouch",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(
                footer = "Reduces the visibility of AssistiveTouch when not in use. Current opacity: ${(state.assistiveIdleOpacity * 100).roundToInt()}%."
            ) {
                IosSliderRow(
                    value = state.assistiveIdleOpacity,
                    onValueChange = { v -> viewModel.updateState { it.copy(assistiveIdleOpacity = v) } },
                    valueRange = 0.15f..1.0f,
                    leadingLabel = "15%",
                    trailingLabel = "100%",
                    testTagName = "idle_opacity_slider"
                )
            }
        }
    }
}

@Composable
fun DisplayAndTextSizeScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    IosNavigationScaffold(
        title = "Display & Text Size",
        backLabel = "Accessibility",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection {
                IosToggleRow(
                    title = "Bold Text",
                    checked = state.boldText,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(boldText = v) } },
                    testTagName = "acc_bold_text_switch"
                )
                IosDivider()
                IosRow(
                    title = "Larger Text",
                    value = "${(state.textSizeScale * 100).roundToInt()}%",
                    showChevron = true,
                    onClick = { viewModel.push(SettingsRoute.TextSize) }
                )
                IosDivider()
                IosToggleRow(
                    title = "Button Shapes",
                    checked = state.buttonShapes,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(buttonShapes = v) } }
                )
                IosDivider()
                IosToggleRow(
                    title = "Reduce Transparency",
                    checked = state.reduceTransparency,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(reduceTransparency = v) } }
                )
                IosDivider()
                IosToggleRow(
                    title = "Increase Contrast",
                    checked = state.increaseContrast,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(increaseContrast = v) } }
                )
                IosDivider()
                IosToggleRow(
                    title = "Smart Invert",
                    checked = state.smartInvert,
                    onCheckedChange = { v -> viewModel.updateState { it.copy(smartInvert = v) } },
                    testTagName = "acc_smart_invert_switch"
                )
                IosDivider()
                IosRow(
                    title = "Open Android Vision & Color Settings",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                )
            }
        }
    }
}

@Composable
fun AccessibilitySubScreens(
    route: SettingsRoute,
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    when (route) {
        SettingsRoute.Motion -> {
            IosNavigationScaffold(title = "Motion", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Reduce the motion of the user interface, including the parallax effect of icons and push transitions.") {
                        IosToggleRow("Reduce Motion", state.reduceMotion, { v -> viewModel.updateState { it.copy(reduceMotion = v) } })
                        IosDivider()
                        IosToggleRow("Auto-Play Video Previews", state.autoPlayVideoPreviews, { v -> viewModel.updateState { it.copy(autoPlayVideoPreviews = v) } })
                    }
                }
            }
        }
        SettingsRoute.VoiceOver -> {
            IosNavigationScaffold(title = "VoiceOver / TalkBack", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Android's built-in screen reader (TalkBack) can be toggled directly in Android Accessibility Settings.") {
                        IosToggleRow("VoiceOver", state.voiceOverEnabled, { v -> viewModel.updateState { it.copy(voiceOverEnabled = v) } })
                        IosDivider()
                        IosRow(
                            title = "Open Android TalkBack & Accessibility",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.Zoom -> {
            IosNavigationScaffold(title = "Zoom / Magnification", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "System-wide screen magnification can be enabled in Android Accessibility Settings.") {
                        IosToggleRow("Zoom", state.zoomEnabled, { v -> viewModel.updateState { it.copy(zoomEnabled = v) } })
                        IosDivider()
                        IosRow(
                            title = "Open Android Magnification Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.SpokenContent -> {
            IosNavigationScaffold(title = "Spoken Content", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection {
                        IosToggleRow("Speak Selection", state.speakSelection, { v -> viewModel.updateState { it.copy(speakSelection = v) } })
                        IosDivider()
                        IosToggleRow("Speak Screen", state.speakScreen, { v -> viewModel.updateState { it.copy(speakScreen = v) } })
                        IosDivider()
                        IosRow(
                            title = "Open Android Text-to-Speech Output",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = {
                                viewModel.openBestSystemSettings(
                                    "com.android.settings.TTS_SETTINGS",
                                    android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS
                                )
                            }
                        )
                    }
                }
            }
        }
        SettingsRoute.AudioDescriptions -> {
            IosNavigationScaffold(title = "Audio Descriptions", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "When available, automatically play audio descriptions of visual content.") {
                        IosToggleRow("Audio Descriptions", state.audioDescriptions, { v -> viewModel.updateState { it.copy(audioDescriptions = v) } })
                    }
                }
            }
        }
        SettingsRoute.HapticTouch -> {
            var pressed by remember { mutableStateOf(false) }
            val scale by animateFloatAsState(if (pressed) 1.07f else 1f, label = "hapticPreview")
            IosNavigationScaffold(title = "Haptic Touch", backLabel = "Touch", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(header = "Touch Duration") {
                        listOf("Fast", "Default", "Slow").forEachIndexed { idx, opt ->
                            IosRow(
                                title = opt,
                                checked = state.hapticTouchDuration == opt,
                                onClick = { viewModel.updateState { it.copy(hapticTouchDuration = opt) } }
                            )
                            if (idx < 2) IosDivider()
                        }
                    }
                }
                item {
                    IosInsetGroupedSection(header = "Touch Duration Test", footer = "Touch and hold the preview card above to test Haptic Touch speed.") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                                .scale(scale)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.accent.copy(alpha = 0.18f))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            pressed = true
                                            tryAwaitRelease()
                                            pressed = false
                                        }
                                    )
                                }
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (pressed) "Preview Popped (${state.hapticTouchDuration})" else "Touch & Hold to Test",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.accent
                            )
                        }
                    }
                }
            }
        }
        SettingsRoute.TouchAccommodations -> {
            IosNavigationScaffold(title = "Touch Accommodations", backLabel = "Touch", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection {
                        IosToggleRow("Touch Accommodations", state.touchAccommodationsEnabled, { v -> viewModel.updateState { it.copy(touchAccommodationsEnabled = v) } })
                        IosDivider()
                        IosToggleRow("Hold Duration", state.holdDurationEnabled, { v -> viewModel.updateState { it.copy(holdDurationEnabled = v) } })
                        IosDivider()
                        IosRow(
                            title = "Open Android Touch & Timing Settings",
                            titleColor = colors.accent,
                            showChevron = true,
                            onClick = { viewModel.openSystemSettings(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS) }
                        )
                    }
                }
            }
        }
        SettingsRoute.FaceIdAndAttention -> {
            IosNavigationScaffold(title = "Face ID & Attention", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "TrueDepth camera will provide an additional level of security by verifying that you are looking at iPhone before unlocking.") {
                        IosToggleRow("Require Attention for Face ID", state.requireAttentionForFaceId, { v -> viewModel.updateState { it.copy(requireAttentionForFaceId = v) } })
                        IosDivider()
                        IosToggleRow("Attention-Aware Features", state.attentionAwareFeatures, { v -> viewModel.updateState { it.copy(attentionAwareFeatures = v) } })
                    }
                }
            }
        }
        SettingsRoute.SwitchControl -> {
            IosNavigationScaffold(title = "Switch Control", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Switch Control allows you to use your iPhone by sequentially highlighting items on the screen that can be activated through an adaptive accessory.") {
                        IosToggleRow("Switch Control", state.switchControlEnabled, { v -> viewModel.updateState { it.copy(switchControlEnabled = v) } })
                    }
                }
            }
        }
        SettingsRoute.VoiceControl -> {
            IosNavigationScaffold(title = "Voice Control", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Speak commands to interact with your iPhone hands-free.") {
                        IosToggleRow("Voice Control", state.voiceControlEnabled, { v -> viewModel.updateState { it.copy(voiceControlEnabled = v) } })
                    }
                }
            }
        }
        SettingsRoute.SideButton -> {
            IosNavigationScaffold(title = "Side Button", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(header = "Click Speed") {
                        listOf("Default", "Slow", "Slowest").forEachIndexed { idx, opt ->
                            IosRow(
                                title = opt,
                                checked = state.sideButtonClickSpeed == opt,
                                onClick = { viewModel.updateState { it.copy(sideButtonClickSpeed = opt) } }
                            )
                            if (idx < 2) IosDivider()
                        }
                    }
                }
            }
        }
        SettingsRoute.ControlNearbyDevices -> {
            IosNavigationScaffold(title = "Control Nearby Devices", backLabel = "Accessibility", onBack = { viewModel.pop() }) {
                item {
                    IosInsetGroupedSection(footer = "Use your iPhone to remotely control nearby Apple devices signed in to the same iCloud account.") {
                        IosRow(
                            title = "Control Nearby Devices",
                            titleColor = colors.accent,
                            onClick = { viewModel.showHud("Searching Nearby", "Looking for signed-in Apple devices...") }
                        )
                    }
                }
            }
        }
        else -> Unit
    }
}
