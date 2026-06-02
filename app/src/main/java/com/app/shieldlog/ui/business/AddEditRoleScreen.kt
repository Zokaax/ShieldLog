package com.app.shieldlog.ui.business

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.app.shieldlog.domain.model.RolePermissions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRoleScreen(
    roleId: String,
    onBack: () -> Unit,
    viewModel: AddEditRoleViewModel
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onBack()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.isEditing) "Editar Rol" else "Nuevo Rol") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.name,
                onValueChange = { viewModel.onNameChange(it) },
                label = { Text("Nombre del rol") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Permisos", style = MaterialTheme.typography.titleSmall)

            PermissionToggle(
                label = "Editar plantillas",
                checked = state.permissions.canEditTemplates,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canEditTemplates = it)) }
            )
            PermissionToggle(
                label = "Gestionar estados",
                checked = state.permissions.canManageStatuses,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canManageStatuses = it)) }
            )
            PermissionToggle(
                label = "Eliminar dispositivos",
                checked = state.permissions.canDeleteDevices,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canDeleteDevices = it)) }
            )
            PermissionToggle(
                label = "Gestionar miembros",
                checked = state.permissions.canManageMembers,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canManageMembers = it)) }
            )
            PermissionToggle(
                label = "Ver dashboard",
                checked = state.permissions.canViewDashboard,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canViewDashboard = it)) }
            )
            PermissionToggle(
                label = "Editar cualquier dispositivo",
                checked = state.permissions.canEditAllDevices,
                onCheckedChange = { viewModel.onPermissionChange(state.permissions.copy(canEditAllDevices = it)) }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { viewModel.saveRole() },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.name.isNotBlank()
            ) {
                Text(if (state.isEditing) "Guardar Cambios" else "Crear Rol")
            }
        }
    }
}

@Composable
fun PermissionToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
