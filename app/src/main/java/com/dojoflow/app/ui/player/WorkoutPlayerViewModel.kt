package com.dojoflow.app.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dojoflow.app.data.local.entity.RoutineDayItemWithExercise
import com.dojoflow.app.data.local.entity.WorkoutLogEntity
import com.dojoflow.app.data.repository.DojoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class PlayerPhase {
    LOADING,
    EMPTY,
    ACTIVE_SET,
    RESTING,
    COMPLETED
}

data class WorkoutPlayerState(
    val routineTitle: String = "Dojo Session",
    val items: List<RoutineDayItemWithExercise> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val phase: PlayerPhase = PlayerPhase.LOADING,
    val timerSecondsRemaining: Int = 0,
    val timerTotalSeconds: Int = 0,
    val isPaused: Boolean = false,
    val elapsedWorkoutSeconds: Int = 0,
    val completedSetsCount: Int = 0,
    val timerCueTick: Int = 0
) {
    val currentItem: RoutineDayItemWithExercise?
        get() = items.getOrNull(currentExerciseIndex)

    val overallProgress: Float
        get() {
            val totalSets = items.sumOf { it.item.targetSets }.coerceAtLeast(1)
            return (completedSetsCount.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f)
        }
}

class WorkoutPlayerViewModel(private val repository: DojoRepository) : ViewModel() {

    private val _state = MutableStateFlow(WorkoutPlayerState())
    val state: StateFlow<WorkoutPlayerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var sessionClockJob: Job? = null
    private var hasLoggedCompletion = false

    fun startDayWorkout(dayOfWeek: Int) {
        timerJob?.cancel()
        sessionClockJob?.cancel()
        hasLoggedCompletion = false

        viewModelScope.launch {
            val meta = repository.observeDayMeta(dayOfWeek).firstOrNull()
            val items = repository.getDayItemsOnce(dayOfWeek)
            if (items.isEmpty()) {
                _state.value = WorkoutPlayerState(
                    routineTitle = meta?.title ?: "Dojo Session",
                    phase = PlayerPhase.EMPTY
                )
                return@launch
            }

            val first = items.first().item
            _state.value = WorkoutPlayerState(
                routineTitle = meta?.title ?: "Dojo Session",
                items = items,
                currentExerciseIndex = 0,
                currentSet = 1,
                phase = PlayerPhase.ACTIVE_SET,
                timerSecondsRemaining = if (first.isTimed) first.targetRepsOrSeconds else 0,
                timerTotalSeconds = if (first.isTimed) first.targetRepsOrSeconds else 0
            )
            startSessionClock()
            if (first.isTimed) {
                startCountdown()
            }
        }
    }

    private fun startSessionClock() {
        sessionClockJob?.cancel()
        sessionClockJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _state.value
                if (!s.isPaused && s.phase != PlayerPhase.COMPLETED && s.phase != PlayerPhase.EMPTY) {
                    _state.update { it.copy(elapsedWorkoutSeconds = it.elapsedWorkoutSeconds + 1) }
                }
            }
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _state.value
                if (s.isPaused) continue
                if (s.phase != PlayerPhase.ACTIVE_SET && s.phase != PlayerPhase.RESTING) break
                if (s.timerSecondsRemaining > 1) {
                    _state.update { it.copy(timerSecondsRemaining = it.timerSecondsRemaining - 1) }
                } else {
                    _state.update { it.copy(timerSecondsRemaining = 0, timerCueTick = it.timerCueTick + 1) }
                    if (s.phase == PlayerPhase.ACTIVE_SET) {
                        completeCurrentSet()
                    } else if (s.phase == PlayerPhase.RESTING) {
                        advanceAfterRest()
                    }
                    break
                }
            }
        }
    }

    fun togglePause() {
        _state.update { it.copy(isPaused = !it.isPaused) }
    }

    fun completeCurrentSet() {
        timerJob?.cancel()
        val s = _state.value
        val current = s.currentItem ?: return
        val newCompletedSets = s.completedSetsCount + 1

        val isLastSetOfExercise = s.currentSet >= current.item.targetSets
        val isLastExercise = s.currentExerciseIndex >= s.items.lastIndex

        if (isLastSetOfExercise && isLastExercise) {
            finishWorkout(newCompletedSets)
            return
        }

        val rest = current.item.restSeconds.coerceAtLeast(5)
        _state.update {
            it.copy(
                phase = PlayerPhase.RESTING,
                completedSetsCount = newCompletedSets,
                timerSecondsRemaining = rest,
                timerTotalSeconds = rest,
                isPaused = false
            )
        }
        startCountdown()
    }

    fun addRestSeconds(extra: Int = 15) {
        _state.update {
            if (it.phase != PlayerPhase.RESTING) it
            else it.copy(
                timerSecondsRemaining = it.timerSecondsRemaining + extra,
                timerTotalSeconds = maxOf(it.timerTotalSeconds, it.timerSecondsRemaining + extra)
            )
        }
    }

    fun skipRest() {
        timerJob?.cancel()
        advanceAfterRest()
    }

    private fun advanceAfterRest() {
        val s = _state.value
        val current = s.currentItem ?: return

        val (nextExIdx, nextSet) = if (s.currentSet < current.item.targetSets) {
            s.currentExerciseIndex to (s.currentSet + 1)
        } else {
            (s.currentExerciseIndex + 1) to 1
        }

        val nextItem = s.items.getOrNull(nextExIdx)
        if (nextItem == null) {
            finishWorkout(s.completedSetsCount)
            return
        }

        val isTimed = nextItem.item.isTimed
        val duration = if (isTimed) nextItem.item.targetRepsOrSeconds else 0

        _state.update {
            it.copy(
                currentExerciseIndex = nextExIdx,
                currentSet = nextSet,
                phase = PlayerPhase.ACTIVE_SET,
                timerSecondsRemaining = duration,
                timerTotalSeconds = duration,
                isPaused = false
            )
        }
        if (isTimed) {
            startCountdown()
        }
    }

    private fun finishWorkout(totalSets: Int) {
        timerJob?.cancel()
        sessionClockJob?.cancel()
        val s = _state.value
        _state.update {
            it.copy(
                phase = PlayerPhase.COMPLETED,
                completedSetsCount = totalSets,
                isPaused = false
            )
        }
        if (!hasLoggedCompletion) {
            hasLoggedCompletion = true
            viewModelScope.launch {
                repository.logCompletedWorkout(
                    WorkoutLogEntity(
                        dateEpochDay = LocalDate.now().toEpochDay(),
                        routineTitle = s.routineTitle,
                        durationSeconds = s.elapsedWorkoutSeconds.coerceAtLeast(1),
                        exercisesCompleted = s.items.size,
                        totalSetsCompleted = totalSets
                    )
                )
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        sessionClockJob?.cancel()
        super.onCleared()
    }
}
