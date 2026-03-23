package com.mobidev.wartalab.data.viewModel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mobidev.wartalab.Networking.StompManager
import com.mobidev.wartalab.data.remote.ChatMessage
import com.mobidev.wartalab.data.remote.Message
import com.mobidev.wartalab.data.repository.ChatRepository
import com.mobidev.wartalab.manager.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _recentChats = MutableStateFlow<List<Message>>(emptyList())
    val recentChats = _recentChats.asStateFlow()

    private var currentChatUserId: Long? = null

    private fun connectWebSocket(userId: Long) {
        StompManager.setOnMessageReceived { incomingMessage ->
            // Only append to the screen if the message belongs to the active chat
            if (incomingMessage.senderId == currentChatUserId || incomingMessage.receiverId == currentChatUserId) {
                _messages.value = _messages.value + incomingMessage
                Log.d("CHAT", "Real-time message received and appended: ${incomingMessage.content}")
            } else {
                Log.d("CHAT", "Message received from ${incomingMessage.senderId} but currently chatting with $currentChatUserId")
            }
        }
        StompManager.connect(userId)
    }

    fun fetchChatHistory(receiverId: Long) {
        currentChatUserId = receiverId
        viewModelScope.launch {
            try {
                val senderId = SessionManager.userId ?: return@launch
                
                // Ensure WebSocket is connected since we now have the user ID
                connectWebSocket(senderId)

                // Mark messages from partner as read when we open the chat
                markAsRead(receiverId)

                val history = repository.getChatHistory(senderId, receiverId)
                _messages.value = history
                Log.d("CHAT", "Loaded ${history.size} messages")
            } catch (e: Exception) {
                Log.e("CHAT", "Error fetching chat history: ${e.message}", e)
            }
        }
    }

    fun markAsRead(partnerId: Long) {
        viewModelScope.launch {
            try {
                val myId = SessionManager.userId ?: return@launch
                repository.markAsRead(senderId = partnerId, receiverId = myId)
                Log.d("CHAT", "Marked messages from $partnerId as read")
            } catch (e: Exception) {
                Log.e("CHAT", "Error marking as read: ${e.message}", e)
            }
        }
    }

    fun sendMessage(content: String, receiverId: Long) {
        viewModelScope.launch {
            try {
                val senderId = SessionManager.userId ?: 0L
                val message = ChatMessage(senderId = senderId.toString(), receiverId = receiverId.toString(), content = content)
                val response = repository.sendMessage(message)

                if (response != null && response.id != 0L) {
                    Log.d("CHAT", "Message sent successfully")
                    // Add the sent message to the local list for instant feedback
                    _messages.value = _messages.value + response
                } else {
                    Log.e("CHAT", "Failed to send message: Response was null or empty")
                }
            } catch (e: Exception) {
                Log.e("CHAT", "Error sending message: ${e.message}", e)
            }
        }
    }

    fun fetchRecentChats() {
        viewModelScope.launch {
            try {
                val userId = SessionManager.userId ?: return@launch
                val chats = repository.getRecentChats(userId)
                _recentChats.value = chats.orEmpty()
                Log.d("CHAT", "Loaded ${chats?.size ?: 0} recent chats")
            } catch (e: Exception) {
                Log.e("CHAT", "Error fetching recent chats: ${e.message}", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        StompManager.disconnect()
    }
}