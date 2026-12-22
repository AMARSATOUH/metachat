package com.example.model

import java.util.UUID

data class UserAccount(
    val phoneNumber: String,
    val displayName: String,
    val photoUri: String? = null,
    val statusNote: String = "متاح الآن",
    val passkeyEnabled: Boolean = false,
)

enum class MessageStatus {
    SENT,
    DELIVERED,
    READ,
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val imageUri: String? = null,
    val timestampLabel: String,
    val isFromMe: Boolean,
    val status: MessageStatus = MessageStatus.READ,
)

data class ChatThread(
    val id: String = UUID.randomUUID().toString(),
    val contactName: String,
    val contactPhone: String,
    val messages: List<ChatMessage> = emptyList(),
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
) {
    val lastMessage: ChatMessage?
        get() = messages.lastOrNull()
}

data class StatusUpdateItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val timestampLabel: String,
    val backgroundColorHex: Long,
)

enum class CallType {
    VOICE,
    VIDEO,
}

data class CallLogItem(
    val id: String = UUID.randomUUID().toString(),
    val contactName: String,
    val contactPhone: String,
    val timestampLabel: String,
    val callType: CallType,
)
