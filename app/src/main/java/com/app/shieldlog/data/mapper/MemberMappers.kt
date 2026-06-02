package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.entity.MemberEntity
import com.app.shieldlog.domain.model.Member

fun MemberEntity.toDomain(): Member {
    return Member(
        id = id,
        businessId = businessId,
        userId = userId,
        userName = userName,
        userEmail = userEmail,
        roleId = roleId,
        joinedAt = joinedAt
    )
}

fun Member.toEntity(): MemberEntity {
    return MemberEntity(
        id = id,
        businessId = businessId,
        userId = userId,
        userName = userName,
        userEmail = userEmail,
        roleId = roleId,
        joinedAt = joinedAt
    )
}
