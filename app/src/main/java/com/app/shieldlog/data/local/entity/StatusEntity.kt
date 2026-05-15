package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "device_statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val iconName: String,
    val colorHex: String,
    val description: String,
    val order: Int
)
