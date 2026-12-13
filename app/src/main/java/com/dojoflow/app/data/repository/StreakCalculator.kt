package com.dojoflow.app.data.repository

object StreakCalculator {
    fun computeCurrentStreak(loggedEpochDays: Set<Long>, todayEpochDay: Long): Int {
        if (loggedEpochDays.isEmpty()) return 0
        var cursor = when {
            loggedEpochDays.contains(todayEpochDay) -> todayEpochDay
            loggedEpochDays.contains(todayEpochDay - 1) -> todayEpochDay - 1
            else -> return 0
        }
        var streak = 0
        while (loggedEpochDays.contains(cursor)) {
            streak++
            cursor--
        }
        return streak
    }

    fun computeLongestStreak(loggedEpochDays: Set<Long>): Int {
        if (loggedEpochDays.isEmpty()) return 0
        val sorted = loggedEpochDays.sorted()
        var longest = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1L) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }
}
