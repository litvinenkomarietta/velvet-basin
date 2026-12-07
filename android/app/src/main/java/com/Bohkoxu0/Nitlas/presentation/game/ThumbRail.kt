package com.Bohkoxu0.Nitlas.presentation.game

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.config.GameConfig
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.GlassPanel
import com.Bohkoxu0.Nitlas.domain.model.RoundPhase
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide

@Composable
fun ThumbRail(
    state: GameUiState,
    cellPx: Float,
    onDragColumns: (Float) -> Unit,
    onRelay: () -> Unit,
    onSwap: () -> Unit,
    onDrop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val relayThreshold = with(density) { GameConfig.RELAY_SWIPE_DP.dp.toPx() }
    val verticalAccum = remember { floatArrayOf(0f) }
    val dropActive = state.dropEnabled && state.phase == RoundPhase.IDLE && !state.paused

    val hint = when {
        state.phase == RoundPhase.HELD && state.swapAvailable &&
            state.focusedTier == state.swapTier -> stringResource(R.string.rail_hint_swap)
        state.phase == RoundPhase.HELD -> stringResource(R.string.rail_hint_held)
        else -> stringResource(R.string.rail_hint)
    }

    GlassPanel(
        shape = RoundedCornerShape(26.dp),
        modifier = modifier.height(92.dp),
        container = VelvetPalette.SurfaceSheet.copy(alpha = 0.92f),
        borderColor = VelvetPalette.Secondary.copy(alpha = 0.2f),
        elevation = 20.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val dragStrip = @Composable {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(cellPx) {
                            detectDragGestures(
                                onDragStart = { verticalAccum[0] = 0f },
                                onDragEnd = { verticalAccum[0] = 0f },
                                onDragCancel = { verticalAccum[0] = 0f }
                            ) { change, dragAmount ->
                                change.consume()
                                if (cellPx > 0f) {
                                    onDragColumns(dragAmount.x / cellPx)
                                }
                                verticalAccum[0] += dragAmount.y
                                if (verticalAccum[0] < -relayThreshold) {
                                    verticalAccum[0] = 0f
                                    onRelay()
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures(onLongPress = { onSwap() })
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelSmall,
                        color = VelvetPalette.TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }

            val dropButton = @Composable {
                Button(
                    onClick = onDrop,
                    enabled = dropActive,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VelvetPalette.Primary,
                        contentColor = VelvetPalette.BackgroundDeepest,
                        disabledContainerColor = VelvetPalette.Peg.copy(alpha = 0.38f),
                        disabledContentColor = VelvetPalette.TextFaint
                    ),
                    modifier = Modifier
                        .width(86.dp)
                        .fillMaxHeight()
                ) {
                    Text(
                        text = stringResource(R.string.drop),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (state.thumbSide == ThumbSide.LEFT) {
                dropButton()
                dragStrip()
            } else {
                dragStrip()
                dropButton()
            }
        }
    }
}

@Composable
fun StageClearOverlay(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.stage_clear),
            style = MaterialTheme.typography.displaySmall,
            color = VelvetPalette.AccentMint,
            textAlign = TextAlign.Center
        )
    }
}
