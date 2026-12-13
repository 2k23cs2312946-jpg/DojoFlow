package com.dojoflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dateEpochDay: Long,
    val routineTitle: String,
    val durationSeconds: Int,
    val exercisesCompleted: Int,
    val totalSetsCompleted: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)
