package com.dojoflow.app.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dojoflow.app.ui.components.ExerciseThumbnail
import com.dojoflow.app.ui.components.formatTimer
import com.dojoflow.app.ui.theme.DojoMotion
import com.dojoflow.app.ui.theme.rememberAnticipationPress
import com.dojoflow.app.ui.theme.rememberBreathingScale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlayerScreen(
    dayOfWeek: Int,
    viewModel: WorkoutPlayerViewModel,
    onExit: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var showFormGuide by remember { mutableStateOf(false) }

    LaunchedEffect(dayOfWeek) {
        viewModel.startDayWorkout(dayOfWeek)
    }

    LaunchedEffect(state.timerCueTick) {
        if (state.timerCueTick > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(state.routineTitle, style = MaterialTheme.typography.titleMedium)
                        if (state.phase == PlayerPhase.ACTIVE_SET || state.phase == PlayerPhase.RESTING) {
                            Text(
                                text = "Elapsed ${formatTimer(state.elapsedWorkoutSeconds)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (state.phase == PlayerPhase.ACTIVE_SET || state.phase == PlayerPhase.RESTING) {
                val animatedProgress by animateFloatAsState(
                    targetValue = state.overallProgress,
                    animationSpec = tween(400, easing = DojoMotion.SlowOutFastIn),
                    label = "workoutProgress"
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                )
                Spacer(Modifier.height(14.dp))
            }

            AnimatedContent(
                targetState = state.phase,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.96f)) togetherWith fadeOut() },
                label = "playerPhase",
                modifier = Modifier.weight(1f)
            ) { phase ->
                when (phase) {
                    PlayerPhase.LOADING -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Preparing Dojo Session...")
                        }
                    }

                    PlayerPhase.EMPTY -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("No exercises scheduled for this day.", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(12.dp))
                                Button(onClick = onExit) { Text("Back to Planner") }
                            }
                        }
                    }

                    PlayerPhase.COMPLETED -> {
                        WorkoutCompletedView(
                            routineTitle = state.routineTitle,
                            durationSeconds = state.elapsedWorkoutSeconds,
                            exercisesCount = state.items.size,
                            setsCount = state.completedSetsCount,
                            onDone = onExit
                        )
                    }

                    PlayerPhase.ACTIVE_SET, PlayerPhase.RESTING -> {
                        val current = state.currentItem ?: return@AnimatedContent
                        val isResting = phase == PlayerPhase.RESTING
                        val breathScale = if (!state.isPaused) rememberBreathingScale(0.985f, 1.025f, 1500) else 1f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                        ) {
                            Surface(
                                color = if (isResting) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = if (isResting) "REST & RECOVER"
                                    else "EXERCISE ${state.currentExerciseIndex + 1}/${state.items.size} • SET ${state.currentSet}/${current.item.targetSets}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isResting) MaterialTheme.colorScheme.onSecondaryContainer
                                    else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(Modifier.height(14.dp))

                            ExerciseThumbnail(
                                photoUri = current.exercise.photoUri,
                                category = current.exercise.category,
                                size = 76.dp
                            )

                            Spacer(Modifier.height(10.dp))

                            Text(
                                text = current.exercise.name,
                                style = MaterialTheme.typography.headlineMedium,
                                textAlign = TextAlign.Center
                            )

                            Spacer(Modifier.height(18.dp))

                            // Animated Timer / Target Ring
                            val ringColor = if (isResting) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            val trackColor = MaterialTheme.colorScheme.surfaceVariant
                            val fraction = if (state.timerTotalSeconds > 0) {
                                state.timerSecondsRemaining.toFloat() / state.timerTotalSeconds.toFloat()
                            } else 1f
                            val animatedSweep by animateFloatAsState(
                                targetValue = fraction * 360f,
                                animationSpec = tween(350, easing = DojoMotion.SlowOutFastIn),
                                label = "ringSweep"
                            )

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(210.dp)
                                    .graphicsLayer {
                                        scaleX = breathScale
                                        scaleY = breathScale
                                    }
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = animatedSweep,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isResting || current.item.isTimed) {
                                        Text(
                                            text = formatTimer(state.timerSecondsRemaining),
                                            style = MaterialTheme.typography.displayLarge,
                                            color = ringColor
                                        )
                                        Text(
                                            text = if (isResting) "Next: Set ${
                                                if (state.currentSet < current.item.targetSets) state.currentSet + 1 else 1
                                            }" else "Hold / Drill",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = "${current.item.targetRepsOrSeconds}",
                                            style = MaterialTheme.typography.displayLarge,
                                            color = ringColor
                                        )
                                        Text(
                                            text = "TARGET REPS",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Action Controls
                            if (isResting) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.addRestSeconds(15) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(50.dp)
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("15s")
                                    }
                                    Button(
                                        onClick = { viewModel.skipRest() },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(50.dp)
                                    ) {
                                        Icon(Icons.Rounded.SkipNext, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Skip Rest")
                                    }
                                }
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (current.item.isTimed) {
                                        OutlinedButton(
                                            onClick = { viewModel.togglePause() },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(52.dp)
                                        ) {
                                            Icon(
                                                if (state.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                                contentDescription = null
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(if (state.isPaused) "Resume" else "Pause")
                                        }
                                    }
                                    val (doneMod, doneSrc) = Modifier.rememberAnticipationPress()
                                    Button(
                                        onClick = { viewModel.completeCurrentSet() },
                                        interactionSource = doneSrc,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = doneMod
                                            .weight(1.5f)
                                            .height(52.dp)
                                    ) {
                                        Icon(Icons.Rounded.Check, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Complete Set", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Collapsible Form Cues
                            Card(
                                onClick = { showFormGuide = !showFormGuide },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Form Steps & Tips", style = MaterialTheme.typography.titleMedium)
                                        Icon(
                                            if (showFormGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null
                                        )
                                    }
                                    AnimatedVisibility(visible = showFormGuide) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(top = 10.dp)
                                        ) {
                                            current.exercise.steps.forEachIndexed { idx, step ->
                                                Text("${idx + 1}. $step", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            if (current.exercise.tips.isNotEmpty()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    "Tip: ${current.exercise.tips.first()}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutCompletedView(
    routineTitle: String,
    durationSeconds: Int,
    exercisesCount: Int,
    setsCount: Int,
    onDone: () -> Unit
) {
    val trophyScale = rememberBreathingScale(0.95f, 1.07f, 1200)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Icon(
            Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .size(84.dp)
                .graphicsLayer {
                    scaleX = trophyScale
                    scaleY = trophyScale
                }
        )
        Spacer(Modifier.height(16.dp))
        Text("Session Complete!", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(6.dp))
        Text(
            text = routineTitle,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(22.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                StatPill("Time", formatTimer(durationSeconds))
                StatPill("Exercises", "$exercisesCount")
                StatPill("Sets", "$setsCount")
            }
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text("Save & Return")
        }
    }
}

@Composable
private fun StatPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
