package com.app.shieldlog.ui.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomRole
import com.app.shieldlog.domain.model.Member
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class MemberManagementState(
    val members: List<Member> = emptyList(),
    val roles: List<CustomRole> = emptyList(),
    val currentMember: Member? = null,
    val isLoading: Boolean = false,
    val showInviteDialog: Boolean = false,
    val generatedInviteCode: String = "",
    val error: String? = null
)

class MemberManagementViewModel(
    private val repository: DeviceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(MemberManagementState())
    val state: StateFlow<MemberManagementState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        val businessId = sessionManager.activeBusinessId
        if (businessId.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val currentMember = repository.getMemberByUser(sessionManager.localUserId, businessId)
            _state.update { it.copy(currentMember = currentMember) }

            combine(
                repository.getMembers(businessId),
                repository.getRoles(businessId)
            ) { members, roles ->
                _state.value.copy(
                    members = members,
                    roles = roles,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    fun showInviteDialog() {
        viewModelScope.launch {
            val business = repository.getBusinessById(sessionManager.activeBusinessId)
            _state.update {
                it.copy(
                    showInviteDialog = true,
                    generatedInviteCode = business?.inviteCode ?: ""
                )
            }
        }
    }

    fun hideInviteDialog() {
        _state.update { it.copy(showInviteDialog = false) }
    }

    fun removeMember(member: Member) {
        viewModelScope.launch {
            repository.removeMember(member)
        }
    }

    fun updateMemberRole(member: Member, newRoleId: String) {
        viewModelScope.launch {
            repository.addMember(member.copy(roleId = newRoleId))
        }
    }
}
