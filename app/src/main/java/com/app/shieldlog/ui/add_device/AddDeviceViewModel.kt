package com.app.shieldlog.ui.add_device

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.*
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class AddDeviceState(
    val templates: List<DeviceTemplate> = emptyList(),
    val selectedTemplate: DeviceTemplate? = null,
    val clientName: String = "",
    val clientId: String = "",
    val phone: String = "",
    val fieldValues: Map<String, String> = emptyMap(),
    val photos: List<String> = emptyList(), // Store URIs or paths
    val createdAt: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val isEdit: Boolean = false,
    val validationError: String? = null
)

class AddDeviceViewModel(
    private val repository: DeviceRepository,
    private val deviceId: String? = null
) : ViewModel() {

    private val _state = MutableStateFlow(AddDeviceState())
    val state: StateFlow<AddDeviceState> = _state.asStateFlow()

    init {
        loadTemplates()
        if (deviceId != null && deviceId != "{deviceId}") {
            loadDevice(deviceId)
        }
    }

    private fun loadDevice(id: String) {
        viewModelScope.launch {
            val device = repository.getDeviceById(id)
            if (device != null) {
                val template = repository.getTemplateById(device.templateId)
                val phone = device.values.find { it.fieldId == "client_phone" }?.value ?: ""
                val otherValues = device.values.filter { it.fieldId != "client_phone" }
                    .associate { it.fieldId to it.value }

                _state.update { it.copy(
                    selectedTemplate = template,
                    clientName = device.clientName,
                    clientId = device.clientId,
                    phone = phone,
                    fieldValues = otherValues,
                    photos = device.photos,
                    createdAt = device.createdAt,
                    isEdit = true
                ) }
            }
        }
    }

    private fun loadTemplates() {
        viewModelScope.launch {
            // Using default_business for now
            repository.getTemplates("default_business").collect { templates ->
                _state.update { it.copy(templates = templates) }
            }
        }
    }

    fun onTemplateSelected(template: DeviceTemplate) {
        viewModelScope.launch {
            val fullTemplate = repository.getTemplateById(template.id)
            _state.update { it.copy(selectedTemplate = fullTemplate) }
        }
    }

    fun onClientNameChange(name: String) {
        _state.update { it.copy(clientName = name.replaceFirstChar { char -> char.uppercase() }) }
    }

    fun onClientIdChange(id: String) {
        _state.update { it.copy(clientId = id.uppercase()) }
    }

    fun onPhoneChange(phone: String) {
        _state.update { it.copy(phone = phone) }
    }

    fun onDateChange(date: Long) {
        _state.update { it.copy(createdAt = date) }
    }

    fun onFieldValueChange(fieldId: String, value: String) {
        val newValues = _state.value.fieldValues.toMutableMap()
        newValues[fieldId] = if (value.isNotEmpty()) value.replaceFirstChar { it.uppercase() } else value
        _state.update { it.copy(fieldValues = newValues) }
    }

    fun addPhoto(uri: String) {
        val newPhotos = _state.value.photos + uri
        _state.update { it.copy(photos = newPhotos) }
    }

    fun removePhoto(uri: String) {
        val newPhotos = _state.value.photos.filter { it != uri }
        _state.update { it.copy(photos = newPhotos) }
    }

    fun saveDevice() {
        val currentState = _state.value
        val template = currentState.selectedTemplate ?: return
        
        // Validación: Solo el nombre del cliente es estrictamente obligatorio
        if (currentState.clientName.isBlank()) {
            _state.update { it.copy(validationError = "Por favor, ingresa el nombre del cliente") }
            return
        }

        val missingFields = template.fields
            .filter { it.isRequired && (currentState.fieldValues[it.id]?.isBlank() ?: true) }
        
        if (missingFields.isNotEmpty()) {
            _state.update { it.copy(validationError = "Faltan campos obligatorios: ${missingFields.joinToString { it.label }}") }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, validationError = null) }
            
            val statuses = repository.getStatuses("default_business").first()
            val initialStatusId = statuses.minByOrNull { it.order }?.id ?: ""

            val device = Device(
                id = if (deviceId != null && deviceId != "{deviceId}") deviceId else UUID.randomUUID().toString(),
                templateId = template.id,
                businessId = "default_business",
                clientName = currentState.clientName,
                clientId = currentState.clientId,
                status = initialStatusId,
                values = currentState.fieldValues.map { FieldValue(it.key, it.value) } + 
                        listOf(FieldValue("client_phone", currentState.phone)),
                photos = currentState.photos,
                createdAt = currentState.createdAt,
                updatedAt = System.currentTimeMillis()
            )
            
            repository.saveDevice(device)
            _state.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun deleteDevice() {
        val id = if (deviceId != null && deviceId != "{deviceId}") deviceId else return
        viewModelScope.launch {
            repository.deleteDevice(id)
            _state.update { it.copy(isDeleted = true, isSaved = true) }
        }
    }
}
