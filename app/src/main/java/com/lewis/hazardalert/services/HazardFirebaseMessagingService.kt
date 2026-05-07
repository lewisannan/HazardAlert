package com.lewis.hazardalert.services

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.lewis.hazardalert.MainActivity
import com.lewis.hazardalert.utils.Constants
import com.lewis.hazardalert.utils.PreferencesManager

// ─────────────────────────────────────────────────────────────
// Firebase Cloud Messaging
// ─────────────────────────────────────────────────────────────
class HazardFirebaseMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        PreferencesManager(this).fcmToken = token
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: message.data["title"] ?: "HazardAlert"
        val body  = message.notification?.body  ?: message.data["body"]  ?: ""

        val nm = getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(this, Constants.CHANNEL_ALERT)
            .setContentTitle(title)
            .setContentText(body)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setAutoCancel(true)
            .setContentIntent(
                PendingIntent.getActivity(this, 0,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE)
            ).build()
        nm.notify(Constants.NOTIF_ACCIDENT_DETECTED, notification)
    }
}
