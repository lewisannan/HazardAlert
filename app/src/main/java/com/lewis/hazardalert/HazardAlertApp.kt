package com.lewis.hazardalert

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.lewis.hazardalert.utils.Constants

class HazardAlertApp : Application() {

    override fun onCreate() {
        super.onCreate()
        instance = this
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)

            // Silent persistent notification for GPS tracking
            NotificationChannel(
                Constants.CHANNEL_LOCATION,
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "HazardAlert is monitoring your location"
                setShowBadge(false)
                nm.createNotificationChannel(this)
            }

            // High-priority channel for accident alerts
            NotificationChannel(
                Constants.CHANNEL_ALERT,
                "Emergency Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical emergency notifications"
                enableVibration(true)
                enableLights(true)
                nm.createNotificationChannel(this)
            }

            // General app updates
            NotificationChannel(
                Constants.CHANNEL_GENERAL,
                "General",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                nm.createNotificationChannel(this)
            }
        }
    }

    companion object {
        lateinit var instance: HazardAlertApp
            private set
    }
}
