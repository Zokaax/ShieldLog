package com.app.shieldlog.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val businessId: String? = null // Nulo si aún no tiene empresa
)

enum class UserRole {
    PRESIDENT, TECH, VIEWER
}
