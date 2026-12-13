package com.dojoflow.app.data.model

enum class ExerciseCategory(val displayName: String, val shortLabel: String) {
    PUSHUPS("Pushups", "Push"),
    SQUATS_LUNGES("Squats & Lunges", "Legs"),
    CORE("Core", "Core"),
    DUMBBELLS("Dumbbells", "DB"),
    MARTIAL_ARTS("Martial Arts", "Dojo")
}

enum class Difficulty(val displayName: String, val level: Int) {
    BEGINNER("Beginner", 1),
    INTERMEDIATE("Intermediate", 2),
    ADVANCED("Advanced", 3),
    MASTER("Master", 4)
}

enum class Equipment(val displayName: String) {
    BODYWEIGHT("Bodyweight"),
    DUMBBELLS("Dumbbells")
}
