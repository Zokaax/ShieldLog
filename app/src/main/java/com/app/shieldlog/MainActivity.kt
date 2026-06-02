package com.app.shieldlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.app.shieldlog.ui.add_device.AddDeviceScreen
import com.app.shieldlog.ui.add_device.AddDeviceViewModel
import com.app.shieldlog.ui.auth.ForgotPasswordScreen
import com.app.shieldlog.ui.auth.LoginScreen
import com.app.shieldlog.ui.auth.SignUpScreen
import com.app.shieldlog.ui.business.*
import com.app.shieldlog.ui.device_detail.DeviceDetailScreen
import com.app.shieldlog.ui.device_detail.DeviceDetailViewModel
import com.app.shieldlog.ui.device_list.DeviceListScreen
import com.app.shieldlog.ui.device_list.DeviceListViewModel
import com.app.shieldlog.ui.main.MainScreen
import com.app.shieldlog.ui.navigation.Screen
import com.app.shieldlog.ui.onboarding.BusinessOnboardingScreen
import com.app.shieldlog.ui.onboarding.CreateBusinessScreen
import com.app.shieldlog.ui.onboarding.CreateBusinessViewModel
import com.app.shieldlog.ui.onboarding.JoinBusinessScreen
import com.app.shieldlog.ui.onboarding.JoinBusinessViewModel
import com.app.shieldlog.ui.templates.TemplateManagementScreen
import com.app.shieldlog.ui.templates.TemplateManagementViewModel
import com.app.shieldlog.ui.templates.AddEditTemplateScreen
import com.app.shieldlog.ui.templates.AddEditTemplateViewModel
import com.app.shieldlog.ui.theme.ShieldLogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShieldLogTheme {
                val navController = rememberNavController()
                val app = application as ShieldLogApp
                val repository = app.deviceRepository
                val session = app.sessionManager

                val startDestination = when {
                    session.hasActiveBusiness -> Screen.Main.route
                    session.isLoggedIn -> Screen.BusinessOnboarding.route
                    else -> Screen.Login.route
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    // --- AUTH ---
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onLoginSuccess = {
                                session.localUserId // asegura que exista un usuario local
                                navController.navigate(Screen.BusinessOnboarding.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            },
                            onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                            onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                        )
                    }
                    composable(Screen.SignUp.route) {
                        SignUpScreen(
                            onSignUpSuccess = { name, email ->
                                session.localUserName = name
                                session.localUserEmail = email
                                navController.navigate(Screen.BusinessOnboarding.route) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.ForgotPassword.route) {
                        ForgotPasswordScreen(
                            onBack = { navController.popBackStack() },
                            onResetSent = { navController.popBackStack() }
                        )
                    }

                    // --- ONBOARDING ---
                    composable(Screen.BusinessOnboarding.route) {
                        BusinessOnboardingScreen(
                            onCreateBusiness = { navController.navigate(Screen.CreateBusiness.route) },
                            onJoinBusiness = { navController.navigate(Screen.JoinBusiness.route) }
                        )
                    }
                    composable(Screen.CreateBusiness.route) {
                        val viewModel: CreateBusinessViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { CreateBusinessViewModel(repository, session) }
                            }
                        )
                        CreateBusinessScreen(
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.navigate(Screen.Main.route) {
                                    popUpTo(Screen.BusinessOnboarding.route) { inclusive = true }
                                }
                            },
                            viewModel = viewModel
                        )
                    }
                    composable(Screen.JoinBusiness.route) {
                        val viewModel: JoinBusinessViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { JoinBusinessViewModel(repository, session) }
                            }
                        )
                        JoinBusinessScreen(
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.navigate(Screen.Main.route) {
                                    popUpTo(Screen.BusinessOnboarding.route) { inclusive = true }
                                }
                            },
                            viewModel = viewModel
                        )
                    }

                    // --- MAIN APP ---
                    composable(Screen.Main.route) {
                        val businessId = session.activeBusinessId
                        val viewModel: DeviceListViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { DeviceListViewModel(repository, businessId) }
                            }
                        )
                        MainScreen(
                            deviceListViewModel = viewModel,
                            onDeviceClick = { id -> navController.navigate(Screen.DeviceDetail.createRoute(id)) },
                            onAddDeviceClick = { navController.navigate(Screen.AddDevice.createRoute()) },
                            onProfileClick = { /* TODO */ },
                            onBusinessClick = { navController.navigate(Screen.BusinessDashboard.route) },
                            onDashboardClick = { navController.navigate(Screen.Dashboard.route) },
                            onLogout = {
                                session.clearSession()
                                navController.navigate(Screen.Login.route) {
                                    popUpTo(Screen.Main.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(
                        route = Screen.DeviceDetail.route,
                        arguments = listOf(navArgument("deviceId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val deviceId = backStackEntry.arguments?.getString("deviceId") ?: ""
                        val viewModel: DeviceDetailViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { DeviceDetailViewModel(repository, deviceId) }
                            }
                        )
                        DeviceDetailScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onEditDevice = { id -> navController.navigate(Screen.AddDevice.createRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.AddDevice.route,
                        arguments = listOf(navArgument("deviceId") { type = NavType.StringType; nullable = true })
                    ) { backStackEntry ->
                        val deviceId = backStackEntry.arguments?.getString("deviceId")
                        val viewModel: AddDeviceViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { AddDeviceViewModel(repository, session.activeBusinessId, deviceId) }
                            }
                        )
                        AddDeviceScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onDeleted = {
                                navController.navigate(Screen.Main.route) {
                                    popUpTo(Screen.Main.route) { inclusive = true }
                                }
                            }
                        )
                    }

                    // --- BUSINESS ADMIN ---
                    composable(Screen.BusinessDashboard.route) {
                        BusinessDashboardScreen(
                            onBack = { navController.popBackStack() },
                            onManageTemplates = { navController.navigate(Screen.TemplateManagement.route) },
                            onManageStatuses = { navController.navigate(Screen.StatusManagement.route) },
                            onManageMembers = { navController.navigate(Screen.MemberManagement.route) },
                            onManageRoles = { navController.navigate(Screen.RoleManagement.route) }
                        )
                    }

                    composable(Screen.StatusManagement.route) {
                        val viewModel: StatusManagementViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { StatusManagementViewModel(repository, session.activeBusinessId) }
                            }
                        )
                        StatusManagementScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Screen.TemplateManagement.route) {
                        val viewModel: TemplateManagementViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { TemplateManagementViewModel(repository, session.activeBusinessId) }
                            }
                        )
                        TemplateManagementScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() },
                            onAddTemplate = { navController.navigate(Screen.AddEditTemplate.createRoute("new")) },
                            onEditTemplate = { id -> navController.navigate(Screen.AddEditTemplate.createRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.AddEditTemplate.route,
                        arguments = listOf(navArgument("templateId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val templateId = backStackEntry.arguments?.getString("templateId")
                        val viewModel: AddEditTemplateViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer {
                                    AddEditTemplateViewModel(
                                        repository = repository,
                                        businessId = session.activeBusinessId,
                                        templateId = templateId
                                    )
                                }
                            }
                        )
                        AddEditTemplateScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // --- DASHBOARD ---
                    composable(Screen.Dashboard.route) {
                        val viewModel: DashboardViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { DashboardViewModel(repository, session.activeBusinessId) }
                            }
                        )
                        DashboardScreen(
                            onBack = { navController.popBackStack() },
                            viewModel = viewModel
                        )
                    }

                    // --- MEMBERS & ROLES ---
                    composable(Screen.MemberManagement.route) {
                        val viewModel: MemberManagementViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { MemberManagementViewModel(repository, session) }
                            }
                        )
                        MemberManagementScreen(
                            onBack = { navController.popBackStack() },
                            onEditRole = { navController.navigate(Screen.RoleManagement.route) },
                            viewModel = viewModel
                        )
                    }

                    composable(Screen.RoleManagement.route) {
                        val viewModel: RoleManagementViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { RoleManagementViewModel(repository, session) }
                            }
                        )
                        RoleManagementScreen(
                            onBack = { navController.popBackStack() },
                            onAddRole = { navController.navigate(Screen.AddEditRole.createRoute("new")) },
                            onEditRole = { roleId -> navController.navigate(Screen.AddEditRole.createRoute(roleId)) },
                            viewModel = viewModel
                        )
                    }

                    composable(
                        route = Screen.AddEditRole.route,
                        arguments = listOf(navArgument("roleId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val roleId = backStackEntry.arguments?.getString("roleId")
                        val viewModel: AddEditRoleViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer {
                                    AddEditRoleViewModel(repository, session, roleId)
                                }
                            }
                        )
                        AddEditRoleScreen(
                            roleId = roleId ?: "new",
                            onBack = { navController.popBackStack() },
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}
