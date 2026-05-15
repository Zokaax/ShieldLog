package com.app.shieldlog

import android.app.Application
import androidx.room.Room
import com.app.shieldlog.data.local.AppDatabase
import com.app.shieldlog.data.repository.RoomDeviceRepository
import com.app.shieldlog.domain.repository.DeviceRepository

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShieldLogApp : Application() {
    
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    private val database by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "shieldlog_db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    val deviceRepository: DeviceRepository by lazy {
        RoomDeviceRepository(
            deviceDao = database.deviceDao(),
            templateDao = database.templateDao(),
            statusDao = database.statusDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        
        // Limpieza de datos obsoletos en el primer arranque tras la actualización
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val isCleaned = prefs.getBoolean("ghost_data_cleaned", false)
        if (!isCleaned) {
            applicationScope.launch {
                try {
                    // database.clearAllTables()
                    prefs.edit().putBoolean("ghost_data_cleaned", true).apply()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
