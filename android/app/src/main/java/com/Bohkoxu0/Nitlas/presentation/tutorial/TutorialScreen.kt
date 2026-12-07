package com.Bohkoxu0.Nitlas.presentation.tutorial

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.config.GameConfig
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.OrbView
import com.Bohkoxu0.Nitlas.core.ui.PrimaryButton
import com.Bohkoxu0.Nitlas.core.ui.ScreenBackground
import com.Bohkoxu0.Nitlas.core.ui.SecondaryButton
import com.Bohkoxu0.Nitlas.core.ui.SequenceStrip
import com.Bohkoxu0.Nitlas.core.di.AppViewModelFactory
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import kotlin.math.floor

private val PRACTICE_HEIGHT = 196.dp
private val TRACK_ZONE = 40.dp
private val CARRIAGE_HEIGHT = 26.dp
private val ORB_SIZE = 20.dp

@Composable
fun TutorialRoute(
    factory: AppViewModelFactory,
    onMenu: () -> Unit
) {
    val viewModel: TutorialViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        viewModel.restart()
        onDispose { viewModel.stop() }
    }

    LaunchedEffect(state.finished) {
        if (state.finished) {
            onMenu()
        }
    }

    TutorialScreen(
        state = state,
        onDragColumns = viewModel::onDrag,
        onRelay = viewModel::onRelay,
        onNext = viewModel::onNext,
        onSkip = viewModel::onSkip,
        onMenu = onMenu
    )
}

