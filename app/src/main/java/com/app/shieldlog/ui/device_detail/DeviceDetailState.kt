package com.app.shieldlog.ui.device_detail

import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate

data class DeviceDetailState(
    val device: Device? = null,
    val template: DeviceTemplate? = null,
    val statuses: List<CustomStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
