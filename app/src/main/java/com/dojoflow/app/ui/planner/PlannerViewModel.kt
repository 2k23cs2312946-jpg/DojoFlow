package com.dojoflow.app.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dojoflow.app.data.local.entity.DayPlanMetaEntity
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemEntity
import com.dojoflow.app.data.local.entity.RoutineDayItemWithExercise
import com.dojoflow.app.data.repository.DojoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PlannerUiState(
    val selectedDay: Int = LocalDate.now().dayOfWeek.value,
    val allDayMeta: Map<Int, DayPlanMetaEntity> = emptyMap(),
    val dayItems: List<RoutineDayItemWithExercise> = emptyList(),
    val allExercises: List<ExerciseEntity> = emptyList(),
    val estimatedMinutes: Int = 0
) {
    val currentMeta: DayPlanMetaEntity
        get() = allDayMeta[selectedDay] ?: DayPlanMetaEntity(selectedDay, "Dojo Training", false)
}

@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModel(private val repository: DojoRepository) : ViewModel() {

    private val selectedDayFlow = MutableStateFlow(LocalDate.now().dayOfWeek.value)

    private val dayItemsFlow = selectedDayFlow.flatMapLatest { day ->
        repository.observeDayItems(day)
    }

    val uiState: StateFlow<PlannerUiState> = combine(
        selectedDayFlow,
        repository.observeAllDayMeta(),
        dayItemsFlow,
        repository.observeAllExercises()
    ) { day, metas, items, exercises ->
        val metaMap = metas.associateBy { it.dayOfWeek }
        val totalSeconds = items.sumOf { (item, _) ->
            val workPerSet = if (item.isTimed) item.targetRepsOrSeconds else item.targetRepsOrSeconds * 3
            (workPerSet + item.restSeconds) * item.targetSets
        }
        PlannerUiState(
            selectedDay = day,
            allDayMeta = metaMap,
            dayItems = items,
            allExercises = exercises,
            estimatedMinutes = (totalSeconds + 59) / 60
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlannerUiState())

    fun selectDay(dayOfWeek: Int) {
        selectedDayFlow.value = dayOfWeek.coerceIn(1, 7)
    }

    fun updateDayTitle(title: String) {
        val current = uiState.value.currentMeta
        viewModelScope.launch {
            repository.updateDayMeta(current.copy(title = title.ifBlank { "Dojo Training" }))
        }
    }

    fun toggleRestDay(isRest: Boolean) {
        val current = uiState.value.currentMeta
        viewModelScope.launch {
            repository.updateDayMeta(current.copy(isRestDay = isRest))
        }
    }

    fun addExerciseToCurrentDay(exercise: ExerciseEntity) {
        viewModelScope.launch {
            repository.addExerciseToDay(selectedDayFlow.value, exercise)
        }
    }

    fun addExerciseToDay(dayOfWeek: Int, exercise: ExerciseEntity) {
        viewModelScope.launch {
            repository.addExerciseToDay(dayOfWeek, exercise)
        }
    }

    fun updateRoutineItem(item: RoutineDayItemEntity) {
        viewModelScope.launch {
            repository.updateRoutineItem(item)
        }
    }

    fun removeRoutineItem(itemId: Long) {
        viewModelScope.launch {
            repository.removeRoutineItem(itemId)
        }
    }

    fun moveItem(itemId: Long, moveUp: Boolean) {
        viewModelScope.launch {
            repository.moveRoutineItem(selectedDayFlow.value, itemId, moveUp)
        }
    }
}
