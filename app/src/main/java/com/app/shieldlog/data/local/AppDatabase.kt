package com.app.shieldlog.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.app.shieldlog.data.local.dao.DeviceDao
import com.app.shieldlog.data.local.dao.StatusDao
import com.app.shieldlog.data.local.dao.TemplateDao
import com.app.shieldlog.data.local.entity.*

@Database(
    entities = [
        BusinessEntity::class,
        TemplateEntity::class,
        CustomFieldEntity::class,
        DeviceEntity::class,
        FieldValueEntity::class,
        StatusEntity::class
    ],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun templateDao(): TemplateDao
    abstract fun statusDao(): StatusDao
}
