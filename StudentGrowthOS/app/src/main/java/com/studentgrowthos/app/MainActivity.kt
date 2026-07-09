package com.studentgrowthos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.studentgrowthos.app.ui.navigation.NavGraph
import com.studentgrowthos.app.ui.navigation.Screen
import com.studentgrowthos.app.ui.screens.auth.AuthViewModel
import com.studentgrowthos.app.ui.theme.StudentGrowthOSTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StudentGrowthOSTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    RootApp()
                }
            }
        }
    }
}

@Composable
private fun RootApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val user by authViewModel.currentUser.collectAsState()

    // Redirect to login if user is null
    androidx.compose.runtime.LaunchedEffect(user) {
        if (user == null) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavGraph(navController = navController, startDestination = if (user != null) Screen.Dashboard.route else Screen.Login.route)
}
