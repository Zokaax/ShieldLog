package com.app.shieldlog.ui.device_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeviceListViewModel(
    private val repository: DeviceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DeviceListState())
    val state: StateFlow<DeviceListState> = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            // For now, using a hardcoded businessId until we have onboarding/auth
            val businessId = "default_business"
            
            // Inicializar estados por defecto si no existen
            initDefaultStatuses(businessId)

            combine(
                repository.getDevices(businessId),
                repository.getTemplates(businessId),
                repository.getStatuses(businessId)
            ) { devices, templates, statuses ->
                _state.value.copy(
                    businessName = "ServiTec Express",
                    devices = devices,
                    templates = templates,
                    statuses = statuses,
                    isLoading = false
                )
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    private suspend fun initDefaultStatuses(businessId: String) {
        val currentStatuses = repository.getStatuses(businessId).first()
        if (currentStatuses.isEmpty()) {
            val defaults = listOf(
                CustomStatus(id = "received", businessId = businessId, name = "Recibido", iconName = "Inbox", colorHex = "#607D8B", description = "Equipo ingresado al taller", order = 0),
                CustomStatus(id = "in_progress", businessId = businessId, name = "En Reparación", iconName = "Build", colorHex = "#2196F3", description = "Técnico trabajando en el equipo", order = 1),
                CustomStatus(id = "ready", businessId = businessId, name = "Listo para Entrega", iconName = "Check", colorHex = "#4CAF50", description = "Reparación finalizada con éxito", order = 2),
                CustomStatus(id = "delivered", businessId = businessId, name = "Entregado", iconName = "LocalShipping", colorHex = "#9C27B0", description = "Equipo retirado por el cliente", order = 3),
                CustomStatus(id = "canceled", businessId = businessId, name = "Cancelado", iconName = "Cancel", colorHex = "#F44336", description = "Reparación rechazada o no posible", order = 4)
            )
            defaults.forEach { repository.saveStatus(it) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update { it.copy(searchQuery = query) }
    }

    fun onYearChange(year: Int?) {
        _state.update { it.copy(selectedYear = year) }
    }
}
