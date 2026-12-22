package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CallLogItem
import com.example.model.CallType
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Country
import com.example.model.CountryCatalog
import com.example.model.MessageStatus
import com.example.model.StatusUpdateItem
import com.example.model.UserAccount
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class LoginStep {
    WELCOME,
    PHONE_ENTRY,
    OTP_VERIFICATION,
    PROFILE_SETUP,
    MESSAGING_HOME,
    CHAT_DETAIL,
    ACCOUNT_SETTINGS,
}

enum class HomeTab {
    CHATS,
    UPDATES,
    COMMUNITIES,
    CALLS,
}

enum class InfoSheetType {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    LEARN_MORE,
    HELP,
    LINK_DEVICE,
}

data class AccountData(
    val account: UserAccount,
    val chats: List<ChatThread> = emptyList(),
    val statusUpdates: List<StatusUpdateItem> = emptyList(),
    val calls: List<CallLogItem> = emptyList(),
)

data class LoginUiState(
    val currentStep: LoginStep = LoginStep.WELCOME,
    val activeHomeTab: HomeTab = HomeTab.CHATS,
    val darkThemeOverride: Boolean? = null,
    val selectedCountry: Country? = CountryCatalog.defaultCountry,
    val countryCodeInput: String = CountryCatalog.defaultCountry.dialCode,
    val phoneNumberInput: String = "",
    val phoneErrorMessage: String? = null,
    val showConfirmPhoneDialog: Boolean = false,
    val showCountryPickerSheet: Boolean = false,
    val countrySearchQuery: String = "",
    val otpCode: String = "",
    val otpErrorMessage: String? = null,
    val isVerifyingOtp: Boolean = false,
    val resendSecondsRemaining: Int = 60,
    val smsResentNotice: Boolean = false,
    val profileName: String = "",
    val profilePhotoUri: String? = null,
    val activeInfoSheet: InfoSheetType? = null,
    // Multi-account isolated messaging state
    val accountsByPhone: Map<String, AccountData> = emptyMap(),
    val activeAccountPhone: String? = null,
    val activeChatId: String? = null,
    val chatSearchQuery: String = "",
    val messageDraft: String = "",
    val showSecurityBanner: Boolean = true,
    val showNewChatSheet: Boolean = false,
    val showEditProfileDialog: Boolean = false,
    val showAccountSwitcherSheet: Boolean = false,
    val showQrDialog: Boolean = false,
    val showStatusComposerDialog: Boolean = false,
) {
    val isPhoneValid: Boolean
        get() {
            val min = selectedCountry?.minDigits ?: 6
            return countryCodeInput.isNotEmpty() &&
                selectedCountry != null &&
                phoneNumberInput.length >= min
        }

    val formattedFullPhone: String
        get() {
            val cleanCode = countryCodeInput.ifEmpty { selectedCountry?.dialCode ?: "" }
            val grouped = phoneNumberInput.chunked(3).joinToString(" ")
            return "+$cleanCode $grouped".trim()
        }

    val activeAccountData: AccountData?
        get() = activeAccountPhone?.let { accountsByPhone[it] }

    val activeChatThread: ChatThread?
        get() = activeAccountData?.chats?.firstOrNull { it.id == activeChatId }
}

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun toggleDarkMode(currentlyDark: Boolean) {
        _uiState.update { it.copy(darkThemeOverride = !currentlyDark) }
    }

    fun openInfoSheet(type: InfoSheetType) {
        _uiState.update { it.copy(activeInfoSheet = type) }
    }

    fun closeInfoSheet() {
        _uiState.update { it.copy(activeInfoSheet = null) }
    }

    fun onAgreeAndContinue() {
        _uiState.update { it.copy(currentStep = LoginStep.PHONE_ENTRY) }
    }

    fun navigateBack() {
        _uiState.update { state ->
            when (state.currentStep) {
                LoginStep.WELCOME -> state
                LoginStep.PHONE_ENTRY -> state.copy(
                    currentStep = LoginStep.WELCOME,
                    phoneErrorMessage = null,
                )
                LoginStep.OTP_VERIFICATION -> {
                    timerJob?.cancel()
                    state.copy(
                        currentStep = LoginStep.PHONE_ENTRY,
                        otpCode = "",
                        otpErrorMessage = null,
                        isVerifyingOtp = false,
                    )
                }
                LoginStep.PROFILE_SETUP -> state.copy(
                    currentStep = LoginStep.OTP_VERIFICATION,
                )
                LoginStep.MESSAGING_HOME -> state
                LoginStep.CHAT_DETAIL -> state.copy(
                    currentStep = LoginStep.MESSAGING_HOME,
                    activeChatId = null,
                    messageDraft = "",
                )
                LoginStep.ACCOUNT_SETTINGS -> state.copy(
                    currentStep = LoginStep.MESSAGING_HOME,
                )
            }
        }
    }

    fun openCountryPicker() {
        _uiState.update { it.copy(showCountryPickerSheet = true, countrySearchQuery = "") }
    }

    fun closeCountryPicker() {
        _uiState.update { it.copy(showCountryPickerSheet = false) }
    }

    fun updateCountrySearch(query: String) {
        _uiState.update { it.copy(countrySearchQuery = query) }
    }

    fun selectCountry(country: Country) {
        _uiState.update {
            it.copy(
                selectedCountry = country,
                countryCodeInput = country.dialCode,
                showCountryPickerSheet = false,
                phoneErrorMessage = null,
            )
        }
    }

    fun onCountryCodeChanged(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(4)
        val matched = CountryCatalog.findByDialCode(digits)
        _uiState.update {
            it.copy(
                countryCodeInput = digits,
                selectedCountry = matched,
                phoneErrorMessage = null,
            )
        }
    }

    fun onPhoneNumberChanged(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(15)
        _uiState.update {
            it.copy(phoneNumberInput = digits, phoneErrorMessage = null)
        }
    }

    fun onNextFromPhone() {
        val state = _uiState.value
        val min = state.selectedCountry?.minDigits ?: 6
        when {
            state.selectedCountry == null || state.countryCodeInput.isEmpty() -> {
                _uiState.update { it.copy(phoneErrorMessage = "invalid_country") }
            }
            state.phoneNumberInput.length < min -> {
                _uiState.update { it.copy(phoneErrorMessage = "too_short") }
            }
            else -> {
                _uiState.update { it.copy(showConfirmPhoneDialog = true, phoneErrorMessage = null) }
            }
        }
    }

    fun dismissConfirmDialog() {
        _uiState.update { it.copy(showConfirmPhoneDialog = false) }
    }

    fun confirmPhoneNumber() {
        _uiState.update {
            it.copy(
                showConfirmPhoneDialog = false,
                currentStep = LoginStep.OTP_VERIFICATION,
                otpCode = "",
                otpErrorMessage = null,
                smsResentNotice = false,
            )
        }
        startResendTimer()
    }

    private fun startResendTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(resendSecondsRemaining = 60) }
        timerJob = viewModelScope.launch {
            while (_uiState.value.resendSecondsRemaining > 0) {
                delay(1000L)
                _uiState.update {
                    it.copy(resendSecondsRemaining = (it.resendSecondsRemaining - 1).coerceAtLeast(0))
                }
            }
        }
    }

    fun onOtpChanged(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(otpCode = digits, otpErrorMessage = null) }
        if (digits.length == 6 && !_uiState.value.isVerifyingOtp) {
            verifyOtpCode(digits)
        }
    }

    fun fillDemoOtp() {
        onOtpChanged("123456")
    }

    fun resendOtp() {
        if (_uiState.value.resendSecondsRemaining == 0) {
            _uiState.update { it.copy(smsResentNotice = true, otpErrorMessage = null) }
            startResendTimer()
        }
    }

    private fun verifyOtpCode(code: String) {
        if (code.length < 6) {
            _uiState.update { it.copy(otpErrorMessage = "invalid_otp") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            delay(750L)
            timerJob?.cancel()
            val currentState = _uiState.value
            val phoneKey = currentState.formattedFullPhone
            val existingAccount = currentState.accountsByPhone[phoneKey]
            if (existingAccount != null) {
                // Returning user opens their own account directly
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        activeAccountPhone = phoneKey,
                        profileName = existingAccount.account.displayName,
                        profilePhotoUri = existingAccount.account.photoUri,
                        currentStep = LoginStep.MESSAGING_HOME,
                        activeHomeTab = HomeTab.CHATS,
                    )
                }
            } else {
                // New user sets up their profile name/photo first
                _uiState.update {
                    it.copy(
                        isVerifyingOtp = false,
                        profileName = "",
                        profilePhotoUri = null,
                        currentStep = LoginStep.PROFILE_SETUP,
                    )
                }
            }
        }
    }

    fun onProfileNameChanged(name: String) {
        _uiState.update { it.copy(profileName = name.take(30)) }
    }

    fun onProfilePhotoSelected(uri: String?) {
        _uiState.update { it.copy(profilePhotoUri = uri) }
    }

    fun finishProfileSetup() {
        _uiState.update { state ->
            val phoneKey = state.formattedFullPhone
            val finalName = state.profileName.trim().ifEmpty { phoneKey }
            val existing = state.accountsByPhone[phoneKey]
            val updatedAccountData = existing?.copy(
                account = existing.account.copy(
                    displayName = finalName,
                    photoUri = state.profilePhotoUri ?: existing.account.photoUri,
                )
            ) ?: AccountData(
                account = UserAccount(
                    phoneNumber = phoneKey,
                    displayName = finalName,
                    photoUri = state.profilePhotoUri,
                ),
                chats = emptyList(), // Clean empty account — no fake contacts from screenshots!
                statusUpdates = emptyList(),
                calls = emptyList(),
            )
            state.copy(
                accountsByPhone = state.accountsByPhone + (phoneKey to updatedAccountData),
                activeAccountPhone = phoneKey,
                currentStep = LoginStep.MESSAGING_HOME,
                activeHomeTab = HomeTab.CHATS,
                showSecurityBanner = true,
            )
        }
    }

    // Messaging Home & Navigation Actions
    fun selectHomeTab(tab: HomeTab) {
        _uiState.update { it.copy(activeHomeTab = tab) }
    }

    fun updateChatSearch(query: String) {
        _uiState.update { it.copy(chatSearchQuery = query) }
    }

    fun openAccountSettings() {
        _uiState.update { it.copy(currentStep = LoginStep.ACCOUNT_SETTINGS) }
    }

    fun openChat(chatId: String) {
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val accountData = state.accountsByPhone[activePhone] ?: return@update state
            val updatedChats = accountData.chats.map { chat ->
                if (chat.id == chatId) chat.copy(unreadCount = 0) else chat
            }
            state.copy(
                accountsByPhone = state.accountsByPhone + (activePhone to accountData.copy(chats = updatedChats)),
                activeChatId = chatId,
                currentStep = LoginStep.CHAT_DETAIL,
                messageDraft = "",
            )
        }
    }

    fun openNewChatSheet() {
        _uiState.update { it.copy(showNewChatSheet = true) }
    }

    fun closeNewChatSheet() {
        _uiState.update { it.copy(showNewChatSheet = false) }
    }

    fun createAndOpenChat(contactName: String, contactPhone: String) {
        val cleanName = contactName.trim().ifEmpty { contactPhone.trim() }
        val cleanPhone = contactPhone.trim()
        if (cleanName.isEmpty()) return

        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val accountData = state.accountsByPhone[activePhone] ?: return@update state
            val existing = accountData.chats.firstOrNull {
                it.contactName.equals(cleanName, ignoreCase = true) ||
                    (cleanPhone.isNotEmpty() && it.contactPhone == cleanPhone)
            }
            if (existing != null) {
                return@update state.copy(
                    showNewChatSheet = false,
                    activeChatId = existing.id,
                    currentStep = LoginStep.CHAT_DETAIL,
                )
            }
            val newThread = ChatThread(
                contactName = cleanName,
                contactPhone = cleanPhone,
                messages = emptyList(),
            )
            val updatedData = accountData.copy(chats = listOf(newThread) + accountData.chats)
            state.copy(
                accountsByPhone = state.accountsByPhone + (activePhone to updatedData),
                showNewChatSheet = false,
                activeChatId = newThread.id,
                currentStep = LoginStep.CHAT_DETAIL,
            )
        }
    }

    fun onMessageDraftChanged(text: String) {
        _uiState.update { it.copy(messageDraft = text) }
    }

    fun sendMessage(imageUri: String? = null) {
        val state = _uiState.value
        val activePhone = state.activeAccountPhone ?: return
        val chatId = state.activeChatId ?: return
        val textToSend = state.messageDraft.trim()
        if (textToSend.isEmpty() && imageUri == null) return

        val timeLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
        val newMessage = ChatMessage(
            text = textToSend,
            imageUri = imageUri,
            timestampLabel = timeLabel,
            isFromMe = true,
            status = MessageStatus.READ,
        )

        _uiState.update { current ->
            val data = current.accountsByPhone[activePhone] ?: return@update current
            val updatedChats = data.chats.map { thread ->
                if (thread.id == chatId) {
                    thread.copy(messages = thread.messages + newMessage)
                } else {
                    thread
                }
            }
            val sortedChats = updatedChats.sortedByDescending { it.id == chatId }
            current.copy(
                accountsByPhone = current.accountsByPhone + (activePhone to data.copy(chats = sortedChats)),
                messageDraft = if (imageUri == null) "" else current.messageDraft,
            )
        }
    }

    fun logCall(contactName: String, contactPhone: String, callType: CallType) {
        val timeLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val data = state.accountsByPhone[activePhone] ?: return@update state
            val call = CallLogItem(
                contactName = contactName,
                contactPhone = contactPhone,
                timestampLabel = timeLabel,
                callType = callType,
            )
            state.copy(
                accountsByPhone = state.accountsByPhone + (
                    activePhone to data.copy(calls = listOf(call) + data.calls)
                )
            )
        }
    }

    fun clearActiveChatMessages() {
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val chatId = state.activeChatId ?: return@update state
            val data = state.accountsByPhone[activePhone] ?: return@update state
            val updatedChats = data.chats.map {
                if (it.id == chatId) it.copy(messages = emptyList()) else it
            }
            state.copy(
                accountsByPhone = state.accountsByPhone + (activePhone to data.copy(chats = updatedChats))
            )
        }
    }

    // Status Updates & Account Profile Settings
    fun openStatusComposer() {
        _uiState.update { it.copy(showStatusComposerDialog = true) }
    }

    fun closeStatusComposer() {
        _uiState.update { it.copy(showStatusComposerDialog = false) }
    }

    fun publishStatusUpdate(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val timeLabel = SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date())
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val data = state.accountsByPhone[activePhone] ?: return@update state
            val status = StatusUpdateItem(
                text = clean,
                timestampLabel = timeLabel,
                backgroundColorHex = 0xFF008069L,
            )
            state.copy(
                accountsByPhone = state.accountsByPhone + (
                    activePhone to data.copy(statusUpdates = listOf(status) + data.statusUpdates)
                ),
                showStatusComposerDialog = false,
            )
        }
    }

    fun dismissSecurityBanner() {
        _uiState.update { it.copy(showSecurityBanner = false) }
    }

    fun enablePasskey() {
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val data = state.accountsByPhone[activePhone] ?: return@update state
            state.copy(
                accountsByPhone = state.accountsByPhone + (
                    activePhone to data.copy(account = data.account.copy(passkeyEnabled = true))
                )
            )
        }
    }

    fun openEditProfileDialog() {
        _uiState.update { it.copy(showEditProfileDialog = true) }
    }

    fun closeEditProfileDialog() {
        _uiState.update { it.copy(showEditProfileDialog = false) }
    }

    fun saveAccountProfile(newName: String, newStatus: String, newPhotoUri: String?) {
        _uiState.update { state ->
            val activePhone = state.activeAccountPhone ?: return@update state
            val data = state.accountsByPhone[activePhone] ?: return@update state
            val updatedAccount = data.account.copy(
                displayName = newName.trim().ifEmpty { data.account.displayName },
                statusNote = newStatus.trim().ifEmpty { data.account.statusNote },
                photoUri = newPhotoUri ?: data.account.photoUri,
            )
            state.copy(
                accountsByPhone = state.accountsByPhone + (
                    activePhone to data.copy(account = updatedAccount)
                ),
                profileName = updatedAccount.displayName,
                profilePhotoUri = updatedAccount.photoUri,
                showEditProfileDialog = false,
            )
        }
    }

    fun openAccountSwitcher() {
        _uiState.update { it.copy(showAccountSwitcherSheet = true) }
    }

    fun closeAccountSwitcher() {
        _uiState.update { it.copy(showAccountSwitcherSheet = false) }
    }

    fun switchToAccount(phoneNumber: String) {
        _uiState.update { state ->
            val target = state.accountsByPhone[phoneNumber] ?: return@update state
            state.copy(
                activeAccountPhone = phoneNumber,
                profileName = target.account.displayName,
                profilePhotoUri = target.account.photoUri,
                showAccountSwitcherSheet = false,
                activeChatId = null,
                currentStep = LoginStep.MESSAGING_HOME,
            )
        }
    }

    fun openQrDialog() {
        _uiState.update { it.copy(showQrDialog = true) }
    }

    fun closeQrDialog() {
        _uiState.update { it.copy(showQrDialog = false) }
    }

    fun addAnotherAccount() {
        timerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                currentStep = LoginStep.PHONE_ENTRY,
                phoneNumberInput = "",
                phoneErrorMessage = null,
                otpCode = "",
                otpErrorMessage = null,
                profileName = "",
                profilePhotoUri = null,
                activeChatId = null,
                showAccountSwitcherSheet = false,
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
