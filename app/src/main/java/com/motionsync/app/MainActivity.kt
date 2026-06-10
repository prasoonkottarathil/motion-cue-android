package com.motionsync.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.motionsync.app.overlay.OverlayController
import com.motionsync.app.ui.screens.HomeScreen
import com.motionsync.app.ui.screens.IntroScreen
import com.motionsync.app.ui.theme.MotionCueTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            MotionCueTheme(themeMode = uiState.settings.themeMode) {
                val navController = rememberNavController()
                NavHost(navController = navController, startDestination = INTRO_ROUTE) {
                    composable(INTRO_ROUTE) {
                        IntroScreen(
                            onAnimationComplete = {
                                navController.navigate(HOME_ROUTE) {
                                    launchSingleTop = true
                                    popUpTo(INTRO_ROUTE) {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }
                    composable(HOME_ROUTE) {
                        HomeScreen(
                            uiState = uiState.copy(hasOverlayPermission = OverlayController.hasOverlayPermission(this@MainActivity)),
                            onRequestOverlayPermission = { startActivity(OverlayController.permissionIntent(this@MainActivity)) },
                            onOverlayEnabledChange = { enabled ->
                                viewModel.setOverlayEnabled(enabled)
                                if (enabled && OverlayController.hasOverlayPermission(this@MainActivity)) {
                                    OverlayController.start(this@MainActivity)
                                } else {
                                    OverlayController.stop(this@MainActivity)
                                }
                            },
                            onSettingsChange = viewModel::updateSettings
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshOverlayPermission(OverlayController.hasOverlayPermission(this))
    }

    private companion object {
        const val INTRO_ROUTE = "intro"
        const val HOME_ROUTE = "home"
    }
}
