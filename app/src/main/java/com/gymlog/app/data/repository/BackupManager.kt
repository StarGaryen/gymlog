package com.gymlog.app.data.repository

import android.content.Context
import android.net.Uri
import com.gymlog.app.data.local.BodyWeightEntity
import com.gymlog.app.data.local.ExerciseEntity
import com.gymlog.app.data.local.GymLogDao
import com.gymlog.app.data.local.RoutineEntity
import com.gymlog.app.data.local.RoutineExerciseEntity
import com.gymlog.app.data.local.WorkoutEntity
import com.gymlog.app.data.local.WorkoutSetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Serializable
data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val exercises: List<ExerciseEntity> = emptyList(),
    val routines: List<RoutineEntity> = emptyList(),
    val routineExercises: List<RoutineExerciseEntity> = emptyList(),
    val workouts: List<WorkoutEntity> = emptyList(),
    val workoutSets: List<WorkoutSetEntity> = emptyList(),
    val bodyWeights: List<BodyWeightEntity> = emptyList()
)

class BackupManager(
    private val context: Context,
    private val dao: GymLogDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    suspend fun exportJsonToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = BackupPayload(
                exercises = dao.getAllExercisesOnce(),
                routines = dao.getAllRoutinesOnce(),
                routineExercises = dao.getAllRoutineExercisesOnce(),
                workouts = dao.getAllWorkoutsOnce(),
                workoutSets = dao.getAllWorkoutSetsOnce(),
                bodyWeights = dao.getAllBodyWeightsOnce()
            )
            val text = json.encodeToString(payload)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(text.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open file for writing")
            payload.workouts.size
        }
    }

    suspend fun importJsonFromUri(uri: Uri): Result<BackupPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val content = context.contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            } ?: error("Could not open backup file")
            val payload = json.decodeFromString<BackupPayload>(content)
            require(payload.exercises.isNotEmpty()) { "Backup file contains no exercises." }
            dao.replaceAllData(
                exercises = payload.exercises,
                routines = payload.routines,
                routineExercises = payload.routineExercises,
                workouts = payload.workouts,
                workoutSets = payload.workoutSets,
                bodyWeights = payload.bodyWeights
            )
            payload
        }
    }

    suspend fun exportWorkoutsCsvToUri(uri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val workouts = dao.getAllWorkoutsOnce().filter { it.finishedAt != null }.sortedBy { it.startedAt }
            val exercises = dao.getAllExercisesOnce().associateBy { it.id }
            val setsByWorkout = dao.getAllWorkoutSetsOnce().groupBy { it.workoutId }
            val isoFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.systemDefault())

            val sb = StringBuilder()
            sb.appendLine("date,workout_name,exercise,muscle_group,set_order,set_type,weight_kg,reps,volume_kg,is_pr")
            var rowCount = 0
            workouts.forEach { w ->
                val dateStr = isoFmt.format(Instant.ofEpochMilli(w.startedAt))
                val wSets = setsByWorkout[w.id].orEmpty()
                    .filter { it.isCompleted }
                    .sortedWith(compareBy({ it.exerciseId }, { it.setOrder }))
                wSets.forEach { s ->
                    val ex = exercises[s.exerciseId]
                    val exName = (ex?.name ?: "Unknown").csvEscape()
                    val muscle = ex?.primaryMuscle?.label ?: ""
                    val vol = if (s.setType.name == "WARMUP") 0.0 else s.weightKg * s.reps
                    sb.appendLine(
                        "$dateStr,${w.name.csvEscape()},$exName,$muscle,${s.setOrder},${s.setType.label},${s.weightKg},${s.reps},$vol,${s.isPr}"
                    )
                    rowCount++
                }
            }
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: error("Could not open CSV file for writing")
            rowCount
        }
    }

    private fun String.csvEscape(): String {
        return if (contains(',') || contains('"') || contains('\n')) {
            "\"${replace("\"", "\"\"")}\""
        } else this
    }
}
