package com.facultyms.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.facultyms.ui.screens.ForgotPasswordScreen
import com.facultyms.ui.screens.LoginScreen
import com.facultyms.ui.screens.ResetPasswordScreen
import com.facultyms.ui.screens.SignupScreen
import com.facultyms.ui.shell.AppShell
import com.facultyms.viewmodel.AuthViewModel

@Composable
fun AppNavHost(vm: AuthViewModel = hiltViewModel()) {
  val navController = rememberNavController()
  LaunchedEffect(Unit) { vm.bootstrap() }
  NavHost(navController = navController, startDestination = Routes.Login) {
    composable(Routes.Login) {
      LoginScreen(onDone = { role -> navController.navigate("${Routes.Shell}/$role") })
    }
    composable(Routes.Signup) { SignupScreen(onDone = { navController.popBackStack() }) }
    composable(Routes.Forgot) { ForgotPasswordScreen() }
    composable(Routes.Reset) { ResetPasswordScreen() }
    composable("${Routes.Shell}/{role}", arguments = listOf(navArgument("role") { type = NavType.StringType })) { backStack ->
      AppShell(
        role = backStack.arguments?.getString("role") ?: "FACULTY",
        onLoggedOut = {
          navController.navigate(Routes.Login) {
            popUpTo(navController.graph.startDestinationId) { inclusive = true }
          }
        }
      )
    }
  }
}
