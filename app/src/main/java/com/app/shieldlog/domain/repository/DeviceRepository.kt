package com.app.shieldlog.domain.repository

import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    // Equipos
    fun getDevices(businessId: String): Flow<List<Device>>
    suspend fun getDeviceById(id: String): Device?
    suspend fun saveDevice(device: Device)
    suspend fun updateDeviceStatus(id: String, statusId: String)
    suspend fun deleteDevice(id: String)
    
    // Plantillas (Lo que hace la app flexible)
    fun getTemplates(businessId: String): Flow<List<DeviceTemplate>>
    suspend fun getTemplateById(id: String): DeviceTemplate?
    suspend fun insertTemplate(template: DeviceTemplate)

    // Estados Personalizados
    fun getStatuses(businessId: String): Flow<List<CustomStatus>>
    suspend fun saveStatus(status: CustomStatus)
    suspend fun deleteStatus(status: CustomStatus)
}
