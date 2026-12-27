package com.gymlog.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.Serializable

@Serializable
enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    BICEPS("Biceps"),
    TRICEPS("Triceps"),
    LEGS("Legs"),
    GLUTES("Glutes"),
    CORE("Core")
}

@Serializable
enum class Equipment(val label: String) {
    BARBELL("Barbell"),
    DUMBBELL("Dumbbell"),
    CABLE("Cable"),
    MACHINE("Machine"),
    BODYWEIGHT("Bodyweight")
}

@Serializable
enum class SetType(val code: String, val label: String) {
    NORMAL("N", "Working"),
    WARMUP("W", "Warm-up"),
    DROP("D", "Drop Set"),
    FAILURE("F", "Failure")
}

class GymLogConverters {
    @TypeConverter
    fun fromMuscleGroup(value: MuscleGroup): String = value.name

    @TypeConverter
    fun toMuscleGroup(value: String): MuscleGroup = runCatching {
        MuscleGroup.valueOf(value)
    }.getOrDefault(MuscleGroup.CHEST)

    @TypeConverter
    fun fromEquipment(value: Equipment): String = value.name

    @TypeConverter
    fun toEquipment(value: String): Equipment = runCatching {
        Equipment.valueOf(value)
    }.getOrDefault(Equipment.BARBELL)

    @TypeConverter
    fun fromSetType(value: SetType): String = value.name

    @TypeConverter
    fun toSetType(value: String): SetType = runCatching {
        SetType.valueOf(value)
    }.getOrDefault(SetType.NORMAL)
}

@Serializable
@Entity(
    tableName = "exercises",
    indices = [Index(value = ["primary_muscle"]), Index(value = ["name"])]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    @ColumnInfo(name = "primary_muscle")
    val primaryMuscle: MuscleGroup,
    @ColumnInfo(name = "secondary_muscles")
    val secondaryMuscles: String = "", // comma-separated MuscleGroup names
    val equipment: Equipment,
    val instructions: String = "",
    @ColumnInfo(name = "is_custom")
    val isCustom: Boolean = false
)

@Serializable
@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val notes: String = "",
    @ColumnInfo(name = "day_of_week")
    val dayOfWeek: Int? = null, // 1 = Monday .. 7 = Sunday
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int = 0
)

@Serializable
@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routine_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("routine_id"), Index("exercise_id")]
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "routine_id")
    val routineId: Long,
    @ColumnInfo(name = "exercise_id")
    val exerciseId: Long,
    @ColumnInfo(name = "sort_order")
    val sortOrder: Int,
    @ColumnInfo(name = "target_sets")
    val targetSets: Int = 3,
    @ColumnInfo(name = "target_reps")
    val targetReps: String = "8-12",
    @ColumnInfo(name = "rest_seconds")
    val restSeconds: Int = 90,
    @ColumnInfo(name = "superset_group")
    val supersetGroup: Int? = null,
    val notes: String = ""
)

@Serializable
@Entity(
    tableName = "workouts",
    indices = [Index("started_at"), Index("routine_id")]
)
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "routine_id")
    val routineId: Long? = null,
    val name: String,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "finished_at")
    val finishedAt: Long? = null,
    @ColumnInfo(name = "total_volume_kg")
    val totalVolumeKg: Double = 0.0,
    val notes: String = ""
)

@Serializable
@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exercise_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workout_id"), Index("exercise_id")]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "workout_id")
    val workoutId: Long,
    @ColumnInfo(name = "exercise_id")
    val exerciseId: Long,
    @ColumnInfo(name = "set_order")
    val setOrder: Int,
    @ColumnInfo(name = "set_type")
    val setType: SetType = SetType.NORMAL,
    @ColumnInfo(name = "weight_kg")
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,
    @ColumnInfo(name = "is_pr")
    val isPr: Boolean = false
)

@Serializable
@Entity(
    tableName = "body_weights",
    indices = [Index(value = ["date"], unique = true)]
)
data class BodyWeightEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val date: Long, // start-of-day epoch millis
    @ColumnInfo(name = "weight_kg")
    val weightKg: Double,
    val note: String = ""
)
