package com.abdoxm.mygympal.ui.screens.createroutine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdoxm.mygympal.data.model.BodyPart
import com.abdoxm.mygympal.data.model.Day
import com.abdoxm.mygympal.data.model.Routine
import com.abdoxm.mygympal.data.repository.RoutineRepository
import kotlinx.coroutines.launch

class CreateRoutineViewModel(private val repository: RoutineRepository) : ViewModel() {
    var routineName by mutableStateOf("")
        private set

    var selectedDay by mutableStateOf<Day?>(null)
        private set

    var replaceDay by mutableStateOf<Day?>(null)
        private set

    var selectedBodyParts by mutableStateOf(setOf<BodyPart>())
        private set

    fun onNameChange(newName: String) {
        routineName = newName
    }

    fun onDayToggle(day: Day?) {
        selectedDay = day
    }

    fun onReplaceDayToggle(day: Day?) {
        replaceDay = day
    }

    fun onPartToggle(part: BodyPart) {
        selectedBodyParts = if (selectedBodyParts.contains(part)) {
            selectedBodyParts - part
        } else {
            selectedBodyParts + part
        }
    }

    fun saveRoutine(onSuccess: () -> Unit) {
        val routine = Routine(
            name = routineName,
            trainingDay = selectedDay,
            replaceDay = replaceDay,
            targetMuscles = selectedBodyParts
        )
        viewModelScope.launch {
            repository.insertRoutine(routine)
            onSuccess()
        }
    }
}
