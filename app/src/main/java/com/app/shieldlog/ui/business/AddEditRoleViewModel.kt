package com.app.shieldlog.ui.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomRole
import com.app.shieldlog.domain.model.RolePermissions
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AddEditRoleState(
    val roleId: String = UUID.randomUUID().toString(),
    val name: String = "",
    val permissions: RolePermissions = RolePermissions(),
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)

class AddEditRoleViewModel(
    private val repository: DeviceRepository,
    private val sessionManager: SessionManager,
    private val roleId: String?
) : ViewModel() {

    private val _state = MutableStateFlow(AddEditRoleState())
    val state: StateFlow<AddEditRoleState> = _state.asStateFlow()

    init {
        if (roleId != null && roleId != "new") {
            loadRole(roleId)
        }
    }

    private fun loadRole(id: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val role = repository.getRoleById(id)
            if (role != null) {
                _state.update {
                    it.copy(
                        roleId = role.id,
                        name = role.name,
                        permissions = role.permissions,
                        isEditing = true,
                        isLoading = false
                    )
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _state.update { it.copy(name = name) }
    }

    fun onPermissionChange(permissions: RolePermissions) {
        _state.update { it.copy(permissions = permissions) }
    }

    fun saveRole() {
        viewModelScope.launch {
            val role = CustomRole(
                id = _state.value.roleId,
                businessId = sessionManager.activeBusinessId,
                name = _state.value.name,
                permissions = _state.value.permissions
            )
            repository.saveRole(role)
            _state.update { it.copy(isSaved = true) }
        }
    }
}
