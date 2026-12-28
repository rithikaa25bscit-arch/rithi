package com.flasha.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flasha.app.ui.navigation.FlashaNavGraph
import com.flasha.app.ui.theme.FlashaTheme
import com.flasha.app.ui.viewmodel.AuthViewModel
import com.flasha.app.ui.viewmodel.DictionaryViewModel
import com.flasha.app.ui.viewmodel.FlashaViewModelFactory
import com.flasha.app.ui.viewmodel.HomeViewModel
import com.flasha.app.ui.viewmodel.ProfileViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as FlashaApplication).container
        val factory = FlashaViewModelFactory(container)

        setContent {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            val dictionaryViewModel: DictionaryViewModel = viewModel(factory = factory)
            val profileViewModel: ProfileViewModel = viewModel(factory = factory)

            val themeMode by profileViewModel.themeMode.collectAsStateWithLifecycle()
            val textSize by profileViewModel.textSize.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            val currentDensity = LocalDensity.current
            val fontScaleMultiplier = when (textSize) {
                "small" -> 0.9f
                "large" -> 1.15f
                else -> 1.0f
            }

            CompositionLocalProvider(
                LocalDensity provides Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale * fontScaleMultiplier
                )
            ) {
                FlashaTheme(darkTheme = darkTheme) {
                    FlashaNavGraph(
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel,
                        dictionaryViewModel = dictionaryViewModel,
                        profileViewModel = profileViewModel
                    )
                }
            }
        }
    }
}
