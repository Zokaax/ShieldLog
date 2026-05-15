package com.app.shieldlog.domain.model

import java.util.UUID

data class Device(
    val id: String = UUID.randomUUID().toString(),
    val templateId: String, // Referencia a qué tipo de equipo es (Laptop, Lavadora, etc.)
    val businessId: String,
    val clientName: String, // Campo fijo como pediste
    val clientId: String,   // Cédula o DNI
    val status: String,     // ID del CustomStatus
    val values: List<FieldValue>, // Aquí se guardan los datos personalizados (RAM, Gas, etc.)
    val photos: List<String> = emptyList(),
    val technicalNotes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class FieldValue(
    val fieldId: String, // Referencia al CustomField del DeviceTemplate
    val value: String    // Todo se guarda como String y se parsea según el FieldType
)
