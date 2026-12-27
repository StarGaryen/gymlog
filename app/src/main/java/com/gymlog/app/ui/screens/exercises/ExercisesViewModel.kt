package com.gymlog.app.ui.screens.exercises

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.Equipment
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.ExerciseHistoryRow
import com.gymlog.app.data.local.MuscleGroup
import com.gymlog.app.data.repository.GymLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExercisesUiState(
    val query: String = "",
    val selectedMuscle: MuscleGroup? = null,
    val selectedEquipment: Equipment? = null,
    val exercises: List<ExerciseEntity> = emptyList()
)

class ExercisesViewModel(private val repository: GymLogRepository) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val muscleFlow = MutableStateFlow<MuscleGroup?>(null)
    private val equipmentFlow = MutableStateFlow<Equipment?>(null)

    val uiState: StateFlow<ExercisesUiState> = combine(
        repository.allExercises,
        queryFlow,
        muscleFlow,
        equipmentFlow
    ) { all, query, muscle, equipment ->
        val filtered = all.filter { ex ->
            val matchesQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true) ||
                ex.primaryMuscle.label.contains(query, ignoreCase = true)
            val matchesMuscle = muscle == null || ex.primaryMuscle == muscle
            val matchesEquipment = equipment == null || ex.equipment == equipment
            matchesQuery && matchesMuscle && matchesEquipment
        }
        ExercisesUiState(
            query = query,
            selectedMuscle = muscle,
            selectedEquipment = equipment,
            exercises = filtered
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExercisesUiState())

    fun setQuery(value: String) { queryFlow.value = value }
    fun toggleMuscle(muscle: MuscleGroup?) {
        muscleFlow.value = if (muscleFlow.value == muscle) null else muscle
    }
    fun toggleEquipment(equipment: Equipment?) {
        equipmentFlow.value = if (equipmentFlow.value == equipment) null else equipment
    }

    fun addCustomExercise(
        name: String,
        primaryMuscle: MuscleGroup,
        equipment: Equipment,
        instructions: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addCustomExercise(
                name = name,
                primaryMuscle = primaryMuscle,
                secondaryMuscles = emptyList(),
                equipment = equipment,
                instructions = instructions
            )
        }
    }

    fun deleteExercise(exercise: ExerciseEntity) {
        viewModelScope.launch { repository.deleteExercise(exercise) }
    }

    fun observeExercise(id: Long): Flow<ExerciseEntity?> = repository.observeExercise(id)
    fun observeHistory(id: Long): Flow<List<ExerciseHistoryRow>> = repository.observeExerciseHistory(id)

    class Factory(private val repository: GymLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ExercisesViewModel(repository) as T
        }
    }
}
