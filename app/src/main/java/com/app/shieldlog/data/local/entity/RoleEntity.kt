package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_roles")
data class RoleEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val name: String,
    val canEditTemplates: Boolean = false,
    val canManageStatuses: Boolean = false,
    val canDeleteDevices: Boolean = false,
    val canManageMembers: Boolean = false,
    val canViewDashboard: Boolean = false,
    val canEditAllDevices: Boolean = false,
    val isFounder: Boolean = false
)
