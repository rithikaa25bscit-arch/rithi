package com.flasha.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.flasha.app.ui.screens.DictionaryScreen
import com.flasha.app.ui.screens.FlashcardsScreen
import com.flasha.app.ui.screens.ForgotPasswordScreen
import com.flasha.app.ui.screens.GuestLoginScreen
import com.flasha.app.ui.screens.HomeScreen
import com.flasha.app.ui.screens.LoginScreen
import com.flasha.app.ui.screens.OnboardingScreen
import com.flasha.app.ui.screens.ProfileScreen
import com.flasha.app.ui.screens.QuizScreen
import com.flasha.app.ui.screens.RegisterScreen
import com.flasha.app.ui.screens.SplashScreen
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
    val onboardingCompleted by authViewModel.onboardingCompleted.collectAsStateWithLifecycle()

    LaunchedEffect(session.isLoggedIn) {
        val currentRoute = navController.currentDestination?.route
        if (currentRoute == Route.Splash.path) return@LaunchedEffect

        if (session.isLoggedIn) {
            val authRoutes = setOf(
                Route.Login.path,
                Route.Register.path,
                Route.ForgotPassword.path,
                Route.GuestLogin.path,
                Route.Onboarding.path
            )
            if (currentRoute in authRoutes) {
                navController.navigate(Route.Home.path) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (currentRoute in setOf(
                Route.Home.path,
                Route.Flashcards.path,
                Route.Dictionary.path,
                Route.Quiz.path,
                Route.Profile.path
            )
        ) {
            navController.navigate(Route.Login.path) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Route.Splash.path,
        enterTransition = {
            fadeIn(animationSpec = tween(380)) +
                slideInHorizontally(animationSpec = tween(380)) { it / 10 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(320)) +
                slideOutHorizontally(animationSpec = tween(320)) { -it / 10 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(360)) +
                slideInHorizontally(animationSpec = tween(360)) { -it / 10 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) +
                slideOutHorizontally(animationSpec = tween(300)) { it / 10 }
        }
    ) {
        composable(
            route = Route.Splash.path,
            exitTransition = {
                fadeOut(animationSpec = tween(550)) +
                    scaleOut(targetScale = 1.08f, animationSpec = tween(550))
            }
        ) {
            SplashScreen(
                onFinished = {
                    val destination = when {
                        session.isLoggedIn -> Route.Home.path
                        onboardingCompleted -> Route.Login.path
                        else -> Route.Onboarding.path
                    }
                    navController.navigate(destination) {
                        popUpTo(Route.Splash.path) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Route.Onboarding.path,
            enterTransition = {
                fadeIn(animationSpec = tween(550)) +
                    slideInHorizontally(animationSpec = tween(550)) { it / 12 }
            }
        ) {
            OnboardingScreen(
                onGetStarted = {
                    authViewModel.completeOnboarding()
                    val next = if (session.isLoggedIn) Route.Home.path else Route.Login.path
                    navController.navigate(next) {
                        popUpTo(Route.Onboarding.path) { inclusive = true }
                    }
                }
            )
        }

        composable(Route.Login.path) {
            LoginScreen(
                authViewModel = authViewModel,
                savedEmail = if (session.rememberMe) session.email else "",
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Route.Register.path)
                },
                onNavigateToForgotPassword = {
                    authViewModel.clearMessages()
                    navController.navigate(Route.ForgotPassword.path)
                },
                onNavigateToGuestLogin = {
                    authViewModel.clearMessages()
                    navController.navigate(Route.GuestLogin.path)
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

        composable(Route.ForgotPassword.path) {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                initialEmail = if (session.rememberMe) session.email else "",
                onNavigateBackToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Route.GuestLogin.path) {
            GuestLoginScreen(
                authViewModel = authViewModel,
                onNavigateBackToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Route.Register.path)
                }
            )
        }

        composable(Route.Home.path) {
            HomeScreen(
                session = session,
                homeViewModel = homeViewModel,
                onOpenProfile = {
                    navController.navigate(Route.Profile.path)
                },
                onOpenFlashcards = {
                    navController.navigate(Route.Flashcards.path)
                },
                onOpenDictionary = {
                    navController.navigate(Route.Dictionary.path)
                },
                onOpenQuiz = {
                    navController.navigate(Route.Quiz.path)
                }
            )
        }

        composable(Route.Flashcards.path) {
            FlashcardsScreen(
                homeViewModel = homeViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Route.Dictionary.path) {
            DictionaryScreen(
                homeViewModel = homeViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Route.Quiz.path) {
            QuizScreen(
                homeViewModel = homeViewModel,
                onNavigateBack = { navController.popBackStack() }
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
