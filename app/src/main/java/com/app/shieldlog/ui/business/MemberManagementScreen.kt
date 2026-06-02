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
import com.app.shieldlog.domain.model.Member

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberManagementScreen(
    onBack: () -> Unit,
    onEditRole: (String) -> Unit,
    viewModel: MemberManagementViewModel
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Miembros del Equipo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.showInviteDialog() }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Invitar")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.members.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Aún no hay miembros en el equipo", style = MaterialTheme.typography.bodyLarge)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.members) { member ->
                    val role = state.roles.find { it.id == member.roleId }
                    val isCurrentUser = member.userId == state.currentMember?.userId
                    val canManage = state.currentMember?.let { current ->
                        state.roles.find { it.id == current.roleId }?.permissions?.canManageMembers ?: false
                    } ?: false

                    MemberCard(
                        member = member,
                        roleName = role?.name ?: "Sin rol",
                        isCurrentUser = isCurrentUser,
                        canRemove = canManage && !isCurrentUser,
                        onRemove = { viewModel.removeMember(member) },
                        onChangeRole = { onEditRole(member.id) }
                    )
                }
            }
        }
    }

    if (state.showInviteDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.hideInviteDialog() },
            title = { Text("Invitar Miembro") },
            text = {
                Column {
                    Text("Comparte este código con la persona que quieras invitar:")
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Text(
                            text = state.generatedInviteCode,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.hideInviteDialog() }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun MemberCard(
    member: Member,
    roleName: String,
    isCurrentUser: Boolean,
    canRemove: Boolean,
    onRemove: () -> Unit,
    onChangeRole: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.userName.ifBlank { member.userEmail },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = roleName + if (isCurrentUser) " (tú)" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (canRemove) {
                IconButton(onClick = onRemove) {
                    Icon(Icons.Default.PersonRemove, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
