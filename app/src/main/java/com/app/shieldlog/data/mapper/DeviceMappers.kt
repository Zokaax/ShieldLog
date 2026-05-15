package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.dao.DeviceWithValues
import com.app.shieldlog.data.local.entity.DeviceEntity
import com.app.shieldlog.data.local.entity.FieldValueEntity
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.FieldValue

fun DeviceWithValues.toDomain(): Device {
    return Device(
        id = device.id,
        templateId = device.templateId,
        businessId = device.businessId,
        clientName = device.clientName,
        clientId = device.clientId,
        status = device.status,
        values = values.map { it.toDomain() },
        photos = device.photos,
        createdAt = device.createdAt,
        updatedAt = device.updatedAt
    )
}

fun FieldValueEntity.toDomain(): FieldValue {
    return FieldValue(
        fieldId = fieldId,
        value = value
    )
}

fun Device.toEntity(): DeviceEntity {
    return DeviceEntity(
        id = id,
        templateId = templateId,
        businessId = businessId,
        clientName = clientName,
        clientId = clientId,
        status = status,
        photos = photos,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun FieldValue.toEntity(deviceId: String): FieldValueEntity {
    return FieldValueEntity(
        deviceId = deviceId,
        fieldId = fieldId,
        value = value
    )
}
