package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.entity.StatusEntity
import com.app.shieldlog.domain.model.CustomStatus

fun StatusEntity.toDomain(): CustomStatus {
    return CustomStatus(
        id = id,
        businessId = businessId,
        name = name,
        iconName = iconName,
        colorHex = colorHex,
        description = description,
        order = order
    )
}

fun CustomStatus.toEntity(): StatusEntity {
    return StatusEntity(
        id = id,
        businessId = businessId,
        name = name,
        iconName = iconName,
        colorHex = colorHex,
        description = description,
        order = order
    )
}
