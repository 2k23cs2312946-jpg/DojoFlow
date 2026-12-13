package com.dojoflow.app.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(
    tableName = "routine_day_items",
    foreignKeys = [
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("exerciseId"), Index("dayOfWeek")]
)
data class RoutineDayItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int,
    val targetRepsOrSeconds: Int,
    val isTimed: Boolean,
    val restSeconds: Int,
    val notes: String = ""
)

data class RoutineDayItemWithExercise(
    @Embedded val item: RoutineDayItemEntity,
    @Relation(
        parentColumn = "exerciseId",
        entityColumn = "id"
    )
    val exercise: ExerciseEntity
)
