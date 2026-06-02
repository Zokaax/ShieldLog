package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.entity.RoleEntity
import com.app.shieldlog.domain.model.CustomRole
import com.app.shieldlog.domain.model.RolePermissions

fun RoleEntity.toDomain(): CustomRole {
    return CustomRole(
        id = id,
        businessId = businessId,
        name = name,
        permissions = RolePermissions(
            canEditTemplates = canEditTemplates,
            canManageStatuses = canManageStatuses,
            canDeleteDevices = canDeleteDevices,
            canManageMembers = canManageMembers,
            canViewDashboard = canViewDashboard,
            canEditAllDevices = canEditAllDevices
        ),
        isFounder = isFounder
    )
}

fun CustomRole.toEntity(): RoleEntity {
    return RoleEntity(
        id = id,
        businessId = businessId,
        name = name,
        canEditTemplates = permissions.canEditTemplates,
        canManageStatuses = permissions.canManageStatuses,
        canDeleteDevices = permissions.canDeleteDevices,
        canManageMembers = permissions.canManageMembers,
        canViewDashboard = permissions.canViewDashboard,
        canEditAllDevices = permissions.canEditAllDevices,
        isFounder = isFounder
    )
}
