package com.example.ui.screens

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IosSettingsState
import com.example.ui.components.IosAlertDialog
import com.example.ui.components.IosDialogTextField
import com.example.ui.components.IosDivider
import com.example.ui.components.IosInsetGroupedSection
import com.example.ui.components.IosNavigationScaffold
import com.example.ui.components.IosRow
import com.example.ui.components.IosSearchBar
import com.example.ui.components.IosToggleRow
import com.example.ui.theme.LocalIosColors
import com.example.viewmodel.SettingsViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun IosPasscodeGate(
    title: String,
    expectedPasscode: String,
    onCancel: () -> Unit,
    onUnlocked: () -> Unit
) {
    val colors = LocalIosColors.current
    val scope = rememberCoroutineScope()
    var entered by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    fun handleDigit(d: String) {
        if (entered.length >= 6) return
        val next = entered + d
        entered = next
        errorMsg = null
        if (next.length == 6) {
            if (next == expectedPasscode) {
                onUnlocked()
            } else {
                errorMsg = "Wrong Passcode (Hint: $expectedPasscode)"
                scope.launch {
                    listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                        shakeOffset.animateTo(target, tween(45))
                    }
                    entered = ""
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Cancel",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.accent,
                modifier = Modifier
                    .clickable(onClick = onCancel)
                    .padding(vertical = 6.dp)
                    .testTag("passcode_cancel")
            )
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
            Spacer(modifier = Modifier.width(52.dp))
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Enter Passcode",
            style = MaterialTheme.typography.headlineMedium,
            color = colors.primaryText
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = errorMsg ?: "Use $expectedPasscode or Face ID",
            style = MaterialTheme.typography.bodySmall,
            color = if (errorMsg != null) colors.red else colors.secondaryText
        )

        Spacer(modifier = Modifier.height(22.dp))

        // 6 Passcode Dots
        Row(
            modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            repeat(6) { idx ->
                val filled = idx < entered.length
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (filled) colors.primaryText else Color.Transparent)
                        .border(1.5.dp, colors.primaryText, CircleShape)
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Numeric iOS Keypad
        val rows = listOf(
            listOf("1" to "", "2" to "ABC", "3" to "DEF"),
            listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
            listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ")
        )
        rows.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier.padding(vertical = 7.dp)
            ) {
                row.forEach { (digit, letters) ->
                    PasscodeKeyButton(
                        digit = digit,
                        letters = letters,
                        onClick = { handleDigit(digit) }
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 7.dp)
        ) {
            // Face ID quick unlock button
            Column(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onUnlocked)
                    .testTag("passcode_face_id_button"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Face, "Unlock with Face ID", tint = colors.accent, modifier = Modifier.size(30.dp))
                Text("Face ID", style = MaterialTheme.typography.labelSmall, color = colors.accent)
            }

            PasscodeKeyButton(digit = "0", letters = "", onClick = { handleDigit("0") })

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Backspace, "Delete", tint = colors.primaryText, modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
private fun PasscodeKeyButton(digit: String, letters: String, onClick: () -> Unit) {
    val colors = LocalIosColors.current
    Column(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(colors.groupedSurface)
            .clickable(onClick = onClick)
            .testTag("passcode_key_$digit"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = digit,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp, fontWeight = FontWeight.Normal),
            color = colors.primaryText
        )
        if (letters.isNotEmpty()) {
            Text(
                text = letters,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp),
                color = colors.secondaryText
            )
        }
    }
}

@Composable
fun FaceIdAndPasscodeScreen(
    state: IosSettingsState,
    viewModel: SettingsViewModel
) {
    val colors = LocalIosColors.current
    var unlocked by remember { mutableStateOf(!state.passcodeEnabled) }
    var showChangePasscode by remember { mutableStateOf(false) }
    var newPinDraft by remember { mutableStateOf("") }

    if (!unlocked) {
        IosPasscodeGate(
            title = "Face ID & Passcode",
            expectedPasscode = state.passcodeValue,
            onCancel = { viewModel.pop() },
            onUnlocked = { unlocked = true }
        )
        return
    }

    IosNavigationScaffold(
        title = "Face ID & Passcode",
        backLabel = "Settings",
        onBack = { viewModel.pop() }
    ) {
        item {
            IosInsetGroupedSection(header = "Use Face ID For") {
                IosToggleRow("iPhone Unlock", state.faceIdUnlockIphone, { v -> viewModel.updateState { it.copy(faceIdUnlockIphone = v) } })
                IosDivider()
                IosToggleRow("iTunes & App Store", state.faceIdItunesAppStore, { v -> viewModel.updateState { it.copy(faceIdItunesAppStore = v) } })
                IosDivider()
                IosToggleRow("Wallet & Apple Pay", state.faceIdWalletApplePay, { v -> viewModel.updateState { it.copy(faceIdWalletApplePay = v) } })
                IosDivider()
                IosToggleRow("Password AutoFill", state.faceIdPasswordAutoFill, { v -> viewModel.updateState { it.copy(faceIdPasswordAutoFill = v) } })
            }
        }

        item {
            IosInsetGroupedSection(footer = "Current passcode is ${if (state.passcodeEnabled) "enabled" else "off"}.") {
                IosRow(
                    title = if (state.passcodeEnabled) "Turn Passcode Off" else "Turn Passcode On",
                    titleColor = colors.accent,
                    onClick = {
                        viewModel.updateState { it.copy(passcodeEnabled = !it.passcodeEnabled) }
                        viewModel.showHud("Passcode", if (!state.passcodeEnabled) "Passcode enabled" else "Passcode turned off")
                    }
                )
                IosDivider()
                IosRow(
                    title = "Change Passcode",
                    titleColor = colors.accent,
                    onClick = {
                        newPinDraft = ""
                        showChangePasscode = true
                    }
                )
            }
        }

        item {
            IosInsetGroupedSection(header = "Device Biometrics & Lock Screen") {
                IosRow(
                    title = "Open Android Biometrics / Fingerprint",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "android.settings.BIOMETRIC_ENROLL",
                            Settings.ACTION_SECURITY_SETTINGS
                        )
                    }
                )
                IosDivider()
                IosRow(
                    title = "Open Android Security Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = { viewModel.openSystemSettings(Settings.ACTION_SECURITY_SETTINGS) }
                )
            }
        }
    }

    if (showChangePasscode) {
        IosAlertDialog(
            title = "Change Passcode",
            message = "Enter a new 6-digit numeric passcode.",
            confirmText = "Save",
            onDismiss = { showChangePasscode = false },
            onConfirm = {
                val digits = newPinDraft.filter { it.isDigit() }
                if (digits.length == 6) {
                    viewModel.updateState { it.copy(passcodeValue = digits, passcodeEnabled = true) }
                    viewModel.showHud("Passcode Updated", "New 6-digit passcode saved")
                    showChangePasscode = false
                }
            },
            bodyContent = {
                IosDialogTextField(
                    value = newPinDraft,
                    onValueChange = { if (it.length <= 6) newPinDraft = it.filter { c -> c.isDigit() } },
                    placeholder = "6 digits (e.g. 654321)"
                )
            }
        )
    }
}

