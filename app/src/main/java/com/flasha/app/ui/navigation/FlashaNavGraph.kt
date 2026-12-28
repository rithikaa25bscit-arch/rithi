package com.flasha.app.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flasha.app.ui.components.BottomNavDestination
import com.flasha.app.ui.components.FlashaBottomBar
import com.flasha.app.ui.screens.AchievementsScreen
import com.flasha.app.ui.screens.CategoriesScreen
import com.flasha.app.ui.screens.DailyChallengeScreen
import com.flasha.app.ui.screens.DictionaryScreen
import com.flasha.app.ui.screens.FavoritesScreen
import com.flasha.app.ui.screens.FlashcardsScreen
import com.flasha.app.ui.screens.ForgotPasswordScreen
import com.flasha.app.ui.screens.GuestLoginScreen
import com.flasha.app.ui.screens.HomeScreen
import com.flasha.app.ui.screens.LearningModesScreen
import com.flasha.app.ui.screens.LoginScreen
import com.flasha.app.ui.screens.OnboardingScreen
import com.flasha.app.ui.screens.ProfileScreen
import com.flasha.app.ui.screens.ProgressDashboardScreen
import com.flasha.app.ui.screens.QuizScreen
import com.flasha.app.ui.screens.RegisterScreen
import com.flasha.app.ui.screens.SentenceBuilderScreen
import com.flasha.app.ui.screens.SettingsScreen
import com.flasha.app.ui.screens.SplashScreen
import com.flasha.app.ui.screens.WordDetailsScreen
import com.flasha.app.ui.viewmodel.AuthViewModel
import com.flasha.app.ui.viewmodel.DictionaryViewModel
import com.flasha.app.ui.viewmodel.HomeViewModel
import com.flasha.app.ui.viewmodel.ProfileViewModel

