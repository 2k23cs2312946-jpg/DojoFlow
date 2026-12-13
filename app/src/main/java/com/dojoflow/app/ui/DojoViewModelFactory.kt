package com.dojoflow.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.dojoflow.app.data.repository.DojoRepository
import com.dojoflow.app.data.repository.PhotoStorageHelper
import com.dojoflow.app.ui.editor.ExerciseEditorViewModel
import com.dojoflow.app.ui.library.LibraryViewModel
import com.dojoflow.app.ui.planner.PlannerViewModel
import com.dojoflow.app.ui.player.WorkoutPlayerViewModel
import com.dojoflow.app.ui.progress.ProgressViewModel

class DojoViewModelFactory(
    private val repository: DojoRepository,
    private val photoStorage: PhotoStorageHelper
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(PlannerViewModel::class.java) ->
                PlannerViewModel(repository) as T
            modelClass.isAssignableFrom(LibraryViewModel::class.java) ->
                LibraryViewModel(repository) as T
            modelClass.isAssignableFrom(ExerciseEditorViewModel::class.java) ->
                ExerciseEditorViewModel(repository, photoStorage) as T
            modelClass.isAssignableFrom(WorkoutPlayerViewModel::class.java) ->
                WorkoutPlayerViewModel(repository) as T
            modelClass.isAssignableFrom(ProgressViewModel::class.java) ->
                ProgressViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