@Composable
fun AppStoreScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    IosNavigationScaffold(title = "App Store", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Automatic Downloads") {
                IosToggleRow("Apps", state.appStoreAutoApps, { v -> viewModel.updateState { it.copy(appStoreAutoApps = v) } })
                IosDivider()
                IosToggleRow("App Updates", state.appStoreAutoUpdates, { v -> viewModel.updateState { it.copy(appStoreAutoUpdates = v) } })
                IosDivider()
                IosToggleRow("In-App Content", state.appStoreInAppContent, { v -> viewModel.updateState { it.copy(appStoreInAppContent = v) } })
            }
        }
        item {
            IosInsetGroupedSection(header = "Mobile Data") {
                IosRow(
                    title = "App Downloads",
                    value = state.appStoreMobileDownloadRule,
                    showChevron = true,
                    onClick = {
                        val next = when (state.appStoreMobileDownloadRule) {
                            "Always Allow" -> "Ask If Over 200 MB"
                            "Ask If Over 200 MB" -> "Always Ask"
                            else -> "Always Allow"
                        }
                        viewModel.updateState { it.copy(appStoreMobileDownloadRule = next) }
                    }
                )
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Video Autoplay",
                    value = state.appStoreVideoAutoplay,
                    showChevron = true,
                    onClick = {
                        val next = when (state.appStoreVideoAutoplay) {
                            "On" -> "Wi-Fi Only"
                            "Wi-Fi Only" -> "Off"
                            else -> "On"
                        }
                        viewModel.updateState { it.copy(appStoreVideoAutoplay = next) }
                    }
                )
                IosDivider()
                IosToggleRow("In-App Ratings & Reviews", state.appStoreInAppRatings, { v -> viewModel.updateState { it.copy(appStoreInAppRatings = v) } })
            }
        }
        item {
            IosInsetGroupedSection {
                IosRow(
                    title = "Open Google Play Store",
                    titleColor = LocalIosColors.current.accent,
                    showChevron = true,
                    onClick = { viewModel.openPlayStore() }
                )
            }
        }
    }
}

