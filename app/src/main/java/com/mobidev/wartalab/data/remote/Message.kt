package com.mobidev.wartalab.data.remote

import java.time.LocalDateTime

data class Message(
    val id: Long,
    val senderId: Long,
    val receiverId: Long,
    val content: String,
    val timestamp: String,
    val senderName: String? = null,
    val receiverName: String? = null,
    val isRead: Boolean = false,
    val unreadCount: Int = 0
)