@Composable
fun TutorialScreen(
    state: TutorialUiState,
    onDragColumns: (Float) -> Unit,
    onRelay: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onMenu: () -> Unit
) {
    val titles = listOf(
        stringResource(R.string.tutorial_step_1_title),
        stringResource(R.string.tutorial_step_2_title),
        stringResource(R.string.tutorial_step_3_title),
        stringResource(R.string.tutorial_step_4_title)
    )
    val gestures = listOf(
        stringResource(R.string.tutorial_step_1_gesture),
        stringResource(R.string.tutorial_step_2_gesture),
        stringResource(R.string.tutorial_step_3_gesture),
        stringResource(R.string.tutorial_step_4_gesture)
    )
    val results = listOf(
        stringResource(R.string.tutorial_step_1_result),
        stringResource(R.string.tutorial_step_2_result),
        stringResource(R.string.tutorial_step_3_result),
        stringResource(R.string.tutorial_step_4_result)
    )
    val index = state.step.coerceIn(0, titles.size - 1)

    ScreenBackground(
        imageAlpha = 0.30f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundBase.copy(alpha = 0.92f),
                VelvetPalette.TutorialBleed.copy(alpha = 0.9f),
                VelvetPalette.BackgroundNear
            )
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val boardMaxWidth = minOf(maxWidth - 64.dp, 380.dp)
            val cell = floor((boardMaxWidth - 16.dp).value / PegLayout.COLUMNS).dp
            val boardWidth = cell * PegLayout.COLUMNS + 16.dp
            val cellPx = with(LocalDensity.current) { cell.toPx() }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.tutorial),
                    style = MaterialTheme.typography.headlineMedium,
                    color = VelvetPalette.TextPrimary
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    PracticeCabinet(
                        state = state,
                        cell = cell,
                        boardWidth = boardWidth
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state.step == 3) {
                        SequenceStrip(
                            required = listOf(state.requiredColor),
                            deliveredCount = state.deliveredCount,
                            animateNext = false
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = VelvetPalette.SurfaceRaised.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.16f))
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = titles[index],
                                style = MaterialTheme.typography.titleMedium,
                                color = VelvetPalette.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = gestures[index],
                                style = MaterialTheme.typography.bodyLarge,
                                color = VelvetPalette.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = results[index],
                                style = MaterialTheme.typography.labelSmall,
                                color = VelvetPalette.TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (dot in titles.indices) {
                            Box(
                                modifier = Modifier
                                    .size(if (dot == index) 10.dp else 8.dp)
                                    .background(
                                        color = if (dot <= index) {
                                            VelvetPalette.Secondary
                                        } else {
                                            VelvetPalette.Peg
                                        },
                                        shape = CircleShape
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    PracticeRail(
                        cellPx = cellPx,
                        onDragColumns = onDragColumns,
                        onRelay = onRelay,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = stringResource(R.string.tutorial_progress, index + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelvetPalette.TextFaint
                )
                Spacer(modifier = Modifier.height(10.dp))

                PrimaryButton(
                    text = stringResource(R.string.next),
                    onClick = onNext,
                    enabled = state.stepDone,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.skip),
                        onClick = onSkip,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.menu),
                        onClick = onMenu,
                        leadingPainter = painterResource(R.drawable.icon_home),
                        leadingDescription = stringResource(R.string.cd_home),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun PracticeCabinet(
    state: TutorialUiState,
    cell: Dp,
    boardWidth: Dp
) {
    val innerWidth = cell * PegLayout.COLUMNS
    val heldColor = state.heldColor

    Surface(
        modifier = Modifier
            .width(boardWidth)
            .height(PRACTICE_HEIGHT),
        shape = RoundedCornerShape(22.dp),
        color = VelvetPalette.GameMid,
        border = BorderStroke(2.dp, VelvetPalette.Hairline)
    ) {
        Box(modifier = Modifier.padding(8.dp)) {
            Box(
                modifier = Modifier
                    .width(innerWidth)
                    .fillMaxHeight()
                    .background(VelvetPalette.TierOne, RoundedCornerShape(16.dp))
            )
            Canvas(
                modifier = Modifier
                    .width(innerWidth)
                    .fillMaxHeight()
            ) {
                val cellPx = cell.toPx()
                for (row in 0 until PegLayout.ROWS_PER_TIER) {
                    val y = size.height * (0.18f + row * 0.20f)
                    for (peg in 0 until PegLayout.pegCount(row)) {
                        drawCircle(
                            color = VelvetPalette.Peg,
                            radius = 5.dp.toPx(),
                            center = Offset(PegLayout.pegCenter(row, peg) * cellPx, y)
                        )
                    }
                }
                drawLine(
                    color = VelvetPalette.Hairline,
                    start = Offset(0f, size.height - TRACK_ZONE.toPx() + 2.dp.toPx()),
                    end = Offset(size.width, size.height - TRACK_ZONE.toPx() + 2.dp.toPx()),
                    strokeWidth = 4.dp.toPx()
                )
            }

            val carriageLeft = cell * (state.carriageColumn - GameConfig.CARRIAGE_HALF_COLUMNS)
            val carriageTop = PRACTICE_HEIGHT - 16.dp - TRACK_ZONE + 6.dp
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_carriage),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(cell * 1.5f)
                    .height(CARRIAGE_HEIGHT)
                    .graphicsLayer {
                        translationX = carriageLeft.toPx()
                        translationY = carriageTop.toPx()
                    }
            )

            if (heldColor != null) {
                val restLeft = cell * state.carriageColumn - ORB_SIZE / 2
                OrbView(
                    color = heldColor,
                    size = ORB_SIZE,
                    modifier = Modifier.graphicsLayer {
                        translationX = restLeft.toPx()
                        translationY = (carriageTop - ORB_SIZE + 6.dp).toPx()
                    }
                )
            }

            if (state.orbVisible) {
                val flyLeft = cell * state.orbColumn - ORB_SIZE / 2
                val flyTop = (PRACTICE_HEIGHT - 16.dp - TRACK_ZONE) * state.orbProgress
                OrbView(
                    color = state.orbColor,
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

@Composable
private fun PracticeRail(
    cellPx: Float,
    onDragColumns: (Float) -> Unit,
    onRelay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val threshold = with(density) { GameConfig.RELAY_SWIPE_DP.dp.toPx() }
    val accumulator = remember { floatArrayOf(0f) }

    Surface(
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(22.dp),
        color = VelvetPalette.SurfaceSheet.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.2f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(cellPx) {
                    detectDragGestures(
                        onDragStart = { accumulator[0] = 0f },
                        onDragEnd = { accumulator[0] = 0f },
                        onDragCancel = { accumulator[0] = 0f }
                    ) { change, dragAmount ->
                        change.consume()
                        if (cellPx > 0f) {
                            onDragColumns(dragAmount.x / cellPx)
                        }
                        accumulator[0] += dragAmount.y
                        if (accumulator[0] < -threshold) {
                            accumulator[0] = 0f
                            onRelay()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.rail_hint),
                style = MaterialTheme.typography.labelSmall,
                color = VelvetPalette.TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
