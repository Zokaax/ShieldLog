package com.app.shieldlog.ui.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomRole
import com.app.shieldlog.domain.model.RolePermissions
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class RoleManagementState(
    val roles: List<CustomRole> = emptyList(),
    val isLoading: Boolean = false,
    val currentMember: com.app.shieldlog.domain.model.Member? = null
)

class RoleManagementViewModel(
    private val repository: DeviceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(RoleManagementState())
    val state: StateFlow<RoleManagementState> = _state.asStateFlow()

    init {
        loadRoles()
    }

    private fun loadRoles() {
        val businessId = sessionManager.activeBusinessId
        if (businessId.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val currentMember = repository.getMemberByUser(sessionManager.localUserId, businessId)
            _state.update { it.copy(currentMember = currentMember) }

            repository.getRoles(businessId).collect { roles ->
                _state.update { it.copy(roles = roles, isLoading = false) }
            }
        }
    }

    fun deleteRole(role: CustomRole) {
        viewModelScope.launch {
            repository.deleteRole(role)
        }
    }
}
