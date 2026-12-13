package com.dojoflow.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dojoflow.app.data.local.dao.ExerciseDao
import com.dojoflow.app.data.local.dao.RoutineDao
import com.dojoflow.app.data.local.dao.WorkoutLogDao
import com.dojoflow.app.data.local.entity.DayPlanMetaEntity
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemEntity
import com.dojoflow.app.data.local.entity.WorkoutLogEntity

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineDayItemEntity::class,
        DayPlanMetaEntity::class,
        WorkoutLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class DojoDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun workoutLogDao(): WorkoutLogDao

    companion object {
        @Volatile
        private var INSTANCE: DojoDatabase? = null

        fun getInstance(context: Context): DojoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DojoDatabase::class.java,
                    "dojo_flow.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
