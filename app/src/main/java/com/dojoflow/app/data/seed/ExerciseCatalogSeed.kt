package com.dojoflow.app.data.seed

import com.dojoflow.app.data.local.entity.ExerciseEntity

object ExerciseCatalogSeed {
    fun allExercises(): List<ExerciseEntity> =
        PushupExercises.all +
            SquatLungeExercises.all +
            CoreExercises.all +
            DumbbellExercises.all +
            MartialArtsDrills.all
}
