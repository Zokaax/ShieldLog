package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "device_templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val order: Int = 0
)

@Entity(tableName = "custom_fields")
data class CustomFieldEntity(
    @PrimaryKey val id: String,
    val templateId: String,
    val label: String,
    val fieldType: String, // TEXT, NUMBER, BOOLEAN, DATE, LIST
    val isRequired: Boolean,
    val isLockedAfterSave: Boolean,
    val isDescriptor: Boolean = false,
    val isSearchable: Boolean = false,
    val order: Int = 0,
    val options: List<String> = emptyList()
)
