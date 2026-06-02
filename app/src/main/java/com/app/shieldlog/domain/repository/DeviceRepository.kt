package com.app.shieldlog.domain.repository

import com.app.shieldlog.domain.model.*
import kotlinx.coroutines.flow.Flow

interface DeviceRepository {
    // Equipos
    fun getDevices(businessId: String): Flow<List<Device>>
    suspend fun getDeviceById(id: String): Device?
    suspend fun saveDevice(device: Device)
    suspend fun updateDeviceStatus(id: String, statusId: String)
    suspend fun updateDeviceNotes(id: String, notes: String)
    suspend fun deleteDevice(id: String)

    // Plantillas
    fun getTemplates(businessId: String): Flow<List<DeviceTemplate>>
    suspend fun getTemplateById(id: String): DeviceTemplate?
    suspend fun insertTemplate(template: DeviceTemplate)
    suspend fun deleteTemplate(id: String)

    // Estados Personalizados
    fun getStatuses(businessId: String): Flow<List<CustomStatus>>
    suspend fun saveStatus(status: CustomStatus)
    suspend fun deleteStatus(status: CustomStatus)

    // Negocios
    suspend fun saveBusiness(business: Business)
    suspend fun getBusinessById(id: String): Business?
    suspend fun getBusinessByInviteCode(code: String): Business?
    fun getAllBusinesses(): Flow<List<Business>>

    // Roles
    fun getRoles(businessId: String): Flow<List<CustomRole>>
    suspend fun getRoleById(id: String): CustomRole?
    suspend fun saveRole(role: CustomRole)
    suspend fun getFounderRole(businessId: String): CustomRole?
    suspend fun deleteRole(role: CustomRole)

    // Miembros
    fun getMembers(businessId: String): Flow<List<Member>>
    suspend fun addMember(member: Member)
    suspend fun removeMember(member: Member)
    suspend fun getMemberByUser(userId: String, businessId: String): Member?
}
