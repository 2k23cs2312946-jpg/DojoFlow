package com.dojoflow.app.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dojoflow.app.data.local.entity.WorkoutLogEntity
import com.dojoflow.app.data.repository.DojoRepository
import com.dojoflow.app.data.repository.StreakCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth

data class ProgressUiState(
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalWorkouts: Int = 0,
    val totalMinutes: Int = 0,
    val loggedDaysSet: Set<Long> = emptySet(),
    val logsForSelectedDay: List<WorkoutLogEntity> = emptyList(),
    val recentLogs: List<WorkoutLogEntity> = emptyList()
)

class ProgressViewModel(repository: DojoRepository) : ViewModel() {

    private val displayedMonth = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<ProgressUiState> = combine(
        repository.observeAllWorkoutLogs(),
        displayedMonth,
        selectedDate
    ) { logs, month, selected ->
        val daySet = logs.map { it.dateEpochDay }.toSet()
        val todayEpoch = LocalDate.now().toEpochDay()
        val selectedEpoch = selected.toEpochDay()
        ProgressUiState(
            displayedMonth = month,
            selectedDate = selected,
            currentStreak = StreakCalculator.computeCurrentStreak(daySet, todayEpoch),
            longestStreak = StreakCalculator.computeLongestStreak(daySet),
            totalWorkouts = logs.size,
            totalMinutes = logs.sumOf { it.durationSeconds } / 60,
            loggedDaysSet = daySet,
            logsForSelectedDay = logs.filter { it.dateEpochDay == selectedEpoch },
            recentLogs = logs.take(10)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

    fun previousMonth() {
        displayedMonth.value = displayedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        displayedMonth.value = displayedMonth.value.plusMonths(1)
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }
}
