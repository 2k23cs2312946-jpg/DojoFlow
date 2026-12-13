package com.dojoflow.app.ui.editor

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.data.model.ExerciseCategory
import com.dojoflow.app.data.repository.DojoRepository
import com.dojoflow.app.data.repository.PhotoStorageHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExerciseEditorState(
    val exerciseId: Long = 0L,
    val name: String = "",
    val category: ExerciseCategory = ExerciseCategory.MARTIAL_ARTS,
    val difficulty: Difficulty = Difficulty.INTERMEDIATE,
    val equipment: Equipment = Equipment.BODYWEIGHT,
    val musclesText: String = "",
    val steps: List<String> = listOf(""),
    val tips: List<String> = listOf(""),
    val mistakes: List<String> = listOf(""),
    val defaultSets: Int = 3,
    val defaultRepsOrSeconds: Int = 12,
    val isTimed: Boolean = false,
    val defaultRestSeconds: Int = 45,
    val photoUri: String? = null,
    val isCustom: Boolean = true,
    val isSaving: Boolean = false,
    val validationError: String? = null
)

class ExerciseEditorViewModel(
    private val repository: DojoRepository,
    private val photoStorage: PhotoStorageHelper
) : ViewModel() {

    private val _state = MutableStateFlow(ExerciseEditorState())
    val state: StateFlow<ExerciseEditorState> = _state.asStateFlow()

    private var pendingCameraUri: Uri? = null

    fun loadExercise(exerciseId: Long?) {
        if (exerciseId == null || exerciseId <= 0L) {
            _state.value = ExerciseEditorState()
            return
        }
        viewModelScope.launch {
            val ex = repository.getExercise(exerciseId) ?: return@launch
            _state.value = ExerciseEditorState(
                exerciseId = ex.id,
                name = ex.name,
                category = ex.category,
                difficulty = ex.difficulty,
                equipment = ex.equipment,
                musclesText = ex.musclesWorked.joinToString(", "),
                steps = ex.steps.ifEmpty { listOf("") },
                tips = ex.tips.ifEmpty { listOf("") },
                mistakes = ex.commonMistakes.ifEmpty { listOf("") },
                defaultSets = ex.defaultSets,
                defaultRepsOrSeconds = ex.defaultRepsOrSeconds,
                isTimed = ex.isTimed,
                defaultRestSeconds = ex.defaultRestSeconds,
                photoUri = ex.photoUri,
                isCustom = ex.isCustom
            )
        }
    }

    fun updateName(v: String) = _state.update { it.copy(name = v, validationError = null) }
    fun updateCategory(v: ExerciseCategory) = _state.update { it.copy(category = v) }
    fun updateDifficulty(v: Difficulty) = _state.update { it.copy(difficulty = v) }
    fun updateEquipment(v: Equipment) = _state.update { it.copy(equipment = v) }
    fun updateMusclesText(v: String) = _state.update { it.copy(musclesText = v) }
    fun updateTimed(v: Boolean) = _state.update { it.copy(isTimed = v) }
    fun updateSets(v: Int) = _state.update { it.copy(defaultSets = v.coerceIn(1, 20)) }
    fun updateRepsOrSeconds(v: Int) = _state.update { it.copy(defaultRepsOrSeconds = v.coerceIn(1, 600)) }
    fun updateRestSeconds(v: Int) = _state.update { it.copy(defaultRestSeconds = v.coerceIn(5, 300)) }

    fun updateStep(index: Int, value: String) = _state.update {
        val list = it.steps.toMutableList()
        if (index in list.indices) list[index] = value
        it.copy(steps = list, validationError = null)
    }

    fun addStep() = _state.update { it.copy(steps = it.steps + "") }
    fun removeStep(index: Int) = _state.update {
        if (it.steps.size <= 1) it else it.copy(steps = it.steps.filterIndexed { i, _ -> i != index })
    }

    fun updateTip(index: Int, value: String) = _state.update {
        val list = it.tips.toMutableList()
        if (index in list.indices) list[index] = value
        it.copy(tips = list)
    }

    fun addTip() = _state.update { it.copy(tips = it.tips + "") }
    fun removeTip(index: Int) = _state.update {
        if (it.tips.size <= 1) it else it.copy(tips = it.tips.filterIndexed { i, _ -> i != index })
    }

    fun updateMistake(index: Int, value: String) = _state.update {
        val list = it.mistakes.toMutableList()
        if (index in list.indices) list[index] = value
        it.copy(mistakes = list)
    }

    fun addMistake() = _state.update { it.copy(mistakes = it.mistakes + "") }
    fun removeMistake(index: Int) = _state.update {
        if (it.mistakes.size <= 1) it else it.copy(mistakes = it.mistakes.filterIndexed { i, _ -> i != index })
    }

    fun prepareCameraUri(): Uri {
        val uri = photoStorage.createCameraOutputUri()
        pendingCameraUri = uri
        return uri
    }

    fun onCameraResult(success: Boolean) {
        if (success && pendingCameraUri != null) {
            val old = _state.value.photoUri
            _state.update { it.copy(photoUri = pendingCameraUri.toString()) }
            if (old != null && old != pendingCameraUri.toString()) {
                photoStorage.deletePhotoIfInternal(old)
            }
        }
        pendingCameraUri = null
    }

    fun onGalleryPicked(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch {
            val persisted = photoStorage.persistPickedImage(uri)
            if (persisted != null) {
                val old = _state.value.photoUri
                _state.update { it.copy(photoUri = persisted) }
                if (old != null && old != persisted) {
                    photoStorage.deletePhotoIfInternal(old)
                }
            }
        }
    }

    fun removePhoto() {
        val old = _state.value.photoUri
        _state.update { it.copy(photoUri = null) }
        photoStorage.deletePhotoIfInternal(old)
    }

    fun save(onSaved: (Long) -> Unit) {
        val current = _state.value
        val cleanName = current.name.trim()
        val cleanSteps = current.steps.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanName.isEmpty()) {
            _state.update { it.copy(validationError = "Please enter an exercise name.") }
            return
        }
        if (cleanSteps.isEmpty()) {
            _state.update { it.copy(validationError = "Add at least one step-by-step instruction.") }
            return
        }

        val muscles = current.musclesText
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Full Body") }
        val cleanTips = current.tips.map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf("Maintain controlled breathing and clean posture.") }
        val cleanMistakes = current.mistakes.map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf("Rushing reps with poor alignment.") }

        _state.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val id = repository.saveExercise(
                ExerciseEntity(
                    id = current.exerciseId,
                    name = cleanName,
                    category = current.category,
                    difficulty = current.difficulty,
                    equipment = current.equipment,
                    musclesWorked = muscles,
                    steps = cleanSteps,
                    tips = cleanTips,
                    commonMistakes = cleanMistakes,
                    defaultSets = current.defaultSets,
                    defaultRepsOrSeconds = current.defaultRepsOrSeconds,
                    isTimed = current.isTimed,
                    defaultRestSeconds = current.defaultRestSeconds,
                    photoUri = current.photoUri,
                    isCustom = current.isCustom
                )
            )
            _state.update { it.copy(isSaving = false) }
            onSaved(id)
        }
    }
}
