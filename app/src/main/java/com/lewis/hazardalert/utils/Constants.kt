package com.lewis.hazardalert.utils

import android.content.Context
import android.content.SharedPreferences

object Constants {
    const val CHANNEL_LOCATION = "channel_location"
    const val CHANNEL_ALERT    = "channel_alert"
    const val CHANNEL_GENERAL  = "channel_general"

    const val NOTIF_LOCATION_SERVICE = 1001
    const val NOTIF_ACCIDENT_DETECTED = 1002

    const val PREF_USER_NAME        = "user_name"
    const val PREF_USER_PHONE       = "user_phone"
    const val PREF_TRACKING_ENABLED = "tracking_enabled"
    const val PREF_SENSITIVITY      = "accident_sensitivity"
    const val PREF_COUNTDOWN        = "countdown_seconds"
    const val PREF_AUTO_CALL        = "auto_call_enabled"
    const val PREF_ONBOARDING_DONE  = "onboarding_complete"
    const val PREF_FCM_TOKEN        = "fcm_token"
    const val PREF_API_BASE_URL     = "api_base_url"

    const val ACTION_STOP_TRACKING  = "com.lewis.hazardalert.STOP_TRACKING"

    const val SENSITIVITY_LOW    = 25f
    const val SENSITIVITY_MEDIUM = 18f
    const val SENSITIVITY_HIGH   = 12f

    const val DEFAULT_COUNTDOWN            = 30
    const val LOCATION_UPDATE_INTERVAL     = 5000L
    const val LOCATION_FASTEST_INTERVAL    = 2000L

    const val API_BASE_URL = "https://your-hazardalert-api.com/api/v1/"

    const val ALERT_MESSAGE_TEMPLATE = """🚨 EMERGENCY ALERT 🚨
%s may have been in an accident.
📍 Location: %s
🗺️ Map: https://maps.google.com/?q=%f,%f
📞 Call them: %s
⏰ Time: %s
— Sent by HazardAlert"""
}

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("hazard_alert_prefs", Context.MODE_PRIVATE)

    var userName: String
        get() = prefs.getString(Constants.PREF_USER_NAME, "") ?: ""
        set(v) { prefs.edit().putString(Constants.PREF_USER_NAME, v).apply() }

    var userPhone: String
        get() = prefs.getString(Constants.PREF_USER_PHONE, "") ?: ""
        set(v) { prefs.edit().putString(Constants.PREF_USER_PHONE, v).apply() }

    var trackingEnabled: Boolean
        get() = prefs.getBoolean(Constants.PREF_TRACKING_ENABLED, false)
        set(v) { prefs.edit().putBoolean(Constants.PREF_TRACKING_ENABLED, v).apply() }

    var sensitivity: String
        get() = prefs.getString(Constants.PREF_SENSITIVITY, "medium") ?: "medium"
        set(v) { prefs.edit().putString(Constants.PREF_SENSITIVITY, v).apply() }

    var countdownSeconds: Int
        get() = prefs.getInt(Constants.PREF_COUNTDOWN, Constants.DEFAULT_COUNTDOWN)
        set(v) { prefs.edit().putInt(Constants.PREF_COUNTDOWN, v).apply() }

    var autoCallEnabled: Boolean
        get() = prefs.getBoolean(Constants.PREF_AUTO_CALL, false)
        set(v) { prefs.edit().putBoolean(Constants.PREF_AUTO_CALL, v).apply() }

    var onboardingDone: Boolean
        get() = prefs.getBoolean(Constants.PREF_ONBOARDING_DONE, false)
        set(v) { prefs.edit().putBoolean(Constants.PREF_ONBOARDING_DONE, v).apply() }

    var fcmToken: String
        get() = prefs.getString(Constants.PREF_FCM_TOKEN, "") ?: ""
        set(v) { prefs.edit().putString(Constants.PREF_FCM_TOKEN, v).apply() }

    var apiBaseUrl: String
        get() = prefs.getString(Constants.PREF_API_BASE_URL, Constants.API_BASE_URL) ?: Constants.API_BASE_URL
        set(v) { prefs.edit().putString(Constants.PREF_API_BASE_URL, v).apply() }
}
