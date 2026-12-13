package com.dojoflow.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dojoflow.app.data.local.entity.DayPlanMetaEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemWithExercise
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Transaction
    @Query("SELECT * FROM routine_day_items WHERE dayOfWeek = :dayOfWeek ORDER BY orderIndex ASC")
    fun observeDayItems(dayOfWeek: Int): Flow<List<RoutineDayItemWithExercise>>

    @Transaction
    @Query("SELECT * FROM routine_day_items ORDER BY dayOfWeek ASC, orderIndex ASC")
    fun observeAllItems(): Flow<List<RoutineDayItemWithExercise>>

    @Transaction
    @Query("SELECT * FROM routine_day_items WHERE dayOfWeek = :dayOfWeek ORDER BY orderIndex ASC")
    suspend fun getDayItemsOnce(dayOfWeek: Int): List<RoutineDayItemWithExercise>

    @Query("SELECT * FROM day_plan_meta ORDER BY dayOfWeek ASC")
    fun observeAllDayMeta(): Flow<List<DayPlanMetaEntity>>

    @Query("SELECT * FROM day_plan_meta WHERE dayOfWeek = :dayOfWeek")
    fun observeDayMeta(dayOfWeek: Int): Flow<DayPlanMetaEntity?>

    @Query("SELECT COUNT(*) FROM day_plan_meta")
    suspend fun dayMetaCount(): Int

    @Query("SELECT COALESCE(MAX(orderIndex), -1) + 1 FROM routine_day_items WHERE dayOfWeek = :dayOfWeek")
    suspend fun nextOrderIndex(dayOfWeek: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayMeta(meta: DayPlanMetaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayMetaAll(metas: List<DayPlanMetaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: RoutineDayItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<RoutineDayItemEntity>)

    @Update
    suspend fun updateItem(item: RoutineDayItemEntity)

    @Update
    suspend fun updateItems(items: List<RoutineDayItemEntity>)

    @Query("DELETE FROM routine_day_items WHERE id = :itemId")
    suspend fun deleteItemById(itemId: Long)
}
