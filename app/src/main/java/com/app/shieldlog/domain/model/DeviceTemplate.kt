package com.app.shieldlog.domain.model

data class DeviceTemplate(
    val id: String,
    val name: String, // Ej: "Laptop", "Celular", "Tarjeta Gráfica"
    val businessId: String,
    val fields: List<CustomField> = emptyList(),
    val order: Int = 0
)

data class CustomField(
    val id: String,
    val label: String, // Ej: "Número de Serie", "Memoria RAM"
    val type: FieldType,
    val isRequired: Boolean = false,
    val isLockedAfterSave: Boolean = false, // El sistema de "candados" que mencionaste
    val isDescriptor: Boolean = false, // Nuevo: Campo que aparece en la lista principal
    val isSearchable: Boolean = false, // Nuevo: Campo que se incluye en el buscador
    val options: List<String> = emptyList() // Para el tipo LIST
)

enum class FieldType {
    TEXT,
    NUMBER,
    BOOLEAN,
    DATE,
    LIST
}
