package com.Bohkoxu0.Nitlas.presentation.game

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.config.GameConfig
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.OrbView
import com.Bohkoxu0.Nitlas.domain.model.DamperKey
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import com.Bohkoxu0.Nitlas.domain.model.RoundPhase

private val BOARD_FRAME = 8.dp
private val BASIN_HEIGHT = 52.dp
private val TRACK_ZONE = 40.dp
private val CARRIAGE_HEIGHT = 28.dp
private val ORB_SIZE = 22.dp

@Composable
fun CabinetBoard(
    state: GameUiState,
    cell: Dp,
    boardWidth: Dp,
    modifier: Modifier = Modifier
) {
    val shake by animateFloatAsState(
        targetValue = if (state.shaking) 6f else 0f,
        animationSpec = spring(dampingRatio = 0.18f, stiffness = Spring.StiffnessHigh)
    )

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val tierHeight = ((maxHeight - BASIN_HEIGHT - BOARD_FRAME * 2) / state.tierCount)
            .coerceIn(104.dp, 152.dp)
        val innerWidth = cell * PegLayout.COLUMNS
        val innerHeight = tierHeight * state.tierCount + BASIN_HEIGHT
        val boardHeight = innerHeight + BOARD_FRAME * 2
        val heldColor = state.heldColor
        val flyingColor = state.orbColor

        Surface(
            modifier = Modifier
                .width(boardWidth)
                .height(boardHeight)
                .graphicsLayer { translationX = shake * this.density }
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = VelvetPalette.Primary,
                    spotColor = VelvetPalette.Secondary
                ),
            shape = RoundedCornerShape(24.dp),
            color = VelvetPalette.GameMid,
            border = BorderStroke(2.dp, VelvetPalette.Hairline)
        ) {
            Box(modifier = Modifier.padding(BOARD_FRAME)) {
                Column(
                    modifier = Modifier
                        .width(innerWidth)
                        .height(innerHeight)
                ) {
                    for (tier in 0 until state.tierCount) {
                        val tint = when (tier % 3) {
                            0 -> VelvetPalette.TierOne
                            1 -> VelvetPalette.TierTwo
                            else -> VelvetPalette.TierThree
                        }
                        val outline = if (tier == state.focusedTier) {
                            VelvetPalette.Secondary.copy(alpha = 0.24f)
                        } else {
                            VelvetPalette.Hairline.copy(alpha = 0.6f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tierHeight)
                                .padding(bottom = 2.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(tint)
                                .border(1.dp, outline, RoundedCornerShape(16.dp))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(BASIN_HEIGHT),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = stringResource(R.string.cd_basin),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(innerWidth)
                                .height(BASIN_HEIGHT)
                        )
                    }
                }

                PegField(
                    state = state,
                    cell = cell,
                    tierHeight = tierHeight,
                    modifier = Modifier
                        .width(innerWidth)
                        .height(innerHeight)
                )

                for (tier in 0 until state.tierCount) {
                    val column = state.carriages.getOrElse(tier) { PegLayout.COLUMNS / 2f }
                    val carriageWidth = cell * 1.5f
                    val carriageLeft = cell * (column - GameConfig.CARRIAGE_HALF_COLUMNS)
                    val carriageTop = tierHeight * (tier + 1) - TRACK_ZONE + 6.dp
                    val focused = tier == state.focusedTier
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_carriage),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .width(carriageWidth)
                            .height(CARRIAGE_HEIGHT)
                            .graphicsLayer {
                                translationX = carriageLeft.toPx()
                                translationY = carriageTop.toPx()
                                alpha = if (focused) 1f else 0.55f
                            }
                    )
                    if (state.heldTier == tier && heldColor != null) {
                        val restLeft = cell * column - ORB_SIZE / 2
                        val restTop = carriageTop - ORB_SIZE + 8.dp
                        OrbView(
                            color = heldColor,
                            size = ORB_SIZE,
                            modifier = Modifier.graphicsLayer {
                                translationX = restLeft.toPx()
                                translationY = restTop.toPx()
                            }
                        )
                    }
                }

                if (state.orbVisible && flyingColor != null) {
                    val flyLeft = cell * state.orbColumn - ORB_SIZE / 2
                    val flyTop = if (state.phase == RoundPhase.DELIVERING) {
                        tierHeight * state.tierCount + BASIN_HEIGHT / 2 - ORB_SIZE / 2
                    } else {
                        tierHeight * state.orbTier +
                            (tierHeight - TRACK_ZONE) * state.orbProgress
                    }
                    OrbView(
                        color = flyingColor,
                        size = ORB_SIZE,
                        modifier = Modifier.graphicsLayer {
                            translationX = flyLeft.toPx()
                            translationY = flyTop.toPx()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PegField(
    state: GameUiState,
    cell: Dp,
    tierHeight: Dp,
    modifier: Modifier
) {
    Canvas(modifier = modifier) {
        val cellPx = cell.toPx()
        val tierPx = tierHeight.toPx()
        val trackPx = TRACK_ZONE.toPx()
        for (tier in 0 until state.tierCount) {
            val base = tierPx * tier
            for (row in 0 until PegLayout.ROWS_PER_TIER) {
                val y = base + tierPx * (0.18f + row * 0.20f)
                for (index in 0 until PegLayout.pegCount(row)) {
                    val x = PegLayout.pegCenter(row, index) * cellPx
                    val damper = DamperKey(tier, row, index) in state.dampers
                    if (damper) {
                        drawCircle(
                            color = VelvetPalette.Primary.copy(alpha = 0.55f),
                            radius = 6.5.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = VelvetPalette.Secondary.copy(alpha = 0.85f),
                            radius = 6.5.dp.toPx(),
                            center = Offset(x, y),
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    } else {
                        drawCircle(
                            color = VelvetPalette.Peg,
                            radius = 5.dp.toPx(),
                            center = Offset(x, y)
                        )
                        drawCircle(
                            color = VelvetPalette.PegHighlight,
                            radius = 5.dp.toPx(),
                            center = Offset(x, y - 0.8.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
            val railY = base + tierPx - trackPx + 2.dp.toPx()
            drawLine(
                color = VelvetPalette.Hairline,
                start = Offset(0f, railY),
                end = Offset(size.width, railY),
                strokeWidth = 4.dp.toPx()
            )
        }

        if (state.assistColumn >= 0 && state.phase == RoundPhase.FALLING) {
            val guideX = (state.assistColumn + 0.5f) * cellPx
            val startY = tierPx * state.orbTier + tierPx * state.orbProgress
            val endY = tierPx * (state.orbTier + 1) - trackPx
            val dash = 6.dp.toPx()
            var cursor = startY
            while (cursor < endY) {
                drawLine(
                    color = VelvetPalette.Secondary.copy(alpha = 0.6f),
                    start = Offset(guideX, cursor),
                    end = Offset(guideX, minOf(cursor + dash, endY)),
                    strokeWidth = 2.dp.toPx()
                )
                cursor += dash * 2f
            }
        }
    }
}

@Composable
fun PreviewLane(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .background(VelvetPalette.SurfaceRaised.copy(alpha = 0.72f))
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.previewQueue.reversed().forEach { color ->
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                OrbView(color = color, size = 14.dp, describe = false)
            }
        }
    }
}
