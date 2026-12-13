package com.dojoflow.app.data.repository

import com.dojoflow.app.data.local.dao.ExerciseDao
import com.dojoflow.app.data.local.dao.RoutineDao
import com.dojoflow.app.data.local.dao.WorkoutLogDao
import com.dojoflow.app.data.local.entity.DayPlanMetaEntity
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemWithExercise
import com.dojoflow.app.data.local.entity.WorkoutLogEntity
import com.dojoflow.app.data.seed.DefaultWeeklyPlan
import kotlinx.coroutines.flow.Flow

class DojoRepository(
    private val exerciseDao: ExerciseDao,
    private val routineDao: RoutineDao,
    private val workoutLogDao: WorkoutLogDao
) {
    suspend fun ensureSeeded() {
        DefaultWeeklyPlan.seedIfNeeded(exerciseDao, routineDao)
    }

    // Exercises
    fun observeAllExercises(): Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    fun observeExercise(id: Long): Flow<ExerciseEntity?> = exerciseDao.observeById(id)
    suspend fun getExercise(id: Long): ExerciseEntity? = exerciseDao.getById(id)

    suspend fun saveExercise(exercise: ExerciseEntity): Long {
        return if (exercise.id == 0L) {
            exerciseDao.insert(exercise)
        } else {
            exerciseDao.update(exercise)
            exercise.id
        }
    }

    suspend fun deleteExercise(exercise: ExerciseEntity) {
        exerciseDao.delete(exercise)
    }

    // Weekly Routine
    fun observeDayItems(dayOfWeek: Int): Flow<List<RoutineDayItemWithExercise>> =
        routineDao.observeDayItems(dayOfWeek)

    fun observeAllRoutineItems(): Flow<List<RoutineDayItemWithExercise>> =
        routineDao.observeAllItems()

    fun observeAllDayMeta(): Flow<List<DayPlanMetaEntity>> =
        routineDao.observeAllDayMeta()

    fun observeDayMeta(dayOfWeek: Int): Flow<DayPlanMetaEntity?> =
        routineDao.observeDayMeta(dayOfWeek)

    suspend fun getDayItemsOnce(dayOfWeek: Int): List<RoutineDayItemWithExercise> =
        routineDao.getDayItemsOnce(dayOfWeek)

    suspend fun updateDayMeta(meta: DayPlanMetaEntity) {
        routineDao.upsertDayMeta(meta)
    }

    suspend fun addExerciseToDay(dayOfWeek: Int, exercise: ExerciseEntity) {
        val nextIndex = routineDao.nextOrderIndex(dayOfWeek)
        routineDao.insertItem(
            RoutineDayItemEntity(
                dayOfWeek = dayOfWeek,
                exerciseId = exercise.id,
                orderIndex = nextIndex,
                targetSets = exercise.defaultSets,
                targetRepsOrSeconds = exercise.defaultRepsOrSeconds,
                isTimed = exercise.isTimed,
                restSeconds = exercise.defaultRestSeconds
            )
        )
    }

    suspend fun updateRoutineItem(item: RoutineDayItemEntity) {
        routineDao.updateItem(item)
    }

    suspend fun removeRoutineItem(itemId: Long) {
        routineDao.deleteItemById(itemId)
    }

    suspend fun moveRoutineItem(dayOfWeek: Int, itemId: Long, moveUp: Boolean) {
        val items = routineDao.getDayItemsOnce(dayOfWeek).map { it.item }.toMutableList()
        val index = items.indexOfFirst { it.id == itemId }
        if (index == -1) return
        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in items.indices) return
        val moved = items.removeAt(index)
        items.add(targetIndex, moved)
        val reindexed = items.mapIndexed { idx, item -> item.copy(orderIndex = idx) }
        routineDao.updateItems(reindexed)
    }

    // Workout Logs & Progress
    fun observeAllWorkoutLogs(): Flow<List<WorkoutLogEntity>> = workoutLogDao.observeAllLogs()

    suspend fun logCompletedWorkout(log: WorkoutLogEntity): Long = workoutLogDao.insertLog(log)
}
