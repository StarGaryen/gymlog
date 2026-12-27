package com.gymlog.app.data.repository

import com.gymlog.app.data.local.BodyWeightEntity
import com.gymlog.app.data.local.Equipment
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.ExerciseHistoryRow
import com.gymlog.app.data.local.GymLogDao
import com.gymlog.app.data.local.MuscleGroup
import com.gymlog.app.data.local.MuscleVolumeRow
import com.gymlog.app.data.local.PrRow
import com.gymlog.app.data.local.RoutineEntity
import com.gymlog.app.data.local.RoutineExerciseEntity
import com.gymlog.app.data.local.RoutineExerciseWithDetails
import com.gymlog.app.data.local.SetType
import com.gymlog.app.data.local.WorkoutEntity
import com.gymlog.app.data.local.WorkoutSetEntity
import com.gymlog.app.data.local.WorkoutSetWithExercise
import com.gymlog.app.data.local.WorkoutSummaryRow
import com.gymlog.app.util.estimate1RM
import kotlinx.coroutines.flow.Flow

data class RoutineExerciseInput(
    val exerciseId: Long,
    val targetSets: Int,
    val targetReps: String,
    val restSeconds: Int,
    val supersetGroup: Int? = null,
    val notes: String = ""
)

data class FinishWorkoutResult(
    val workoutId: Long,
    val durationSeconds: Long,
    val completedSets: Int,
    val totalVolumeKg: Double,
    val prCount: Int,
    val prExercises: List<String>
)

class GymLogRepository(private val dao: GymLogDao) {

    // -------- Exercises --------
    val allExercises: Flow<List<ExerciseEntity>> = dao.observeAllExercises()
    val exercisesWithHistory: Flow<List<ExerciseEntity>> = dao.observeExercisesWithHistory()

    fun observeExercise(id: Long): Flow<ExerciseEntity?> = dao.observeExerciseById(id)

    suspend fun getExerciseById(id: Long): ExerciseEntity? = dao.getExerciseById(id)

    suspend fun addCustomExercise(
        name: String,
        primaryMuscle: MuscleGroup,
        secondaryMuscles: List<MuscleGroup>,
        equipment: Equipment,
        instructions: String
    ): Long {
        return dao.insertExercise(
            ExerciseEntity(
                name = name.trim(),
                primaryMuscle = primaryMuscle,
                secondaryMuscles = secondaryMuscles.filter { it != primaryMuscle }.joinToString(",") { it.name },
                equipment = equipment,
                instructions = instructions.trim(),
                isCustom = true
            )
        )
    }

    suspend fun deleteExercise(exercise: ExerciseEntity) = dao.deleteExercise(exercise)

    fun observeExerciseHistory(exerciseId: Long): Flow<List<ExerciseHistoryRow>> =
        dao.observeExerciseHistory(exerciseId)

    // -------- Routines --------
    val allRoutines: Flow<List<RoutineEntity>> = dao.observeAllRoutines()

    suspend fun getRoutineById(id: Long): RoutineEntity? = dao.getRoutineById(id)

    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseWithDetails>> =
        dao.observeRoutineExercises(routineId)

    suspend fun getRoutineExercisesOnce(routineId: Long): List<RoutineExerciseWithDetails> =
        dao.getRoutineExercisesOnce(routineId)

    suspend fun saveRoutine(
        id: Long?,
        name: String,
        notes: String,
        dayOfWeek: Int?,
        exercises: List<RoutineExerciseInput>
    ): Long {
        val routineId = if (id == null || id == 0L) {
            dao.insertRoutine(
                RoutineEntity(
                    name = name.trim(),
                    notes = notes.trim(),
                    dayOfWeek = dayOfWeek,
                    sortOrder = dao.getAllRoutinesOnce().size
                )
            )
        } else {
            val existing = dao.getRoutineById(id)
            dao.updateRoutine(
                RoutineEntity(
                    id = id,
                    name = name.trim(),
                    notes = notes.trim(),
                    dayOfWeek = dayOfWeek,
                    sortOrder = existing?.sortOrder ?: 0
                )
            )
            dao.clearRoutineExercises(id)
            id
        }
        val items = exercises.mapIndexed { index, input ->
            RoutineExerciseEntity(
                routineId = routineId,
                exerciseId = input.exerciseId,
                sortOrder = index,
                targetSets = input.targetSets.coerceIn(1, 20),
                targetReps = input.targetReps.trim().ifBlank { "8-12" },
                restSeconds = input.restSeconds.coerceIn(15, 600),
                supersetGroup = input.supersetGroup,
                notes = input.notes.trim()
            )
        }
        if (items.isNotEmpty()) {
            dao.insertRoutineExercises(items)
        }
        return routineId
    }

