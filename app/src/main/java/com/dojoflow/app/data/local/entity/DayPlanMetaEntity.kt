package com.dojoflow.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "day_plan_meta")
data class DayPlanMetaEntity(
    @PrimaryKey
    val dayOfWeek: Int, // 1 = Monday .. 7 = Sunday
    val title: String,
    val isRestDay: Boolean = false
)
