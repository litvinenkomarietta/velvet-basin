package com.Bohkoxu0.Nitlas.presentation.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.di.AppViewModelFactory
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.GlassPanel
import com.Bohkoxu0.Nitlas.core.ui.IntegrityMeter
import com.Bohkoxu0.Nitlas.core.ui.ScreenBackground
import com.Bohkoxu0.Nitlas.core.ui.SequenceStrip
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import com.Bohkoxu0.Nitlas.domain.model.RoundResult
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide
import com.Bohkoxu0.Nitlas.presentation.dialog.PauseDialog
import kotlin.math.floor

@Composable
fun GameRoute(
    factory: AppViewModelFactory,
    runId: Long,
    onGameOver: (RoundResult) -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { result ->
            onGameOver(result)
        }
    }

    DisposableEffect(runId) {
        viewModel.startRun(runId)
        onDispose { viewModel.pause() }
    }

    BackHandler {
        if (state.paused) {
            onMenu()
        } else {
            viewModel.onPauseRequested()
        }
    }

    GameScreen(
        state = state,
        onPause = viewModel::onPauseRequested,
        onResume = viewModel::onResumeRequested,
        onMenu = onMenu,
        onDrop = viewModel::onDrop,
        onDragColumns = viewModel::onDrag,
        onRelay = viewModel::onRelaySwipe,
        onSwap = viewModel::onSwapRequested
    )
}

@Composable
fun GameScreen(
    state: GameUiState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit,
    onDrop: () -> Unit,
    onDragColumns: (Float) -> Unit,
    onRelay: () -> Unit,
    onSwap: () -> Unit
) {
    ScreenBackground(
        imageAlpha = 0.22f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundNear,
                VelvetPalette.GameMid.copy(alpha = 0.94f),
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
            ) {
                GameHeader(
                    state = state,
                    onPause = onPause,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.thumbSide == ThumbSide.LEFT) {
                        PreviewLane(state = state, modifier = Modifier.width(28.dp))
                    } else {
                        Spacer(modifier = Modifier.width(28.dp))
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        CabinetBoard(
                            state = state,
                            cell = cell,
                            boardWidth = boardWidth,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 6.dp)
                        )
                        if (state.stageClear) {
                            StageClearOverlay(modifier = Modifier.align(Alignment.Center))
                        }
                    }
                    if (state.thumbSide == ThumbSide.RIGHT) {
                        PreviewLane(state = state, modifier = Modifier.width(28.dp))
                    } else {
                        Spacer(modifier = Modifier.width(28.dp))
                    }
                }

                ThumbRail(
                    state = state,
                    cellPx = cellPx,
                    onDragColumns = onDragColumns,
                    onRelay = onRelay,
                    onSwap = onSwap,
                    onDrop = onDrop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (state.paused) {
        PauseDialog(
            stage = state.stage,
            chain = state.chain,
            integrity = state.integrity,
            maxIntegrity = state.maxIntegrity,
            onResume = onResume,
            onMenu = onMenu
        )
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassPanel(
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.height(72.dp),
        container = VelvetPalette.SurfaceSheet.copy(alpha = 0.88f),
        borderColor = VelvetPalette.Secondary.copy(alpha = 0.14f),
        elevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onPause,
                modifier = Modifier.size(48.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = stringResource(R.string.cd_pause),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.stage_label, state.stage),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelvetPalette.TextMuted
                )
                Spacer(modifier = Modifier.height(5.dp))
                SequenceStrip(
                    required = state.sequence,
                    deliveredCount = state.deliveredIndex
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.chain_label, state.chain),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (state.chain >= 2) {
                        VelvetPalette.AccentMint
                    } else {
                        VelvetPalette.TextSecondary
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                IntegrityMeter(
                    intact = state.integrity,
                    total = state.maxIntegrity,
                    warn = state.integrity <= 1
                )
            }
        }
    }
}
