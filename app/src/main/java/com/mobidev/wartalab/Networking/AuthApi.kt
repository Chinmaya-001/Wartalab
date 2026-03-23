package com.mobidev.wartalab.Networking

import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mobidev.wartalab.data.ApiResponse
import com.mobidev.wartalab.data.remote.LoginRequest
import com.mobidev.wartalab.data.remote.LoginResponse
import com.mobidev.wartalab.data.remote.User
import com.mobidev.wartalab.manager.TokenManager
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType

class AuthApi {

    private val client = KtorClient.client
    private val gson = Gson()

    private val token = TokenManager.TOKEN_KEY

    suspend fun register(request: LoginRequest): ApiResponse<LoginResponse> {
        val response = client.post(ApiRoutes.AUTH_REGISTER) {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return parseResponse(response)
    }

    suspend fun login(request: LoginRequest): ApiResponse<LoginResponse> {
        val response = client.post(ApiRoutes.AUTH_LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(request)
            Log.d("API", "Request: $request")
        }
        Log.d("API", "Response: $response")
        return parseResponse(response)
    }

    suspend fun getUserById(id: Long): ApiResponse<User>{
        val response = client.get("${ApiRoutes.USER_BY_ID}/$id"){
        }
        Log.d("API", "Request: $response")
        return parseResponse(response)
    }

    suspend fun getUserByEmail(email: String): ApiResponse<User> {
        Log.d("API", "Searching user by email: $email")
        val response = client.get(ApiRoutes.USER_BY_EMAIL) {
            parameter("email", email)
        }
        return parseResponse(response)
    }

    suspend fun getUsersByEmail(email: String): ApiResponse<List<User>> {
        Log.d("API", "Searching user by email: $email")
        val response = client.get(ApiRoutes.USERS_BY_EMAIL) {
            parameter("email", email)
        }
        return parseResponse(response)
    }

    suspend fun updateUser(
        id: Long,
        name: String,
        password: String
    ): ApiResponse<User> {
        val userUpdate = User(id = id, name = name, password = password, email = "", fcmToken = "")
        val response = client.patch(ApiRoutes.UPDATE_USER) {
            contentType(ContentType.Application.Json)
            setBody(userUpdate)
        }
        Log.d("API", "Response: $response")
        return parseResponse(response)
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