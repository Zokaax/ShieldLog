package com.app.shieldlog.data.mapper

import com.app.shieldlog.data.local.dao.TemplateWithFields
import com.app.shieldlog.data.local.entity.CustomFieldEntity
import com.app.shieldlog.data.local.entity.TemplateEntity
import com.app.shieldlog.domain.model.CustomField
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.domain.model.FieldType

fun TemplateWithFields.toDomain(): DeviceTemplate {
    return DeviceTemplate(
        id = template.id,
        businessId = template.businessId,
        name = template.name,
        fields = fields.sortedBy { it.order }.map { it.toDomain() },
        order = template.order
    )
}

fun CustomFieldEntity.toDomain(): CustomField {
    return CustomField(
        id = id,
        label = label,
        type = FieldType.valueOf(fieldType),
        isRequired = isRequired,
        isLockedAfterSave = isLockedAfterSave,
        isDescriptor = isDescriptor,
        isSearchable = isSearchable,
        options = options
    )
}

fun DeviceTemplate.toEntity(): TemplateEntity {
    return TemplateEntity(
        id = id,
        businessId = businessId,
        name = name,
        order = order
    )
}

fun CustomField.toEntity(templateId: String, order: Int): CustomFieldEntity {
    return CustomFieldEntity(
        id = id,
        templateId = templateId,
        label = label,
        fieldType = type.name,
        isRequired = isRequired,
        isLockedAfterSave = isLockedAfterSave,
        isDescriptor = isDescriptor,
        isSearchable = isSearchable,
        order = order,
        options = options
    )
}
