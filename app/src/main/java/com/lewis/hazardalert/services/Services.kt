package com.lewis.hazardalert.services

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Geocoder
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.lewis.hazardalert.MainActivity
import com.lewis.hazardalert.R
import com.lewis.hazardalert.database.AppDatabase
import com.lewis.hazardalert.models.LocationData
import com.lewis.hazardalert.ui.screens.sos.SOSActivity
import com.lewis.hazardalert.utils.Constants
import com.lewis.hazardalert.utils.PreferencesManager
import kotlinx.coroutines.*
import java.util.Locale
import kotlin.math.sqrt

// ─────────────────────────────────────────────────────────────
// LocationTrackingService
// ─────────────────────────────────────────────────────────────
class LocationTrackingService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var callback: LocationCallback
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val db by lazy { AppDatabase.getInstance(this) }

    companion object {
        @Volatile var currentLatitude:  Double  = 0.0
        @Volatile var currentLongitude: Double  = 0.0
        @Volatile var currentAddress:   String  = "Fetching location…"
        @Volatile var currentSpeed:     Float   = 0f
        @Volatile var currentAccuracy:  Float   = 0f
        @Volatile var isRunning:        Boolean = false
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                currentLatitude  = loc.latitude
                currentLongitude = loc.longitude
                currentSpeed     = loc.speed
                currentAccuracy  = loc.accuracy
                scope.launch {
                    db.locationDao().insertLocation(
                        LocationData(latitude=loc.latitude, longitude=loc.longitude,
                            altitude=loc.altitude, speed=loc.speed, accuracy=loc.accuracy, bearing=loc.bearing)
                    )
                    db.locationDao().deleteOldLocations(System.currentTimeMillis() - 86_400_000L)
                    reverseGeocode(loc.latitude, loc.longitude)
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == Constants.ACTION_STOP_TRACKING) { stop(); return START_NOT_STICKY }
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            startForeground(Constants.NOTIF_LOCATION_SERVICE, buildNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(Constants.NOTIF_LOCATION_SERVICE, buildNotification())
        }

        startUpdates()
        isRunning = true
        return START_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startUpdates() {
        val req = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, Constants.LOCATION_UPDATE_INTERVAL)
            .setMinUpdateIntervalMillis(Constants.LOCATION_FASTEST_INTERVAL)
            .setWaitForAccurateLocation(false).build()
        fusedClient.requestLocationUpdates(req, callback, Looper.getMainLooper())
    }

    private fun reverseGeocode(lat: Double, lng: Double) {
        try {
            val geo  = Geocoder(this, Locale.getDefault())
            val list = geo.getFromLocation(lat, lng, 1)
            if (!list.isNullOrEmpty()) {
                val a = list[0]
                currentAddress = buildString {
                    a.thoroughfare?.let { append(it); append(", ") }
                    (a.locality ?: a.subAdminArea)?.let { append(it) }
                }.ifBlank { "%.5f, %.5f".format(lat, lng) }
            }
        } catch (_: Exception) { currentAddress = "%.5f, %.5f".format(lat, lng) }
    }

    private fun stop() {
        fusedClient.removeLocationUpdates(callback)
        isRunning = false; scope.cancel()
        stopForeground(STOP_FOREGROUND_REMOVE); stopSelf()
    }

    private fun buildNotification() = NotificationCompat.Builder(this, Constants.CHANNEL_LOCATION)
        .setContentTitle("HazardAlert Active")
        .setContentText("Monitoring your location for safety 🛡️")
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setOngoing(true)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setContentIntent(PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
        .build()

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() { super.onDestroy(); isRunning = false; scope.cancel() }
}

// ─────────────────────────────────────────────────────────────
// AccidentDetectionService
// ─────────────────────────────────────────────────────────────
class AccidentDetectionService : Service(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private val gravity = FloatArray(3)
    private var lastImpact = 0L
    private val COOLDOWN = 10_000L
    private var threshold = Constants.SENSITIVITY_MEDIUM

    companion object {
        @Volatile var isRunning: Boolean = false
        @Volatile var lastForce: Float   = 0f
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager  = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer  = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        // START FOREGROUND IMMEDIATELY
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            startForeground(
                Constants.NOTIF_ACCIDENT_DETECTED,
                buildNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(
                Constants.NOTIF_ACCIDENT_DETECTED,
                buildNotification()
            )
        }

        // THEN do other work
        val prefs = PreferencesManager(this)

        threshold = when (prefs.sensitivity) {
            "high" -> Constants.SENSITIVITY_HIGH
            "low"  -> Constants.SENSITIVITY_LOW
            else   -> Constants.SENSITIVITY_MEDIUM
        }

        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_GAME
            )
        }

        isRunning = true

        return START_STICKY
    }

    private fun buildNotification() = NotificationCompat.Builder(this, Constants.CHANNEL_GENERAL)
        .setContentTitle("Accident Detection Active")
        .setContentText("Monitoring for impacts to keep you safe 🛡️")
        .setSmallIcon(android.R.drawable.ic_menu_compass)
        .setOngoing(true)
        .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        .setContentIntent(PendingIntent.getActivity(this, 0,
            Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
        .build()

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]; val y = event.values[1]; val z = event.values[2]
        val alpha = 0.8f
        gravity[0] = alpha * gravity[0] + (1 - alpha) * x
        gravity[1] = alpha * gravity[1] + (1 - alpha) * y
        gravity[2] = alpha * gravity[2] + (1 - alpha) * z
        val lx = x - gravity[0]; val ly = y - gravity[1]; val lz = z - gravity[2]
        val force = sqrt((lx*lx + ly*ly + lz*lz).toDouble()).toFloat()
        val now = System.currentTimeMillis()
        if (force > threshold && (now - lastImpact) > COOLDOWN) {
            lastImpact = now; lastForce = force
            onCrashDetected(force)
        }
    }

    private fun onCrashDetected(force: Float) {
        // Vibrate
        try {
            val vib = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S)
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
            else @Suppress("DEPRECATION") getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vib.vibrate(VibrationEffect.createWaveform(longArrayOf(0,500,200,500,200,500), -1))
        } catch (_: Exception) {}

        // Launch SOS screen
        startActivity(Intent(this, SOSActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("impact_force", force)
            putExtra("latitude",     LocationTrackingService.currentLatitude)
            putExtra("longitude",    LocationTrackingService.currentLongitude)
            putExtra("address",      LocationTrackingService.currentAddress)
            putExtra("trigger_type", "ACCIDENT_AUTO")
        })
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        isRunning = false
        stopForeground(STOP_FOREGROUND_REMOVE)
    }
}