@Composable
fun WalletAndApplePayScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    val colors = LocalIosColors.current
    var showAddCard by remember { mutableStateOf(false) }
    var cardName by remember { mutableStateOf("") }
    var cardDigits by remember { mutableStateOf("") }

    IosNavigationScaffold(title = "Wallet & Apple Pay", backLabel = "Settings", onBack = { viewModel.pop() }) {
        item {
            IosInsetGroupedSection(header = "Payment Cards") {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.walletCards.forEach { card ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(Color(card.startColor), Color(card.endColor))))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (card.id == "apple_card") Color(0xFF1C1C1E) else Color.White,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                            Text(
                                text = card.network,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (card.id == "apple_card") Color(0xFF48484A) else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.align(Alignment.TopEnd)
                            )
                            Text(
                                text = "•••• ${card.lastFour}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (card.id == "apple_card") Color(0xFF1C1C1E) else Color.White,
                                modifier = Modifier.align(Alignment.BottomStart)
                            )
                            if (card.isExpressTransit) {
                                Text(
                                    text = "Express Transit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.align(Alignment.BottomEnd)
                                )
                            }
                        }
                    }
                }
                IosDivider()
                IosRow(
                    title = "Add Card",
                    titleColor = colors.accent,
                    testTagName = "wallet_add_card",
                    onClick = {
                        cardName = ""
                        cardDigits = ""
                        showAddCard = true
                    }
                )
            }
        }
        item {
            IosInsetGroupedSection(header = "Payment Defaults") {
                IosToggleRow("Double-Click Side Button", state.walletDoubleClickSideButton, { v -> viewModel.updateState { it.copy(walletDoubleClickSideButton = v) } })
                IosDivider()
                val expressCard = state.walletCards.firstOrNull { it.isExpressTransit }
                IosRow(
                    title = "Express Transit Card",
                    value = expressCard?.title ?: "None",
                    showChevron = true,
                    onClick = {
                        val cards = state.walletCards
                        if (cards.isNotEmpty()) {
                            val currentIdx = cards.indexOfFirst { it.isExpressTransit }
                            val nextIdx = (currentIdx + 1) % cards.size
                            viewModel.updateState { s ->
                                s.copy(walletCards = s.walletCards.mapIndexed { i, c -> c.copy(isExpressTransit = i == nextIdx) })
                            }
                        }
                    }
                )
            }
        }
        item {
            val dev = state.realDevice
            val nfcLabel = when {
                dev?.nfcSupported == false -> "Not Supported"
                dev?.nfcEnabled == true -> "Enabled"
                else -> "Off"
            }
            IosInsetGroupedSection(header = "Device NFC & Contactless Payments") {
                IosRow("NFC Hardware", value = nfcLabel)
                IosDivider()
                IosRow(
                    title = "Open Android Tap & Pay Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            Settings.ACTION_NFC_PAYMENT_SETTINGS,
                            Settings.ACTION_NFC_SETTINGS,
                            Settings.ACTION_WIRELESS_SETTINGS
                        )
                    }
                )
            }
        }
    }

    if (showAddCard) {
        IosAlertDialog(
            title = "Add Payment Card",
            confirmText = "Add",
            onDismiss = { showAddCard = false },
            onConfirm = {
                viewModel.addWalletCard(cardName.ifBlank { "Platinum Card" }, cardDigits.ifBlank { "3019" }, "Mastercard")
                showAddCard = false
            },
            bodyContent = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosDialogTextField(value = cardName, onValueChange = { cardName = it }, placeholder = "Card Name")
                    IosDialogTextField(value = cardDigits, onValueChange = { cardDigits = it.filter { c -> c.isDigit() }.take(4) }, placeholder = "Last 4 Digits")
                }
            }
        )
    }
}

