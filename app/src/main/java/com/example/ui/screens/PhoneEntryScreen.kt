package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Country
import com.example.model.CountryCatalog
import com.example.ui.InfoSheetType
import com.example.ui.LoginUiState
import com.example.ui.components.WhatsAppTopBar
import com.example.ui.theme.LocalExtraColors
import com.example.ui.theme.NumericFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneEntryScreen(
    uiState: LoginUiState,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenInfoSheet: (InfoSheetType) -> Unit,
    onBackClick: () -> Unit,
    onOpenCountryPicker: () -> Unit,
    onCloseCountryPicker: () -> Unit,
    onCountrySearchChanged: (String) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onCountryCodeChanged: (String) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onNextClick: () -> Unit,
    onDismissConfirmDialog: () -> Unit,
    onConfirmPhoneNumber: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBackClick() }

    val extraColors = LocalExtraColors.current
    val phoneFocusRequester = remember { FocusRequester() }
    var isCodeFocused by remember { mutableStateOf(false) }
    var isPhoneFocused by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        phoneFocusRequester.requestFocus()
    }

    val learnMoreText = stringResource(R.string.learn_more)
    val subtitleAnnotated = buildAnnotatedString {
        append(stringResource(R.string.phone_subtitle_prefix))
        withLink(
            LinkAnnotation.Clickable(
                tag = "learn_more",
                styles = TextLinkStyles(
                    style = SpanStyle(
                        color = extraColors.accentLink,
                        fontWeight = FontWeight.Medium,
                    )
                ),
                linkInteractionListener = { onOpenInfoSheet(InfoSheetType.LEARN_MORE) },
            )
        ) {
            append(learnMoreText)
        }
    }

    val canPressNext = uiState.phoneNumberInput.isNotEmpty() && uiState.countryCodeInput.isNotEmpty()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            WhatsAppTopBar(
                showBackArrow = true,
                onBackClick = onBackClick,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme,
                onHelpClick = { onOpenInfoSheet(InfoSheetType.HELP) },
                onLinkDeviceClick = { onOpenInfoSheet(InfoSheetType.LINK_DEVICE) },
            )
        },
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onNextClick,
                    enabled = canPressNext,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        disabledContainerColor = extraColors.disabledButton,
                        disabledContentColor = extraColors.disabledButtonText,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                        .heightIn(min = 48.dp)
                        .testTag("phone_next_button"),
                ) {
                    Text(
                        text = stringResource(R.string.next_button),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.phone_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("phone_entry_title"),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subtitleAnnotated,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.5.sp,
                    lineHeight = 22.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 360.dp),
            )

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Country Selector Dropdown Row
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenCountryPicker)
                        .padding(vertical = 8.dp)
                        .testTag("country_selector_row"),
                ) {
                    Text(
                        text = uiState.selectedCountry?.nameAr
                            ?: stringResource(R.string.invalid_country_code),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                        color = if (uiState.selectedCountry != null) {
                            MaterialTheme.colorScheme.onBackground
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = stringResource(R.string.cd_country_dropdown),
                        tint = extraColors.accentLink,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(24.dp),
                    )
                }
                HorizontalDivider(
                    thickness = 1.2.dp,
                    color = extraColors.fieldUnderline,
                )

                Spacer(modifier = Modifier.height(14.dp))

                // LTR Row: [+ 213] on the left, [رقم الهاتف] on the right, matching Screenshot 2
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        // Country Dial Code Box
                        Column(
                            modifier = Modifier.width(86.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "+",
                                    style = TextStyle(
                                        fontFamily = NumericFontFamily,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                BasicTextField(
                                    value = uiState.countryCodeInput,
                                    onValueChange = onCountryCodeChanged,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = NumericFontFamily,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        textAlign = TextAlign.Start,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Next,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .onFocusChanged { isCodeFocused = it.isFocused }
                                        .testTag("country_code_input"),
                                )
                            }
                            HorizontalDivider(
                                thickness = if (isCodeFocused) 2.dp else 1.2.dp,
                                color = if (uiState.phoneErrorMessage == "invalid_country") {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    extraColors.fieldUnderline
                                },
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Phone Number Input Box
                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                BasicTextField(
                                    value = uiState.phoneNumberInput,
                                    onValueChange = onPhoneNumberChanged,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = NumericFontFamily,
                                        fontSize = 17.sp,
                                        letterSpacing = 0.7.sp,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Phone,
                                        imeAction = ImeAction.Done,
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            if (canPressNext) onNextClick()
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(phoneFocusRequester)
                                        .onFocusChanged { isPhoneFocused = it.isFocused }
                                        .testTag("phone_number_input"),
                                    decorationBox = { innerTextField ->
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.CenterStart,
                                        ) {
                                            if (uiState.phoneNumberInput.isEmpty()) {
                                                Text(
                                                    text = stringResource(R.string.phone_hint),
                                                    style = MaterialTheme.typography.bodyLarge.copy(
                                                        fontSize = 17.sp,
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            innerTextField()
                                        }
                                    },
                                )
                            }
                            HorizontalDivider(
                                thickness = if (isPhoneFocused) 2.dp else 1.4.dp,
                                color = if (uiState.phoneErrorMessage == "too_short") {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    extraColors.fieldUnderline
                                },
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = uiState.phoneErrorMessage != null) {
                    val msg = when (uiState.phoneErrorMessage) {
                        "invalid_country" -> stringResource(R.string.invalid_country_code)
                        "too_short" -> stringResource(R.string.phone_error_too_short)
                        else -> ""
                    }
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                    )
                }
            }
        }
    }

    // Searchable Country Picker ModalBottomSheet
    if (uiState.showCountryPickerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val filteredCountries = remember(uiState.countrySearchQuery) {
            val q = uiState.countrySearchQuery.trim()
            if (q.isEmpty()) {
                CountryCatalog.countries
            } else {
                CountryCatalog.countries.filter {
                    it.nameAr.contains(q, ignoreCase = true) ||
                        it.nameEn.contains(q, ignoreCase = true) ||
                        it.dialCode.contains(q)
                }
            }
        }

        ModalBottomSheet(
            onDismissRequest = onCloseCountryPicker,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .padding(horizontal = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.choose_country_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = uiState.countrySearchQuery,
                    onValueChange = onCountrySearchChanged,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_country_hint),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (uiState.countrySearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onCountrySearchChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("country_search_input"),
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                ) {
                    items(filteredCountries, key = { it.isoCode }) { country ->
                        val isSelected = country.isoCode == uiState.selectedCountry?.isoCode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = androidx.compose.material3.ripple(),
                                ) { onCountrySelected(country) }
                                .padding(horizontal = 8.dp, vertical = 14.dp)
                                .testTag("country_item_${country.isoCode}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = country.flagEmoji,
                                fontSize = 22.sp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = country.nameAr,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = country.nameEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = "+${country.dialCode}",
                                    style = TextStyle(
                                        fontFamily = NumericFontFamily,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Confirm Phone Number Dialog (Authentic WhatsApp Step)
    if (uiState.showConfirmPhoneDialog) {
        AlertDialog(
            onDismissRequest = onDismissConfirmDialog,
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.confirm_phone_question),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            },
            text = {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Text(
                        text = uiState.formattedFullPhone,
                        style = TextStyle(
                            fontFamily = NumericFontFamily,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmPhoneNumber,
                    modifier = Modifier.testTag("confirm_phone_ok_button"),
                ) {
                    Text(
                        text = stringResource(R.string.confirm_phone_ok),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onDismissConfirmDialog,
                    modifier = Modifier.testTag("confirm_phone_edit_button"),
                ) {
                    Text(
                        text = stringResource(R.string.confirm_phone_edit),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        )
    }
}
