package com.jean.msafari.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jean.m_safari.ui.screens.about.AboutScreen
import com.jean.m_safari.ui.screens.admin.AddOperatorScreen
import com.jean.m_safari.ui.screens.admin.AdminScreen
import com.jean.m_safari.ui.screens.admin.PromoteUserScreen
import com.jean.m_safari.ui.screens.admin.ScanScreen
import com.jean.m_safari.ui.screens.admin.SuperAdminDashboard
import com.jean.m_safari.ui.screens.auth.LoginScreen
import com.jean.m_safari.ui.screens.auth.RegisterScreen
import com.jean.m_safari.ui.screens.busroute.BusRouteScreen
import com.jean.m_safari.ui.screens.dashboard.ConfirmationScreen
import com.jean.m_safari.ui.screens.dashboard.DashboardScreen
import com.jean.m_safari.ui.screens.dashboard.HistoryScreen
import com.jean.m_safari.ui.screens.dashboard.PaymentScreen
import com.jean.m_safari.ui.screens.dashboard.WalletScreen
import com.jean.m_safari.ui.screens.operator.ViewOperatorsScreen
import com.jean.m_safari.ui.screens.profile.PasswordScreen
import com.jean.m_safari.ui.screens.profile.ProfileScreen
import com.jean.m_safari.ui.screens.profile.SettingsScreen
import com.jean.m_safari.ui.screens.splash.SplashScreen


@Composable
fun AppNavHost (
    modifier: Modifier = Modifier,
    navHostController: NavHostController = rememberNavController(),
    startDestination: String = "splash"
){
    NavHost(
        navController = navHostController,
        startDestination = startDestination,
        modifier = modifier
    ){
        composable("splash"){
            SplashScreen(navHostController)
        }
        composable("login") {
            LoginScreen(navHostController)
        }
        composable("register") {
            RegisterScreen(navHostController)
        }
        composable("dashboard") {
            DashboardScreen(navHostController)
        }
        composable("admin") {
            AdminScreen(navHostController)
        }
        composable("about"){
            AboutScreen(navHostController)
        }
        composable("wallet"){
            WalletScreen(navHostController)
        }
        composable("add_operator"){
            AddOperatorScreen(navHostController)
        }
        composable("view_operators"){
            ViewOperatorsScreen(navHostController)
        }
        composable("scan"){
            ScanScreen(navHostController)
        }
        composable("busroute"){
            BusRouteScreen(navHostController)
        }
        composable("payment"){
            PaymentScreen(navHostController)
        }
        composable("profile"){
            ProfileScreen(navHostController)
        }
        composable("settings"){
            SettingsScreen(navHostController)
        }
        composable("promote"){
            PromoteUserScreen(navHostController)
        }
        composable("history"){
            HistoryScreen(navHostController)
        }
        composable("change_password"){
            PasswordScreen(navHostController)
        }
        composable("confirmation_screen/{code}"){
            val code = it.arguments?.getString("code")
            ConfirmationScreen(navHostController, code)
        }
        composable("superadmin"){
            SuperAdminDashboard(navHostController)
        }

    }
}

@Preview(showBackground = true)
@Composable
fun AppNavHostPreview(){
    AppNavHost()
}
