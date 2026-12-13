package com.dojoflow.app.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dojoflow.app.data.local.entity.ExerciseEntity
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.Equipment
import com.dojoflow.app.ui.components.DifficultyBadge
import com.dojoflow.app.ui.components.ExerciseThumbnail
import com.dojoflow.app.ui.theme.rememberAnticipationPress

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onOpenExercise: (Long) -> Unit,
    onCreateExercise: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateExercise,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Exercise")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Exercise Library", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "${state.exercises.size} of ${state.totalCount} movements",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search pushups, kicks, muscles...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            // Category chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val chips = listOf(
                    LibraryFilterChip.ALL to "All",
                    LibraryFilterChip.MARTIAL_ARTS to "Martial Arts",
                    LibraryFilterChip.PUSHUPS to "Pushups (50)",
                    LibraryFilterChip.SQUATS_LUNGES to "Squats & Lunges",
                    LibraryFilterChip.CORE to "Core",
                    LibraryFilterChip.DUMBBELLS to "Dumbbells",
                    LibraryFilterChip.CUSTOM to "My Custom"
                )
                items(chips) { (chip, label) ->
                    FilterChip(
                        selected = state.selectedCategory == chip,
                        onClick = { viewModel.setCategory(chip) },
                        label = { Text(label) }
                    )
                }
            }

            // Difficulty & Equipment filter row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Difficulty.entries) { diff ->
                    FilterChip(
                        selected = state.selectedDifficulty == diff,
                        onClick = { viewModel.toggleDifficulty(diff) },
                        label = { Text(diff.displayName) }
                    )
                }
                items(Equipment.entries) { equip ->
                    FilterChip(
                        selected = state.selectedEquipment == equip,
                        onClick = { viewModel.toggleEquipment(equip) },
                        label = { Text(equip.displayName) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.exercises, key = { it.id }) { exercise ->
                    ExerciseLibraryCard(
                        exercise = exercise,
                        onClick = { onOpenExercise(exercise.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseLibraryCard(
    exercise: ExerciseEntity,
    onClick: () -> Unit
) {
    val (pressMod, source) = Modifier.rememberAnticipationPress(pressedScale = 0.98f)
    Card(
        onClick = onClick,
        interactionSource = source,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        modifier = pressMod.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            ExerciseThumbnail(
                photoUri = exercise.photoUri,
                category = exercise.category,
                size = 56.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (exercise.isCustom) {
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "Custom",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = exercise.musclesWorked.take(3).joinToString(" • "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DifficultyBadge(exercise.difficulty)
                    Text(
                        text = "${exercise.category.shortLabel} • ${exercise.equipment.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
