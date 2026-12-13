package com.dojoflow.app.data.seed

import com.dojoflow.app.data.local.dao.ExerciseDao
import com.dojoflow.app.data.local.dao.RoutineDao
import com.dojoflow.app.data.local.entity.DayPlanMetaEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemEntity

object DefaultWeeklyPlan {
    suspend fun seedIfNeeded(exerciseDao: ExerciseDao, routineDao: RoutineDao) {
        if (exerciseDao.count() == 0) {
            exerciseDao.insertAll(ExerciseCatalogSeed.allExercises())
        }

        if (routineDao.dayMetaCount() == 0) {
            val metas = listOf(
                DayPlanMetaEntity(1, "Push + Boxing Hands", isRestDay = false),
                DayPlanMetaEntity(2, "Legs + Kicking Power", isRestDay = false),
                DayPlanMetaEntity(3, "Dumbbells + Grappling Core", isRestDay = false),
                DayPlanMetaEntity(4, "Active Recovery & Mobility", isRestDay = true),
                DayPlanMetaEntity(5, "Explosive Push + Muay Thai", isRestDay = false),
                DayPlanMetaEntity(6, "Full-Body Conditioning", isRestDay = false),
                DayPlanMetaEntity(7, "Dojo Rest Day", isRestDay = true)
            )
            routineDao.upsertDayMetaAll(metas)

            val dayPlans = mapOf(
                1 to listOf(
                    "Boxing Stance & Pendulum Footwork",
                    "Jab-Cross (1-2) Shadow Drill",
                    "Standard Pushup",
                    "Diamond Pushup",
                    "Pike Pushup",
                    "Hollow Body Hold"
                ),
                2 to listOf(
                    "Lead Teep (Push Kick) Drill",
                    "Muay Thai Roundhouse Kick (Shadow)",
                    "Bodyweight Air Squat",
                    "Bulgarian Split Squat",
                    "Cossack Squat",
                    "Horse Stance (Ma Bu) Hold"
                ),
                3 to listOf(
                    "Dumbbell Goblet Squat",
                    "Dumbbell Romanian Deadlift (RDL)",
                    "Bent-Over Dumbbell Row",
                    "Standing Dumbbell Overhead Press",
                    "Hip Escape (Shrimp) Drill",
                    "Dead Bug"
                ),
                5 to listOf(
                    "4-Punch Combo (1-2-3-2) Flow",
                    "Muay Thai Knee Strike & Check",
                    "Explosive Pushup",
                    "Cobra / Hindu Pushup",
                    "Cross-Body Mountain Climbers",
                    "Side Plank"
                ),
                6 to listOf(
                    "Freestyle Boxing Shadowboxing",
                    "MMA Sprawl & Stand-Up",
                    "Dumbbell Thruster",
                    "Dumbbell Swing (Two-Hand or Single)",
                    "Spiderman Pushup",
                    "V-Up"
                )
            )

            val items = mutableListOf<RoutineDayItemEntity>()
            dayPlans.forEach { (day, names) ->
                names.forEachIndexed { idx, name ->
                    val ex = exerciseDao.getByName(name)
                    if (ex != null) {
                        items.add(
                            RoutineDayItemEntity(
                                dayOfWeek = day,
                                exerciseId = ex.id,
                                orderIndex = idx,
                                targetSets = ex.defaultSets,
                                targetRepsOrSeconds = ex.defaultRepsOrSeconds,
                                isTimed = ex.isTimed,
                                restSeconds = ex.defaultRestSeconds
                            )
                        )
                    }
                }
            }
            if (items.isNotEmpty()) {
                routineDao.insertItems(items)
            }
        }
    }
}
