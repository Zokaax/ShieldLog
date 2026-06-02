package com.app.shieldlog.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.Business
import com.app.shieldlog.domain.model.CustomRole
import com.app.shieldlog.domain.model.Member
import com.app.shieldlog.domain.model.RolePermissions
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class CreateBusinessState(
    val businessName: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class CreateBusinessViewModel(
    private val repository: DeviceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(CreateBusinessState())
    val state: StateFlow<CreateBusinessState> = _state.asStateFlow()

    fun onNameChange(name: String) {
        _state.update { it.copy(businessName = name, error = null) }
    }

    fun createBusiness() {
        val name = _state.value.businessName.trim()
        if (name.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val businessId = UUID.randomUUID().toString()
                val inviteCode = generateInviteCode()
                val founderRoleId = UUID.randomUUID().toString()
                val userId = sessionManager.localUserId

                val business = Business(
                    id = businessId,
                    name = name,
                    inviteCode = inviteCode,
                    ownerId = userId,
                    category = null
                )
                repository.saveBusiness(business)

                val founderRole = CustomRole(
                    id = founderRoleId,
                    businessId = businessId,
                    name = "Fundador",
                    permissions = RolePermissions(
                        canEditTemplates = true,
                        canManageStatuses = true,
                        canDeleteDevices = true,
                        canManageMembers = true,
                        canViewDashboard = true,
                        canEditAllDevices = true
                    ),
                    isFounder = true
                )
                repository.saveRole(founderRole)

                val member = Member(
                    id = UUID.randomUUID().toString(),
                    businessId = businessId,
                    userId = userId,
                    userName = sessionManager.localUserName,
                    userEmail = sessionManager.localUserEmail,
                    roleId = founderRoleId
                )
                repository.addMember(member)

                sessionManager.setActiveBusiness(businessId, name)
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Error al crear empresa") }
            }
        }
    }

    private fun generateInviteCode(): String {
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        return (1..8).map { chars.random() }.joinToString("")
    }
}
