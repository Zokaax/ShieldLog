package com.app.shieldlog.ui.business

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.domain.repository.DeviceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardState(
    val businessName: String = "",
    val totalDevices: Int = 0,
    val devicesThisMonth: Int = 0,
    val statusDistribution: List<StatusCount> = emptyList(),
    val topTemplates: List<TemplateCount> = emptyList(),
    val isLoading: Boolean = false
)

data class StatusCount(
    val statusId: String,
    val name: String,
    val colorHex: String,
    val count: Int
)

data class TemplateCount(
    val templateName: String,
    val count: Int
)

class DashboardViewModel(
    private val repository: DeviceRepository,
    private val businessId: String
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        loadDashboard()
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val business = repository.getBusinessById(businessId)
            _state.update { it.copy(businessName = business?.name ?: "") }

            combine(
                repository.getDevices(businessId),
                repository.getStatuses(businessId),
                repository.getTemplates(businessId)
            ) { devices, statuses, templates ->
                computeDashboard(devices, statuses, templates)
            }.collect { newState ->
                _state.value = newState
            }
        }
    }

    private fun computeDashboard(
        devices: List<Device>,
        statuses: List<CustomStatus>,
        templates: List<DeviceTemplate>
    ): DashboardState {
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        val devicesThisMonth = devices.count { device ->
            val cal = Calendar.getInstance().apply { timeInMillis = device.createdAt }
            cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
        }

        val statusDistribution = statuses.map { status ->
            StatusCount(
                statusId = status.id,
                name = status.name,
                colorHex = status.colorHex,
                count = devices.count { it.status == status.id }
            )
        }

        val templateMap = templates.associateBy { it.id }
        val topTemplates = devices.groupBy { it.templateId }
            .map { (templateId, deviceList) ->
                TemplateCount(
                    templateName = templateMap[templateId]?.name ?: "Desconocida",
                    count = deviceList.size
                )
            }
            .sortedByDescending { it.count }
            .take(5)

        return DashboardState(
            businessName = _state.value.businessName,
            totalDevices = devices.size,
            devicesThisMonth = devicesThisMonth,
            statusDistribution = statusDistribution,
            topTemplates = topTemplates,
            isLoading = false
        )
    }
}
