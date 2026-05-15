package com.app.shieldlog.ui.templates

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.shieldlog.domain.model.FieldType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTemplateScreen(
    viewModel: AddEditTemplateViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onBack()
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text(if (state.name.isEmpty()) "Nueva Plantilla" else state.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.addField() }) {
                        Icon(Icons.Default.Add, contentDescription = "Añadir Campo")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Nombre de la Plantilla (ej: Laptop)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text("Campos Personalizados", style = MaterialTheme.typography.titleMedium)
            }

            itemsIndexed(state.fields) { index, field ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Orden: ${index + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                IconButton(
                                    onClick = { viewModel.moveFieldUp(index) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.ArrowUpward, contentDescription = "Subir", modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = { viewModel.moveFieldDown(index) },
                                    enabled = index < state.fields.size - 1,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Default.ArrowDownward, contentDescription = "Bajar", modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = field.label,
                                onValueChange = { viewModel.onFieldLabelChange(field.id, it) },
                                label = { Text("Nombre del campo") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            IconButton(onClick = { viewModel.removeField(field.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Tipo:", 
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            FilterChip(
                                selected = field.type == FieldType.TEXT,
                                onClick = { viewModel.onFieldTypeChange(field.id, FieldType.TEXT) },
                                label = { Text("Texto", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = field.type == FieldType.NUMBER,
                                onClick = { viewModel.onFieldTypeChange(field.id, FieldType.NUMBER) },
                                label = { Text("Num", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = field.type == FieldType.BOOLEAN,
                                onClick = { viewModel.onFieldTypeChange(field.id, FieldType.BOOLEAN) },
                                label = { Text("Si/No", style = MaterialTheme.typography.labelSmall) }
                            )
                            FilterChip(
                                selected = field.type == FieldType.LIST,
                                onClick = { viewModel.onFieldTypeChange(field.id, FieldType.LIST) },
                                label = { Text("Lista", style = MaterialTheme.typography.labelSmall) }
                            )
                        }

                        if (field.type == FieldType.LIST) {
                            var newOption by remember { mutableStateOf("") }
                            Column(modifier = Modifier.padding(top = 8.dp)) {
                                Text("Opciones de la lista:", style = MaterialTheme.typography.labelSmall)
                                field.options.forEach { option ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(start = 8.dp)
                                    ) {
                                        Text("• $option", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                        IconButton(
                                            onClick = { viewModel.removeFieldOption(field.id, option) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(top = 4.dp)
                                ) {
                                    OutlinedTextField(
                                        value = newOption,
                                        onValueChange = { newOption = it },
                                        label = { Text("Nueva opción", style = MaterialTheme.typography.bodySmall) },
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1
                                    )
                                    IconButton(onClick = { 
                                        if (newOption.isNotBlank()) {
                                            viewModel.addFieldOption(field.id, newOption)
                                            newOption = ""
                                        }
                                    }) {
                                        Icon(Icons.Default.AddCircle, contentDescription = null)
                                    }
                                }
                            }
                        }
                        
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            maxItemsInEachRow = 2
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = field.isRequired,
                                    onCheckedChange = { viewModel.onFieldRequiredChange(field.id, it) },
                                    modifier = Modifier.size(32.dp)
                                )
                                Text("Requerido", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = field.isLockedAfterSave,
                                    onCheckedChange = { viewModel.onFieldLockedChange(field.id, it) },
                                    modifier = Modifier.size(32.dp)
                                )
                                Text("Bloquear", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = field.isDescriptor,
                                    onCheckedChange = { viewModel.onFieldDescriptorChange(field.id, it) },
                                    modifier = Modifier.size(32.dp)
                                )
                                Text("Como Título", style = MaterialTheme.typography.labelSmall)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = field.isSearchable,
                                    onCheckedChange = { viewModel.onFieldSearchableChange(field.id, it) },
                                    modifier = Modifier.size(32.dp)
                                )
                                Text("Buscable", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.saveTemplate() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Guardar Plantilla")
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}
