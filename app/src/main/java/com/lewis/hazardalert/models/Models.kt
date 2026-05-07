package com.lewis.hazardalert.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "emergency_contacts")
data class EmergencyContact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val relationship: String = "",
    val isPrimary: Boolean = false,
    val notifyViaSms: Boolean = true,
    val notifyViaCall: Boolean = false,
    val notifyViaEmail: Boolean = false,
    val email: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "alerts")
data class Alert(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: AlertType,
    val latitude: Double,
    val longitude: Double,
    val address: String = "",
    val triggeredAt: Long = System.currentTimeMillis(),
    val sentAt: Long? = null,
    val contactsNotified: Int = 0,
    val smsSuccess: Boolean = false,
    val apiSuccess: Boolean = false,
    val wasCancelled: Boolean = false,
    val impactForce: Float = 0f,
    val notes: String = ""
)

enum class AlertType { ACCIDENT_AUTO, MANUAL_SOS, FALL_DETECTED, CUSTOM }

@Entity(tableName = "location_history")
data class LocationData(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0,
    val speed: Float = 0f,
    val accuracy: Float = 0f,
    val bearing: Float = 0f,
    val timestamp: Long = System.currentTimeMillis(),
    val provider: String = "gps"
)

// API models
data class AlertRequest(
    val userName: String, val userPhone: String,
    val latitude: Double, val longitude: Double,
    val address: String, val alertType: String,
    val impactForce: Float, val timestamp: Long,
    val contacts: List<ContactNotifyRequest>,
    val fcmToken: String = ""
)

data class ContactNotifyRequest(
    val name: String, val phone: String, val email: String,
    val notifyViaSms: Boolean, val notifyViaEmail: Boolean
)

data class AlertResponse(
    val success: Boolean, val alertId: String,
    val message: String, val smsDelivered: Int,
    val emailsDelivered: Int, val timestamp: Long
)

data class RegisterRequest(val name: String, val phone: String, val fcmToken: String)
data class RegisterResponse(val success: Boolean, val userId: String, val message: String)
