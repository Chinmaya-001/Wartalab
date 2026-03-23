package com.mobidev.wartalab.Networking

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mobidev.wartalab.data.ApiResponse
import com.mobidev.wartalab.data.remote.ChatMessage
import com.mobidev.wartalab.data.remote.Message
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.client.statement.bodyAsText
import io.ktor.http.contentType

class ChatApi {

    private val client = KtorClient.client
    private val gson = Gson()


    suspend fun sendMessage(
        message: ChatMessage
    ): Message {
        val response = client.post(ApiRoutes.CHAT_SEND_MESSAGE) {
            contentType(ContentType.Application.Json)
            setBody(message)
        }
        return parseResponse(response)
    }

    suspend fun getChatHistory(user1: Long, user2: Long): List<Message> {
        val response = client.get("${ApiRoutes.CHAT_HISTORY}/$user1/$user2")
        return parseResponse(response)
    }

    suspend fun getRecentChats(userId: Long): List<Message>? {
        val response = client.get("${ApiRoutes.RECENT_CHATS}/$userId")
        return parseResponse(response)
    }

    suspend fun markAsRead(senderId: Long, receiverId: Long) {
        client.put("${ApiRoutes.MARK_AS_READ}/$senderId/$receiverId")
    }


    private suspend inline fun <reified T> parseResponse(response: HttpResponse): T {
        val bodyText = response.bodyAsText()

        Log.d("API_RESPONSE", "Status: ${response.status}")
        Log.d("API_RESPONSE", "Body: $bodyText")

        return try {
            val type = object : TypeToken<T>() {}.type
            gson.fromJson(bodyText, type)
        } catch (e: Exception) {
            Log.e("API_ERROR", "Parsing failed: $bodyText", e)
            throw Exception("Parsing failed")
        }
    }
}