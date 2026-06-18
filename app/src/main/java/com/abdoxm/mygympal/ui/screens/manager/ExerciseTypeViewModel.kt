package com.abdoxm.mygympal.ui.screens.manager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.ExerciseType
import com.abdoxm.mygympal.data.repository.ManagerRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ExerciseTypeViewModel(
    private val repository: ManagerRepository = ManagerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExerciseTypeUiState>(ExerciseTypeUiState.Loading)
    val uiState: StateFlow<ExerciseTypeUiState> = _uiState.asStateFlow()

    init {
        loadExerciseTypes()
    }

    private fun loadExerciseTypes() {
        viewModelScope.launch {
            repository.getExerciseTypes()
                .catch { e -> _uiState.value = ExerciseTypeUiState.Error(e.message ?: "Unknown error") }
                .collect { types -> _uiState.value = ExerciseTypeUiState.Success(types) }
        }
    }

    fun addExerciseType(name: String, bodyParts: List<BodyPart>, iconUrl: String?) {
        viewModelScope.launch {
            try {
                repository.addExerciseType(ExerciseType(name = name, bodyParts = bodyParts, iconUrl = iconUrl))
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateExerciseType(type: ExerciseType) {
        viewModelScope.launch {
            try {
                repository.updateExerciseType(type)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun deleteExerciseType(typeId: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val exercises = repository.getExercisesByType(typeId)
                if (exercises.isNotEmpty()) {
                    onError("Cannot delete type with associated exercises")
                } else {
                    repository.deleteExerciseType(typeId)
                    onSuccess()
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to delete")
            }
        }
    }
}

sealed class ExerciseTypeUiState {
    object Loading : ExerciseTypeUiState()
    data class Success(val types: List<ExerciseType>) : ExerciseTypeUiState()
    data class Error(val message: String) : ExerciseTypeUiState()
}
