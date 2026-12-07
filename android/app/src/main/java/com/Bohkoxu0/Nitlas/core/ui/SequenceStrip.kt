package com.Bohkoxu0.Nitlas.core.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.domain.model.OrbColor

@Composable
fun SequenceStrip(
    required: List<OrbColor>,
    deliveredCount: Int,
    modifier: Modifier = Modifier,
    brokenIndex: Int = -1,
    animateNext: Boolean = true
) {
    val pulse = nextDotAlpha(animateNext)
    val description = stringResource(R.string.state_sequence, deliveredCount, required.size)

    Row(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        required.forEachIndexed { index, color ->
            val done = index < deliveredCount
            val isNext = index == deliveredCount
            val broken = index == brokenIndex
            val tint = orbTint(color)
            val diameter = if (isNext) 18.dp else 14.dp
            Box(
                modifier = Modifier
                    .size(diameter)
                    .background(
                        color = if (done) tint else tint.copy(alpha = 0.45f),
                        shape = CircleShape
                    )
                    .border(
                        width = if (isNext || broken) 2.dp else 0.dp,
                        color = when {
                            broken -> VelvetPalette.AccentAmber
                            isNext -> VelvetPalette.TextPrimary.copy(alpha = pulse)
                            else -> VelvetPalette.Hairline.copy(alpha = 0f)
                        },
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Text(
                        text = checkGlyph,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = VelvetPalette.BackgroundDeepest
                    )
                }
            }
        }
    }
}

@Composable
private fun nextDotAlpha(animate: Boolean): Float {
    if (!animate) return 1f
    val transition = rememberInfiniteTransition()
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        )
    )
    return pulse
}

private const val checkGlyph = "✓"
