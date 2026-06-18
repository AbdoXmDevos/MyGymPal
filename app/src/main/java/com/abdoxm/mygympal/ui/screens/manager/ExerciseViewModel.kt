package com.abdoxm.mygympal.ui.screens.manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Exercise
import com.abdoxm.mygympal.data.model.ExerciseType
import com.abdoxm.mygympal.data.repository.ManagerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExerciseViewModel(
    private val repository: ManagerRepository = ManagerRepository()
) : ViewModel() {

    private val _selectedBodyPart = MutableStateFlow<BodyPart?>(null)
    val selectedBodyPart: StateFlow<BodyPart?> = _selectedBodyPart.asStateFlow()

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    private val _loading = MutableStateFlow(true)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExerciseUiState> = combine(
        _exercises,
        _selectedBodyPart,
        _loading,
        _error
    ) { exercises, selectedPart, loading, error ->
        when {
            loading -> ExerciseUiState.Loading
            error != null -> ExerciseUiState.Error(error)
            else -> {
                val filteredExercises = if (selectedPart == null) {
                    exercises
                } else {
                    exercises.filter { it.targetedBodyParts.contains(selectedPart) }
                }
                ExerciseUiState.Success(filteredExercises)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExerciseUiState.Loading)

    private val _exerciseTypes = MutableStateFlow<List<ExerciseType>>(emptyList())
    val exerciseTypes: StateFlow<List<ExerciseType>> = _exerciseTypes.asStateFlow()

    init {
        loadExercises()
        loadExerciseTypes()
    }

    private fun loadExercises() {
        viewModelScope.launch {
            repository.getExercises()
                .onStart { _loading.value = true }
                .catch { e -> 
                    _error.value = e.message ?: "Unknown error"
                    _loading.value = false
                }
                .collect { exercises -> 
                    _exercises.value = exercises
                    _loading.value = false
                    _error.value = null
                }
        }
    }

    private fun loadExerciseTypes() {
        viewModelScope.launch {
            repository.getExerciseTypes()
                .catch { /* handle error */ }
                .collect { types -> _exerciseTypes.value = types }
        }
    }

    fun selectBodyPart(bodyPart: BodyPart?) {
        _selectedBodyPart.value = bodyPart
    }

    fun addExercise(exercise: Exercise) {
        viewModelScope.launch {
            try {
                repository.addExercise(exercise)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateExercise(exercise: Exercise) {
        viewModelScope.launch {
            try {
                repository.updateExercise(exercise)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteExercise(exerciseId: String) {
        viewModelScope.launch {
            try {
                repository.deleteExercise(exerciseId)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun getExerciseById(id: String): Exercise? {
        val state = uiState.value
        return if (state is ExerciseUiState.Success) {
            state.exercises.find { it.id == id }
        } else {
            null
        }
    }
}

sealed class ExerciseUiState {
    object Loading : ExerciseUiState()
    data class Success(val exercises: List<Exercise>) : ExerciseUiState()
    data class Error(val message: String) : ExerciseUiState()
}
