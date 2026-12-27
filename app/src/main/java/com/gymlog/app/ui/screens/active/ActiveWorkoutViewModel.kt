package com.gymlog.app.ui.screens.active

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.Equipment
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.MuscleGroup
import com.gymlog.app.data.local.SetType
import com.gymlog.app.data.local.WorkoutEntity
import com.gymlog.app.data.local.WorkoutSetEntity
import com.gymlog.app.data.local.WorkoutSetWithExercise
import com.gymlog.app.data.repository.FinishWorkoutResult
import com.gymlog.app.data.repository.GymLogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ExerciseGroupInWorkout(
    val exerciseId: Long,
    val exerciseName: String,
    val primaryMuscle: MuscleGroup,
    val equipment: Equipment,
    val sets: List<WorkoutSetWithExercise>,
    val previousSets: List<WorkoutSetEntity>,
    val restSeconds: Int
)

class ActiveWorkoutViewModel(
    private val workoutId: Long,
    private val defaultRestSeconds: Int,
    private val repository: GymLogRepository
) : ViewModel() {

    val workout: StateFlow<WorkoutEntity?> = repository.observeWorkout(workoutId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allExercises: StateFlow<List<ExerciseEntity>> = repository.allExercises
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _groups = MutableStateFlow<List<ExerciseGroupInWorkout>>(emptyList())
    val groups: StateFlow<List<ExerciseGroupInWorkout>> = _groups.asStateFlow()

    private val previousCache = mutableMapOf<Long, List<WorkoutSetEntity>>()
    private val restSecondsByExercise = mutableMapOf<Long, Int>()

    init {
        viewModelScope.launch {
            val w = repository.getWorkoutById(workoutId)
            if (w?.routineId != null) {
                repository.getRoutineExercisesOnce(w.routineId).forEach { re ->
                    restSecondsByExercise[re.exerciseId] = re.restSeconds
                }
            }
            repository.observeWorkoutSets(workoutId).collect { flatSets ->
                val ordered = linkedMapOf<Long, MutableList<WorkoutSetWithExercise>>()
                flatSets.forEach { s ->
                    ordered.getOrPut(s.exerciseId) { mutableListOf() }.add(s)
                }
                val built = ordered.map { (exerciseId, sets) ->
                    val prev = previousCache.getOrPut(exerciseId) {
                        repository.getPreviousSets(exerciseId, excludeWorkoutId = workoutId)
                    }
                    val first = sets.first()
                    ExerciseGroupInWorkout(
                        exerciseId = exerciseId,
                        exerciseName = first.exerciseName,
                        primaryMuscle = first.primaryMuscle,
                        equipment = first.equipment,
                        sets = sets.sortedBy { it.setOrder },
                        previousSets = prev,
                        restSeconds = restSecondsByExercise[exerciseId] ?: defaultRestSeconds
                    )
                }
                _groups.value = built
            }
        }
    }

    fun updateSet(set: WorkoutSetWithExercise, weightKg: Double, reps: Int, completed: Boolean, setType: SetType = set.setType) {
        viewModelScope.launch {
            repository.updateSet(
                WorkoutSetEntity(
                    id = set.id,
                    workoutId = set.workoutId,
                    exerciseId = set.exerciseId,
                    setOrder = set.setOrder,
                    setType = setType,
                    weightKg = weightKg.coerceAtLeast(0.0),
                    reps = reps.coerceAtLeast(0),
                    isCompleted = completed,
                    isPr = set.isPr
                )
            )
        }
    }

    fun addSet(exerciseId: Long) {
        viewModelScope.launch { repository.addSetToExercise(workoutId, exerciseId) }
    }

    fun deleteSet(setId: Long) {
        viewModelScope.launch { repository.deleteSet(setId, workoutId) }
    }

    fun addExercise(exerciseId: Long) {
        viewModelScope.launch { repository.addExerciseToWorkout(workoutId, exerciseId) }
    }

    fun removeExercise(exerciseId: Long) {
        viewModelScope.launch { repository.removeExerciseFromWorkout(workoutId, exerciseId) }
    }

    fun swapExercise(oldExerciseId: Long, newExerciseId: Long) {
        viewModelScope.launch {
            previousCache.remove(newExerciseId)
            repository.swapExerciseInWorkout(workoutId, oldExerciseId, newExerciseId)
        }
    }

    fun updateWorkoutNameAndNotes(name: String, notes: String) {
        viewModelScope.launch { repository.updateWorkoutMeta(workoutId, name, notes) }
    }

    fun createCustomExercise(name: String, muscle: MuscleGroup, eq: Equipment, instructions: String) {
        viewModelScope.launch {
            repository.addCustomExercise(name, muscle, emptyList(), eq, instructions)
        }
    }

    fun finishWorkout(onFinished: (FinishWorkoutResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.finishWorkout(workoutId)
            onFinished(result)
        }
    }

    fun discardWorkout(onDiscarded: () -> Unit) {
        viewModelScope.launch {
            repository.discardWorkout(workoutId)
            onDiscarded()
        }
    }

    class Factory(
        private val workoutId: Long,
        private val defaultRestSeconds: Int,
        private val repository: GymLogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ActiveWorkoutViewModel(workoutId, defaultRestSeconds, repository) as T
        }
    }
}
