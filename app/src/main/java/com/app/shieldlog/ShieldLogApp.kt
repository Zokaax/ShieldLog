package com.app.shieldlog

import android.app.Application
import androidx.room.Room
import com.app.shieldlog.data.local.AppDatabase
import com.app.shieldlog.data.local.AppDatabase.Companion.MIGRATION_7_8
import com.app.shieldlog.data.repository.RoomDeviceRepository
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class ShieldLogApp : Application() {

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var sessionManager: SessionManager
        private set

    private val database by lazy {
        Room.databaseBuilder(
            this,
            AppDatabase::class.java,
            "shieldlog_db"
        ).addMigrations(MIGRATION_7_8)
            .build()
    }

    val deviceRepository: DeviceRepository by lazy {
        RoomDeviceRepository(
            deviceDao = database.deviceDao(),
            templateDao = database.templateDao(),
            statusDao = database.statusDao(),
            businessDao = database.businessDao(),
            roleDao = database.roleDao(),
            memberDao = database.memberDao()
        )
    }

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
    }
}
