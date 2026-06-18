package com.abdoxm.mygympal.ui.screens.activeworkout

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abdoxm.mygympal.data.local.AppDatabase
import com.abdoxm.mygympal.data.model.ExerciseSet
import com.abdoxm.mygympal.data.model.Routine
import com.abdoxm.mygympal.data.model.RoutineExercise
import com.abdoxm.mygympal.data.model.RoutineHistory
import com.abdoxm.mygympal.data.repository.RoutineRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ActiveWorkoutViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RoutineRepository
    
    private val _routine = MutableStateFlow<Routine?>(null)
    val routine: StateFlow<Routine?> = _routine.asStateFlow()

    private val _currentExerciseIndex = MutableStateFlow(0)
    val currentExerciseIndex: StateFlow<Int> = _currentExerciseIndex.asStateFlow()

    private val _completedSets = MutableStateFlow<Map<Int, Set<Int>>>(emptyMap()) // ExerciseIndex -> SetIndexes
    val completedSets: StateFlow<Map<Int, Set<Int>>> = _completedSets.asStateFlow()

    private val _workoutTimeSeconds = MutableStateFlow(0)
    val workoutTimeSeconds: StateFlow<Int> = _workoutTimeSeconds.asStateFlow()

    private val _restTimeSeconds = MutableStateFlow(0)
    val restTimeSeconds: StateFlow<Int> = _restTimeSeconds.asStateFlow()

    private var timerJob: Job? = null
    private var restTimerJob: Job? = null

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RoutineRepository(database.routineDao(), database.routineHistoryDao())
        startWorkoutTimer()
    }

    fun loadRoutine(id: Long) {
        viewModelScope.launch {
            _routine.value = repository.getRoutineById(id)
        }
    }

    private fun startWorkoutTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _workoutTimeSeconds.value += 1
            }
        }
    }

    fun toggleSetCompleted(exerciseIndex: Int, setIndex: Int) {
        val currentSets = _completedSets.value[exerciseIndex] ?: emptySet()
        val newSets = if (currentSets.contains(setIndex)) {
            currentSets - setIndex
        } else {
            startRestTimer(60)
            currentSets + setIndex
        }
        
        _completedSets.value = _completedSets.value + (exerciseIndex to newSets)
    }

    fun toggleExerciseCompleted(exerciseIndex: Int) {
        val routine = _routine.value ?: return
        val currentSets = _completedSets.value[exerciseIndex] ?: emptySet()
        val totalSets = routine.exercises[exerciseIndex].sets.size
        
        val newSets = if (currentSets.size == totalSets) {
            emptySet()
        } else {
            (0 until totalSets).toSet()
        }
        
        _completedSets.value = _completedSets.value + (exerciseIndex to newSets)
    }

    private fun startRestTimer(seconds: Int) {
        _restTimeSeconds.value = seconds
        restTimerJob?.cancel()
        restTimerJob = viewModelScope.launch {
            while (_restTimeSeconds.value > 0) {
                delay(1000)
                _restTimeSeconds.value -= 1
            }
        }
    }

    fun nextExercise() {
        val routine = _routine.value ?: return
        if (_currentExerciseIndex.value < routine.exercises.size - 1) {
            _currentExerciseIndex.value += 1
        }
    }

    fun previousExercise() {
        if (_currentExerciseIndex.value > 0) {
            _currentExerciseIndex.value -= 1
        }
    }

    fun skipRest() {
        _restTimeSeconds.value = 0
        restTimerJob?.cancel()
    }

    fun finishWorkout(onComplete: () -> Unit) {
        val routine = _routine.value ?: return
        val workoutDuration = _workoutTimeSeconds.value
        val completedSetsMap = _completedSets.value

        // Create a snapshot of exercises with only the completed sets
        val completedExercises = routine.exercises.mapIndexed { index, exercise ->
            val doneSetIndexes = completedSetsMap[index] ?: emptySet()
            val doneSets = exercise.sets.filterIndexed { setIndex, _ -> doneSetIndexes.contains(setIndex) }
            exercise.copy(sets = doneSets)
        }.filter { it.sets.isNotEmpty() }

        if (completedExercises.isEmpty()) {
            onComplete()
            return
        }

        val history = RoutineHistory(
            routineName = routine.name,
            completionDate = System.currentTimeMillis(),
            durationSeconds = workoutDuration,
            targetMuscles = routine.targetMuscles,
            exercises = completedExercises
        )

        viewModelScope.launch {
            repository.insertRoutineHistory(history)
            onComplete()
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        restTimerJob?.cancel()
    }
}