    suspend fun duplicateRoutine(routine: RoutineEntity): Long {
        val copyId = dao.insertRoutine(
            RoutineEntity(
                name = "${routine.name} (Copy)",
                notes = routine.notes,
                dayOfWeek = null,
                sortOrder = dao.getAllRoutinesOnce().size
            )
        )
        val originalItems = dao.getRoutineExercisesOnce(routine.id)
        if (originalItems.isNotEmpty()) {
            dao.insertRoutineExercises(
                originalItems.map { item ->
                    RoutineExerciseEntity(
                        routineId = copyId,
                        exerciseId = item.exerciseId,
                        sortOrder = item.sortOrder,
                        targetSets = item.targetSets,
                        targetReps = item.targetReps,
                        restSeconds = item.restSeconds,
                        supersetGroup = item.supersetGroup,
                        notes = item.notes
                    )
                }
            )
        }
        return copyId
    }

    suspend fun deleteRoutine(routine: RoutineEntity) = dao.deleteRoutine(routine)

    // -------- Workouts --------
    val finishedWorkouts: Flow<List<WorkoutSummaryRow>> = dao.observeFinishedWorkouts()

    suspend fun getInProgressWorkout(): WorkoutEntity? = dao.getInProgressWorkout()

    fun observeWorkout(workoutId: Long): Flow<WorkoutEntity?> = dao.observeWorkoutById(workoutId)

    suspend fun getWorkoutById(workoutId: Long): WorkoutEntity? = dao.getWorkoutById(workoutId)

    fun observeWorkoutSets(workoutId: Long): Flow<List<WorkoutSetWithExercise>> =
        dao.observeSetsForWorkout(workoutId)

    suspend fun startEmptyWorkout(name: String = "Freestyle Workout"): Long {
        val now = System.currentTimeMillis()
        return dao.insertWorkout(
            WorkoutEntity(
                routineId = null,
                name = name,
                startedAt = now,
                finishedAt = null
            )
        )
    }

    suspend fun startWorkoutFromRoutine(routineId: Long): Long {
        val routine = dao.getRoutineById(routineId) ?: return startEmptyWorkout()
        val now = System.currentTimeMillis()
        val workoutId = dao.insertWorkout(
            WorkoutEntity(
                routineId = routineId,
                name = routine.name,
                startedAt = now,
                finishedAt = null
            )
        )
        val routineExercises = dao.getRoutineExercisesOnce(routineId)
        val setsToInsert = mutableListOf<WorkoutSetEntity>()
        routineExercises.forEach { re ->
            val previous = dao.getPreviousSetsForExercise(re.exerciseId, excludeWorkoutId = workoutId)
            val count = re.targetSets.coerceAtLeast(1)
            for (i in 0 until count) {
                val prev = previous.getOrNull(i)
                setsToInsert.add(
                    WorkoutSetEntity(
                        workoutId = workoutId,
                        exerciseId = re.exerciseId,
                        setOrder = i + 1,
                        setType = SetType.NORMAL,
                        weightKg = prev?.weightKg ?: 0.0,
                        reps = prev?.reps ?: 0,
                        isCompleted = false,
                        isPr = false
                    )
                )
            }
        }
        if (setsToInsert.isNotEmpty()) {
            dao.insertSets(setsToInsert)
        }
        return workoutId
    }

    suspend fun repeatWorkout(sourceWorkoutId: Long): Long {
        val source = dao.getWorkoutById(sourceWorkoutId) ?: return startEmptyWorkout()
        val sourceSets = dao.getSetsForWorkoutOnce(sourceWorkoutId)
        val now = System.currentTimeMillis()
        val newWorkoutId = dao.insertWorkout(
            WorkoutEntity(
                routineId = source.routineId,
                name = source.name,
                startedAt = now,
                finishedAt = null
            )
        )
        val grouped = linkedMapOf<Long, MutableList<WorkoutSetEntity>>()
        sourceSets.forEach { set ->
            grouped.getOrPut(set.exerciseId) { mutableListOf() }.add(set)
        }
        val setsToInsert = mutableListOf<WorkoutSetEntity>()
        grouped.forEach { (exerciseId, sets) ->
            sets.sortedBy { it.setOrder }.forEachIndexed { idx, s ->
                setsToInsert.add(
                    WorkoutSetEntity(
                        workoutId = newWorkoutId,
                        exerciseId = exerciseId,
                        setOrder = idx + 1,
                        setType = s.setType,
                        weightKg = s.weightKg,
                        reps = s.reps,
                        isCompleted = false,
                        isPr = false
                    )
                )
            }
        }
        if (setsToInsert.isNotEmpty()) {
            dao.insertSets(setsToInsert)
        }
        return newWorkoutId
    }

