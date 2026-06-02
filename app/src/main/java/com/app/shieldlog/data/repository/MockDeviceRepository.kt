package com.app.shieldlog.data.repository

import com.app.shieldlog.domain.model.*
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.UUID

class MockDeviceRepository : DeviceRepository {

    private val laptopTemplateId = "laptop_id"
    private val phoneTemplateId = "phone_id"

    private val templates = listOf(
        DeviceTemplate(
            id = laptopTemplateId,
            name = "Laptop",
            businessId = "default_business",
            fields = listOf(
                CustomField("l1", "Procesador", FieldType.TEXT, isRequired = true),
                CustomField("l2", "RAM (GB)", FieldType.NUMBER, isRequired = true),
                CustomField("l3", "Cargador Incluido", FieldType.BOOLEAN)
            )
        ),
        DeviceTemplate(
            id = phoneTemplateId,
            name = "Smartphone",
            businessId = "default_business",
            fields = listOf(
                CustomField("p1", "IMEI", FieldType.TEXT, isRequired = true, isLockedAfterSave = true),
                CustomField("p2", "Capacidad Batería %", FieldType.NUMBER)
            )
        )
    )

    private val devices = listOf(
        Device(
            id = "d1",
            templateId = laptopTemplateId,
            businessId = "default_business",
            clientName = "Juan Perez",
            clientId = "12345678",
            status = "received_id",
            values = listOf(
                FieldValue("l1", "Intel i7"),
                FieldValue("l2", "16")
            )
        ),
        Device(
            id = "d2",
            templateId = phoneTemplateId,
            businessId = "default_business",
            clientName = "Maria Garcia",
            clientId = "87654321",
            status = "in_progress_id",
            values = listOf(
                FieldValue("p1", "359876543210"),
                FieldValue("p2", "85")
            )
        )
    )

    override fun getDevices(businessId: String): Flow<List<Device>> = flowOf(devices)
    override suspend fun getDeviceById(id: String): Device? = devices.find { it.id == id }
    override suspend fun saveDevice(device: Device) {}
    override suspend fun updateDeviceStatus(id: String, statusId: String) {}
    override suspend fun updateDeviceNotes(id: String, notes: String) {}
    override suspend fun deleteDevice(id: String) {}
    override fun getTemplates(businessId: String): Flow<List<DeviceTemplate>> = flowOf(templates)
    override suspend fun getTemplateById(id: String): DeviceTemplate? = templates.find { it.id == id }
    override suspend fun insertTemplate(template: DeviceTemplate) {}
    override suspend fun deleteTemplate(id: String) {}
    override fun getStatuses(businessId: String): Flow<List<CustomStatus>> = flowOf(emptyList())
    override suspend fun saveStatus(status: CustomStatus) {}
    override suspend fun deleteStatus(status: CustomStatus) {}
    override suspend fun saveBusiness(business: Business) {}
    override suspend fun getBusinessById(id: String): Business? = null
    override suspend fun getBusinessByInviteCode(code: String): Business? = null
    override fun getAllBusinesses(): Flow<List<Business>> = flowOf(emptyList())
    override fun getRoles(businessId: String): Flow<List<CustomRole>> = flowOf(emptyList())
    override suspend fun getRoleById(id: String): CustomRole? = null
    override suspend fun saveRole(role: CustomRole) {}
    override suspend fun getFounderRole(businessId: String): CustomRole? = null
    override suspend fun deleteRole(role: CustomRole) {}
    override fun getMembers(businessId: String): Flow<List<Member>> = flowOf(emptyList())
    override suspend fun addMember(member: Member) {}
    override suspend fun removeMember(member: Member) {}
    override suspend fun getMemberByUser(userId: String, businessId: String): Member? = null
}
