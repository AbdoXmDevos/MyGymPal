package com.abdoxm.mygympal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.abdoxm.mygympal.ui.screens.activeworkout.ActiveWorkoutScreen
import com.abdoxm.mygympal.ui.screens.createroutine.CreateRoutineScreen
import com.abdoxm.mygympal.ui.screens.history.RoutineHistoryScreen
import com.abdoxm.mygympal.ui.screens.home.HomeScreen
import com.abdoxm.mygympal.ui.screens.manager.*
import com.abdoxm.mygympal.ui.screens.routinedetail.RoutineDetailScreen
import com.abdoxm.mygympal.ui.screens.settings.SettingsScreen
import com.abdoxm.mygympal.ui.screens.splash.SplashScreen



@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onSplashFinished = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Home.route) {
            HomeScreen(
                onRoutineClick = { routineId ->
                    navController.navigate(Screen.RoutineDetail.createRoute(routineId))
                },
                onCreateRoutineClick = {
                    navController.navigate(Screen.CreateRoutine.route)
                }
            )
        }
        composable(Screen.Manager.route) {
            ManagerScreen(
                onNavigateToExerciseTypes = { navController.navigate(Screen.ExerciseTypes.route) },
                onNavigateToExercises = { navController.navigate(Screen.Exercises.route) }
            )
        }
        composable(Screen.ExerciseTypes.route) {
            ExerciseTypeListScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Exercises.route) {
            ExerciseListScreen(
                onBack = { navController.popBackStack() },
                onAddExercise = { navController.navigate(Screen.AddEditExercise.createRoute()) },
                onExerciseClick = { id -> navController.navigate(Screen.ExerciseDetail.createRoute(id)) }
            )
        }
        composable(Screen.AddEditExercise.route) { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId")
            AddEditExerciseScreen(
                exerciseId = exerciseId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Screen.ExerciseDetail.route) { backStackEntry ->
            val exerciseId = backStackEntry.arguments?.getString("exerciseId") ?: ""
            ExerciseDetailScreen(
                exerciseId = exerciseId,
                onBack = { navController.popBackStack() },
                onEditExercise = { id -> navController.navigate(Screen.AddEditExercise.createRoute(id)) }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
        composable(Screen.History.route) {
            RoutineHistoryScreen()
        }
        composable(Screen.CreateRoutine.route) {
            CreateRoutineScreen(onBack = {
                navController.popBackStack()
            })
        }
        composable(Screen.RoutineDetail.route) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString("routineId") ?: ""
            RoutineDetailScreen(
                routineId = routineId,
                onBack = { navController.popBackStack() },
                onStartRoutine = { id -> navController.navigate(Screen.ActiveWorkout.createRoute(id)) }
            )
        }
        composable(Screen.ActiveWorkout.route) { backStackEntry ->
            val routineId = backStackEntry.arguments?.getString("routineId") ?: ""
            ActiveWorkoutScreen(
                routineId = routineId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
