package com.gymlog.app.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.ListAlt
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.gymlog.app.GymLogApp
import com.gymlog.app.data.repository.AppSettings
import com.gymlog.app.ui.screens.active.ActiveWorkoutScreen
import com.gymlog.app.ui.screens.active.ActiveWorkoutViewModel
import com.gymlog.app.ui.screens.diary.DiaryScreen
import com.gymlog.app.ui.screens.diary.DiaryViewModel
import com.gymlog.app.ui.screens.diary.WorkoutDetailScreen
import com.gymlog.app.ui.screens.exercises.ExerciseDetailScreen
import com.gymlog.app.ui.screens.exercises.ExercisesScreen
import com.gymlog.app.ui.screens.exercises.ExercisesViewModel
import com.gymlog.app.ui.screens.progress.ProgressScreen
import com.gymlog.app.ui.screens.progress.ProgressViewModel
import com.gymlog.app.ui.screens.routines.RoutineEditorScreen
import com.gymlog.app.ui.screens.routines.RoutinesScreen
import com.gymlog.app.ui.screens.routines.RoutinesViewModel
import com.gymlog.app.ui.screens.settings.SettingsScreen
import com.gymlog.app.ui.screens.settings.SettingsViewModel

private data class BottomNavTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private object Routes {
    const val DIARY = "diary"
    const val ROUTINES = "routines"
    const val EXERCISES = "exercises"
    const val PROGRESS = "progress"
    const val SETTINGS = "settings"
    const val ACTIVE_WORKOUT = "active/{workoutId}"
    const val WORKOUT_DETAIL = "workout/{workoutId}"
    const val ROUTINE_EDITOR = "routine_editor/{routineId}"
    const val EXERCISE_DETAIL = "exercise/{exerciseId}"

    fun activeWorkout(id: Long) = "active/$id"
    fun workoutDetail(id: Long) = "workout/$id"
    fun routineEditor(id: Long) = "routine_editor/$id"
    fun exerciseDetail(id: Long) = "exercise/$id"
}

private val bottomTabs = listOf(
    BottomNavTab(Routes.DIARY, "Diary", Icons.Rounded.CalendarMonth),
    BottomNavTab(Routes.ROUTINES, "Routines", Icons.Rounded.ListAlt),
    BottomNavTab(Routes.EXERCISES, "Exercises", Icons.Rounded.FitnessCenter),
    BottomNavTab(Routes.PROGRESS, "Progress", Icons.Rounded.ShowChart)
)

@Composable
fun GymLogRoot(
    app: GymLogApp,
    settings: AppSettings,
    onKeepScreenAwakeChanged: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomTabs.map { it.route }

    val diaryVm: DiaryViewModel = viewModel(factory = DiaryViewModel.Factory(app.repository))
    val routinesVm: RoutinesViewModel = viewModel(factory = RoutinesViewModel.Factory(app.repository))
    val exercisesVm: ExercisesViewModel = viewModel(factory = ExercisesViewModel.Factory(app.repository))
    val progressVm: ProgressViewModel = viewModel(factory = ProgressViewModel.Factory(app.repository))
    val settingsVm: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(app.settingsRepository, app.backupManager)
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DIARY,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DIARY) {
                DiaryScreen(
                    viewModel = diaryVm,
                    onStartWorkout = { workoutId ->
                        navController.navigate(Routes.activeWorkout(workoutId))
                    },
                    onWorkoutClick = { workoutId ->
                        navController.navigate(Routes.workoutDetail(workoutId))
                    },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS)
                    }
                )
            }

            composable(Routes.ROUTINES) {
                RoutinesScreen(
                    viewModel = routinesVm,
                    onCreateRoutine = { navController.navigate(Routes.routineEditor(0L)) },
                    onEditRoutine = { id -> navController.navigate(Routes.routineEditor(id)) },
                    onStartWorkout = { workoutId ->
                        navController.navigate(Routes.activeWorkout(workoutId))
                    }
                )
            }

            composable(Routes.EXERCISES) {
                ExercisesScreen(
                    viewModel = exercisesVm,
                    onExerciseClick = { id -> navController.navigate(Routes.exerciseDetail(id)) }
                )
            }

            composable(Routes.PROGRESS) {
                ProgressScreen(viewModel = progressVm)
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    viewModel = settingsVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.ACTIVE_WORKOUT,
                arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
            ) { entry ->
                val workoutId = entry.arguments?.getLong("workoutId") ?: return@composable
                val activeVm: ActiveWorkoutViewModel = viewModel(
                    key = "active_$workoutId",
                    factory = ActiveWorkoutViewModel.Factory(
                        workoutId = workoutId,
                        defaultRestSeconds = settings.defaultRestSeconds,
                        repository = app.repository
                    )
                )
                ActiveWorkoutScreen(
                    viewModel = activeVm,
                    autoStartRestTimer = settings.autoStartRestTimer,
                    keepScreenAwake = settings.keepScreenAwake,
                    onKeepScreenAwakeChanged = onKeepScreenAwakeChanged,
                    onOpenExerciseDetail = { exId ->
                        navController.navigate(Routes.exerciseDetail(exId))
                    },
                    onExit = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.WORKOUT_DETAIL,
                arguments = listOf(navArgument("workoutId") { type = NavType.LongType })
            ) { entry ->
                val workoutId = entry.arguments?.getLong("workoutId") ?: return@composable
                WorkoutDetailScreen(
                    workoutId = workoutId,
                    viewModel = diaryVm,
                    onBack = { navController.popBackStack() },
                    onRepeatStarted = { newId ->
                        navController.navigate(Routes.activeWorkout(newId)) {
                            popUpTo(Routes.DIARY)
                        }
                    }
                )
            }

            composable(
                route = Routes.ROUTINE_EDITOR,
                arguments = listOf(navArgument("routineId") { type = NavType.LongType })
            ) { entry ->
                val routineId = entry.arguments?.getLong("routineId") ?: 0L
                RoutineEditorScreen(
                    routineId = routineId.takeIf { it > 0L },
                    defaultRestSeconds = settings.defaultRestSeconds,
                    viewModel = routinesVm,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.EXERCISE_DETAIL,
                arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
            ) { entry ->
                val exerciseId = entry.arguments?.getLong("exerciseId") ?: return@composable
                ExerciseDetailScreen(
                    exerciseId = exerciseId,
                    viewModel = exercisesVm,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
