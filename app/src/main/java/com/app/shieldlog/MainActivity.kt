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
import com.app.shieldlog.ui.device_detail.DeviceDetailScreen
import com.app.shieldlog.ui.device_detail.DeviceDetailViewModel
import com.app.shieldlog.ui.device_list.DeviceListScreen
import com.app.shieldlog.ui.device_list.DeviceListViewModel
import com.app.shieldlog.ui.main.MainScreen
import com.app.shieldlog.ui.navigation.Screen
import com.app.shieldlog.ui.onboarding.BusinessOnboardingScreen
import com.app.shieldlog.ui.onboarding.CreateBusinessScreen
import com.app.shieldlog.ui.onboarding.JoinBusinessScreen
import com.app.shieldlog.ui.business.BusinessDashboardScreen
import com.app.shieldlog.ui.business.StatusManagementScreen
import com.app.shieldlog.ui.business.StatusManagementViewModel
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
                val repository = (application as ShieldLogApp).deviceRepository

                NavHost(
                    navController = navController,
                    startDestination = Screen.Login.route
                ) {
                    // --- AUTH ---
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onLoginSuccess = { navController.navigate(Screen.BusinessOnboarding.route) },
                            onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                            onNavigateToForgotPassword = { navController.navigate(Screen.ForgotPassword.route) }
                        )
                    }
                    composable(Screen.SignUp.route) {
                        SignUpScreen(
                            onSignUpSuccess = { navController.navigate(Screen.BusinessOnboarding.route) },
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
                        CreateBusinessScreen(
                            onBack = { navController.popBackStack() },
                            onSuccess = { navController.navigate(Screen.Main.route) }
                        )
                    }
                    composable(Screen.JoinBusiness.route) {
                        JoinBusinessScreen(
                            onBack = { navController.popBackStack() },
                            onSuccess = { navController.navigate(Screen.Main.route) }
                        )
                    }

                    // --- MAIN APP ---
                    composable(Screen.Main.route) {
                        val viewModel: DeviceListViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { DeviceListViewModel(repository) }
                            }
                        )
                        MainScreen(
                            deviceListViewModel = viewModel,
                            onDeviceClick = { id -> navController.navigate(Screen.DeviceDetail.createRoute(id)) },
                            onAddDeviceClick = { navController.navigate(Screen.AddDevice.createRoute()) },
                            onProfileClick = { /* navController.navigate(Screen.Profile.route) */ },
                            onBusinessClick = { navController.navigate(Screen.BusinessDashboard.route) },
                            onDashboardClick = { /* navController.navigate(Screen.Dashboard.route) */ },
                            onLogout = {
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
                                initializer { AddDeviceViewModel(repository, deviceId) }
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

                    composable(Screen.BusinessDashboard.route) {
                        BusinessDashboardScreen(
                            onBack = { navController.popBackStack() },
                            onManageTemplates = { navController.navigate(Screen.TemplateManagement.route) },
                            onManageStatuses = { navController.navigate(Screen.StatusManagement.route) },
                            onManageMembers = { /* navController.navigate(Screen.MemberManagement.route) */ }
                        )
                    }

                    composable(Screen.StatusManagement.route) {
                        val viewModel: StatusManagementViewModel = viewModel(
                            factory = viewModelFactory {
                                initializer { StatusManagementViewModel(repository, "default_business") }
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
                                initializer { TemplateManagementViewModel(repository) }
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
                                initializer { AddEditTemplateViewModel(repository, templateId) }
                            }
                        )
                        AddEditTemplateScreen(
                            viewModel = viewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
