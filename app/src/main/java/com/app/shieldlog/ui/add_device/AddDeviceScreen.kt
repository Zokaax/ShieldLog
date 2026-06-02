package com.app.shieldlog.ui.add_device

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import com.app.shieldlog.domain.model.FieldType
import com.app.shieldlog.ui.components.ZoomableImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDeviceScreen(
    viewModel: AddDeviceViewModel,
    onBack: () -> Unit,
    onDeleted: () -> Unit = onBack
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Manejar navegación tras borrado o guardado
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            onDeleted()
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved && !state.isDeleted) {
            onBack()
        }
    }

    // Estados para la cámara y previsualización
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showPermissionModal by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var fullscreenPhotoIndex by remember { mutableStateOf<Int?>(null) }
    
    var hasUnsavedChanges by remember { mutableStateOf(false) }
    var showUnsavedChangesModal by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    val handleBack = {
        if (hasUnsavedChanges) {
            showUnsavedChangesModal = true
        } else {
            onBack()
        }
    }

    BackHandler {
        handleBack()
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            focusManager.clearFocus()
            uris.forEach { viewModel.addPhoto(it.toString()) }
            hasUnsavedChanges = true
        }
    }

    lateinit var launchCamera: () -> Unit

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            focusManager.clearFocus()
            viewModel.addPhoto(tempPhotoUri.toString())
            hasUnsavedChanges = true
            launchCamera()
        }
    }

    launchCamera = {
        val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
            val file = File(context.cacheDir, "temp_photo_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            tempPhotoUri = uri
            cameraLauncher.launch(uri)
        } else {
            showPermissionModal = true
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        }
    }

    Scaffold(
        modifier = Modifier.imePadding(),
        topBar = {
            TopAppBar(
                title = { Text("") },
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                actions = {
                    IconButton(onClick = { launchCamera() }) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Cámara")
                    }
                    IconButton(onClick = { galleryLauncher.launch("image/*") }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Galería")
                    }
                    IconButton(onClick = { viewModel.saveDevice() }) {
                        Icon(Icons.Default.Save, contentDescription = "Guardar")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Client Information Section
                Text("Información del Cliente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                var isClientNameLocked by remember(state.isEdit) { mutableStateOf(state.isEdit) }

                OutlinedTextField(
                    value = state.clientName,
                    onValueChange = { 
                        if (!isClientNameLocked) {
                            viewModel.onClientNameChange(it)
                            hasUnsavedChanges = true
                        }
                    },
                    label = { Text("Nombre del Cliente *") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    trailingIcon = if (state.isEdit) {
                        {
                            IconButton(onClick = { isClientNameLocked = !isClientNameLocked }) {
                                Icon(
                                    if (isClientNameLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = if (isClientNameLocked) "Desbloquear" else "Bloquear"
                                )
                            }
                        }
                    } else null,
                    isError = state.clientName.isBlank(),
                    readOnly = isClientNameLocked,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (isClientNameLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                        unfocusedContainerColor = if (isClientNameLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                    )
                )

                OutlinedTextField(
                    value = state.clientId,
                    onValueChange = { 
                        viewModel.onClientIdChange(it)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Cédula / DNI") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) }
                )

                OutlinedTextField(
                    value = state.phone,
                    onValueChange = {
                        viewModel.onPhoneChange(it)
                        hasUnsavedChanges = true
                    },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                state.validationError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                HorizontalDivider()

                // Device Template Selection
                Text("Tipo de Equipo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = state.selectedTemplate?.name ?: "Seleccionar plantilla",
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        state.templates.forEach { template ->
                            DropdownMenuItem(
                                text = { Text(template.name) },
                                onClick = {
                                    viewModel.onTemplateSelected(template)
                                    expanded = false
                                    hasUnsavedChanges = true
                                }
                            )
                        }
                    }
                }

                // Dynamic Fields Area
                state.selectedTemplate?.let { template ->
                    Text("Detalles del Equipo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    template.fields.forEach { field ->
                        DynamicFieldInput(
                            fieldLabel = field.label,
                            fieldType = field.type,
                            value = state.fieldValues[field.id] ?: "",
                            isRequired = field.isRequired,
                            options = field.options,
                            onValueChange = { 
                                viewModel.onFieldValueChange(field.id, it)
                                hasUnsavedChanges = true
                            },
                            isLocked = state.isEdit && field.isLockedAfterSave && (state.fieldValues[field.id]?.isNotEmpty() == true)
                        )
                    }
                }

                // Photos Area
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Imágenes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { launchCamera() }) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Cámara",
                            tint = Color(0xFF00BCD4) // Cyan / Turquesa
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 600.dp)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(max = 1000.dp),
                        userScrollEnabled = false
                    ) {
                        itemsIndexed(state.photos) { index, photoUri ->
                            Box(modifier = Modifier
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { 
                                    focusManager.clearFocus()
                                    fullscreenPhotoIndex = index 
                                }
                            ) {
                                AsyncImage(
                                    model = photoUri,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { 
                                        viewModel.removePhoto(photoUri)
                                        hasUnsavedChanges = true
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(18.dp)
                                        .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Eliminar",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Date and Action Buttons
                var showDatePicker by remember { mutableStateOf(false) }
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = state.createdAt
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fecha de ingreso: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(state.createdAt))}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                }

                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                datePickerState.selectedDateMillis?.let {
                                    viewModel.onDateChange(it)
                                    hasUnsavedChanges = true
                                }
                                showDatePicker = false
                            }) { Text("Aceptar") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.isEdit) {
                        OutlinedButton(
                            onClick = { showDeleteConfirmation = true },
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(0.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar")
                        }
                    }
                    
                    Button(
                        onClick = { viewModel.saveDevice() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 16.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (state.isEdit) "Actualizar" else "Guardar Recepción")
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Diálogo de Confirmación para Eliminar
            if (showDeleteConfirmation) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmation = false },
                    title = { Text("¿Eliminar recepción?") },
                    text = { Text("Esta acción no se puede deshacer y borrará todos los datos asociados a este equipo.") },
                    confirmButton = {
                        TextButton(
                            onClick = { 
                                showDeleteConfirmation = false
                                viewModel.deleteDevice() 
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Eliminar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmation = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // Modal de Permisos
            if (showPermissionModal) {
                AlertDialog(
                    onDismissRequest = { showPermissionModal = false },
                    title = { Text("Permiso de Cámara") },
                    text = { Text("ShieldLog necesita acceso a tu cámara para tomar fotos de los equipos.") },
                    confirmButton = {
                        TextButton(onClick = { 
                            showPermissionModal = false
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }) {
                            Text("Permitir")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPermissionModal = false }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            // Modal de Cambios sin Guardar
            if (showUnsavedChangesModal) {
                AlertDialog(
                    onDismissRequest = { showUnsavedChangesModal = false },
                    title = { Text("Cambios sin guardar") },
                    text = { Text("Tienes cambios sin guardar. ¿Estás seguro de que quieres salir? Perderás toda la información modificada.") },
                    confirmButton = {
                        TextButton(
                            onClick = onBack,
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Salir sin guardar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showUnsavedChangesModal = false }) {
                            Text("Continuar editando")
                        }
                    }
                )
            }
        }
    }

        // Visor de fotos a pantalla completa (Carrusel con zoom + swipe)
    fullscreenPhotoIndex?.let { index ->
        val pagerState = rememberPagerState(initialPage = index) { state.photos.size }
        
        BackHandler {
            fullscreenPhotoIndex = null
        }
        
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                pageSpacing = 16.dp,
                userScrollEnabled = true
            ) { page ->
                ZoomableImage(uri = state.photos[page])
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { fullscreenPhotoIndex = null },
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                }

                Text(
                    text = "${pagerState.currentPage + 1} / ${state.photos.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )

                IconButton(
                    onClick = {
                        val currentUri = state.photos[pagerState.currentPage]
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_STREAM, Uri.parse(currentUri))
                            type = "image/*"
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        val shareIntent = Intent.createChooser(sendIntent, null)
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier.background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicFieldInput(
    fieldLabel: String,
    fieldType: FieldType,
    value: String,
    isRequired: Boolean,
    options: List<String>,
    onValueChange: (String) -> Unit,
    isLocked: Boolean = false
) {
    val label = if (isRequired) "$fieldLabel *" else fieldLabel
    var currentLocked by remember(isLocked) { mutableStateOf(isLocked) }
    
    val trailingIcon: @Composable (() -> Unit)? = if (isLocked) {
        {
            IconButton(onClick = { currentLocked = !currentLocked }) {
                Icon(
                    if (currentLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                    contentDescription = null
                )
            }
        }
    } else null

    when (fieldType) {
        FieldType.TEXT -> {
            OutlinedTextField(
                value = value,
                onValueChange = { if (!currentLocked) onValueChange(it) },
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth(),
                isError = isRequired && value.isBlank(),
                readOnly = currentLocked,
                trailingIcon = trailingIcon,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                    unfocusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                )
            )
        }
        FieldType.NUMBER -> {
            OutlinedTextField(
                value = value,
                onValueChange = { if (!currentLocked) onValueChange(it) },
                label = { Text(label) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = isRequired && value.isBlank(),
                readOnly = currentLocked,
                trailingIcon = trailingIcon,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                    unfocusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                )
            )
        }
        FieldType.BOOLEAN -> {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    )
                    .clickable(enabled = !currentLocked) { onValueChange((!value.toBoolean()).toString()) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                    if (isLocked) {
                        IconButton(onClick = { currentLocked = !currentLocked }) {
                            Icon(
                                if (currentLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (value.toBoolean()) "Si" else "No",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Switch(
                        checked = value.toBoolean(),
                        onCheckedChange = { if (!currentLocked) onValueChange(it.toString()) },
                        enabled = !currentLocked
                    )
                }
            }
        }
        FieldType.DATE -> {
            OutlinedTextField(
                value = value,
                onValueChange = { if (!currentLocked) onValueChange(it) },
                label = { Text("$label (DD/MM/YYYY)") },
                modifier = Modifier.fillMaxWidth(),
                isError = isRequired && value.isBlank(),
                readOnly = currentLocked,
                trailingIcon = trailingIcon,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                    unfocusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                )
            )
        }
        FieldType.LIST -> {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded && !currentLocked,
                onExpandedChange = { if (!currentLocked) expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(label) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                    trailingIcon = { 
                        Row {
                            if (isLocked) {
                                IconButton(onClick = { currentLocked = !currentLocked }) {
                                    Icon(if (currentLocked) Icons.Default.Lock else Icons.Default.LockOpen, null)
                                }
                            }
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        }
                    },
                    isError = isRequired && value.isBlank(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                        unfocusedContainerColor = if (currentLocked) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else Color.Transparent,
                    )
                )
                ExposedDropdownMenu(
                    expanded = expanded && !currentLocked,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                onValueChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}
