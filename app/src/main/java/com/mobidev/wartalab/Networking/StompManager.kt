package com.mobidev.wartalab.Networking

import android.util.Log
import com.google.gson.Gson
import com.mobidev.wartalab.data.remote.Message
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.schedulers.Schedulers
import ua.naiksoftware.stomp.Stomp
import ua.naiksoftware.stomp.StompClient
import ua.naiksoftware.stomp.dto.LifecycleEvent

object StompManager {

    private var stompClient: StompClient? = null
    private val compositeDisposable = CompositeDisposable()
    private val gson = Gson()

    private var onMessageReceived: ((Message) -> Unit)? = null

    fun setOnMessageReceived(listener: (Message) -> Unit) {
        onMessageReceived = listener
    }

    fun connect(userId: Long) {
        if (stompClient?.isConnected == true) {
            Log.d("STOMP", "Already connected")
            return
        }

        val token = com.mobidev.wartalab.manager.SessionManager.token
        val headers: Map<String, String> = if (token != null) {
            mapOf("Authorization" to "Bearer $token")
        } else {
            emptyMap()
        }

        stompClient = Stomp.over(
            Stomp.ConnectionProvider.OKHTTP,
            ApiRoutes.WS_URL,
            headers
        )

        stompClient?.let { client ->

            // Lifecycle events
            val lifecycleDisposable = client.lifecycle()
                .subscribeOn(Schedulers.io())
                .subscribe { event ->
                    when (event.type) {
                        LifecycleEvent.Type.OPENED -> Log.d("STOMP", "Connected!")
                        LifecycleEvent.Type.CLOSED -> Log.d("STOMP", "Disconnected")
                        LifecycleEvent.Type.ERROR -> Log.e("STOMP", "Error: ${event.exception?.message}", event.exception)
                        else -> Log.d("STOMP", "Event: ${event.type}")
                    }
                }
            compositeDisposable.add(lifecycleDisposable)

            // Subscribe to incoming messages for this user via direct queue (bypassing Spring's /user/ magic)
            val topicDisposable = client.topic("/queue/messages/$userId")
                .subscribeOn(Schedulers.io())
                .subscribe({ stompMessage ->
                    Log.d("STOMP", "Received: ${stompMessage.payload}")
                    try {
                        val message = gson.fromJson(stompMessage.payload, Message::class.java)
                        onMessageReceived?.invoke(message)
                    } catch (e: Exception) {
                        Log.e("STOMP", "Parse error: ${e.message}", e)
                    }
                }, { error ->
                    Log.e("STOMP", "Subscribe error: ${error.message}", error)
                })
            compositeDisposable.add(topicDisposable)

            client.connect()
        }
    }

    fun disconnect() {
        stompClient?.disconnect()
        compositeDisposable.clear()
        onMessageReceived = null
        Log.d("STOMP", "Disconnected and cleaned up")
    }
}
