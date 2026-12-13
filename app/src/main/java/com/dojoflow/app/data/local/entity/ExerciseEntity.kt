package com.dojoflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.data.model.ExerciseCategory

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val category: ExerciseCategory,
    val difficulty: Difficulty,
    val equipment: Equipment,
    val musclesWorked: List<String>,
    val steps: List<String>,
    val tips: List<String>,
    val commonMistakes: List<String>,
    val defaultSets: Int = 3,
    val defaultRepsOrSeconds: Int = 12,
    val isTimed: Boolean = false,
    val defaultRestSeconds: Int = 45,
    val photoUri: String? = null,
    val isCustom: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