    suspend fun getPreviousSets(exerciseId: Long, excludeWorkoutId: Long): List<WorkoutSetEntity> =
        dao.getPreviousSetsForExercise(exerciseId, excludeWorkoutId)

    suspend fun addExerciseToWorkout(workoutId: Long, exerciseId: Long, defaultSets: Int = 3) {
        val previous = dao.getPreviousSetsForExercise(exerciseId, excludeWorkoutId = workoutId)
        val count = previous.size.coerceIn(1, 6).takeIf { previous.isNotEmpty() } ?: defaultSets
        val sets = (0 until count).map { i ->
            val prev = previous.getOrNull(i)
            WorkoutSetEntity(
                workoutId = workoutId,
                exerciseId = exerciseId,
                setOrder = i + 1,
                setType = SetType.NORMAL,
                weightKg = prev?.weightKg ?: 0.0,
                reps = prev?.reps ?: 0,
                isCompleted = false
            )
        }
        dao.insertSets(sets)
    }

    suspend fun addSetToExercise(workoutId: Long, exerciseId: Long): Long {
        val current = dao.getSetsForWorkoutOnce(workoutId).filter { it.exerciseId == exerciseId }
        val last = current.maxByOrNull { it.setOrder }
        return dao.insertSet(
            WorkoutSetEntity(
                workoutId = workoutId,
                exerciseId = exerciseId,
                setOrder = (last?.setOrder ?: 0) + 1,
                setType = SetType.NORMAL,
                weightKg = last?.weightKg ?: 0.0,
                reps = last?.reps ?: 0,
                isCompleted = false
            )
        )
    }

    suspend fun updateSet(set: WorkoutSetEntity) {
        dao.updateSet(set)
        // Keep cached volume accurate if editing an already-finished workout
        val workout = dao.getWorkoutById(set.workoutId)
        if (workout?.finishedAt != null) {
            recalculateWorkoutVolume(set.workoutId)
        }
    }

    suspend fun deleteSet(setId: Long, workoutId: Long) {
        dao.deleteSetById(setId)
        val remaining = dao.getSetsForWorkoutOnce(workoutId)
        // Re-number setOrder cleanly per exercise
        val grouped = remaining.groupBy { it.exerciseId }
        grouped.values.forEach { list ->
            list.sortedBy { it.setOrder }.forEachIndexed { idx, s ->
                val expected = idx + 1
                if (s.setOrder != expected) {
                    dao.updateSet(s.copy(setOrder = expected))
                }
            }
        }
        val workout = dao.getWorkoutById(workoutId)
        if (workout?.finishedAt != null) {
            recalculateWorkoutVolume(workoutId)
        }
    }

    suspend fun removeExerciseFromWorkout(workoutId: Long, exerciseId: Long) {
        dao.deleteExerciseFromWorkout(workoutId, exerciseId)
    }

    suspend fun swapExerciseInWorkout(workoutId: Long, oldExerciseId: Long, newExerciseId: Long) {
        if (oldExerciseId == newExerciseId) return
        val currentSets = dao.getSetsForWorkoutOnce(workoutId)
        val targetSets = currentSets.filter { it.exerciseId == oldExerciseId }
        val prevForNew = dao.getPreviousSetsForExercise(newExerciseId, excludeWorkoutId = workoutId)
        targetSets.sortedBy { it.setOrder }.forEachIndexed { idx, set ->
            val prev = prevForNew.getOrNull(idx)
            dao.updateSet(
                set.copy(
                    exerciseId = newExerciseId,
                    weightKg = if (set.isCompleted) set.weightKg else (prev?.weightKg ?: 0.0),
                    reps = if (set.isCompleted) set.reps else (prev?.reps ?: 0),
                    isPr = false
                )
            )
        }
    }

