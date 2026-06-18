package com.abdoxm.mygympal.data.repository

import com.abdoxm.mygympal.data.model.Exercise
import com.abdoxm.mygympal.data.model.ExerciseType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class ManagerRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val exerciseTypesCollection = firestore.collection("exercise_types")
    private val exercisesCollection = firestore.collection("exercises")

    // Exercise Types CRUD
    fun getExerciseTypes(): Flow<List<ExerciseType>> = callbackFlow {
        val subscription = exerciseTypesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val types = snapshot.documents.mapNotNull { it.toObject(ExerciseType::class.java)?.copy(id = it.id) }
                trySend(types)
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addExerciseType(type: ExerciseType) {
        exerciseTypesCollection.add(type).await()
    }

    suspend fun updateExerciseType(type: ExerciseType) {
        exerciseTypesCollection.document(type.id).set(type).await()
    }

    suspend fun deleteExerciseType(typeId: String) {
        exerciseTypesCollection.document(typeId).delete().await()
    }

    // Exercises CRUD
    fun getExercises(): Flow<List<Exercise>> = callbackFlow {
        val subscription = exercisesCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            if (snapshot != null) {
                val exercises = snapshot.documents.mapNotNull { it.toObject(Exercise::class.java)?.copy(id = it.id) }
                trySend(exercises)
            }
        }
        awaitClose { subscription.remove() }
    }

    suspend fun addExercise(exercise: Exercise) {
        exercisesCollection.add(exercise).await()
    }

    suspend fun updateExercise(exercise: Exercise) {
        exercisesCollection.document(exercise.id).set(exercise).await()
    }

    suspend fun deleteExercise(exerciseId: String) {
        exercisesCollection.document(exerciseId).delete().await()
    }

    suspend fun getExercisesByType(typeId: String): List<Exercise> {
        return exercisesCollection.whereEqualTo("typeId", typeId).get().await()
            .documents.mapNotNull { it.toObject(Exercise::class.java)?.copy(id = it.id) }
    }
}
