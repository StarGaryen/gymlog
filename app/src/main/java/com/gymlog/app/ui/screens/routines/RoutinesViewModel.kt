package com.gymlog.app.ui.screens.routines

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.Equipment
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.MuscleGroup
import com.gymlog.app.data.local.RoutineEntity
import com.gymlog.app.data.local.RoutineExerciseWithDetails
import com.gymlog.app.data.repository.GymLogRepository
import com.gymlog.app.data.repository.RoutineExerciseInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RoutinesViewModel(private val repository: GymLogRepository) : ViewModel() {

    val routines: StateFlow<List<RoutineEntity>> = repository.allRoutines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExercises: StateFlow<List<ExerciseEntity>> = repository.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseWithDetails>> =
        repository.observeRoutineExercises(routineId)

    suspend fun getRoutineById(id: Long): RoutineEntity? = repository.getRoutineById(id)

    suspend fun getRoutineExercisesOnce(id: Long): List<RoutineExerciseWithDetails> =
        repository.getRoutineExercisesOnce(id)

    fun saveRoutine(
        id: Long?,
        name: String,
        notes: String,
        dayOfWeek: Int?,
        exercises: List<RoutineExerciseInput>,
        onSaved: (Long) -> Unit
    ) {
        viewModelScope.launch {
            val savedId = repository.saveRoutine(id, name, notes, dayOfWeek, exercises)
            onSaved(savedId)
        }
    }

    fun duplicateRoutine(routine: RoutineEntity) {
        viewModelScope.launch { repository.duplicateRoutine(routine) }
    }

    fun deleteRoutine(routine: RoutineEntity) {
        viewModelScope.launch { repository.deleteRoutine(routine) }
    }

    fun startRoutine(routineId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val workoutId = repository.startWorkoutFromRoutine(routineId)
            onStarted(workoutId)
        }
    }

    fun createCustomExercise(
        name: String,
        muscle: MuscleGroup,
        equipment: Equipment,
        instructions: String
    ) {
        viewModelScope.launch {
            repository.addCustomExercise(name, muscle, emptyList(), equipment, instructions)
        }
    }

    class Factory(private val repository: GymLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RoutinesViewModel(repository) as T
        }
    }
}
