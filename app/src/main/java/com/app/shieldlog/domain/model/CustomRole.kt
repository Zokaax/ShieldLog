package com.app.shieldlog.domain.model

data class CustomRole(
    val id: String,
    val businessId: String,
    val name: String,
    val permissions: RolePermissions = RolePermissions(),
    val isFounder: Boolean = false
)

data class RolePermissions(
    val canEditTemplates: Boolean = false,
    val canManageStatuses: Boolean = false,
    val canDeleteDevices: Boolean = false,
    val canManageMembers: Boolean = false,
    val canViewDashboard: Boolean = false,
    val canEditAllDevices: Boolean = false
)
