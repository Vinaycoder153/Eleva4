package com.studentgrowthos.app.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.studentgrowthos.app.ui.components.MainScaffold
import com.studentgrowthos.app.ui.screens.attendance.AttendanceScreen
import com.studentgrowthos.app.ui.screens.auth.LoginScreen
import com.studentgrowthos.app.ui.screens.auth.SignUpScreen
import com.studentgrowthos.app.ui.screens.dashboard.DashboardScreen
import com.studentgrowthos.app.ui.screens.dsa.DsaTrackerScreen
import com.studentgrowthos.app.ui.screens.habits.HabitTrackerScreen
import com.studentgrowthos.app.ui.screens.tasks.TaskListScreen

@Composable
fun NavGraph(navController: NavHostController, startDestination: String) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = { fadeIn(animationSpec = tween(300)) + slideInHorizontally(animationSpec = tween(300)) },
        exitTransition = { fadeOut(animationSpec = tween(300)) + slideOutHorizontally(animationSpec = tween(300)) },
        popEnterTransition = { fadeIn(animationSpec = tween(300)) + slideInHorizontally(animationSpec = tween(300), initialOffsetX = { -it }) },
        popExitTransition = { fadeOut(animationSpec = tween(300)) + slideOutHorizontally(animationSpec = tween(300), targetOffsetX = { it }) }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                onSignUpSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToLogin = { navController.popBackStack() }
            )
        }
        
        // Authenticated screens wrapped in MainScaffold
        composable(Screen.Dashboard.route) {
            MainScaffold(navController) { padding ->
                DashboardScreen(
                    onNavigate = { route -> navController.navigate(route) },
                    modifier = Modifier.padding(padding)
                )
            }
        }
        composable(Screen.Tasks.route) {
            MainScaffold(navController) { padding ->
                TaskListScreen(modifier = Modifier.padding(padding))
            }
        }
        composable(Screen.Attendance.route) {
            MainScaffold(navController) { padding ->
                AttendanceScreen(modifier = Modifier.padding(padding))
            }
        }
        composable(Screen.Habits.route) {
            MainScaffold(navController) { padding ->
                HabitTrackerScreen(modifier = Modifier.padding(padding))
            }
        }
        composable(Screen.Dsa.route) {
            MainScaffold(navController) { padding ->
                DsaTrackerScreen(modifier = Modifier.padding(padding))
            }
        }
    }
}
