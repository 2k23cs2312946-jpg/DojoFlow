package com.dojoflow.app.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.data.model.ExerciseCategory
import com.dojoflow.app.data.repository.DojoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryFilterChip {
    ALL, CUSTOM, PUSHUPS, SQUATS_LUNGES, CORE, DUMBBELLS, MARTIAL_ARTS
}

data class LibraryUiState(
    val searchQuery: String = "",
    val selectedCategory: LibraryFilterChip = LibraryFilterChip.ALL,
    val selectedDifficulty: Difficulty? = null,
    val selectedEquipment: Equipment? = null,
    val exercises: List<ExerciseEntity> = emptyList(),
    val totalCount: Int = 0
)

class LibraryViewModel(private val repository: DojoRepository) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow(LibraryFilterChip.ALL)
    private val selectedDifficulty = MutableStateFlow<Difficulty?>(null)
    private val selectedEquipment = MutableStateFlow<Equipment?>(null)

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeAllExercises(),
        searchQuery,
        selectedCategory,
        selectedDifficulty,
        selectedEquipment
    ) { all, query, cat, diff, equip ->
        val q = query.trim().lowercase()
        val filtered = all.filter { ex ->
            val matchesCat = when (cat) {
                LibraryFilterChip.ALL -> true
                LibraryFilterChip.CUSTOM -> ex.isCustom
                LibraryFilterChip.PUSHUPS -> ex.category == ExerciseCategory.PUSHUPS
                LibraryFilterChip.SQUATS_LUNGES -> ex.category == ExerciseCategory.SQUATS_LUNGES
                LibraryFilterChip.CORE -> ex.category == ExerciseCategory.CORE
                LibraryFilterChip.DUMBBELLS -> ex.category == ExerciseCategory.DUMBBELLS
                LibraryFilterChip.MARTIAL_ARTS -> ex.category == ExerciseCategory.MARTIAL_ARTS
            }
            val matchesDiff = diff == null || ex.difficulty == diff
            val matchesEquip = equip == null || ex.equipment == equip
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.musclesWorked.any { it.lowercase().contains(q) } ||
                ex.category.displayName.lowercase().contains(q)
            matchesCat && matchesDiff && matchesEquip && matchesQuery
        }
        LibraryUiState(
            searchQuery = query,
            selectedCategory = cat,
            selectedDifficulty = diff,
            selectedEquipment = equip,
            exercises = filtered,
            totalCount = all.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryUiState())

    fun setSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setCategory(chip: LibraryFilterChip) {
        selectedCategory.value = chip
    }

    fun toggleDifficulty(difficulty: Difficulty) {
        selectedDifficulty.value = if (selectedDifficulty.value == difficulty) null else difficulty
    }

    fun toggleEquipment(equipment: Equipment) {
        selectedEquipment.value = if (selectedEquipment.value == equipment) null else equipment
    }

    fun observeExercise(id: Long): Flow<ExerciseEntity?> = repository.observeExercise(id)

    fun deleteCustomExercise(exercise: ExerciseEntity) {
        if (!exercise.isCustom) return
        viewModelScope.launch {
            repository.deleteExercise(exercise)
        }
    }
}
