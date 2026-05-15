package com.app.shieldlog.ui.business

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.shieldlog.domain.model.CustomStatus

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StatusManagementScreen(
    viewModel: StatusManagementViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var showAddEditDialog by remember { mutableStateOf<CustomStatus?>(null) }
    var isCreating by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estados de Recepción") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { isCreating = true }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Estado")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Flujo de Trabajo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (state.statuses.isEmpty() && !state.isLoading) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        "No hay estados definidos.\nAgrega uno para comenzar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.statuses) { status ->
                        StatusItem(
                            status = status,
                            onClick = { showAddEditDialog = status }
                        )
                    }
                }
            }
        }

        if (isCreating) {
            AddEditStatusDialog(
                onDismiss = { isCreating = false },
                onSave = { name, icon, color, desc ->
                    viewModel.saveStatus(name = name, iconName = icon, colorHex = color, description = desc)
                    isCreating = false
                }
            )
        }

        showAddEditDialog?.let { status ->
            AddEditStatusDialog(
                status = status,
                onDismiss = { showAddEditDialog = null },
                onSave = { name, icon, color, desc ->
                    viewModel.saveStatus(id = status.id, name = name, iconName = icon, colorHex = color, description = desc)
                    showAddEditDialog = null
                },
                onDelete = {
                    viewModel.deleteStatus(status)
                    showAddEditDialog = null
                }
            )
        }
    }
}

@Composable
fun StatusItem(status: CustomStatus, onClick: () -> Unit) {
    val color = Color(android.graphics.Color.parseColor(status.colorHex))
    val icon = getIconFromName(status.iconName)

    Surface(
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column {
                Text(
                    text = status.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = status.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Icon(
                Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStatusDialog(
    status: CustomStatus? = null,
    onDismiss: () -> Unit,
    onSave: (name: String, icon: String, color: String, desc: String) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(status?.name ?: "") }
    var description by remember { mutableStateOf(status?.description ?: "") }
    var selectedIcon by remember { mutableStateOf(status?.iconName ?: "Inbox") }
    var selectedColor by remember { mutableStateOf(status?.colorHex ?: "#607D8B") }

    val icons = listOf(
        "Inbox" to Icons.Default.Inbox,
        "Build" to Icons.Default.Build,
        "Check" to Icons.Default.CheckCircle,
        "Cancel" to Icons.Default.Cancel,
        "LocalShipping" to Icons.Default.LocalShipping,
        "Warning" to Icons.Default.Warning,
        "History" to Icons.Default.History,
        "Engineering" to Icons.Default.Engineering,
        "Verified" to Icons.Default.Verified,
        "Pause" to Icons.Default.PauseCircle
    )

    val colors = listOf(
        "#607D8B", // Blue Grey
        "#2196F3", // Blue
        "#4CAF50", // Green
        "#FFC107", // Amber
        "#F44336", // Red
        "#9C27B0", // Purple
        "#00BCD4", // Cyan
        "#E91E63", // Pink
        "#FF9800", // Orange
        "#795548"  // Brown
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (status == null) "Nuevo Estado" else "Editar Estado") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del Estado") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Texto de muestra (Ej: 'En revisión')") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Icono", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    icons.chunked(5).forEach { rowIcons ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowIcons.forEach { (iconName, iconVector) ->
                                FilterChip(
                                    selected = selectedIcon == iconName,
                                    onClick = { selectedIcon = iconName },
                                    label = { Icon(iconVector, contentDescription = null) }
                                )
                            }
                        }
                    }
                }

                Text("Color", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    colors.forEach { colorHex ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(android.graphics.Color.parseColor(colorHex)), CircleShape)
                                .clickable { selectedColor = colorHex }
                                .padding(4.dp)
                        ) {
                            if (selectedColor == colorHex) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedIcon, selectedColor, description) },
                enabled = name.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            Row {
                if (status != null && onDelete != null) {
                    TextButton(onClick = onDelete, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                        Text("Eliminar")
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

fun getIconFromName(name: String): ImageVector {
    return when (name) {
        "Inbox" -> Icons.Default.Inbox
        "Build" -> Icons.Default.Build
        "Check" -> Icons.Default.CheckCircle
        "Cancel" -> Icons.Default.Cancel
        "LocalShipping" -> Icons.Default.LocalShipping
        "Warning" -> Icons.Default.Warning
        "History" -> Icons.Default.History
        "Engineering" -> Icons.Default.Engineering
        "Verified" -> Icons.Default.Verified
        "Pause" -> Icons.Default.PauseCircle
        else -> Icons.AutoMirrored.Filled.Help
    }
}
