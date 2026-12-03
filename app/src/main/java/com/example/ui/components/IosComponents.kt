package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalAccessibilityVisuals
import com.example.ui.theme.LocalIosColors

@Composable
fun IosNavigationScaffold(
    title: String,
    modifier: Modifier = Modifier,
    backLabel: String? = null,
    onBack: (() -> Unit)? = null,
    largeTitle: Boolean = false,
    trailingActionLabel: String? = null,
    trailingActionTag: String = "nav_trailing_action",
    onTrailingAction: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    stickySubHeader: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val colors = LocalIosColors.current
    val visuals = LocalAccessibilityVisuals.current
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 28
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Translucent iOS Top Navigation Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isScrolled || !largeTitle) colors.navBarBackground else colors.background)
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 6.dp)
                ) {
                    // Leading Back Button
                    if (backLabel != null && onBack != null) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    onClick = onBack,
                                    role = Role.Button
                                )
                                .padding(horizontal = 4.dp, vertical = 10.dp)
                                .testTag("nav_back_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Back to $backLabel",
                                tint = colors.accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = backLabel,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (visuals.buttonShapes) TextDecoration.Underline else TextDecoration.None
                                ),
                                color = colors.accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Center Title
                    if (!largeTitle || isScrolled) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 88.dp)
                        )
                    }

                    // Trailing Action (Edit / Done / Add)
                    if (trailingActionLabel != null && onTrailingAction != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onTrailingAction, role = Role.Button)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag(trailingActionTag),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = trailingActionLabel,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (visuals.buttonShapes) TextDecoration.Underline else TextDecoration.None
                                ),
                                color = colors.accent
                            )
                        }
                    }
                }

                stickySubHeader?.invoke()

                if (isScrolled || !largeTitle) {
                    HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(
                    top = if (largeTitle) 2.dp else 14.dp,
                    bottom = 44.dp
                )
            ) {
                if (largeTitle) {
                    item(key = "ios_large_title") {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.displayLarge,
                            color = colors.primaryText,
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 2.dp,
                                bottom = 10.dp
                            )
                        )
                    }
                }
                content()
                item(key = "ios_nav_bar_spacer") {
                    Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
            }
        }
    }
}

@Composable
fun IosSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search"
) {
    val colors = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.searchBarBackground)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = colors.secondaryText,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.secondaryText
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.primaryText),
                    cursorBrush = SolidColor(colors.accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Clear search",
                    tint = colors.secondaryText,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onQueryChange("") }
                        .testTag("settings_search_clear")
                )
            }
        }
        if (query.isNotEmpty()) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.accent,
                modifier = Modifier
                    .clickable { onQueryChange("") }
                    .padding(vertical = 8.dp)
                    .testTag("settings_search_cancel")
            )
        }
    }
}

@Composable
fun IosInsetGroupedSection(
    modifier: Modifier = Modifier,
    header: String? = null,
    footer: String? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalIosColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (header != null) {
            Text(
                text = header.uppercase(),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(colors.groupedSurface)
        ) {
            content()
        }
        if (footer != null) {
            Text(
                text = footer,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 7.dp)
            )
        }
    }
}

@Composable
fun IosDivider(startIndent: Dp = 16.dp) {
    val colors = LocalIosColors.current
    HorizontalDivider(
        modifier = Modifier.padding(start = startIndent),
        thickness = 0.5.dp,
        color = colors.separator
    )
}

@Composable
fun IosIconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    contentDescription: String? = null,
    iconTint: Color = Color.White,
    size: Dp = 29.dp,
    gradientEnd: Color? = null
) {
    val bgModifier = if (gradientEnd != null) {
        Modifier.background(Brush.linearGradient(listOf(backgroundColor, gradientEnd)))
    } else {
        Modifier.background(backgroundColor)
    }
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(7.dp))
            .then(bgModifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(size * 0.64f)
        )
    }
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagName: String? = null
) {
    val colors = LocalIosColors.current
    val visuals = LocalAccessibilityVisuals.current
    val trackColor by animateColorAsState(
        targetValue = if (checked) colors.green else colors.switchOffTrack,
        animationSpec = tween(if (visuals.reduceMotion) 0 else 180),
        label = "iosSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = if (visuals.reduceMotion) {
            tween(0)
        } else {
            spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)
        },
        label = "iosSwitchThumb"
    )

    Box(
        modifier = modifier
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .size(width = 51.dp, height = 31.dp)
            .clip(CircleShape)
            .background(if (enabled) trackColor else trackColor.copy(alpha = 0.45f))
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(27.dp)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun IosRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    checked: Boolean = false,
    onInfoClick: (() -> Unit)? = null,
    titleColor: Color? = null,
    enabled: Boolean = true,
    testTagName: String? = null,
    onClick: (() -> Unit)? = null
) {
    val colors = LocalIosColors.current
    val effectiveTitleColor = titleColor ?: if (enabled) colors.primaryText else colors.secondaryText

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier)
            .heightIn(min = 48.dp)
            .then(
                if (onClick != null && enabled) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = colors.rowPressHighlight),
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leading != null) {
            leading()
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = effectiveTitleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (value != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
        if (checked) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = colors.accent,
                modifier = Modifier.size(20.dp)
            )
        }
        if (onInfoClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onInfoClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = "Info",
                    tint = colors.accent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        if (showChevron) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.chevron,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun IosToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    testTagName: String? = null
) {
    IosRow(
        title = title,
        subtitle = subtitle,
        leading = leading,
        enabled = enabled,
        modifier = modifier,
        trailing = {
            IosSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                testTagName = testTagName
            )
        }
    )
}

@Composable
fun IosSliderRow(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    leadingLabel: String? = null,
    trailingLabel: String? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    testTagName: String? = null
) {
    val colors = LocalIosColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = colors.secondaryText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else if (leadingLabel != null) {
            Text(
                text = leadingLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText
            )
            Spacer(modifier = Modifier.width(10.dp))
        }

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            onValueChangeFinished = onValueChangeFinished,
            modifier = Modifier
                .weight(1f)
                .then(if (testTagName != null) Modifier.testTag(testTagName) else Modifier),
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = colors.accent,
                inactiveTrackColor = colors.separator
            )
        )

        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = colors.secondaryText,
                modifier = Modifier.size(22.dp)
            )
        } else if (trailingLabel != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondaryText
            )
        }
    }
}

@Composable
fun IosAlertDialog(
    title: String,
    message: String? = null,
    confirmText: String,
    dismissText: String = "Cancel",
    isDestructive: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    bodyContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalIosColors.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .width(290.dp)
                .clip(RoundedCornerShape(14.dp)),
            color = colors.alertSurface,
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 8.dp
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primaryText,
                        textAlign = TextAlign.Center
                    )
                    if (message != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.primaryText.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )
                    }
                    if (bodyContent != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        bodyContent()
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = colors.separator)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(onClick = onDismiss)
                            .testTag("ios_alert_dismiss"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = dismissText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.accent
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(0.5.dp)
                            .height(48.dp)
                            .background(colors.separator)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(onClick = onConfirm)
                            .testTag("ios_alert_confirm"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = confirmText,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isDestructive) colors.red else colors.accent
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IosDialogTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalIosColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.background.copy(alpha = 0.65f))
            .border(0.5.dp, colors.separator, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.primaryText),
            cursorBrush = SolidColor(colors.accent),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ios_dialog_text_field")
        )
    }
}
