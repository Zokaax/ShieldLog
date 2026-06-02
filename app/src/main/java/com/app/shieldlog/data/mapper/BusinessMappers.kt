package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.entity.BusinessEntity
import com.app.shieldlog.domain.model.Business

fun BusinessEntity.toDomain(): Business {
    return Business(
        id = id,
        name = name,
        inviteCode = inviteCode,
        ownerId = ownerId,
        category = category
    )
}

fun Business.toEntity(): BusinessEntity {
    return BusinessEntity(
        id = id,
        name = name,
        inviteCode = inviteCode,
        ownerId = ownerId,
        category = category
    )
}