@Composable
fun PasswordsScreen(state: IosSettingsState, viewModel: SettingsViewModel) {
    val colors = LocalIosColors.current
    val clipboard = LocalClipboardManager.current
    var unlocked by remember { mutableStateOf(!state.passcodeEnabled) }
    var search by remember { mutableStateOf("") }
    var showAddModal by remember { mutableStateOf(false) }
    var revealedIds by remember { mutableStateOf(setOf<String>()) }
    var siteDraft by remember { mutableStateOf("") }
    var userDraft by remember { mutableStateOf("") }
    var passDraft by remember { mutableStateOf("") }

    if (!unlocked) {
        IosPasscodeGate(
            title = "Passwords",
            expectedPasscode = state.passcodeValue,
            onCancel = { viewModel.pop() },
            onUnlocked = { unlocked = true }
        )
        return
    }

    val filtered = state.savedPasswords.filter {
        search.isBlank() || it.site.contains(search, ignoreCase = true) || it.username.contains(search, ignoreCase = true)
    }

    IosNavigationScaffold(
        title = "Passwords",
        backLabel = "Settings",
        onBack = { viewModel.pop() },
        trailingActionLabel = "+ Add",
        trailingActionTag = "passwords_add_button",
        onTrailingAction = {
            siteDraft = ""
            userDraft = ""
            passDraft = ""
            showAddModal = true
        }
    ) {
        item {
            IosSearchBar(query = search, onQueryChange = { search = it }, placeholder = "Search Passwords")
        }
        item {
            IosInsetGroupedSection(header = "Saved Accounts (${filtered.size})") {
                if (filtered.isEmpty()) {
                    IosRow("No matching passwords", enabled = false)
                } else {
                    filtered.forEachIndexed { idx, entry ->
                        val isRevealed = entry.id in revealedIds
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Rounded.Key, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(entry.site, style = MaterialTheme.typography.titleMedium, color = colors.primaryText)
                                        Text(entry.username, style = MaterialTheme.typography.bodySmall, color = colors.secondaryText)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(
                                        imageVector = if (isRevealed) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        contentDescription = "Toggle password visibility",
                                        tint = colors.secondaryText,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clickable {
                                                revealedIds = if (isRevealed) revealedIds - entry.id else revealedIds + entry.id
                                            }
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete password",
                                        tint = colors.red,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clickable { viewModel.deletePassword(entry.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isRevealed) entry.password else "••••••••••••",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.primaryText
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.elevatedSurface)
                                            .clickable {
                                                clipboard.setText(AnnotatedString(entry.username))
                                                viewModel.showHud("Copied Username", entry.username)
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, "Copy User", tint = colors.accent, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("User", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(colors.elevatedSurface)
                                            .clickable {
                                                clipboard.setText(AnnotatedString(entry.password))
                                                viewModel.showHud("Copied Password", entry.site)
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, "Copy Password", tint = colors.accent, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Pass", style = MaterialTheme.typography.labelSmall, color = colors.accent)
                                    }
                                }
                            }
                        }
                        if (idx < filtered.lastIndex) IosDivider()
                    }
                }
            }
        }
        item {
            IosInsetGroupedSection(header = "System AutoFill") {
                IosRow(
                    title = "Open Android Password & Autofill Settings",
                    titleColor = colors.accent,
                    showChevron = true,
                    onClick = {
                        viewModel.openBestSystemSettings(
                            "android.settings.REQUEST_SET_AUTOFILL_SERVICE",
                            Settings.ACTION_SYNC_SETTINGS,
                            Settings.ACTION_SETTINGS
                        )
                    }
                )
            }
        }
    }

    if (showAddModal) {
        IosAlertDialog(
            title = "New Password",
            confirmText = "Save",
            onDismiss = { showAddModal = false },
            onConfirm = {
                viewModel.addPassword(siteDraft, userDraft, passDraft)
                showAddModal = false
            },
            bodyContent = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    IosDialogTextField(value = siteDraft, onValueChange = { siteDraft = it }, placeholder = "Website (e.g. icloud.com)")
                    IosDialogTextField(value = userDraft, onValueChange = { userDraft = it }, placeholder = "Username")
                    IosDialogTextField(value = passDraft, onValueChange = { passDraft = it }, placeholder = "Password")
                }
            }
        )
    }
}
