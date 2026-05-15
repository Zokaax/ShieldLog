package com.app.shieldlog.ui.device_detail

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.PdfGenerator
import com.app.shieldlog.domain.model.CustomStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeviceDetailViewModel(
    private val repository: DeviceRepository,
    private val deviceId: String
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceDetailState())
    val state: StateFlow<DeviceDetailState> = _state.asStateFlow()

    init {
        loadDeviceDetail()
    }

    fun loadDeviceDetail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val device = repository.getDeviceById(deviceId)
            if (device != null) {
                val template = repository.getTemplateById(device.templateId)
                
                repository.getStatuses(device.businessId).collect { statuses ->
                    _state.update { 
                        it.copy(
                            device = device,
                            template = template,
                            statuses = statuses,
                            isLoading = false
                        )
                    }
                }
            } else {
                _state.update { 
                    it.copy(
                        isLoading = false,
                        error = "Dispositivo no encontrado"
                    )
                }
            }
        }
    }

    fun sharePdf(context: Context) {
        val device = _state.value.device ?: return
        val template = _state.value.template
        val status = _state.value.statuses.find { it.id == device.status }
        
        val pdfFile = PdfGenerator.generateReceptionReport(context, device, template, status)
        pdfFile?.let { file ->
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Compartir Reporte"))
        }
    }

    fun editDevice() {
        // This is handled by navigation in the UI layer
    }

    fun updateStatus(statusId: String) {
        viewModelScope.launch {
            val currentDevice = _state.value.device ?: return@launch
            repository.updateDeviceStatus(currentDevice.id, statusId)
            val updatedDevice = currentDevice.copy(
                status = statusId,
                updatedAt = System.currentTimeMillis()
            )
            _state.update { it.copy(device = updatedDevice) }
        }
    }

    fun updateTechnicalNotes(notes: String) {
        viewModelScope.launch {
            val currentDevice = _state.value.device ?: return@launch
            val updatedDevice = currentDevice.copy(
                technicalNotes = notes,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveDevice(updatedDevice)
            _state.update { it.copy(device = updatedDevice) }
        }
    }

    fun updateCreationDate(newDate: Long) {
        viewModelScope.launch {
            val currentDevice = _state.value.device ?: return@launch
            val updatedDevice = currentDevice.copy(
                createdAt = newDate,
                updatedAt = System.currentTimeMillis()
            )
            repository.saveDevice(updatedDevice)
            _state.update { it.copy(device = updatedDevice) }
        }
    }
}
