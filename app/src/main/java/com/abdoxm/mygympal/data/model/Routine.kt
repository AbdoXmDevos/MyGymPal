package com.abdoxm.mygympal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val trainingDay: Day?,
    val replaceDay: Day?,
    val targetMuscles: Set<BodyPart>,
    val exercises: List<RoutineExercise> = emptyList()
)
