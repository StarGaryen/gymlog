package com.gymlog.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

data class RoutineExerciseWithDetails(
    val id: Long,
    @ColumnInfo(name = "routine_id") val routineId: Long,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "sort_order") val sortOrder: Int,
    @ColumnInfo(name = "target_sets") val targetSets: Int,
    @ColumnInfo(name = "target_reps") val targetReps: String,
    @ColumnInfo(name = "rest_seconds") val restSeconds: Int,
    @ColumnInfo(name = "superset_group") val supersetGroup: Int?,
    val notes: String,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    @ColumnInfo(name = "primary_muscle") val primaryMuscle: MuscleGroup,
    val equipment: Equipment
)

data class WorkoutSetWithExercise(
    val id: Long,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "set_order") val setOrder: Int,
    @ColumnInfo(name = "set_type") val setType: SetType,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    val reps: Int,
    @ColumnInfo(name = "is_completed") val isCompleted: Boolean,
    @ColumnInfo(name = "is_pr") val isPr: Boolean,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    @ColumnInfo(name = "primary_muscle") val primaryMuscle: MuscleGroup,
    val equipment: Equipment
)

data class WorkoutSummaryRow(
    val id: Long,
    @ColumnInfo(name = "routine_id") val routineId: Long?,
    val name: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long?,
    @ColumnInfo(name = "total_volume_kg") val totalVolumeKg: Double,
    val notes: String,
    @ColumnInfo(name = "completed_sets") val completedSets: Int,
    @ColumnInfo(name = "pr_count") val prCount: Int,
    @ColumnInfo(name = "exercise_count") val exerciseCount: Int
)

data class ExerciseHistoryRow(
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "workout_name") val workoutName: String,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "set_order") val setOrder: Int,
    @ColumnInfo(name = "set_type") val setType: SetType,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    val reps: Int,
    @ColumnInfo(name = "is_pr") val isPr: Boolean
)

data class PrRow(
    @ColumnInfo(name = "exercise_id") val exerciseId: Long,
    @ColumnInfo(name = "exercise_name") val exerciseName: String,
    @ColumnInfo(name = "primary_muscle") val primaryMuscle: MuscleGroup,
    @ColumnInfo(name = "weight_kg") val weightKg: Double,
    val reps: Int,
    @ColumnInfo(name = "started_at") val startedAt: Long
)

data class MuscleVolumeRow(
    @ColumnInfo(name = "primary_muscle") val primaryMuscle: MuscleGroup,
    @ColumnInfo(name = "total_volume_kg") val totalVolumeKg: Double,
    @ColumnInfo(name = "total_sets") val totalSets: Int
)

@Dao
interface GymLogDao {

