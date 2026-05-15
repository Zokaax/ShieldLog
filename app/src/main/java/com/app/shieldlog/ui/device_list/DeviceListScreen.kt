package com.app.shieldlog.ui.device_list

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.Device
import com.app.shieldlog.domain.model.DeviceTemplate
import com.app.shieldlog.ui.business.getIconFromName
import com.app.shieldlog.ui.device_detail.getStatusColor
import com.app.shieldlog.ui.device_detail.getStatusLabel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DeviceListScreen(
    viewModel: DeviceListViewModel,
    onDeviceClick: (String) -> Unit,
    showRecentsOnly: Boolean = false
) {
    val state by viewModel.state.collectAsState()

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        val filteredDevices = remember(state.devices, state.searchQuery, state.selectedYear, showRecentsOnly) {
            var list = state.devices

            // Filtro de búsqueda
            if (state.searchQuery.isNotBlank()) {
                list = list.filter { device ->
                    val template = state.templates.find { it.id == device.templateId }
                    val templateName = template?.name ?: ""
                    
                    val searchableFieldIds = template?.fields?.filter { it.isSearchable }?.map { it.id } ?: emptyList()
                    val customFieldsMatch = device.values.any { fieldValue ->
                        fieldValue.fieldId in searchableFieldIds && 
                        fieldValue.value.contains(state.searchQuery, ignoreCase = true)
                    }

                    device.clientName.contains(state.searchQuery, ignoreCase = true) ||
                    templateName.contains(state.searchQuery, ignoreCase = true) ||
                    getStatusLabel(device.status, state.statuses).contains(state.searchQuery, ignoreCase = true) ||
                    customFieldsMatch
                }
            }

            if (showRecentsOnly) {
                list.sortedByDescending { it.updatedAt }.take(10)
            } else {
                // Filtro por año
                val calendar = Calendar.getInstance()
                if (state.selectedYear != null) {
                    list = list.filter {
                        calendar.timeInMillis = it.createdAt
                        calendar.get(Calendar.YEAR) == state.selectedYear
                    }
                } else {
                    // Por defecto, año actual si no hay filtro
                    val currentYear = calendar.get(Calendar.YEAR)
                    list = list.filter {
                        calendar.timeInMillis = it.createdAt
                        calendar.get(Calendar.YEAR) == currentYear
                    }
                }
                list.sortedByDescending { it.createdAt }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            val availableYears = remember(state.devices) {
                state.devices.map {
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = it.createdAt
                    cal.get(Calendar.YEAR)
                }.distinct().sortedDescending()
            }

            if (!showRecentsOnly) {
                ListFilters(
                    searchQuery = state.searchQuery,
                    onSearchChange = viewModel::onSearchQueryChange,
                    selectedYear = state.selectedYear,
                    onYearChange = viewModel::onYearChange,
                    availableYears = availableYears
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!showRecentsOnly) {
                    val groupedDevices = filteredDevices.groupBy {
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = it.createdAt
                        cal.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale("es", "ES"))?.uppercase() ?: ""
                    }

                    groupedDevices.forEach { (month, devices) ->
                        item {
                            Column {
                                Text(
                                    text = month,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                        items(devices) { device ->
                            val template = state.templates.find { it.id == device.templateId }
                            DeviceItem(
                                device = device,
                                template = template,
                                statuses = state.statuses,
                                onClick = { onDeviceClick(device.id) }
                            )
                        }
                    }
                } else {
                    items(filteredDevices) { device ->
                        val template = state.templates.find { it.id == device.templateId }
                        DeviceItem(
                            device = device,
                            template = template,
                            statuses = state.statuses,
                            onClick = { onDeviceClick(device.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ListFilters(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedYear: Int?,
    onYearChange: (Int?) -> Unit,
    availableYears: List<Int>
) {
    if (availableYears.size > 1 || (availableYears.size == 1 && availableYears.first() != Calendar.getInstance().get(Calendar.YEAR))) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                placeholder = { Text("Buscar...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    { IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Close, null) } }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            var expanded by remember { mutableStateOf(false) }
            Box {
                val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                val displayText = selectedYear?.toString() ?: currentYear.toString()
                
                OutlinedButton(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Text(displayText)
                    Icon(Icons.Default.ArrowDropDown, null)
                }
                
                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    availableYears.forEach { year ->
                        DropdownMenuItem(
                            text = { Text(year.toString()) },
                            onClick = {
                                onYearChange(year)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    } else {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Buscar...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = if (searchQuery.isNotEmpty()) {
                { IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Close, null) } }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )
    }
}

@Composable
fun DeviceItem(device: Device, template: DeviceTemplate?, statuses: List<CustomStatus>, onClick: () -> Unit) {
    val statusColor = getStatusColor(device.status, statuses)
    val statusLabel = getStatusLabel(device.status, statuses)
    val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(device.createdAt))
    
    val descriptorField = template?.fields?.find { it.isDescriptor }
    val descriptorValue = descriptorField?.let { field ->
        device.values.find { it.fieldId == field.id }?.value
    }
    
    val displayName = if (template != null) {
        if (!descriptorValue.isNullOrBlank()) {
            "${template.name} $descriptorValue"
        } else {
            template.name
        }
    } else {
        "Sin Plantilla"
    }

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, statusColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    val statusObj = statuses.find { it.id == device.status }
                    Icon(
                        imageVector = statusObj?.let { getIconFromName(it.iconName) } ?: Icons.Default.Help,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = statusColor
                    )
                }
                Text(
                    text = statusLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = device.clientName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}
