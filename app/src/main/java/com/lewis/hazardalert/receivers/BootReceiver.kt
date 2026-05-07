package com.lewis.hazardalert.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.lewis.hazardalert.services.AccidentDetectionService
import com.lewis.hazardalert.services.LocationTrackingService
import com.lewis.hazardalert.utils.PreferencesManager

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (PreferencesManager(context).trackingEnabled) {
                ContextCompat.startForegroundService(context, Intent(context, LocationTrackingService::class.java))
                ContextCompat.startForegroundService(context, Intent(context, AccidentDetectionService::class.java))
            }
        }
    }
}
