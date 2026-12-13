package com.dojoflow.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Motion tokens inspired by Disney's 12 Principles & The Animator's Survival Kit:
 * - Slow-in / Slow-out arcs
 * - Anticipation & Follow-Through via bouncy spring physics
 * - Living idle breathing pulse for timers & streaks
 */
object DojoMotion {
    val SlowOutFastIn = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    fun <T> bouncyFollowThrough() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> crispSnap() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium
    )
}

/**
 * Applies subtle squash-and-anticipation on press and springy follow-through on release.
 */
@Composable
fun Modifier.rememberAnticipationPress(
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    pressedScale: Float = 0.96f
): Pair<Modifier, MutableInteractionSource> {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = DojoMotion.bouncyFollowThrough(),
        label = "anticipationScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    } to interactionSource
}

@Composable
fun rememberBreathingScale(
    minScale: Float = 0.97f,
    maxScale: Float = 1.04f,
    durationMillis: Int = 1400
): Float {
    val infinite = rememberInfiniteTransition(label = "breathing")
    val value by infinite.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = DojoMotion.SlowOutFastIn),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathValue"
    )
    return value
}
