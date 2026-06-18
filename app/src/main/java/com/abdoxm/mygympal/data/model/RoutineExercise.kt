package com.abdoxm.mygympal.data.model

data class ExerciseSet(
    val weight: Double = 0.0,
    val reps: Int = 0
)

data class RoutineExercise(
    val exerciseId: String = "",
    val exerciseTitle: String = "",
    val exerciseImageUrl: String? = null,
    val sets: List<ExerciseSet> = emptyList()
)
