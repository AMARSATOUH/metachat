package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.LoginStep
import com.example.ui.LoginViewModel
import com.example.ui.components.InfoBottomSheetHost
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatsHomeScreen
import com.example.ui.screens.OtpVerificationScreen
import com.example.ui.screens.PhoneEntryScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.TawasolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TawasolApp(
                onUpdateSystemBars = { isDark ->
                    enableEdgeToEdge(
                        statusBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                        navigationBarStyle = if (isDark) {
                            SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                        } else {
                            SystemBarStyle.light(
                                android.graphics.Color.TRANSPARENT,
                                android.graphics.Color.TRANSPARENT,
                            )
                        },
                    )
                }
            )
        }
    }
}

@Composable
fun TawasolApp(
    onUpdateSystemBars: (Boolean) -> Unit = {},
    loginViewModel: LoginViewModel = viewModel(),
) {
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = uiState.darkThemeOverride ?: systemDark

    LaunchedEffect(isDarkTheme) {
        onUpdateSystemBars(isDarkTheme)
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        TawasolTheme(darkTheme = isDarkTheme) {
            AnimatedContent(
                targetState = uiState.currentStep,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    if (forward) {
                        (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200)))
                            .togetherWith(slideOutHorizontally(tween(240)) { it / 3 } + fadeOut(tween(160)))
                    } else {
                        (slideInHorizontally(tween(240)) { it / 3 } + fadeIn(tween(200)))
                            .togetherWith(slideOutHorizontally(tween(240)) { -it / 3 } + fadeOut(tween(160)))
                    }
                },
                label = "app_step_transition",
            ) { step ->
                when (step) {
                    LoginStep.WELCOME -> WelcomeScreen(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onAgreeAndContinue = loginViewModel::onAgreeAndContinue,
                    )

                    LoginStep.PHONE_ENTRY -> PhoneEntryScreen(
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onBackClick = loginViewModel::navigateBack,
                        onOpenCountryPicker = loginViewModel::openCountryPicker,
                        onCloseCountryPicker = loginViewModel::closeCountryPicker,
                        onCountrySearchChanged = loginViewModel::updateCountrySearch,
                        onCountrySelected = loginViewModel::selectCountry,
                        onCountryCodeChanged = loginViewModel::onCountryCodeChanged,
                        onPhoneNumberChanged = loginViewModel::onPhoneNumberChanged,
                        onNextClick = loginViewModel::onNextFromPhone,
                        onDismissConfirmDialog = loginViewModel::dismissConfirmDialog,
                        onConfirmPhoneNumber = loginViewModel::confirmPhoneNumber,
                    )

                    LoginStep.OTP_VERIFICATION -> OtpVerificationScreen(
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onBackClick = loginViewModel::navigateBack,
                        onOtpChanged = loginViewModel::onOtpChanged,
                        onFillDemoCode = loginViewModel::fillDemoOtp,
                        onResendSms = loginViewModel::resendOtp,
                    )

                    LoginStep.PROFILE_SETUP -> ProfileSetupScreen(
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onBackClick = loginViewModel::navigateBack,
                        onNameChanged = loginViewModel::onProfileNameChanged,
                        onPhotoSelected = loginViewModel::onProfilePhotoSelected,
                        onFinishClick = loginViewModel::finishProfileSetup,
                    )

                    LoginStep.MESSAGING_HOME -> ChatsHomeScreen(
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onSelectTab = loginViewModel::selectHomeTab,
                        onSearchChanged = loginViewModel::updateChatSearch,
                        onOpenChat = loginViewModel::openChat,
                        onOpenNewChatSheet = loginViewModel::openNewChatSheet,
                        onCloseNewChatSheet = loginViewModel::closeNewChatSheet,
                        onCreateChat = loginViewModel::createAndOpenChat,
                        onOpenAccountSettings = loginViewModel::openAccountSettings,
                        onOpenStatusComposer = loginViewModel::openStatusComposer,
                        onCloseStatusComposer = loginViewModel::closeStatusComposer,
                        onPublishStatus = loginViewModel::publishStatusUpdate,
                    )

                    LoginStep.CHAT_DETAIL -> {
                        val thread = uiState.activeChatThread
                        if (thread != null) {
                            ChatDetailScreen(
                                thread = thread,
                                messageDraft = uiState.messageDraft,
                                isDarkTheme = isDarkTheme,
                                onBackClick = loginViewModel::navigateBack,
                                onDraftChanged = loginViewModel::onMessageDraftChanged,
                                onSendMessage = loginViewModel::sendMessage,
                                onLogCall = loginViewModel::logCall,
                                onClearChat = loginViewModel::clearActiveChatMessages,
                            )
                        } else {
                            ChatsHomeScreen(
                                uiState = uiState,
                                isDarkTheme = isDarkTheme,
                                onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                                onOpenInfoSheet = loginViewModel::openInfoSheet,
                                onSelectTab = loginViewModel::selectHomeTab,
                                onSearchChanged = loginViewModel::updateChatSearch,
                                onOpenChat = loginViewModel::openChat,
                                onOpenNewChatSheet = loginViewModel::openNewChatSheet,
                                onCloseNewChatSheet = loginViewModel::closeNewChatSheet,
                                onCreateChat = loginViewModel::createAndOpenChat,
                                onOpenAccountSettings = loginViewModel::openAccountSettings,
                                onOpenStatusComposer = loginViewModel::openStatusComposer,
                                onCloseStatusComposer = loginViewModel::closeStatusComposer,
                                onPublishStatus = loginViewModel::publishStatusUpdate,
                            )
                        }
                    }

                    LoginStep.ACCOUNT_SETTINGS -> AccountSettingsScreen(
                        uiState = uiState,
                        isDarkTheme = isDarkTheme,
                        onBackClick = loginViewModel::navigateBack,
                        onToggleTheme = { loginViewModel.toggleDarkMode(isDarkTheme) },
                        onOpenInfoSheet = loginViewModel::openInfoSheet,
                        onDismissSecurityBanner = loginViewModel::dismissSecurityBanner,
                        onEnablePasskey = loginViewModel::enablePasskey,
                        onOpenEditProfile = loginViewModel::openEditProfileDialog,
                        onCloseEditProfile = loginViewModel::closeEditProfileDialog,
                        onSaveProfile = loginViewModel::saveAccountProfile,
                        onOpenAccountSwitcher = loginViewModel::openAccountSwitcher,
                        onCloseAccountSwitcher = loginViewModel::closeAccountSwitcher,
                        onSwitchAccount = loginViewModel::switchToAccount,
                        onAddAnotherAccount = loginViewModel::addAnotherAccount,
                        onOpenQrDialog = loginViewModel::openQrDialog,
                        onCloseQrDialog = loginViewModel::closeQrDialog,
                    )
                }
            }

            InfoBottomSheetHost(
                activeSheet = uiState.activeInfoSheet,
                onDismiss = loginViewModel::closeInfoSheet,
            )
        }
    }
}
