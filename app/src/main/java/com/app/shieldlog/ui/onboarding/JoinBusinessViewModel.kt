package com.app.shieldlog.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.Member
import com.app.shieldlog.domain.repository.DeviceRepository
import com.app.shieldlog.util.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class JoinBusinessState(
    val inviteCode: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

class JoinBusinessViewModel(
    private val repository: DeviceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(JoinBusinessState())
    val state: StateFlow<JoinBusinessState> = _state.asStateFlow()

    fun onCodeChange(code: String) {
        _state.update { it.copy(inviteCode = code.uppercase(), error = null) }
    }

    fun joinBusiness() {
        val code = _state.value.inviteCode.trim().uppercase()
        if (code.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val business = repository.getBusinessByInviteCode(code)
                if (business == null) {
                    _state.update { it.copy(isLoading = false, error = "Código de invitación inválido") }
                    return@launch
                }

                val userId = sessionManager.localUserId
                val existingMember = repository.getMemberByUser(userId, business.id)
                if (existingMember != null) {
                    _state.update { it.copy(isLoading = false, error = "Ya eres miembro de esta empresa") }
                    return@launch
                }

                val roles = repository.getRoles(business.id).let { flow ->
                    var list: List<com.app.shieldlog.domain.model.CustomRole> = emptyList()
                    flow.collect { list = it }
                    list
                }
                val defaultRole = roles.firstOrNull { !it.isFounder }

                val member = Member(
                    id = UUID.randomUUID().toString(),
                    businessId = business.id,
                    userId = userId,
                    userName = sessionManager.localUserName,
                    userEmail = sessionManager.localUserEmail,
                    roleId = defaultRole?.id ?: UUID.randomUUID().toString()
                )
                repository.addMember(member)

                sessionManager.setActiveBusiness(business.id, business.name)
                _state.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "Error al unirse") }
            }
        }
    }
}
