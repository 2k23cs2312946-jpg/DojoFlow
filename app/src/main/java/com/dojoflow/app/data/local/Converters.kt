package com.dojoflow.app.data.local

import androidx.room.TypeConverter
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.data.model.ExerciseCategory
import org.json.JSONArray

class Converters {
    @TypeConverter
    fun fromStringList(list: List<String>): String {
        val array = JSONArray()
        list.forEach { array.put(it) }
        return array.toString()
    }

    @TypeConverter
    fun toStringList(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { index -> array.getString(index) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromCategory(category: ExerciseCategory): String = category.name

    @TypeConverter
    fun toCategory(name: String): ExerciseCategory =
        runCatching { ExerciseCategory.valueOf(name) }.getOrDefault(ExerciseCategory.PUSHUPS)

    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): String = difficulty.name

    @TypeConverter
    fun toDifficulty(name: String): Difficulty =
        runCatching { Difficulty.valueOf(name) }.getOrDefault(Difficulty.BEGINNER)

    @TypeConverter
    fun fromEquipment(equipment: Equipment): String = equipment.name

    @TypeConverter
    fun toEquipment(name: String): Equipment =
        runCatching { Equipment.valueOf(name) }.getOrDefault(Equipment.BODYWEIGHT)
}
