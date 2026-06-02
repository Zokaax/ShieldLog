package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val roleId: String,
    val joinedAt: Long = System.currentTimeMillis()
)