    // -------- Exercises --------
    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAllExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAllExercisesOnce(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    fun observeExerciseById(id: Long): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getExerciseById(id: Long): ExerciseEntity?

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun countExercises(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercises(exercises: List<ExerciseEntity>): List<Long>

    @Update
    suspend fun updateExercise(exercise: ExerciseEntity)

    @Delete
    suspend fun deleteExercise(exercise: ExerciseEntity)

    // -------- Routines --------
    @Query("SELECT * FROM routines ORDER BY sort_order ASC, name ASC")
    fun observeAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY sort_order ASC, name ASC")
    suspend fun getAllRoutinesOnce(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: Long): RoutineEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutines(routines: List<RoutineEntity>)

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Delete
    suspend fun deleteRoutine(routine: RoutineEntity)

    @Query(
        """
        SELECT re.id, re.routine_id, re.exercise_id, re.sort_order,
               re.target_sets, re.target_reps, re.rest_seconds, re.superset_group, re.notes,
               e.name AS exercise_name, e.primary_muscle, e.equipment
        FROM routine_exercises re
        INNER JOIN exercises e ON e.id = re.exercise_id
        WHERE re.routine_id = :routineId
        ORDER BY re.sort_order ASC
        """
    )
    fun observeRoutineExercises(routineId: Long): Flow<List<RoutineExerciseWithDetails>>

    @Query(
        """
        SELECT re.id, re.routine_id, re.exercise_id, re.sort_order,
               re.target_sets, re.target_reps, re.rest_seconds, re.superset_group, re.notes,
               e.name AS exercise_name, e.primary_muscle, e.equipment
        FROM routine_exercises re
        INNER JOIN exercises e ON e.id = re.exercise_id
        WHERE re.routine_id = :routineId
        ORDER BY re.sort_order ASC
        """
    )
    suspend fun getRoutineExercisesOnce(routineId: Long): List<RoutineExerciseWithDetails>

    @Query("SELECT * FROM routine_exercises ORDER BY routine_id ASC, sort_order ASC")
    suspend fun getAllRoutineExercisesOnce(): List<RoutineExerciseEntity>

    @Query("DELETE FROM routine_exercises WHERE routine_id = :routineId")
    suspend fun clearRoutineExercises(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    // -------- Workouts --------
    @Query(
        """
        SELECT w.id, w.routine_id, w.name, w.started_at, w.finished_at, w.total_volume_kg, w.notes,
               COALESCE(SUM(CASE WHEN ws.is_completed = 1 THEN 1 ELSE 0 END), 0) AS completed_sets,
               COALESCE(SUM(CASE WHEN ws.is_completed = 1 AND ws.is_pr = 1 THEN 1 ELSE 0 END), 0) AS pr_count,
               COUNT(DISTINCT CASE WHEN ws.is_completed = 1 THEN ws.exercise_id ELSE NULL END) AS exercise_count
        FROM workouts w
        LEFT JOIN workout_sets ws ON ws.workout_id = w.id
        WHERE w.finished_at IS NOT NULL
        GROUP BY w.id
        ORDER BY w.started_at DESC
        """
    )
    fun observeFinishedWorkouts(): Flow<List<WorkoutSummaryRow>>

    @Query("SELECT * FROM workouts ORDER BY started_at DESC")
    suspend fun getAllWorkoutsOnce(): List<WorkoutEntity>

    @Query("SELECT * FROM workouts WHERE id = :id LIMIT 1")
    suspend fun getWorkoutById(id: Long): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE id = :id LIMIT 1")
    fun observeWorkoutById(id: Long): Flow<WorkoutEntity?>

    @Query("SELECT * FROM workouts WHERE finished_at IS NULL ORDER BY started_at DESC LIMIT 1")
    suspend fun getInProgressWorkout(): WorkoutEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkouts(workouts: List<WorkoutEntity>)

    @Update
    suspend fun updateWorkout(workout: WorkoutEntity)

    @Query("DELETE FROM workouts WHERE id = :workoutId")
    suspend fun deleteWorkoutById(workoutId: Long)

    // -------- Workout Sets --------
    @Query(
        """
        SELECT ws.id, ws.workout_id, ws.exercise_id, ws.set_order, ws.set_type,
               ws.weight_kg, ws.reps, ws.is_completed, ws.is_pr,
               e.name AS exercise_name, e.primary_muscle, e.equipment
        FROM workout_sets ws
        INNER JOIN exercises e ON e.id = ws.exercise_id
        WHERE ws.workout_id = :workoutId
        ORDER BY ws.id ASC
        """
    )
    fun observeSetsForWorkout(workoutId: Long): Flow<List<WorkoutSetWithExercise>>

    @Query("SELECT * FROM workout_sets WHERE workout_id = :workoutId ORDER BY id ASC")
    suspend fun getSetsForWorkoutOnce(workoutId: Long): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY workout_id ASC, id ASC")
    suspend fun getAllWorkoutSetsOnce(): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSet(set: WorkoutSetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Update
    suspend fun updateSet(set: WorkoutSetEntity)

    @Query("DELETE FROM workout_sets WHERE id = :setId")
    suspend fun deleteSetById(setId: Long)

    @Query("DELETE FROM workout_sets WHERE workout_id = :workoutId AND exercise_id = :exerciseId")
    suspend fun deleteExerciseFromWorkout(workoutId: Long, exerciseId: Long)

    @Query(
        """
        SELECT ws.*
        FROM workout_sets ws
        INNER JOIN workouts w ON w.id = ws.workout_id
        WHERE ws.exercise_id = :exerciseId
          AND w.finished_at IS NOT NULL
          AND ws.is_completed = 1
          AND w.id = (
              SELECT w2.id
              FROM workouts w2
              INNER JOIN workout_sets ws2 ON ws2.workout_id = w2.id
              WHERE ws2.exercise_id = :exerciseId
                AND w2.finished_at IS NOT NULL
                AND ws2.is_completed = 1
                AND w2.id != :excludeWorkoutId
              ORDER BY w2.started_at DESC
              LIMIT 1
          )
        ORDER BY ws.set_order ASC
        """
    )
    suspend fun getPreviousSetsForExercise(exerciseId: Long, excludeWorkoutId: Long): List<WorkoutSetEntity>

    @Query(
        """
        SELECT ws.*
        FROM workout_sets ws
        INNER JOIN workouts w ON w.id = ws.workout_id
        WHERE ws.exercise_id = :exerciseId
          AND w.finished_at IS NOT NULL
          AND ws.is_completed = 1
          AND ws.set_type != 'WARMUP'
          AND w.id != :excludeWorkoutId
        """
    )
    suspend fun getHistoricalWorkingSets(exerciseId: Long, excludeWorkoutId: Long): List<WorkoutSetEntity>

    // -------- Analytics / History --------
    @Query(
        """
        SELECT w.id AS workout_id, w.name AS workout_name, w.started_at,
               ws.set_order, ws.set_type, ws.weight_kg, ws.reps, ws.is_pr
        FROM workout_sets ws
        INNER JOIN workouts w ON w.id = ws.workout_id
        WHERE ws.exercise_id = :exerciseId
          AND w.finished_at IS NOT NULL
          AND ws.is_completed = 1
        ORDER BY w.started_at DESC, ws.set_order ASC
        """
    )
    fun observeExerciseHistory(exerciseId: Long): Flow<List<ExerciseHistoryRow>>

    @Query(
        """
        SELECT ws.exercise_id, e.name AS exercise_name, e.primary_muscle,
               ws.weight_kg, ws.reps, w.started_at
        FROM workout_sets ws
        INNER JOIN workouts w ON w.id = ws.workout_id
        INNER JOIN exercises e ON e.id = ws.exercise_id
        WHERE w.finished_at IS NOT NULL
          AND ws.is_completed = 1
          AND ws.set_type != 'WARMUP'
          AND ws.weight_kg > 0
          AND ws.reps > 0
        ORDER BY w.started_at DESC
        """
    )
    fun observeAllWorkingSetsForRecords(): Flow<List<PrRow>>

    @Query(
        """
        SELECT e.primary_muscle,
               COALESCE(SUM(CASE WHEN ws.set_type != 'WARMUP' THEN ws.weight_kg * ws.reps ELSE 0 END), 0) AS total_volume_kg,
               COALESCE(SUM(CASE WHEN ws.set_type != 'WARMUP' THEN 1 ELSE 0 END), 0) AS total_sets
        FROM workout_sets ws
        INNER JOIN workouts w ON w.id = ws.workout_id
        INNER JOIN exercises e ON e.id = ws.exercise_id
        WHERE w.finished_at IS NOT NULL
          AND ws.is_completed = 1
          AND w.started_at >= :sinceMillis
        GROUP BY e.primary_muscle
        ORDER BY total_volume_kg DESC
        """
    )
    fun observeMuscleVolumeSince(sinceMillis: Long): Flow<List<MuscleVolumeRow>>

    @Query(
        """
        SELECT DISTINCT e.*
        FROM exercises e
        INNER JOIN workout_sets ws ON ws.exercise_id = e.id
        INNER JOIN workouts w ON w.id = ws.workout_id
        WHERE w.finished_at IS NOT NULL AND ws.is_completed = 1
        ORDER BY e.name ASC
        """
    )
    fun observeExercisesWithHistory(): Flow<List<ExerciseEntity>>

    // -------- Body Weight --------
    @Query("SELECT * FROM body_weights ORDER BY date DESC")
    fun observeBodyWeights(): Flow<List<BodyWeightEntity>>

    @Query("SELECT * FROM body_weights ORDER BY date ASC")
    suspend fun getAllBodyWeightsOnce(): List<BodyWeightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyWeight(entry: BodyWeightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBodyWeights(entries: List<BodyWeightEntity>)

    @Delete
    suspend fun deleteBodyWeight(entry: BodyWeightEntity)

    // -------- Backup Restore --------
    @Query("DELETE FROM workout_sets")
    suspend fun clearAllWorkoutSets()

    @Query("DELETE FROM workouts")
    suspend fun clearAllWorkouts()

    @Query("DELETE FROM routine_exercises")
    suspend fun clearAllRoutineExercises()

    @Query("DELETE FROM routines")
    suspend fun clearAllRoutines()

    @Query("DELETE FROM exercises")
    suspend fun clearAllExercises()

    @Query("DELETE FROM body_weights")
    suspend fun clearAllBodyWeights()

    @Transaction
    suspend fun replaceAllData(
        exercises: List<ExerciseEntity>,
        routines: List<RoutineEntity>,
        routineExercises: List<RoutineExerciseEntity>,
        workouts: List<WorkoutEntity>,
        workoutSets: List<WorkoutSetEntity>,
        bodyWeights: List<BodyWeightEntity>
    ) {
        clearAllWorkoutSets()
        clearAllWorkouts()
        clearAllRoutineExercises()
        clearAllRoutines()
        clearAllExercises()
        clearAllBodyWeights()

        insertExercises(exercises)
        insertRoutines(routines)
        insertRoutineExercises(routineExercises)
        insertWorkouts(workouts)
        insertSets(workoutSets)
        insertBodyWeights(bodyWeights)
    }
}
