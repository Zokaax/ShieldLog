package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class DeviceEntity(
    @PrimaryKey val id: String,
    val templateId: String,
    val businessId: String,
    val clientName: String,
    val clientId: String,
    val status: String,
    val photos: List<String> = emptyList(),
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "field_values",
    primaryKeys = ["deviceId", "fieldId"]
)
data class FieldValueEntity(
    val deviceId: String,
    val fieldId: String,
    val value: String
)
