package com.dojoflow.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.dojoflow.app.ui.DojoViewModelFactory
import com.dojoflow.app.ui.editor.ExerciseEditorScreen
import com.dojoflow.app.ui.editor.ExerciseEditorViewModel
import com.dojoflow.app.ui.library.ExerciseDetailScreen
import com.dojoflow.app.ui.library.LibraryScreen
import com.dojoflow.app.ui.library.LibraryViewModel
import com.dojoflow.app.ui.planner.PlannerScreen
import com.dojoflow.app.ui.planner.PlannerViewModel
import com.dojoflow.app.ui.player.WorkoutPlayerScreen
import com.dojoflow.app.ui.player.WorkoutPlayerViewModel
import com.dojoflow.app.ui.progress.ProgressScreen
import com.dojoflow.app.ui.progress.ProgressViewModel
import java.time.LocalDate

sealed class TopTab(val route: String, val label: String, val icon: ImageVector) {
    data object Planner : TopTab("planner", "Planner", Icons.Rounded.CalendarMonth)
    data object Library : TopTab("library", "Library", Icons.Rounded.FitnessCenter)
    data object TodayWorkout : TopTab("today_workout", "Train", Icons.Rounded.PlayCircle)
    data object Progress : TopTab("progress", "Streaks", Icons.Rounded.LocalFireDepartment)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DojoAppShell(
    factory: DojoViewModelFactory,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val plannerVm: PlannerViewModel = viewModel(factory = factory)
    val libraryVm: LibraryViewModel = viewModel(factory = factory)
    val editorVm: ExerciseEditorViewModel = viewModel(factory = factory)
    val playerVm: WorkoutPlayerViewModel = viewModel(factory = factory)
    val progressVm: ProgressViewModel = viewModel(factory = factory)

    val topRoutes = setOf(TopTab.Planner.route, TopTab.Library.route, TopTab.Progress.route)
    val showChrome = currentRoute in topRoutes

    Scaffold(
        topBar = {
            if (showChrome) {
                TopAppBar(
                    title = { Text("DojoFlow") },
                    actions = {
                        IconButton(onClick = onToggleTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle Theme"
                            )
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showChrome) {
                NavigationBar {
                    listOf(
                        TopTab.Planner,
                        TopTab.Library,
                        TopTab.TodayWorkout,
                        TopTab.Progress
                    ).forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab == TopTab.TodayWorkout) {
                                    val today = LocalDate.now().dayOfWeek.value
                                    navController.navigate("workout/$today")
                                } else {
                                    navController.navigate(tab.route) {
                                        popUpTo(TopTab.Planner.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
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
            startDestination = TopTab.Planner.route,
            enterTransition = { fadeIn() + slideInHorizontally { it / 16 } },
            exitTransition = { fadeOut() },
            popEnterTransition = { fadeIn() },
            popExitTransition = { fadeOut() + slideOutHorizontally { it / 16 } },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TopTab.Planner.route) {
                PlannerScreen(
                    viewModel = plannerVm,
                    onStartWorkout = { day -> navController.navigate("workout/$day") },
                    onOpenExerciseDetail = { id -> navController.navigate("exercise/$id") }
                )
            }
            composable(TopTab.Library.route) {
                LibraryScreen(
                    viewModel = libraryVm,
                    onOpenExercise = { id -> navController.navigate("exercise/$id") },
                    onCreateExercise = { navController.navigate("editor") }
                )
            }
            composable(TopTab.Progress.route) {
                ProgressScreen(viewModel = progressVm)
            }
            composable(
                route = "exercise/{exerciseId}",
                arguments = listOf(navArgument("exerciseId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("exerciseId") ?: 0L
                ExerciseDetailScreen(
                    exerciseId = id,
                    libraryViewModel = libraryVm,
                    onBack = { navController.popBackStack() },
                    onEdit = { editId -> navController.navigate("editor?exerciseId=$editId") },
                    onAddToDay = { day, ex -> plannerVm.addExerciseToDay(day, ex) }
                )
            }
            composable(
                route = "editor?exerciseId={exerciseId}",
                arguments = listOf(
                    navArgument("exerciseId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { entry ->
                val rawId = entry.arguments?.getLong("exerciseId") ?: -1L
                ExerciseEditorScreen(
                    exerciseId = if (rawId > 0L) rawId else null,
                    viewModel = editorVm,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(
                route = "workout/{dayOfWeek}",
                arguments = listOf(navArgument("dayOfWeek") { type = NavType.IntType })
            ) { entry ->
                val day = entry.arguments?.getInt("dayOfWeek") ?: LocalDate.now().dayOfWeek.value
                WorkoutPlayerScreen(
                    dayOfWeek = day,
                    viewModel = playerVm,
                    onExit = { navController.popBackStack() }
                )
            }
        }
    }
}
