package com.flasha.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flasha.app.ui.screens.HomeScreen
import com.flasha.app.ui.screens.LoginScreen
import com.flasha.app.ui.screens.ProfileScreen
import com.flasha.app.ui.screens.RegisterScreen
import com.flasha.app.ui.viewmodel.AuthViewModel
import com.flasha.app.ui.viewmodel.HomeViewModel
import com.flasha.app.ui.viewmodel.ProfileViewModel

@Composable
fun FlashaNavGraph(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    profileViewModel: ProfileViewModel,
    navController: NavHostController = rememberNavController()
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()

    LaunchedEffect(session.isLoggedIn) {
        val currentRoute = navController.currentDestination?.route
        if (session.isLoggedIn) {
            if (currentRoute == Route.Login.path || currentRoute == Route.Register.path || currentRoute == null) {
                navController.navigate(Route.Home.path) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (currentRoute == Route.Home.path || currentRoute == Route.Profile.path) {
            navController.navigate(Route.Login.path) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (session.isLoggedIn) Route.Home.path else Route.Login.path
    ) {
        composable(Route.Login.path) {
            LoginScreen(
                authViewModel = authViewModel,
                savedEmail = if (session.rememberMe) session.email else "",
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Route.Register.path)
                }
            )
        }

        composable(Route.Register.path) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBackToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Route.Home.path) {
            HomeScreen(
                session = session,
                homeViewModel = homeViewModel,
                onOpenProfile = {
                    navController.navigate(Route.Profile.path)
                }
            )
        }

        composable(Route.Profile.path) {
            ProfileScreen(
                session = session,
                profileViewModel = profileViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
