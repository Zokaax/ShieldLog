package com.app.shieldlog.ui.device_detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import com.app.shieldlog.domain.model.CustomField
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material.icons.filled.DateRange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput

import com.app.shieldlog.domain.model.CustomStatus
import com.app.shieldlog.domain.model.FieldValue
import com.app.shieldlog.ui.business.getIconFromName
import com.app.shieldlog.ui.components.ZoomableImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    viewModel: DeviceDetailViewModel,
    onBack: () -> Unit,
    onEditDevice: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var fullscreenPhotoIndex by remember { mutableStateOf<Int?>(null) }

    // Actualizar datos al volver de editar
    LaunchedEffect(Unit) {
        viewModel.loadDeviceDetail()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalles") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.sharePdf(context) }) {
                        Icon(Icons.Default.Share, contentDescription = "Compartir PDF")
                    }
                    IconButton(onClick = { 
                        state.device?.let { onEditDevice(it.id) }
                    }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar Recepción")
                    }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (state.error != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(state.error!!)
            }
        } else {
                state.device?.let { device ->
                    val currentStatus = state.statuses.find { it.id == device.status }
                    val statusColor = currentStatus?.let { Color(android.graphics.Color.parseColor(it.colorHex)) } ?: MaterialTheme.colorScheme.outline
                    val statusLabel = currentStatus?.name ?: "Sin Estado"

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Status Badge and Management
                        var showStatusMenu by remember { mutableStateOf(false) }
                        
                        Box {
                            Surface(
                                color = statusColor,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .padding(bottom = 8.dp)
                                    .clickable { showStatusMenu = true }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = statusLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                    Icon(
                                        Icons.Default.MoreVert,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp).padding(start = 4.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showStatusMenu,
                                onDismissRequest = { showStatusMenu = false }
                            ) {
                                state.statuses.forEach { status ->
                                    DropdownMenuItem(
                                        text = { Text(status.name) },
                                        onClick = {
                                            viewModel.updateStatus(status.id)
                                            showStatusMenu = false
                                        },
                                        leadingIcon = {
                                            if (status.id == device.status) {
                                                Icon(Icons.Default.Check, contentDescription = null)
                                            } else {
                                                Icon(getIconFromName(status.iconName), contentDescription = null, modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    )
                                }
                            }
                        }

                    // Información fija del Cliente
                    Text(text = "Información del Cliente", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(text = device.clientName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(text = "Cédula/ID: ${formatClientId(device.clientId)}", style = MaterialTheme.typography.bodyMedium)
                    
                    // TODO: Get phone from device model if added, for now use a placeholder or check if it's in values
                    val phone = device.values.find { it.fieldId == "client_phone" }?.value ?: ""
                    if (phone.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        ) {
                            Column {
                                Text(text = "Teléfono", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                Text(text = phone, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            IconButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW)
                                    // Limpiar el número de espacios o caracteres no numéricos para el link de WhatsApp
                                    val cleanPhone = phone.replace(Regex("[^0-9]"), "")
                                    intent.data = Uri.parse("https://wa.me/$cleanPhone")
                                    context.startActivity(intent)
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF25D366), CircleShape)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = "WhatsApp", tint = Color.White, modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                    
                    // Información dinámica técnica
                    Text(
                        text = "Ficha Técnica: ${state.template?.name ?: "General"}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    state.template?.fields?.forEach { field ->
                        if (field.id != "client_phone") { // Hide phone from dynamic list if already shown
                            val value = device.values.find { it.fieldId == field.id }?.value ?: "No especificado"
                            
                            val formattedValue = when {
                                field.type == com.app.shieldlog.domain.model.FieldType.BOOLEAN -> {
                                    if (value.lowercase() == "true") "Si" else "No"
                                }
                                else -> value
                            }
                            
                            DynamicFieldItem(field = field, value = formattedValue)
                        }
                    }

                    if (device.photos.isNotEmpty()) {
                        Text(
                            text = "Imágenes",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.heightIn(max = 300.dp)
                        ) {
                            itemsIndexed(device.photos) { index, photoUri ->
                                AsyncImage(
                                    model = photoUri,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { fullscreenPhotoIndex = index },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Fecha de ingreso: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(device.createdAt))}",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    } // End of Scaffold padding

    fullscreenPhotoIndex?.let { index ->
        val device = state.device ?: return@let
        val pagerState = rememberPagerState(initialPage = index) { device.photos.size }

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
                ZoomableImage(uri = device.photos[page])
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
                    text = "${pagerState.currentPage + 1} / ${device.photos.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )

                IconButton(
                    onClick = {
                        val currentUri = device.photos[pagerState.currentPage]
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

@Composable
fun getStatusColor(statusId: String, statuses: List<CustomStatus>): Color {
    val status = statuses.find { it.id == statusId }
    return status?.let { Color(android.graphics.Color.parseColor(it.colorHex)) } ?: Color(0xFF607D8B)
}

fun getStatusLabel(statusId: String, statuses: List<CustomStatus>): String {
    return statuses.find { it.id == statusId }?.name ?: "Desconocido"
}

fun formatClientId(id: String): String {
    return try {
        val number = id.replace(".", "").toLong()
        java.text.NumberFormat.getInstance(java.util.Locale("de", "DE")).format(number)
    } catch (e: Exception) {
        id
    }
}

@Composable
fun DynamicFieldItem(field: CustomField, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = field.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
            Text(text = value, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
