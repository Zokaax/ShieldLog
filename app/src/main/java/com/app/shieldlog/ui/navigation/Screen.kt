package com.app.shieldlog.ui.navigation

sealed class Screen(val route: String) {
    // Auth
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object ForgotPassword : Screen("forgot_password")
    
    // Onboarding
    object BusinessOnboarding : Screen("business_onboarding")
    object CreateBusiness : Screen("create_business")
    object JoinBusiness : Screen("join_business")
    
    // Main App
    object Main : Screen("main")
    object Dashboard : Screen("dashboard")
    object DeviceList : Screen("device_list")
    object DeviceDetail : Screen("device_detail/{deviceId}") {
        fun createRoute(deviceId: String) = "device_detail/$deviceId"
    }
    object AddDevice : Screen("add_device?deviceId={deviceId}") {
        fun createRoute(deviceId: String? = null) = if (deviceId != null) "add_device?deviceId=$deviceId" else "add_device"
    }
    object Profile : Screen("profile")
    object BusinessDashboard : Screen("business_dashboard")
    object TemplateManagement : Screen("template_management")
    object StatusManagement : Screen("status_management")
    object MemberManagement : Screen("member_management")
    object RoleManagement : Screen("role_management")
    object AddEditRole : Screen("add_edit_role/{roleId}") {
        fun createRoute(roleId: String) = "add_edit_role/$roleId"
    }
    object AddEditTemplate : Screen("add_edit_template/{templateId}") {
        fun createRoute(templateId: String) = "add_edit_template/$templateId"
    }
}