    suspend fun updateWorkoutMeta(workoutId: Long, name: String, notes: String) {
        val workout = dao.getWorkoutById(workoutId) ?: return
        dao.updateWorkout(workout.copy(name = name.trim().ifBlank { workout.name }, notes = notes.trim()))
    }

    suspend fun discardWorkout(workoutId: Long) {
        dao.deleteWorkoutById(workoutId)
    }

    suspend fun finishWorkout(workoutId: Long, notes: String? = null): FinishWorkoutResult {
        val workout = dao.getWorkoutById(workoutId)
            ?: return FinishWorkoutResult(workoutId, 0, 0, 0.0, 0, emptyList())
        val now = System.currentTimeMillis()
        val allSets = dao.getSetsForWorkoutOnce(workoutId)

        // Drop uncompleted sets so history stays clean
        val uncompleted = allSets.filter { !it.isCompleted }
        uncompleted.forEach { dao.deleteSetById(it.id) }
        val completedSets = allSets.filter { it.isCompleted }

        var totalVolume = 0.0
        val prExerciseIds = linkedSetOf<Long>()
        var prCount = 0

        val byExercise = completedSets.groupBy { it.exerciseId }
        byExercise.forEach { (exerciseId, sets) ->
            val history = dao.getHistoricalWorkingSets(exerciseId, excludeWorkoutId = workoutId)
            val bestHistWeight = history.maxOfOrNull { it.weightKg } ?: 0.0
            val bestHist1RM = history.maxOfOrNull { estimate1RM(it.weightKg, it.reps) } ?: 0.0
            val hasHistory = history.isNotEmpty()

            var runningBestWeight = bestHistWeight
            var runningBest1RM = bestHist1RM

            sets.sortedBy { it.setOrder }.forEach { set ->
                val isWorking = set.setType != SetType.WARMUP
                if (isWorking && set.weightKg > 0 && set.reps > 0) {
                    totalVolume += set.weightKg * set.reps
                }
                val est1rm = estimate1RM(set.weightKg, set.reps)
                val isRealPr = isWorking && set.weightKg > 0 && set.reps > 0 && hasHistory &&
                    (set.weightKg > runningBestWeight || est1rm > runningBest1RM + 0.05)

                if (isWorking && set.weightKg > runningBestWeight) runningBestWeight = set.weightKg
                if (isWorking && est1rm > runningBest1RM) runningBest1RM = est1rm

                if (isRealPr) {
                    prCount++
                    prExerciseIds.add(exerciseId)
                }
                if (set.isPr != isRealPr) {
                    dao.updateSet(set.copy(isPr = isRealPr))
                }
            }
        }

        dao.updateWorkout(
            workout.copy(
                finishedAt = now,
                totalVolumeKg = totalVolume,
                notes = notes?.trim() ?: workout.notes
            )
        )

        val prNames = prExerciseIds.mapNotNull { dao.getExerciseById(it)?.name }
        val durationSec = ((now - workout.startedAt) / 1000L).coerceAtLeast(0L)
        return FinishWorkoutResult(
            workoutId = workoutId,
            durationSeconds = durationSec,
            completedSets = completedSets.size,
            totalVolumeKg = totalVolume,
            prCount = prCount,
            prExercises = prNames
        )
    }

    private suspend fun recalculateWorkoutVolume(workoutId: Long) {
        val workout = dao.getWorkoutById(workoutId) ?: return
        val sets = dao.getSetsForWorkoutOnce(workoutId)
        val volume = sets
            .filter { it.isCompleted && it.setType != SetType.WARMUP && it.weightKg > 0 && it.reps > 0 }
            .sumOf { it.weightKg * it.reps }
        dao.updateWorkout(workout.copy(totalVolumeKg = volume))
    }

    // -------- Progress & Body Weight --------
    val allWorkingSetsForRecords: Flow<List<PrRow>> = dao.observeAllWorkingSetsForRecords()

    fun observeMuscleVolumeSince(sinceMillis: Long): Flow<List<MuscleVolumeRow>> =
        dao.observeMuscleVolumeSince(sinceMillis)

    val bodyWeights: Flow<List<BodyWeightEntity>> = dao.observeBodyWeights()

    suspend fun saveBodyWeight(dateStartMillis: Long, weightKg: Double, note: String = "") {
        dao.upsertBodyWeight(
            BodyWeightEntity(
                date = dateStartMillis,
                weightKg = weightKg,
                note = note.trim()
            )
        )
    }

    suspend fun deleteBodyWeight(entry: BodyWeightEntity) = dao.deleteBodyWeight(entry)
}
