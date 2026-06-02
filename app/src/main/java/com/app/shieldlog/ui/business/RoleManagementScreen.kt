package com.app.shieldlog.ui.business

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleManagementScreen(
    onBack: () -> Unit,
    onAddRole: () -> Unit,
    onEditRole: (String) -> Unit,
    viewModel: RoleManagementViewModel
) {
    val state by viewModel.state.collectAsState()
    val canManage = state.currentMember?.let { member ->
        state.roles.find { it.id == member.roleId }?.permissions?.canManageMembers ?: false
    } ?: false

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Roles del Equipo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (canManage) {
                        IconButton(onClick = onAddRole) {
                            Icon(Icons.Default.Add, contentDescription = "Nuevo rol")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.roles) { role ->
                    RoleCard(
                        name = role.name,
                        isFounder = role.isFounder,
                        permissions = role.permissions,
                        isDeletable = !role.isFounder && canManage,
                        onEdit = { onEditRole(role.id) },
                        onDelete = { viewModel.deleteRole(role) }
                    )
                }
            }
        }
    }
}

@Composable
fun RoleCard(
    name: String,
    isFounder: Boolean,
    permissions: com.app.shieldlog.domain.model.RolePermissions,
    isDeletable: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isFounder) Icons.Default.Star else Icons.Default.Badge,
                    contentDescription = null,
                    tint = if (isFounder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (isDeletable) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = listOfNotNull(
                    if (permissions.canEditTemplates) "Plantillas" else null,
                    if (permissions.canManageStatuses) "Estados" else null,
                    if (permissions.canManageMembers) "Miembros" else null,
                    if (permissions.canDeleteDevices) "Eliminar equipos" else null,
                    if (permissions.canEditAllDevices) "Editar cualquier equipo" else null,
                    if (permissions.canViewDashboard) "Dashboard" else null
                ).joinToString(", ").ifEmpty { "Sin permisos" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
