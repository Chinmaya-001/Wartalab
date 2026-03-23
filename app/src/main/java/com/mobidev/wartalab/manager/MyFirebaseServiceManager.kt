package com.mobidev.wartalab.manager

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.mobidev.wartalab.MainActivity
import com.mobidev.wartalab.R

class MyFirebaseService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        val senderId = remoteMessage.data["senderId"]
        val senderEmail = remoteMessage.data["senderEmail"]
        val title = remoteMessage.notification?.title ?: remoteMessage.data["title"]
        val body = remoteMessage.notification?.body ?: remoteMessage.data["body"]

        showNotification(title, body, senderId, senderEmail)
    }

    private fun showNotification(
        title: String?,
        message: String?,
        senderId: String?,
        senderEmail: String?
    ) {
        val channelId = "chat_channel"

        // Create intent that opens MainActivity with chat extras
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("navigateTo", "chat")
            putExtra("userId", senderId)
            putExtra("userEmail", senderEmail)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.wartalab_logo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val channel = NotificationChannel(
            channelId,
            "Chat Notifications",
            NotificationManager.IMPORTANCE_HIGH
        )

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
