package com.gymlog.app.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.RoutineEntity
import com.gymlog.app.data.local.WorkoutEntity
import com.gymlog.app.data.local.WorkoutSetWithExercise
import com.gymlog.app.data.local.WorkoutSummaryRow
import com.gymlog.app.data.repository.GymLogRepository
import com.gymlog.app.util.epochMillisToLocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DiaryUiState(
    val workouts: List<WorkoutSummaryRow> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val todayRoutine: RoutineEntity? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val workoutDates: Set<LocalDate> = emptySet(),
    val streakDays: Int = 0,
    val inProgressWorkout: WorkoutEntity? = null
)

class DiaryViewModel(private val repository: GymLogRepository) : ViewModel() {

    private val selectedDateFlow = MutableStateFlow(LocalDate.now())
    private val _inProgress = MutableStateFlow<WorkoutEntity?>(null)

    val uiState: StateFlow<DiaryUiState> = combine(
        repository.finishedWorkouts,
        repository.allRoutines,
        selectedDateFlow,
        _inProgress
    ) { workouts, routines, selectedDate, inProgress ->
        val dates = workouts.map { epochMillisToLocalDate(it.startedAt) }.toSet()
        val todayDow = LocalDate.now().dayOfWeek.value // 1=Mon..7=Sun
        val todayRoutine = routines.firstOrNull { it.dayOfWeek == todayDow } ?: routines.firstOrNull()
        DiaryUiState(
            workouts = workouts,
            routines = routines,
            todayRoutine = todayRoutine,
            selectedDate = selectedDate,
            workoutDates = dates,
            streakDays = computeStreakWeeks(dates),
            inProgressWorkout = inProgress
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiaryUiState())

    init {
        refreshInProgress()
    }

    fun refreshInProgress() {
        viewModelScope.launch {
            _inProgress.value = repository.getInProgressWorkout()
        }
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = date
    }

    fun startEmptyWorkout(onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.startEmptyWorkout()
            _inProgress.value = repository.getInProgressWorkout()
            onStarted(id)
        }
    }

    fun startRoutineWorkout(routineId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.startWorkoutFromRoutine(routineId)
            _inProgress.value = repository.getInProgressWorkout()
            onStarted(id)
        }
    }

    fun repeatWorkout(sourceWorkoutId: Long, onStarted: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.repeatWorkout(sourceWorkoutId)
            _inProgress.value = repository.getInProgressWorkout()
            onStarted(id)
        }
    }

    fun deleteWorkout(workoutId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.discardWorkout(workoutId)
            onDeleted()
        }
    }

    fun observeWorkout(workoutId: Long): Flow<WorkoutEntity?> = repository.observeWorkout(workoutId)

    fun observeWorkoutSets(workoutId: Long): Flow<List<WorkoutSetWithExercise>> =
        repository.observeWorkoutSets(workoutId)

    fun updateSetValue(set: WorkoutSetWithExercise, weightKg: Double, reps: Int) {
        viewModelScope.launch {
            repository.updateSet(
                com.gymlog.app.data.local.WorkoutSetEntity(
                    id = set.id,
                    workoutId = set.workoutId,
                    exerciseId = set.exerciseId,
                    setOrder = set.setOrder,
                    setType = set.setType,
                    weightKg = weightKg.coerceAtLeast(0.0),
                    reps = reps.coerceAtLeast(0),
                    isCompleted = set.isCompleted,
                    isPr = set.isPr
                )
            )
        }
    }

    private fun computeStreakWeeks(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        // Count consecutive days ending today or yesterday
        val today = LocalDate.now()
        var cursor = if (dates.contains(today)) today else if (dates.contains(today.minusDays(1))) today.minusDays(1) else return 0
        var count = 0
        while (dates.contains(cursor)) {
            count++
            cursor = cursor.minusDays(1)
        }
        return count
    }

    class Factory(private val repository: GymLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DiaryViewModel(repository) as T
        }
    }
}
