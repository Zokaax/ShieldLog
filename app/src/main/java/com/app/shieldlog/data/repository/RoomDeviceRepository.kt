package com.app.shieldlog.data.repository

import com.app.shieldlog.data.local.dao.*
import com.app.shieldlog.data.mapper.*
import com.app.shieldlog.domain.model.*
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomDeviceRepository(
    private val deviceDao: DeviceDao,
    private val templateDao: TemplateDao,
    private val statusDao: StatusDao,
    private val businessDao: BusinessDao,
    private val roleDao: RoleDao,
    private val memberDao: MemberDao
) : DeviceRepository {

    // --- Devices ---

    override fun getDevices(businessId: String): Flow<List<Device>> {
        return deviceDao.getDevicesByBusiness(businessId).map { entities ->
            entities.map { entity ->
                val values = deviceDao.getFieldValuesForDevice(entity.id).map { it.toDomain() }
                entity.toDomain(values)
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

    override suspend fun updateDeviceNotes(id: String, notes: String) {
        val device = deviceDao.getDeviceById(id)
        if (device != null) {
            deviceDao.insertDevice(device.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    override suspend fun deleteDevice(id: String) {
        val device = deviceDao.getDeviceById(id)
        if (device != null) {
            deviceDao.deleteDevice(device)
        }
    }

    // --- Templates ---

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

    override suspend fun deleteTemplate(id: String) {
        // TODO: Check if devices use this template before deleting
    }

    // --- Statuses ---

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

    // --- Businesses ---

    override suspend fun saveBusiness(business: Business) {
        businessDao.insertBusiness(business.toEntity())
    }

    override suspend fun getBusinessById(id: String): Business? {
        return businessDao.getBusinessById(id)?.toDomain()
    }

    override suspend fun getBusinessByInviteCode(code: String): Business? {
        return businessDao.getBusinessByInviteCode(code)?.toDomain()
    }

    override fun getAllBusinesses(): Flow<List<Business>> {
        return businessDao.getAllBusinesses().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    // --- Roles ---

    override fun getRoles(businessId: String): Flow<List<CustomRole>> {
        return roleDao.getRolesForBusiness(businessId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRoleById(id: String): CustomRole? {
        return roleDao.getRoleById(id)?.toDomain()
    }

    override suspend fun saveRole(role: CustomRole) {
        roleDao.insertRole(role.toEntity())
    }

    override suspend fun getFounderRole(businessId: String): CustomRole? {
        return roleDao.getFounderRole(businessId)?.toDomain()
    }

    override suspend fun deleteRole(role: CustomRole) {
        roleDao.deleteRole(role.toEntity())
    }

    // --- Members ---

    override fun getMembers(businessId: String): Flow<List<Member>> {
        return memberDao.getMembersForBusiness(businessId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addMember(member: Member) {
        memberDao.insertMember(member.toEntity())
    }

    override suspend fun removeMember(member: Member) {
        memberDao.deleteMember(member.toEntity())
    }

    override suspend fun getMemberByUser(userId: String, businessId: String): Member? {
        return memberDao.getMemberByUser(userId, businessId)?.toDomain()
    }
}
