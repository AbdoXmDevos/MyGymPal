package com.abdoxm.mygympal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routine_history")
data class RoutineHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineName: String,
    val completionDate: Long, // Timestamp
    val durationSeconds: Int,
    val targetMuscles: Set<BodyPart>,
    val exercises: List<RoutineExercise>
)
