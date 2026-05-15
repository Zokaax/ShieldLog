package com.app.shieldlog.domain.model

data class CustomStatus(
    val id: String,
    val businessId: String,
    val name: String,
    val iconName: String, // Referencia a nombre del icono de material
    val colorHex: String,
    val description: String, // Texto de muestra en las recepciones
    val order: Int
)
