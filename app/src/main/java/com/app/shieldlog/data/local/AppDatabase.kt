package com.app.shieldlog.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.app.shieldlog.data.local.dao.*
import com.app.shieldlog.data.local.entity.*

@Database(
    entities = [
        BusinessEntity::class,
        TemplateEntity::class,
        CustomFieldEntity::class,
        DeviceEntity::class,
        FieldValueEntity::class,
        StatusEntity::class,
        RoleEntity::class,
        MemberEntity::class
    ],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun templateDao(): TemplateDao
    abstract fun statusDao(): StatusDao
    abstract fun businessDao(): BusinessDao
    abstract fun roleDao(): RoleDao
    abstract fun memberDao(): MemberDao

    companion object {
        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `custom_roles` (
                        `id` TEXT NOT NULL,
                        `businessId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `canEditTemplates` INTEGER NOT NULL DEFAULT 0,
                        `canManageStatuses` INTEGER NOT NULL DEFAULT 0,
                        `canDeleteDevices` INTEGER NOT NULL DEFAULT 0,
                        `canManageMembers` INTEGER NOT NULL DEFAULT 0,
                        `canViewDashboard` INTEGER NOT NULL DEFAULT 0,
                        `canEditAllDevices` INTEGER NOT NULL DEFAULT 0,
                        `isFounder` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                """)
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `members` (
                        `id` TEXT NOT NULL,
                        `businessId` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `userName` TEXT NOT NULL,
                        `userEmail` TEXT NOT NULL,
                        `roleId` TEXT NOT NULL,
                        `joinedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """)
            }
        }
    }
}
