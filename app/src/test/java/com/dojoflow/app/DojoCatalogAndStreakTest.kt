package com.dojoflow.app

import com.dojoflow.app.data.model.ExerciseCategory
import com.dojoflow.app.data.repository.StreakCalculator
import com.dojoflow.app.data.seed.CoreExercises
import com.dojoflow.app.data.seed.DumbbellExercises
import com.dojoflow.app.data.seed.ExerciseCatalogSeed
import com.dojoflow.app.data.seed.MartialArtsDrills
import com.dojoflow.app.data.seed.PushupExercises
import com.dojoflow.app.data.seed.SquatLungeExercises
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DojoCatalogAndStreakTest {

    @Test
    fun verifyExactExerciseCatalogCountsAndFields() {
        assertEquals(50, PushupExercises.all.size)
        assertEquals(30, SquatLungeExercises.all.size)
        assertEquals(30, CoreExercises.all.size)
        assertEquals(30, DumbbellExercises.all.size)
        assertEquals(30, MartialArtsDrills.all.size)

        val all = ExerciseCatalogSeed.allExercises()
        assertEquals(170, all.size)

        val uniqueNames = all.map { it.name }.toSet()
        assertEquals(170, uniqueNames.size)

        all.forEach { ex ->
            assertTrue("Missing name", ex.name.isNotBlank())
            assertTrue("Missing muscles for ${ex.name}", ex.musclesWorked.isNotEmpty())
            assertTrue("Missing steps for ${ex.name}", ex.steps.isNotEmpty())
            assertTrue("Missing tips for ${ex.name}", ex.tips.isNotEmpty())
            assertTrue("Missing mistakes for ${ex.name}", ex.commonMistakes.isNotEmpty())
        }

        assertEquals(50, all.count { it.category == ExerciseCategory.PUSHUPS })
        assertEquals(30, all.count { it.category == ExerciseCategory.SQUATS_LUNGES })
        assertEquals(30, all.count { it.category == ExerciseCategory.CORE })
        assertEquals(30, all.count { it.category == ExerciseCategory.DUMBBELLS })
        assertEquals(30, all.count { it.category == ExerciseCategory.MARTIAL_ARTS })
    }

    @Test
    fun verifyStreakCalculations() {
        val today = 20000L
        assertEquals(0, StreakCalculator.computeCurrentStreak(emptySet(), today))
        assertEquals(3, StreakCalculator.computeCurrentStreak(setOf(today, today - 1, today - 2), today))
        assertEquals(2, StreakCalculator.computeCurrentStreak(setOf(today - 1, today - 2), today))
        assertEquals(0, StreakCalculator.computeCurrentStreak(setOf(today - 2, today - 3), today))

        val days = setOf(100L, 101L, 102L, 105L, 106L, 107L, 108L)
        assertEquals(4, StreakCalculator.computeLongestStreak(days))
    }
}
