package com.dojoflow.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dojoflow.app.data.model.Difficulty
import com.dojoflow.app.data.model.ExerciseCategory
import com.dojoflow.app.ui.theme.AmberGold
import com.dojoflow.app.ui.theme.CrimsonEmber
import com.dojoflow.app.ui.theme.IndigoStrike
import com.dojoflow.app.ui.theme.JadeMint

fun categoryIcon(category: ExerciseCategory): ImageVector = when (category) {
    ExerciseCategory.PUSHUPS -> Icons.Rounded.AccessibilityNew
    ExerciseCategory.SQUATS_LUNGES -> Icons.Rounded.DirectionsRun
    ExerciseCategory.CORE -> Icons.Rounded.SelfImprovement
    ExerciseCategory.DUMBBELLS -> Icons.Rounded.FitnessCenter
    ExerciseCategory.MARTIAL_ARTS -> Icons.Rounded.SportsMma
}

fun categoryColor(category: ExerciseCategory): Color = when (category) {
    ExerciseCategory.PUSHUPS -> CrimsonEmber
    ExerciseCategory.SQUATS_LUNGES -> JadeMint
    ExerciseCategory.CORE -> AmberGold
    ExerciseCategory.DUMBBELLS -> IndigoStrike
    ExerciseCategory.MARTIAL_ARTS -> Color(0xFFFF6B35)
}

fun difficultyColor(difficulty: Difficulty): Color = when (difficulty) {
    Difficulty.BEGINNER -> JadeMint
    Difficulty.INTERMEDIATE -> AmberGold
    Difficulty.ADVANCED -> Color(0xFFFF6B35)
    Difficulty.MASTER -> CrimsonEmber
}

@Composable
fun DifficultyBadge(difficulty: Difficulty, modifier: Modifier = Modifier) {
    val color = difficultyColor(difficulty)
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = difficulty.displayName,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ExerciseThumbnail(
    photoUri: String?,
    category: ExerciseCategory,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    val accent = categoryColor(category)
    if (!photoUri.isNullOrBlank()) {
        AsyncImage(
            model = photoUri,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.linearGradient(
                        listOf(accent.copy(alpha = 0.25f), accent.copy(alpha = 0.08f))
                    )
                )
        ) {
            Icon(
                imageVector = categoryIcon(category),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(size * 0.52f)
            )
        }
    }
}

fun formatTimer(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return if (mins > 0) "%d:%02d".format(mins, secs) else "${secs}s"
}

fun dayShortName(dayOfWeek: Int): String = when (dayOfWeek) {
    1 -> "Mon"
    2 -> "Tue"
    3 -> "Wed"
    4 -> "Thu"
    5 -> "Fri"
    6 -> "Sat"
    7 -> "Sun"
    else -> "Day"
}

fun dayFullName(dayOfWeek: Int): String = when (dayOfWeek) {
    1 -> "Monday"
    2 -> "Tuesday"
    3 -> "Wednesday"
    4 -> "Thursday"
    5 -> "Friday"
    6 -> "Saturday"
    7 -> "Sunday"
    else -> "Day $dayOfWeek"
}
