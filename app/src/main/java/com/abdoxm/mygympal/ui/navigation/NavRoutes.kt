package com.abdoxm.mygympal.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object History : Screen("history")
    object Manager : Screen("manager")
    object Settings : Screen("settings")
    object CreateRoutine : Screen("create_routine")
    object RoutineDetail : Screen("routine_detail/{routineId}") {
        fun createRoute(routineId: String) = "routine_detail/$routineId"
    }

    object ExerciseTypes : Screen("exercise_types")
    object Exercises : Screen("exercises")
    object AddEditExercise : Screen("add_edit_exercise?exerciseId={exerciseId}") {
        fun createRoute(exerciseId: String? = null) = if (exerciseId != null) "add_edit_exercise?exerciseId=$exerciseId" else "add_edit_exercise"
    }
    object ExerciseDetail : Screen("exercise_detail/{exerciseId}") {
        fun createRoute(exerciseId: String) = "exercise_detail/$exerciseId"
    }
    object ActiveWorkout : Screen("active_workout/{routineId}") {
        fun createRoute(routineId: String) = "active_workout/$routineId"
    }
}