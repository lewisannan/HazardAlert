package com.lewis.hazardalert.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.telephony.SmsManager
import android.util.Log
import com.lewis.hazardalert.api.RetrofitClient
import com.lewis.hazardalert.database.AppDatabase
import com.lewis.hazardalert.models.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

object AlertManager {
    private const val TAG = "AlertManager"

    suspend fun dispatchAlert(
        context: Context,
        latitude: Double,
        longitude: Double,
        address: String,
        alertType: AlertType,
        impactForce: Float = 0f
    ): AlertResult = withContext(Dispatchers.IO) {
        val prefs    = PreferencesManager(context)
        val db       = AppDatabase.getInstance(context)
        val contacts = db.emergencyContactDao().getAllContactsSync()
        val dateStr  = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date())

        val message = String.format(
            Constants.ALERT_MESSAGE_TEMPLATE,
            prefs.userName.ifBlank { "Someone" },
            address,
            latitude, longitude,
            prefs.userPhone,
            dateStr
        )

        var smsSentCount = 0
        var apiSuccess   = false

        // 1. Device SMS (works offline)
        contacts.filter { it.notifyViaSms }.forEach { contact ->
            if (sendSms(contact.phone, message)) smsSentCount++
        }

        // 2. Auto-call primary contact
        if (prefs.autoCallEnabled) {
            contacts.firstOrNull { it.isPrimary }?.let { makeCall(context, it.phone) }
        }

        // 3. Backend API (Twilio + SendGrid redundancy)
        try {
            val response = RetrofitClient.getInstance(prefs.apiBaseUrl).dispatchAlert(
                AlertRequest(
                    userName    = prefs.userName,
                    userPhone   = prefs.userPhone,
                    latitude    = latitude,
                    longitude   = longitude,
                    address     = address,
                    alertType   = alertType.name,
                    impactForce = impactForce,
                    timestamp   = System.currentTimeMillis(),
                    contacts    = contacts.map {
                        ContactNotifyRequest(it.name, it.phone, it.email, it.notifyViaSms, it.notifyViaEmail)
                    },
                    fcmToken    = prefs.fcmToken
                )
            )
            apiSuccess = response.isSuccessful && response.body()?.success == true
        } catch (e: Exception) {
            Log.e(TAG, "API dispatch failed: ${e.message}")
        }

        // 4. Persist alert record
        db.alertDao().insertAlert(Alert(
            type             = alertType,
            latitude         = latitude,
            longitude        = longitude,
            address          = address,
            sentAt           = System.currentTimeMillis(),
            contactsNotified = smsSentCount,
            smsSuccess       = smsSentCount > 0,
            apiSuccess       = apiSuccess,
            impactForce      = impactForce
        ))

        AlertResult(
            success      = smsSentCount > 0 || apiSuccess,
            smsSent      = smsSentCount,
            apiSuccess   = apiSuccess,
            contactCount = contacts.size
        )
    }

    @Suppress("DEPRECATION")
    private fun sendSms(phone: String, message: String): Boolean = try {
        val mgr   = SmsManager.getDefault()
        val parts = mgr.divideMessage(message)
        mgr.sendMultipartTextMessage(phone, null, parts, null, null)
        Log.d(TAG, "SMS → $phone"); true
    } catch (e: Exception) {
        Log.e(TAG, "SMS failed → $phone: ${e.message}"); false
    }

    private fun makeCall(context: Context, phone: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_CALL).apply {
                data  = Uri.parse("tel:$phone")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        } catch (e: Exception) { Log.e(TAG, "Call failed: ${e.message}") }
    }
}

data class AlertResult(
    val success: Boolean,
    val smsSent: Int,
    val apiSuccess: Boolean,
    val contactCount: Int
)