@Composable
fun FlashaNavGraph(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel,
    dictionaryViewModel: DictionaryViewModel,
    profileViewModel: ProfileViewModel,
    navController: NavHostController = rememberNavController()
) {
    val session by authViewModel.session.collectAsStateWithLifecycle()
    val onboardingCompleted by authViewModel.onboardingCompleted.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topLevelRoutes = setOf(
        Route.Home.path,
        Route.Dictionary.path,
        Route.Flashcards.path,
        Route.Quiz.path,
        Route.Profile.path
    )
    val showBottomBar = session.isLoggedIn && currentRoute in topLevelRoutes

    val navigateToTab: (String) -> Unit = { targetRoute ->
        if (currentRoute != targetRoute) {
            navController.navigate(targetRoute) {
                popUpTo(Route.Home.path) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(session.isLoggedIn) {
        val activeRoute = navController.currentDestination?.route
        if (activeRoute == Route.Splash.path) return@LaunchedEffect

        if (session.isLoggedIn) {
            val authRoutes = setOf(
                Route.Login.path,
                Route.Register.path,
                Route.ForgotPassword.path,
                Route.GuestLogin.path,
                Route.Onboarding.path
            )
            if (activeRoute in authRoutes) {
                navController.navigate(Route.Home.path) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (activeRoute in topLevelRoutes ||
            activeRoute == Route.WordDetail.path ||
            activeRoute == Route.Categories.path ||
            activeRoute == Route.LearningModes.path ||
            activeRoute == Route.SentenceBuilder.path ||
            activeRoute == Route.DailyChallenge.path ||
            activeRoute == Route.Favorites.path ||
            activeRoute == Route.ProgressDashboard.path ||
            activeRoute == Route.Achievements.path ||
            activeRoute == Route.Settings.path
        ) {
            navController.navigate(Route.Login.path) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { it },
                exit = fadeOut(tween(200)) + slideOutVertically(tween(200)) { it }
            ) {
                FlashaBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { destination: BottomNavDestination ->
                        navigateToTab(destination.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else innerPadding.calculateBottomPadding() * 0f)
                .consumeWindowInsets(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Route.Splash.path,
                enterTransition = {
                    fadeIn(animationSpec = tween(320)) +
                        slideInHorizontally(animationSpec = tween(320)) { it / 14 }
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(260)) +
                        slideOutHorizontally(animationSpec = tween(260)) { -it / 14 }
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(300)) +
                        slideInHorizontally(animationSpec = tween(300)) { -it / 14 }
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(240)) +
                        slideOutHorizontally(animationSpec = tween(240)) { it / 14 }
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

                composable(
                    route = Route.Home.path,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(200)) }
                ) {
                    HomeScreen(
                        session = session,
                        homeViewModel = homeViewModel,
                        onOpenProfile = { navigateToTab(Route.Profile.path) },
                        onOpenFlashcards = { navigateToTab(Route.Flashcards.path) },
                        onOpenDictionary = { navigateToTab(Route.Dictionary.path) },
                        onOpenQuiz = { navigateToTab(Route.Quiz.path) },
                        onOpenWordDetail = { wordId ->
                            navController.navigate(Route.WordDetail.create(wordId))
                        },
                        onOpenCategories = {
                            navController.navigate(Route.Categories.path)
                        },
                        onOpenModes = {
                            navController.navigate(Route.LearningModes.path)
                        },
                        onOpenSentenceBuilder = {
                            navController.navigate(Route.SentenceBuilder.path)
                        },
                        onOpenDailyChallenge = {
                            navController.navigate(Route.DailyChallenge.path)
                        },
                        onOpenFavorites = {
                            navController.navigate(Route.Favorites.path)
                        }
                    )
                }

                composable(Route.Favorites.path) {
                    FavoritesScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenWordDetail = { wordId ->
                            navController.navigate(Route.WordDetail.create(wordId))
                        },
                        onOpenFlashcards = { navigateToTab(Route.Flashcards.path) },
                        onOpenQuiz = { navigateToTab(Route.Quiz.path) }
                    )
                }

                composable(Route.DailyChallenge.path) {
                    DailyChallengeScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Route.SentenceBuilder.path) {
                    SentenceBuilderScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Route.LearningModes.path) {
                    LearningModesScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onStartFlashcards = {
                            navController.navigate(Route.Flashcards.path) {
                                popUpTo(Route.Home.path) { saveState = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable(Route.Categories.path) {
                    CategoriesScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onOpenWordDetail = { wordId ->
                            navController.navigate(Route.WordDetail.create(wordId))
                        }
                    )
                }

                composable(
                    route = Route.Flashcards.path,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(200)) }
                ) {
                    FlashcardsScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navigateToTab(Route.Home.path) },
                        onOpenModes = { navController.navigate(Route.LearningModes.path) }
                    )
                }

                composable(
                    route = Route.Dictionary.path,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(200)) }
                ) {
                    DictionaryScreen(
                        dictionaryViewModel = dictionaryViewModel,
                        onNavigateBack = { navigateToTab(Route.Home.path) },
                        onOpenWordDetail = { wordId ->
                            navController.navigate(Route.WordDetail.create(wordId))
                        }
                    )
                }

                composable(
                    route = Route.WordDetail.path,
                    arguments = listOf(
                        navArgument(Route.WordDetail.ARG_WORD_ID) { type = NavType.LongType }
                    )
                ) { backStackEntry ->
                    val wordId = backStackEntry.arguments?.getLong(Route.WordDetail.ARG_WORD_ID) ?: -1L
                    WordDetailsScreen(
                        wordId = wordId,
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onSearchRelatedWord = { related ->
                            dictionaryViewModel.submitSearch(related)
                            navigateToTab(Route.Dictionary.path)
                        }
                    )
                }

                composable(
                    route = Route.Quiz.path,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(200)) }
                ) {
                    QuizScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navigateToTab(Route.Home.path) }
                    )
                }

                composable(
                    route = Route.Profile.path,
                    enterTransition = { fadeIn(tween(240)) },
                    exitTransition = { fadeOut(tween(200)) }
                ) {
                    ProfileScreen(
                        session = session,
                        profileViewModel = profileViewModel,
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navigateToTab(Route.Home.path) },
                        onOpenProgress = { navController.navigate(Route.ProgressDashboard.path) },
                        onOpenAchievements = { navController.navigate(Route.Achievements.path) },
                        onOpenFavorites = { navController.navigate(Route.Favorites.path) },
                        onOpenSettings = { navController.navigate(Route.Settings.path) }
                    )
                }

                composable(Route.Settings.path) {
                    SettingsScreen(
                        profileViewModel = profileViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Route.ProgressDashboard.path) {
                    ProgressDashboardScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Route.Achievements.path) {
                    AchievementsScreen(
                        homeViewModel = homeViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
