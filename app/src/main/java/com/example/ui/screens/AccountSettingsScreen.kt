package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.InfoSheetType
import com.example.ui.LoginUiState
import com.example.ui.components.WhatsAppDoodleBackground
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.NumericFontFamily
import kotlinx.coroutines.launch

private data class SettingsRowModel(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val icon: ImageVector,
    val hasNewBadge: Boolean = false,
    val tintError: Boolean = false,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSettingsScreen(
    uiState: LoginUiState,
    isDarkTheme: Boolean,
    onBackClick: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenInfoSheet: (InfoSheetType) -> Unit,
    onDismissSecurityBanner: () -> Unit,
    onEnablePasskey: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onCloseEditProfile: () -> Unit,
    onSaveProfile: (String, String, String?) -> Unit,
    onOpenAccountSwitcher: () -> Unit,
    onCloseAccountSwitcher: () -> Unit,
    onSwitchAccount: (String) -> Unit,
    onAddAnotherAccount: () -> Unit,
    onOpenQrDialog: () -> Unit,
    onCloseQrDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackClick() }

    val account = uiState.activeAccountData?.account
    val extraColors = LocalExtraColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val displayName = account?.displayName ?: stringResource(R.string.default_user_name)
    val statusNote = account?.statusNote ?: stringResource(R.string.default_status_note)
    val phoneNumber = account?.phoneNumber ?: uiState.formattedFullPhone

    val showToast: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val passkeyEnabledMsg = stringResource(R.string.passkey_active)

    val settingsItems = listOf(
        SettingsRowModel(
            id = "account",
            title = stringResource(R.string.settings_account),
            subtitle = "${stringResource(R.string.settings_account_sub)} • $phoneNumber",
            icon = Icons.Outlined.VpnKey,
            onClick = onOpenAccountSwitcher,
        ),
        SettingsRowModel(
            id = "privacy",
            title = stringResource(R.string.settings_privacy),
            subtitle = stringResource(R.string.settings_privacy_sub),
            icon = Icons.Outlined.Lock,
            onClick = { onOpenInfoSheet(InfoSheetType.PRIVACY_POLICY) },
        ),
        SettingsRowModel(
            id = "devices",
            title = stringResource(R.string.menu_link_device),
            subtitle = stringResource(R.string.app_name),
            icon = Icons.Default.Devices,
            onClick = { onOpenInfoSheet(InfoSheetType.LINK_DEVICE) },
        ),
        SettingsRowModel(
            id = "lists",
            title = stringResource(R.string.settings_lists),
            subtitle = stringResource(R.string.settings_lists_sub),
            icon = Icons.Outlined.ListAlt,
            onClick = { showToast(displayName) },
        ),
        SettingsRowModel(
            id = "chats",
            title = stringResource(R.string.settings_chats),
            subtitle = stringResource(R.string.settings_chats_sub),
            icon = Icons.AutoMirrored.Filled.Chat,
            onClick = onBackClick,
        ),
        SettingsRowModel(
            id = "appearance",
            title = stringResource(R.string.settings_appearance),
            subtitle = stringResource(R.string.settings_appearance_sub),
            icon = Icons.Outlined.Palette,
            onClick = onToggleTheme,
        ),
        SettingsRowModel(
            id = "events",
            title = stringResource(R.string.settings_events),
            subtitle = stringResource(R.string.settings_events_sub),
            icon = Icons.Outlined.CalendarToday,
            hasNewBadge = true,
            onClick = { showToast("لا توجد مناسبات حالياً") },
        ),
        SettingsRowModel(
            id = "notifications",
            title = stringResource(R.string.settings_notifications),
            subtitle = stringResource(R.string.settings_notifications_sub),
            icon = Icons.Outlined.Notifications,
            onClick = { showToast("إشعارات الرسائل مفعّلة") },
        ),
        SettingsRowModel(
            id = "storage",
            title = stringResource(R.string.settings_storage),
            subtitle = stringResource(R.string.settings_storage_sub),
            icon = Icons.Default.DataUsage,
            onClick = { showToast("استخدام التخزين منخفض") },
        ),
        SettingsRowModel(
            id = "parental",
            title = stringResource(R.string.settings_parental),
            subtitle = stringResource(R.string.settings_parental_sub),
            icon = Icons.Default.Shield,
            onClick = { onOpenInfoSheet(InfoSheetType.PRIVACY_POLICY) },
        ),
        SettingsRowModel(
            id = "accessibility",
            title = stringResource(R.string.settings_accessibility),
            subtitle = stringResource(R.string.settings_accessibility_sub),
            icon = Icons.Outlined.AccessibilityNew,
            onClick = onToggleTheme,
        ),
        SettingsRowModel(
            id = "language",
            title = stringResource(R.string.settings_language),
            subtitle = stringResource(R.string.settings_language_sub),
            icon = Icons.Default.Language,
            onClick = { showToast("العربية (لغة الجهاز)") },
        ),
        SettingsRowModel(
            id = "help",
            title = stringResource(R.string.settings_help),
            subtitle = stringResource(R.string.settings_help_sub),
            icon = Icons.AutoMirrored.Filled.HelpOutline,
            onClick = { onOpenInfoSheet(InfoSheetType.HELP) },
        ),
        SettingsRowModel(
            id = "invite",
            title = stringResource(R.string.settings_invite),
            subtitle = null,
            icon = Icons.Outlined.GroupAdd,
            onClick = { showToast("انضم إليّ في تطبيق تواصل") },
        ),
        SettingsRowModel(
            id = "switch_logout",
            title = stringResource(R.string.settings_logout),
            subtitle = stringResource(R.string.settings_logout_sub),
            icon = Icons.AutoMirrored.Filled.Logout,
            tintError = true,
            onClick = onOpenAccountSwitcher,
        ),
    )

    val filteredSettings = remember(settingsItems, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) settingsItems
        else settingsItems.filter {
            it.title.contains(q, ignoreCase = true) ||
                (it.subtitle?.contains(q, ignoreCase = true) == true)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(bottom = 28.dp),
        ) {
            // Decorative Doodle Top Banner + Overlapping Profile Hero matching Image 4
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Doodle pattern header
                    WhatsAppDoodleBackground(
                        isDarkTheme = isDarkTheme,
                        lightBackground = Color(0xFFF3EFE8),
                        darkBackground = Color(0xFF162127),
                        doodleAlpha = if (isDarkTheme) 0.08f else 0.11f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp),
                    )

                    // White curved card surface overlapping the bottom of the doodle banner
                    Surface(
                        color = MaterialTheme.colorScheme.background,
                        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 148.dp)
                            .height(48.dp),
                    ) {}

                    // Top bar icons over doodle banner (Right: Back Arrow, Left: Search, QR, Edit)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("settings_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = { showSearch = !showSearch },
                            modifier = Modifier.testTag("settings_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        IconButton(
                            onClick = onOpenQrDialog,
                            modifier = Modifier.testTag("settings_qr_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = stringResource(R.string.cd_qr_code),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        IconButton(
                            onClick = onOpenEditProfile,
                            modifier = Modifier.testTag("settings_edit_profile_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_edit_profile),
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }

                    // Status Note Pill + Circular User Avatar centered at the banner seam
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 62.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            onClick = onOpenEditProfile,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                        ) {
                            Text(
                                text = statusNote,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .size(108.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.background)
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .clickable { onOpenEditProfile() }
                                .testTag("settings_profile_avatar"),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (account?.photoUri != null) {
                                AsyncImage(
                                    model = account.photoUri,
                                    contentDescription = stringResource(R.string.cd_profile_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = stringResource(R.string.cd_profile_avatar),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(52.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Account Name + Green Online Dot + Account Switcher Chevron
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onOpenAccountSwitcher() }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("settings_account_switcher_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = phoneNumber,
                            style = TextStyle(
                                fontFamily = NumericFontFamily,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }

            // Optional Search Bar inside Settings
            item {
                AnimatedVisibility(visible = showSearch) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(stringResource(R.string.cd_search)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = CircleShape,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                    )
                }
            }

            // Green Security Card Banner matching Image 4 ("حماية حسابك")
            if (uiState.showSecurityBanner) {
                item {
                    val passkeyLinkText = stringResource(R.string.create_passkey)
                    val securityBody = buildAnnotatedString {
                        if (account?.passkeyEnabled == true) {
                            append(passkeyEnabledMsg)
                        } else {
                            append(stringResource(R.string.protect_account_body))
                            withLink(
                                LinkAnnotation.Clickable(
                                    tag = "passkey",
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = extraColors.accentLink,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    ),
                                    linkInteractionListener = {
                                        onEnablePasskey()
                                        showToast(passkeyEnabledMsg)
                                    },
                                )
                            ) {
                                append(passkeyLinkText)
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extraColors.softBadgeBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.protect_account_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = securityBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = onDismissSecurityBanner,
                                modifier = Modifier.offset(y = (-6).dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.close),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            } else {
                item { Spacer(modifier = Modifier.height(12.dp)) }
            }

            // Full Settings Rows matching Images 2, 3, 4
            items(filteredSettings, key = { it.id }) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = row.onClick)
                        .padding(horizontal = 20.dp, vertical = 15.dp)
                        .testTag("settings_row_${row.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = row.icon,
                        contentDescription = null,
                        tint = if (row.tintError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = if (row.tintError) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onBackground
                                },
                            )
                            if (row.hasNewBadge) {
                                Surface(
                                    shape = CircleShape,
                                    color = extraColors.softBadgeBackground,
                                ) {
                                    Text(
                                        text = stringResource(R.string.badge_new),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = extraColors.accentLink,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        if (!row.subtitle.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }

    // Edit Profile Dialog
    if (uiState.showEditProfileDialog) {
        var editedName by remember(displayName) { mutableStateOf(displayName) }
        var editedStatus by remember(statusNote) { mutableStateOf(statusNote) }
        var editedPhotoUri by remember(account?.photoUri) { mutableStateOf(account?.photoUri) }

        val picker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null) {
                editedPhotoUri = uri.toString()
            }
        }

        AlertDialog(
            onDismissRequest = onCloseEditProfile,
            title = { Text(stringResource(R.string.edit_profile_title)) },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable {
                                picker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (editedPhotoUri != null) {
                            AsyncImage(
                                model = editedPhotoUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp),
                            )
                        }
                    }
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = { editedName = it.take(30) },
                        label = { Text(stringResource(R.string.profile_name_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = editedStatus,
                        onValueChange = { editedStatus = it.take(60) },
                        label = { Text(stringResource(R.string.status_note_hint)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onSaveProfile(editedName, editedStatus, editedPhotoUri) }
                ) {
                    Text(
                        text = stringResource(R.string.save),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onCloseEditProfile) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    // Multi-Account Switcher BottomSheet
    if (uiState.showAccountSwitcherSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val accounts = uiState.accountsByPhone.values.toList()

        ModalBottomSheet(
            onDismissRequest = onCloseAccountSwitcher,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = stringResource(R.string.switch_account_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))

                accounts.forEach { accData ->
                    val acc = accData.account
                    val isCurrent = acc.phoneNumber == uiState.activeAccountPhone
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSwitchAccount(acc.phoneNumber) }
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (acc.photoUri != null) {
                                AsyncImage(
                                    model = acc.photoUri,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = acc.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = acc.phoneNumber,
                                    style = TextStyle(
                                        fontFamily = NumericFontFamily,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                        if (isCurrent) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = onAddAnotherAccount,
                    shape = CircleShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("switcher_add_account_button"),
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.add_another_account),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }

    // Personal QR Code Dialog
    if (uiState.showQrDialog) {
        AlertDialog(
            onDismissRequest = onCloseQrDialog,
            title = {
                Text(
                    text = stringResource(R.string.my_qr_title),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = phoneNumber,
                            style = TextStyle(
                                fontFamily = NumericFontFamily,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Deterministic visual QR matrix seeded from user's phone number
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        modifier = Modifier
                            .size(170.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                        ) {
                            val grid = 11
                            val cell = size.width / grid
                            val seed = phoneNumber.hashCode()
                            for (r in 0 until grid) {
                                for (c in 0 until grid) {
                                    val isFinderCorner =
                                        (r < 3 && c < 3) || (r < 3 && c >= grid - 3) || (r >= grid - 3 && c < 3)
                                    val isDataBit = ((r * 31 + c * 17 + seed) and 1) == 0
                                    if (isFinderCorner || isDataBit) {
                                        drawRect(
                                            color = Color(0xFF111B21),
                                            topLeft = Offset(c * cell, r * cell),
                                            size = Size(cell * 0.85f, cell * 0.85f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.my_qr_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onCloseQrDialog,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }
}
