package com.mobidev.wartalab.Networking

import android.util.Log
import com.mobidev.wartalab.manager.SessionManager
import io.ktor.client.HttpClient
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.serialization.gson.gson


object KtorClient {

    val client = HttpClient(io.ktor.client.engine.okhttp.OkHttp) {
        engine {
            addInterceptor { chain ->
                val original = chain.request()
                val requestBuilder = original.newBuilder()
                
                SessionManager.token?.let {
                    Log.d("API", "Adding Authorization Header: Bearer $it")
                    requestBuilder.header("Authorization", "Bearer $it")
                } ?: Log.w("API", "No token found in SessionManager!")
                
                chain.proceed(requestBuilder.build())
            }
        }

        install(ContentNegotiation) {
            gson()
        }

        install(io.ktor.client.plugins.logging.Logging) {
            level = io.ktor.client.plugins.logging.LogLevel.ALL
        }
    }
}
