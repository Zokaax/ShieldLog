package com.app.shieldlog.ui.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import com.app.shieldlog.ui.device_list.DeviceListScreen
import com.app.shieldlog.ui.device_list.DeviceListViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    deviceListViewModel: DeviceListViewModel,
    onDeviceClick: (String) -> Unit,
    onAddDeviceClick: () -> Unit,
    onProfileClick: () -> Unit,
    onBusinessClick: () -> Unit,
    onDashboardClick: () -> Unit,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val state by deviceListViewModel.state.collectAsState()
    
    // 0: Menú (virtual), 1: Recientes, 2: Recepciones
    // Usamos un PagerState para manejar el swipe entre Recientes y Recepciones.
    // El menú lateral se abre al deslizar desde el borde izquierdo o al llegar al final del swipe si quisiéramos, 
    // pero Drawer ya maneja su propio gesto. No obstante, el usuario pide que gestos específicos abran el menú.
    
    val pagerState = rememberPagerState(initialPage = 0) { 2 }
    val selectedItem = if (pagerState.currentPage == 0) "Recientes" else "Recepciones"

    // Efecto para abrir/cerrar el drawer basado en la lógica de navegación por gestos solicitada
    // Aunque el Drawer de M3 tiene su propia lógica, podemos forzarla.
    
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true, // Permite deslizar desde el borde
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                // Header con nombre de empresa
                Text(
                    text = state.businessName,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                HorizontalDivider()
                Spacer(modifier = Modifier.height(12.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Business, contentDescription = null) },
                    label = { Text("Mi Empresa") },
                    selected = false,
                    onClick = { 
                        onBusinessClick()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Mi Perfil") },
                    selected = false,
                    onClick = { 
                        onProfileClick()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
                    label = { Text("Dashboard") },
                    selected = false,
                    onClick = { 
                        onDashboardClick()
                        scope.launch { drawerState.close() }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 28.dp))
                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("Recientes") },
                    selected = pagerState.currentPage == 0,
                    onClick = { 
                        scope.launch { 
                            pagerState.animateScrollToPage(0)
                            drawerState.close() 
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.ListAlt, contentDescription = null) },
                    label = { Text("Recepciones") },
                    selected = pagerState.currentPage == 1,
                    onClick = { 
                        scope.launch { 
                            pagerState.animateScrollToPage(1)
                            drawerState.close() 
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(modifier = Modifier.weight(1f))
                NavigationDrawerItem(
                    icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                    label = { Text("Cerrar Sesión") },
                    selected = false,
                    onClick = onLogout,
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(state.businessName, style = MaterialTheme.typography.titleMedium)
                            Text(selectedItem, style = MaterialTheme.typography.labelSmall)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = onAddDeviceClick) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar Recepción")
                }
            }
        ) { padding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) { page ->
                DeviceListScreen(
                    viewModel = deviceListViewModel,
                    onDeviceClick = onDeviceClick,
                    showRecentsOnly = page == 0
                )
            }
        }
    }
}
