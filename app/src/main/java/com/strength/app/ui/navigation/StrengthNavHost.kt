package com.strength.app.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.strength.app.di.AppContainer
import com.strength.app.ui.screens.history.HistoryScreen
import com.strength.app.ui.screens.history.HistoryViewModel
import com.strength.app.ui.screens.history.SessionDetailScreen
import com.strength.app.ui.screens.history.SessionDetailViewModel
import com.strength.app.ui.screens.progress.ProgressScreen
import com.strength.app.ui.screens.progress.ProgressViewModel
import com.strength.app.ui.screens.settings.ExerciseCatalogScreen
import com.strength.app.ui.screens.settings.ExerciseCatalogViewModel
import com.strength.app.ui.screens.settings.SettingsScreen
import com.strength.app.ui.screens.settings.SettingsViewModel
import com.strength.app.ui.screens.template_editor.TemplateEditorScreen
import com.strength.app.ui.screens.template_editor.TemplateEditorViewModel
import com.strength.app.ui.screens.train.TrainScreen
import com.strength.app.ui.screens.train.TrainViewModel
import com.strength.app.ui.screens.workout.ActiveWorkoutScreen
import com.strength.app.ui.screens.workout.ActiveWorkoutViewModel

@Composable
fun StrengthNavHost(
    navController: NavHostController,
    container: AppContainer,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Train,
        modifier = modifier.fillMaxSize()
    ) {
        composable<Screen.Train> {
            val viewModel = remember {
                TrainViewModel(
                    templateRepository = container.templateRepository,
                    workoutRepository = container.workoutRepository,
                    exerciseRepository = container.exerciseRepository,
                    jsonBackupManager = container.jsonBackupManager
                )
            }
            TrainScreen(
                viewModel = viewModel,
                onNavigateToActiveWorkout = { id ->
                    navController.navigate(Screen.ActiveWorkout(sessionId = id))
                },
                onNavigateToTemplateEditor = { id ->
                    navController.navigate(Screen.TemplateEditor(templateId = id))
                }
            )
        }

        composable<Screen.History> {
            val viewModel = remember {
                HistoryViewModel(workoutRepository = container.workoutRepository)
            }
            HistoryScreen(
                viewModel = viewModel,
                onNavigateToSessionDetail = { id ->
                    navController.navigate(Screen.SessionDetail(sessionId = id))
                }
            )
        }

        composable<Screen.Progress> {
            val viewModel = remember {
                ProgressViewModel(
                    workoutRepository = container.workoutRepository,
                    exerciseRepository = container.exerciseRepository
                )
            }
            ProgressScreen(viewModel = viewModel)
        }

        composable<Screen.Settings> {
            val viewModel = remember {
                SettingsViewModel(
                    database = container.database,
                    userPreferencesRepository = container.userPreferencesRepository,
                    exerciseRepository = container.exerciseRepository,
                    templateRepository = container.templateRepository,
                    workoutRepository = container.workoutRepository,
                    jsonBackupManager = container.jsonBackupManager
                )
            }
            SettingsScreen(
                viewModel = viewModel,
                onNavigateToExerciseCatalog = {
                    navController.navigate(Screen.ExerciseCatalog)
                }
            )
        }

        composable<Screen.ActiveWorkout> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.ActiveWorkout>()
            val viewModel = remember(route.sessionId) {
                ActiveWorkoutViewModel(
                    workoutRepository = container.workoutRepository,
                    exerciseRepository = container.exerciseRepository,
                    userPreferencesRepository = container.userPreferencesRepository
                )
            }
            ActiveWorkoutScreen(
                viewModel = viewModel,
                exerciseRepository = container.exerciseRepository,
                onMinimize = {
                    navController.popBackStack()
                },
                onFinished = { finishedId ->
                    if (finishedId != null) {
                        // Al terminar, mostrar el resumen de la sesión recién guardada.
                        navController.navigate(Screen.SessionDetail(sessionId = finishedId)) {
                            popUpTo(Screen.Train) { inclusive = false }
                        }
                    } else {
                        navController.popBackStack(Screen.Train, inclusive = false)
                    }
                }
            )
        }

        composable<Screen.SessionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.SessionDetail>()
            val viewModel = remember(route.sessionId) {
                SessionDetailViewModel(
                    sessionId = route.sessionId,
                    workoutRepository = container.workoutRepository
                )
            }
            SessionDetailScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onNavigateToActiveWorkout = { id ->
                    navController.navigate(Screen.ActiveWorkout(sessionId = id)) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Screen.TemplateEditor> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.TemplateEditor>()
            val viewModel = remember(route.templateId) {
                TemplateEditorViewModel(
                    templateId = route.templateId,
                    templateRepository = container.templateRepository,
                    exerciseRepository = container.exerciseRepository
                )
            }
            TemplateEditorScreen(
                viewModel = viewModel,
                exerciseRepository = container.exerciseRepository,
                onBack = { navController.popBackStack() }
            )
        }

        composable<Screen.ExerciseCatalog> {
            val viewModel = remember {
                ExerciseCatalogViewModel(exerciseRepository = container.exerciseRepository)
            }
            ExerciseCatalogScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
