package com.strength.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.strength.app.data.preferences.AppThemeMode
import com.strength.app.data.preferences.UserPreferences
import com.strength.app.service.RestTimerManager
import com.strength.app.ui.components.ActiveWorkoutBanner
import com.strength.app.ui.navigation.BottomTab
import com.strength.app.ui.navigation.Screen
import com.strength.app.ui.navigation.StrengthBottomBar
import com.strength.app.ui.navigation.StrengthNavHost
import com.strength.app.ui.theme.AmoledBlack
import com.strength.app.ui.theme.StrengthTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        // La app es siempre oscura: iconos claros en las barras del sistema.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val app = application as StrengthApplication
        val container = app.container

        setContent {
            val preferences by container.userPreferencesRepository
                .userPreferencesFlow
                .collectAsState(initial = UserPreferences())
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (preferences.themeMode) {
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
                AppThemeMode.SYSTEM -> systemDark
            }

            LaunchedEffect(useDarkTheme) {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            StrengthTheme(darkTheme = useDarkTheme) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Request POST_NOTIFICATIONS permission on Android 13+
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { _ -> }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            this@MainActivity,
                            Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!hasPermission) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                }

                val activeSessionWithSets by container.workoutRepository
                    .getActiveSessionWithSetsFlow()
                    .collectAsState(initial = null)

                val timerState by RestTimerManager.timerState.collectAsState()

                val isCurrentRouteActiveWorkout = currentRoute?.contains("ActiveWorkout") == true
                val isBottomTabRoute = BottomTab.entries.any { tab ->
                    currentRoute?.contains(tab.route::class.simpleName ?: "") == true
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = AmoledBlack,
                    bottomBar = {
                        Column(modifier = Modifier.fillMaxWidth().background(AmoledBlack)) {
                            // Floating banner persistent above BottomBar
                            val hasActiveSession = activeSessionWithSets != null && !isCurrentRouteActiveWorkout
                            if (hasActiveSession) {
                                val active = activeSessionWithSets!!
                                val s = active.session
                                val sets = active.setsWithExercise
                                ActiveWorkoutBanner(
                                    visible = true,
                                    sessionName = s.name,
                                    startedAt = s.startedAt,
                                    timerState = timerState,
                                    completedSets = sets.count { it.set.isCompleted },
                                    totalSets = sets.size,
                                    onClick = {
                                        navController.navigate(Screen.ActiveWorkout(sessionId = s.id)) {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }

                            if (isBottomTabRoute) {
                                StrengthBottomBar(
                                    currentRoute = currentRoute,
                                    onNavigateToTab = { screen ->
                                        navController.navigate(screen) {
                                            popUpTo(Screen.Train) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        StrengthNavHost(
                            navController = navController,
                            container = container
                        )
                    }
                }
            }
        }
    }
}
