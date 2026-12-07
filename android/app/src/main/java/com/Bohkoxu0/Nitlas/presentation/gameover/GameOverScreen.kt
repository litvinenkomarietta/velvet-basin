package com.Bohkoxu0.Nitlas.presentation.gameover

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.di.AppViewModelFactory
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.PrimaryButton
import com.Bohkoxu0.Nitlas.core.ui.ScreenBackground
import com.Bohkoxu0.Nitlas.core.ui.SecondaryButton
import com.Bohkoxu0.Nitlas.core.ui.SequenceStrip
import com.Bohkoxu0.Nitlas.core.ui.StatCard
import com.Bohkoxu0.Nitlas.core.ui.formatCount
import com.Bohkoxu0.Nitlas.domain.model.BreakReason
import com.Bohkoxu0.Nitlas.domain.model.RoundResult

private data class ResultStat(
    val label: String,
    val value: String,
    val accent: Color
)

@Composable
fun GameOverRoute(
    factory: AppViewModelFactory,
    result: RoundResult,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val viewModel: GameOverViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    GameOverScreen(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
fun GameOverScreen(
    result: RoundResult,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val lift by animateFloatAsState(
        targetValue = if (entered) 0f else 32f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
    )
    val fade by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
    )
    val ribbonScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.7f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
    )

    val headline = when (result.reason) {
        BreakReason.WRONG_COLOUR -> stringResource(R.string.wrong_colour)
        BreakReason.BASIN_FILLED -> stringResource(R.string.basin_filled)
        else -> stringResource(R.string.relay_broken)
    }
    val headlineColor = if (result.reason == BreakReason.BASIN_FILLED) {
        VelvetPalette.AccentMint
    } else {
        VelvetPalette.AccentAmber
    }

    val scoreLabel = stringResource(R.string.stat_score)
    val chainLabel = stringResource(R.string.stat_best_chain)
    val stageLabel = stringResource(R.string.stat_stage)
    val chainValue = stringResource(R.string.chain_value, result.bestChain)

    val stats = ArrayList<ResultStat>(3)
    if (result.score > 0) {
        stats.add(ResultStat(scoreLabel, formatCount(result.score), VelvetPalette.Secondary))
    }
    if (result.bestChain > 0) {
        stats.add(ResultStat(chainLabel, chainValue, VelvetPalette.AccentMint))
    }
    if (result.stage > 0) {
        stats.add(ResultStat(stageLabel, formatCount(result.stage), VelvetPalette.AccentAmber))
    }

    ScreenBackground(
        imageAlpha = 0.45f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundNear.copy(alpha = 0.92f),
                VelvetPalette.ResultBleed.copy(alpha = 0.86f),
                VelvetPalette.BackgroundNear.copy(alpha = 0.96f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (result.newBestStage) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = ribbonScale
                                scaleY = ribbonScale
                            }
                            .height(32.dp)
                            .background(
                                color = VelvetPalette.AccentMint.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.new_best_stage),
                            style = MaterialTheme.typography.labelSmall,
                            color = VelvetPalette.AccentMint
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    color = headlineColor,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(
                        R.string.result_context,
                        result.stage,
                        result.delivered
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = VelvetPalette.TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationY = lift
                            alpha = fade
                        }
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = VelvetPalette.Primary,
                            spotColor = VelvetPalette.Secondary
                        ),
                    shape = RoundedCornerShape(24.dp),
                    color = VelvetPalette.SurfaceRaised.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.18f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (stats.size >= 2) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                stats.forEach { stat ->
                                    StatCard(
                                        label = stat.label,
                                        value = stat.value,
                                        accent = stat.accent,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                        if (result.delivered == 0) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = stringResource(R.string.no_orbs),
                                style = MaterialTheme.typography.bodyLarge,
                                color = VelvetPalette.TextFaint,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (result.sequence.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            SequenceStrip(
                                required = result.sequence,
                                deliveredCount = result.deliveredCount,
                                brokenIndex = result.brokenIndex,
                                animateNext = false
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.stat_best_stage),
                            style = MaterialTheme.typography.labelSmall,
                            color = VelvetPalette.TextFaint
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatCount(state.bestStage),
                            style = MaterialTheme.typography.titleMedium,
                            color = VelvetPalette.TextSecondary
                        )
                    }
                }
            }

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = onPlayAgain,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                onClick = onMenu,
                leadingPainter = painterResource(R.drawable.icon_home),
                leadingDescription = stringResource(R.string.cd_home),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
