package com.app.shieldlog.ui.device_list

import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate

data class DeviceListState(
    val businessName: String = "ShieldLog",
    val devices: List<Device> = emptyList(),
    val templates: List<DeviceTemplate> = emptyList(),
    val statuses: List<CustomStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedYear: Int? = null
)
