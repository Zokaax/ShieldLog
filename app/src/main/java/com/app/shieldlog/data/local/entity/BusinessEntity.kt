package com.app.shieldlog.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey val id: String,
    val name: String,
    val inviteCode: String,
    val ownerId: String,
    val category: String?
)
