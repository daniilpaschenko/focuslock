package com.example.focuslock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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
                            onCreatePreset = { navController.navigate("apps") },
                        )
                    }

                    composable("apps") {
                        val viewModel: AppsViewModel = hiltViewModel()
                        AppsRoute(viewModel = viewModel)
                    }
                }
            }
        }
    }
}