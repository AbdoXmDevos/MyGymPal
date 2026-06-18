package com.abdoxm.mygympal.ui.screens.routinedetail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abdoxm.mygympal.data.local.AppDatabase
import com.abdoxm.mygympal.data.model.Routine
import com.abdoxm.mygympal.data.model.RoutineExercise
import com.abdoxm.mygympal.data.repository.RoutineRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RoutineDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RoutineRepository
    
    private val _routine = MutableStateFlow<Routine?>(null)
    val routine: StateFlow<Routine?> = _routine.asStateFlow()

    private var updateJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RoutineRepository(database.routineDao(), database.routineHistoryDao())
    }

    fun loadRoutine(id: Long) {
        viewModelScope.launch {
            _routine.value = repository.getRoutineById(id)
        }
    }

    fun addExerciseToRoutine(routineExercise: RoutineExercise) {
        val currentRoutine = _routine.value ?: return
        val updatedExercises = currentRoutine.exercises + routineExercise
        val updatedRoutine = currentRoutine.copy(exercises = updatedExercises)
        
        _routine.value = updatedRoutine
        
        viewModelScope.launch {
            repository.updateRoutine(updatedRoutine)
        }
    }

    fun updateExerciseSets(exerciseId: String, sets: List<com.abdoxm.mygympal.data.model.ExerciseSet>) {
        val currentRoutine = _routine.value ?: return
        val updatedExercises = currentRoutine.exercises.map {
            if (it.exerciseId == exerciseId) it.copy(sets = sets) else it
        }
        val updatedRoutine = currentRoutine.copy(exercises = updatedExercises)
        
        _routine.value = updatedRoutine

        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            delay(500) // Debounce DB update to avoid lag and excessive writes
            repository.updateRoutine(updatedRoutine)
        }
    }

    fun removeExerciseFromRoutine(exerciseId: String) {
        val currentRoutine = _routine.value ?: return
        val updatedExercises = currentRoutine.exercises.filter { it.exerciseId != exerciseId }
        val updatedRoutine = currentRoutine.copy(exercises = updatedExercises)
        
        _routine.value = updatedRoutine

        viewModelScope.launch {
            repository.updateRoutine(updatedRoutine)
        }
    }

    fun moveExercise(fromIndex: Int, toIndex: Int) {
        val currentRoutine = _routine.value ?: return
        val updatedExercises = currentRoutine.exercises.toMutableList()
        if (fromIndex !in updatedExercises.indices || toIndex !in updatedExercises.indices) return
        
        val item = updatedExercises.removeAt(fromIndex)
        updatedExercises.add(toIndex, item)
        
        val updatedRoutine = currentRoutine.copy(exercises = updatedExercises)
        _routine.value = updatedRoutine

        updateJob?.cancel()
        updateJob = viewModelScope.launch {
            delay(500)
            repository.updateRoutine(updatedRoutine)
        }
    }
}
