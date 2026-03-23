package com.mobidev.wartalab.data.repository

import com.mobidev.wartalab.Networking.ChatApi
import com.mobidev.wartalab.data.remote.ChatMessage

class ChatRepository {
    val api = ChatApi()

    suspend fun sendMessage(message: ChatMessage): com.mobidev.wartalab.data.remote.Message = api.sendMessage(message)

    suspend fun getChatHistory(user1: Long, user2: Long): List<com.mobidev.wartalab.data.remote.Message> = api.getChatHistory(user1, user2)

    suspend fun getRecentChats(userId: Long): List<com.mobidev.wartalab.data.remote.Message>? = api.getRecentChats(userId)

    suspend fun markAsRead(senderId: Long, receiverId: Long) = api.markAsRead(senderId, receiverId)
}