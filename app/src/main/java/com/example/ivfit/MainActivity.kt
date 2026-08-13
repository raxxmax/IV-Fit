package com.example.ivfit

import android.R.attr.type
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ivfit.ui.auth.AuthScreen
import com.example.ivfit.ui.auth.AuthViewModel
import com.example.ivfit.ui.main.MainScreen
import com.example.ivfit.ui.dashboard.DashboardViewModel
import com.example.ivfit.ui.profile.ProfileScreen
import com.example.ivfit.ui.profile.ProfileViewModel
import com.example.ivfit.ui.theme.IVFitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IVFitTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val app = application as IVFitApplication
                    val authRepository = app.authRepository
                    val userRepository = app.userRepository
                    
                    val webClientId = getString(resources.getIdentifier("default_web_client_id", "string", packageName))
                    
                    val navController = rememberNavController()
                    
                    // We can observe auth state to decide start destination
                    val currentUser by authRepository.authStateFlow.collectAsState(initial = authRepository.currentUser)

                    NavHost(
                        navController = navController,
                        startDestination = if (currentUser != null) "dashboard" else "auth"
                    ) {
                        composable("auth") {
                            val viewModel: AuthViewModel = viewModel(
                                factory = object : ViewModelProvider.Factory {
                                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                        return AuthViewModel(authRepository) as T
                                    }
                                }
                            )
                            AuthScreen(
                                viewModel = viewModel,
                                onAuthSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                },
                                webClientId = webClientId
                            )
                        }

                        composable("dashboard") {
                            // Check if still logged in
                            if (currentUser == null) {
                                LaunchedEffect(Unit) {
                                    navController.navigate("auth") {
                                        popUpTo("dashboard_screen") { inclusive = true }
                                    }
                                }
                                return@composable
                            }
                            
                            val viewModel: DashboardViewModel = viewModel(
                                factory = object : ViewModelProvider.Factory {
                                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                        return DashboardViewModel(userRepository, currentUser!!.uid) as T
                                    }
                                }
                            )
                            MainScreen(
                                viewModel = viewModel,
                                onAddProfile = {
                                    navController.navigate("profile/-1")
                                },
                                onEditProfile = { profileId ->
                                    navController.navigate("profile/$profileId")
                                },
                                onSignOut = {
                                    authRepository.signOut()
                                    navController.navigate("auth") {
                                        popUpTo("dashboard_screen") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(
                            route = "profile/{profileId}",
                            arguments = listOf(navArgument("profileId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            if (currentUser == null) return@composable
                            
                            val profileId = backStackEntry.arguments?.getInt("profileId")?.takeIf { it != -1 }
                            
                            val viewModel: ProfileViewModel = viewModel(
                                factory = object : ViewModelProvider.Factory {
                                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                        return ProfileViewModel(userRepository, currentUser!!.uid, profileId) as T
                                    }
                                }
                            )
                            ProfileScreen(
                                viewModel = viewModel,
                                onSaveSuccess = {
                                    navController.popBackStack()
                                },
                                onBack = {
                                    navController.popBackStack()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}