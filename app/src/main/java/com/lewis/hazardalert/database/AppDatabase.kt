package com.lewis.hazardalert.database

import android.content.Context
import androidx.room.*
import com.lewis.hazardalert.models.*
import kotlinx.coroutines.flow.Flow

class Converters {
    @TypeConverter fun fromAlertType(v: AlertType): String = v.name
    @TypeConverter fun toAlertType(v: String): AlertType = AlertType.valueOf(v)
}

@Dao
interface EmergencyContactDao {
    @Query("SELECT * FROM emergency_contacts ORDER BY isPrimary DESC, name ASC")
    fun getAllContacts(): Flow<List<EmergencyContact>>

    @Query("SELECT * FROM emergency_contacts ORDER BY isPrimary DESC, name ASC")
    suspend fun getAllContactsSync(): List<EmergencyContact>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: EmergencyContact): Long

    @Update suspend fun updateContact(contact: EmergencyContact)
    @Delete  suspend fun deleteContact(contact: EmergencyContact)

    @Query("SELECT COUNT(*) FROM emergency_contacts")
    suspend fun getContactCount(): Int
}

@Dao
interface AlertDao {
    @Query("SELECT * FROM alerts ORDER BY triggeredAt DESC")
    fun getAllAlerts(): Flow<List<Alert>>

    @Query("SELECT * FROM alerts ORDER BY triggeredAt DESC LIMIT 50")
    suspend fun getRecentAlerts(): List<Alert>

    @Insert suspend fun insertAlert(alert: Alert): Long
    @Update suspend fun updateAlert(alert: Alert)

    @Query("SELECT COUNT(*) FROM alerts WHERE wasCancelled = 0")
    suspend fun getActualAlertCount(): Int
}

@Dao
interface LocationDao {
    @Insert suspend fun insertLocation(location: LocationData)

    @Query("SELECT * FROM location_history ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestLocation(): LocationData?

    @Query("DELETE FROM location_history WHERE timestamp < :before")
    suspend fun deleteOldLocations(before: Long)
}

@Database(
    entities = [EmergencyContact::class, Alert::class, LocationData::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun emergencyContactDao(): EmergencyContactDao
    abstract fun alertDao(): AlertDao
    abstract fun locationDao(): LocationDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "hazard_alert_db")
                    .build().also { INSTANCE = it }
            }
    }
}
