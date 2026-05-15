package com.app.shieldlog.ui.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class StatusManagementState(
    val statuses: List<CustomStatus> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
)

class StatusManagementViewModel(
    private val repository: DeviceRepository,
    private val businessId: String
) : ViewModel() {

    private val _state = MutableStateFlow(StatusManagementState())
    val state: StateFlow<StatusManagementState> = _state.asStateFlow()

    init {
        loadStatuses()
    }

    private fun loadStatuses() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            repository.getStatuses(businessId).collect { statuses ->
                _state.update { it.copy(statuses = statuses, isLoading = false) }
            }
        }
    }

    fun saveStatus(
        id: String? = null,
        name: String,
        iconName: String,
        colorHex: String,
        description: String
    ) {
        viewModelScope.launch {
            val status = CustomStatus(
                id = id ?: UUID.randomUUID().toString(),
                businessId = businessId,
                name = name,
                iconName = iconName,
                colorHex = colorHex,
                description = description,
                order = if (id == null) state.value.statuses.size else state.value.statuses.find { it.id == id }?.order ?: 0
            )
            repository.saveStatus(status)
        }
    }

    fun deleteStatus(status: CustomStatus) {
        viewModelScope.launch {
            repository.deleteStatus(status)
        }
    }

    fun updateOrder(orderedList: List<CustomStatus>) {
        viewModelScope.launch {
            orderedList.forEachIndexed { index, status ->
                repository.saveStatus(status.copy(order = index))
            }
        }
    }
}
