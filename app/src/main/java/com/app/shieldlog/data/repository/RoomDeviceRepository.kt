package com.app.shieldlog.data.repository

import com.app.shieldlog.data.local.dao.DeviceDao
import com.app.shieldlog.data.local.dao.StatusDao
import com.app.shieldlog.data.local.dao.TemplateDao
import com.app.shieldlog.data.mapper.toDomain
import com.app.shieldlog.data.mapper.toEntity
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDeviceRepository(
    private val deviceDao: DeviceDao,
    private val templateDao: TemplateDao,
    private val statusDao: StatusDao
) : DeviceRepository {

    override fun getDevices(businessId: String): Flow<List<Device>> {
        return deviceDao.getDevicesByBusiness(businessId).map { entities ->
            entities.map { entity ->
                val values = deviceDao.getFieldValuesForDevice(entity.id).map { it.toDomain() }
                Device(
                    id = entity.id,
                    templateId = entity.templateId,
                    businessId = entity.businessId,
                    clientName = entity.clientName,
                    clientId = entity.clientId,
                    status = entity.status,
                    values = values,
                    photos = entity.photos,
                    createdAt = entity.createdAt,
                    updatedAt = entity.updatedAt
                )
            }
        }
    }

    override suspend fun getDeviceById(id: String): Device? {
        return deviceDao.getDeviceWithValues(id)?.toDomain()
    }

    override suspend fun saveDevice(device: Device) {
        deviceDao.insertDevice(device.toEntity())
        deviceDao.insertFieldValues(device.values.map { it.toEntity(device.id) })
    }

    override suspend fun updateDeviceStatus(id: String, statusId: String) {
        val device = deviceDao.getDeviceById(id)
        if (device != null) {
            deviceDao.insertDevice(device.copy(status = statusId, updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun deleteDevice(id: String) {
        val device = deviceDao.getDeviceById(id)
        if (device != null) {
            deviceDao.deleteDevice(device)
        }
    }

    override fun getTemplates(businessId: String): Flow<List<DeviceTemplate>> {
        return templateDao.getTemplatesWithFields(businessId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTemplateById(id: String): DeviceTemplate? {
        return templateDao.getTemplateWithFields(id)?.toDomain()
    }

    override suspend fun insertTemplate(template: DeviceTemplate) {
        templateDao.insertTemplate(template.toEntity())
        templateDao.insertCustomFields(template.fields.mapIndexed { index, field -> 
            field.toEntity(template.id, index) 
        })
    }

    override fun getStatuses(businessId: String): Flow<List<CustomStatus>> {
        return statusDao.getStatusesForBusiness(businessId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveStatus(status: CustomStatus) {
        statusDao.insertStatus(status.toEntity())
    }

    override suspend fun deleteStatus(status: CustomStatus) {
        statusDao.deleteStatus(status.toEntity())
    }
}
