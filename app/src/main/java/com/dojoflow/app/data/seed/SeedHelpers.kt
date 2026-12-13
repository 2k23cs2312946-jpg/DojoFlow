package com.dojoflow.app.data.seed

import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.data.model.ExerciseCategory

internal fun ex(
    name: String,
    category: ExerciseCategory,
    difficulty: Difficulty,
    equipment: Equipment = Equipment.BODYWEIGHT,
    muscles: List<String>,
    steps: List<String>,
    tips: List<String>,
    mistakes: List<String>,
    sets: Int = 3,
    repsOrSec: Int = 12,
    isTimed: Boolean = false,
    restSec: Int = 45
) = ExerciseEntity(
    name = name,
    category = category,
    difficulty = difficulty,
    equipment = equipment,
    musclesWorked = muscles,
    steps = steps,
    tips = tips,
    commonMistakes = mistakes,
    defaultSets = sets,
    defaultRepsOrSeconds = repsOrSec,
    isTimed = isTimed,
    defaultRestSeconds = restSec,
    isCustom = false
)
