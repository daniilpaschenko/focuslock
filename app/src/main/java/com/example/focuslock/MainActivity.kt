package com.example.focuslock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.focuslock.feature.apps.AppsRoute
import com.example.focuslock.feature.apps.AppsViewModel
import com.example.focuslock.feature.focus.FocusRoute
import com.example.focuslock.ui.theme.FocuslockTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FocuslockTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "focus",
                ) {
                    composable("focus") {
                        FocusRoute(
                            onOpenPresetApps = { presetId ->
                                navController.navigate("apps/presets/$presetId")
                            },
                            onOpenManualApps = {
                                navController.navigate("apps/manual")
                            },
                        )
                    }

                    composable(
                        route = "apps/presets/{${AppsViewModel.ARG_PRESET_ID}}",
                        arguments = listOf(
                            navArgument(AppsViewModel.ARG_PRESET_ID) { type = NavType.StringType },
                        ),
                    ) {
                        val viewModel: AppsViewModel = hiltViewModel()
                        AppsRoute(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                        )
                    }

                    composable("apps/manual") {
                        val viewModel: AppsViewModel = hiltViewModel()
                        AppsRoute(
                            viewModel = viewModel,
                            onNavigateBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}