package com.gymlog.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutSetEntity::class,
        BodyWeightEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(GymLogConverters::class)
abstract class GymLogDatabase : RoomDatabase() {
    abstract fun dao(): GymLogDao

    companion object {
        private const val DB_NAME = "gymlog_offline.db"

        @Volatile
        private var INSTANCE: GymLogDatabase? = null

        fun getInstance(context: Context): GymLogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): GymLogDatabase {
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            return Room.databaseBuilder(
                context,
                GymLogDatabase::class.java,
                DB_NAME
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch {
                            INSTANCE?.let { database ->
                                seedIfEmpty(database.dao())
                            }
                        }
                    }
                })
                .build()
        }

        suspend fun seedIfEmpty(dao: GymLogDao) {
            if (dao.countExercises() > 0) return
            val exercises = SeedData.defaultExercises()
            val insertedIds = dao.insertExercises(exercises)
            val idByName = exercises.mapIndexed { index, exercise ->
                exercise.name to insertedIds[index]
            }.toMap()

            val starterRoutines = SeedData.starterRoutines()
            starterRoutines.forEachIndexed { rIndex, template ->
                val routineId = dao.insertRoutine(
                    RoutineEntity(
                        name = template.name,
                        notes = template.notes,
                        dayOfWeek = template.dayOfWeek,
                        sortOrder = rIndex
                    )
                )
                val items = template.exercises.mapIndexedNotNull { eIndex, item ->
                    val exId = idByName[item.exerciseName] ?: return@mapIndexedNotNull null
                    RoutineExerciseEntity(
                        routineId = routineId,
                        exerciseId = exId,
                        sortOrder = eIndex,
                        targetSets = item.sets,
                        targetReps = item.reps,
                        restSeconds = item.restSeconds,
                        supersetGroup = item.supersetGroup,
                        notes = item.notes
                    )
                }
                if (items.isNotEmpty()) {
                    dao.insertRoutineExercises(items)
                }
            }
        }
    }
}
