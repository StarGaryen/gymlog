package com.gymlog.app.ui.screens.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gymlog.app.data.local.BodyWeightEntity
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.ExerciseHistoryRow
import com.gymlog.app.data.local.MuscleVolumeRow
import com.gymlog.app.data.local.PrRow
import com.gymlog.app.data.repository.GymLogRepository
import com.gymlog.app.util.estimate1RM
import com.gymlog.app.util.localDateToStartEpochMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ExerciseBestRecord(
    val exerciseId: Long,
    val exerciseName: String,
    val muscleLabel: String,
    val bestWeightKg: Double,
    val bestRepsAtMax: Int,
    val bestEst1RmKg: Double
)

class ProgressViewModel(private val repository: GymLogRepository) : ViewModel() {

    val exercisesWithHistory: StateFlow<List<ExerciseEntity>> = repository.exercisesWithHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bodyWeights: StateFlow<List<BodyWeightEntity>> = repository.bodyWeights
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val sevenDaysAgoMillis: Long = localDateToStartEpochMillis(LocalDate.now().minusDays(6))
    val weeklyMuscleVolume: StateFlow<List<MuscleVolumeRow>> = repository
        .observeMuscleVolumeSince(sevenDaysAgoMillis)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val personalRecords: StateFlow<List<ExerciseBestRecord>> = repository.allWorkingSetsForRecords
        .map { rows -> buildBestRecords(rows) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedExerciseId = MutableStateFlow<Long?>(null)
    val selectedExerciseId: StateFlow<Long?> = _selectedExerciseId.asStateFlow()

    fun selectExercise(id: Long) {
        _selectedExerciseId.value = id
    }

    fun observeExerciseHistory(id: Long): Flow<List<ExerciseHistoryRow>> =
        repository.observeExerciseHistory(id)

    fun logBodyWeight(weightKg: Double, note: String = "") {
        if (weightKg <= 0.0) return
        viewModelScope.launch {
            val todayMillis = localDateToStartEpochMillis(LocalDate.now())
            repository.saveBodyWeight(todayMillis, weightKg, note)
        }
    }

    fun deleteBodyWeight(entry: BodyWeightEntity) {
        viewModelScope.launch { repository.deleteBodyWeight(entry) }
    }

    private fun buildBestRecords(rows: List<PrRow>): List<ExerciseBestRecord> {
        return rows.groupBy { it.exerciseId }.map { (exId, list) ->
            val maxWeightRow = list.maxWithOrNull(compareBy({ it.weightKg }, { it.reps }))!!
            val max1Rm = list.maxOf { estimate1RM(it.weightKg, it.reps) }
            ExerciseBestRecord(
                exerciseId = exId,
                exerciseName = maxWeightRow.exerciseName,
                muscleLabel = maxWeightRow.primaryMuscle.label,
                bestWeightKg = maxWeightRow.weightKg,
                bestRepsAtMax = maxWeightRow.reps,
                bestEst1RmKg = max1Rm
            )
        }.sortedByDescending { it.bestEst1RmKg }
    }

    class Factory(private val repository: GymLogRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProgressViewModel(repository) as T
        }
    }
}
