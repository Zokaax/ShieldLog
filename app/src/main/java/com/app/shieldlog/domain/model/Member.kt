package com.app.shieldlog.domain.model

data class Member(
    val id: String,
    val businessId: String,
    val userId: String,
    val userName: String,
    val userEmail: String,
    val roleId: String,
    val joinedAt: Long = System.currentTimeMillis()
)
