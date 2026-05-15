package com.app.shieldlog.domain.model

data class Business(
    val id: String,
    val name: String,
    val inviteCode: String,
    val ownerId: String, // ID del usuario PRESIDENT
    val category: String? = null // Ej: "Servicio Técnico Computación"
)
