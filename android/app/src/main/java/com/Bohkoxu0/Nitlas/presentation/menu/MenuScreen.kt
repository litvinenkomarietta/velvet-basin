package com.Bohkoxu0.Nitlas.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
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
import com.Bohkoxu0.Nitlas.core.ui.StatCard
import com.Bohkoxu0.Nitlas.core.ui.formatCount

private data class MenuStat(
    val label: String,
    val value: String,
    val accent: Color
)

@Composable
fun MenuRoute(
    factory: AppViewModelFactory,
    onPlay: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    val viewModel: MenuViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    MenuScreen(
        state = state,
        onPlay = onPlay,
        onTutorial = onTutorial,
        onSettings = onSettings
    )
}

@Composable
fun MenuScreen(
    state: MenuUiState,
    onPlay: () -> Unit,
    onTutorial: () -> Unit,
    onSettings: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
    val sheetLift by animateFloatAsState(
        targetValue = if (entered) 0f else 48f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
    )
    val sheetAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
    )

    val transition = rememberInfiniteTransition()
    val logoBreath by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val pillTravel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val bestStageLabel = stringResource(R.string.stat_best_stage)
    val bestChainLabel = stringResource(R.string.stat_best_chain)
    val deliveredLabel = stringResource(R.string.stat_delivered)
    val chainValue = stringResource(R.string.chain_value, state.bestChain)

    val stats = ArrayList<MenuStat>(3)
    if (state.bestStage > 0) {
        stats.add(MenuStat(bestStageLabel, formatCount(state.bestStage), VelvetPalette.Secondary))
    }
    if (state.bestChain > 0) {
        stats.add(MenuStat(bestChainLabel, chainValue, VelvetPalette.AccentMint))
    }
    if (state.totalDelivered > 0) {
        stats.add(
            MenuStat(deliveredLabel, formatCount(state.totalDelivered), VelvetPalette.AccentAmber)
        )
    }

    ScreenBackground(
        imageAlpha = 0.85f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundBase.copy(alpha = 0.10f),
                VelvetPalette.BackgroundBase.copy(alpha = 0.55f),
                VelvetPalette.BackgroundNear.copy(alpha = 0.96f)
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(R.drawable.logo),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(128.dp)
                            .graphicsLayer {
                                scaleX = logoBreath
                                scaleY = logoBreath
                            }
                            .shadow(
                                elevation = 24.dp,
                                shape = RoundedCornerShape(64.dp),
                                ambientColor = VelvetPalette.Primary,
                                spotColor = VelvetPalette.Primary
                            )
                    )
                    Spacer(modifier = Modifier.height(26.dp))
                    RelayDiagram(
                        travel = pillTravel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 48.dp)
                            .height(74.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationY = sheetLift
                        alpha = sheetAlpha
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                        ambientColor = VelvetPalette.Primary,
                        spotColor = VelvetPalette.Secondary
                    ),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = VelvetPalette.SurfaceSheet.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.16f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = stringResource(R.string.app_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = VelvetPalette.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = VelvetPalette.TextMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    if (stats.size >= 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                    } else {
                        Text(
                            text = stringResource(R.string.first_relay),
                            style = MaterialTheme.typography.bodyLarge,
                            color = VelvetPalette.TextFaint,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.menu_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = VelvetPalette.TextFaint,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    PrimaryButton(
                        text = stringResource(R.string.play),
                        onClick = onPlay,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SecondaryButton(
                            text = stringResource(R.string.tutorial),
                            onClick = onTutorial,
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = stringResource(R.string.settings),
                            onClick = onSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun RelayDiagram(travel: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val rows = 3
        val rowGap = size.height * 0.22f
        for (row in 0 until rows) {
            val count = if (row % 2 == 0) 4 else 3
            val offset = if (row % 2 == 0) 0f else size.width / 8f
            for (index in 0 until count) {
                val x = offset + size.width * (index + 0.5f) / 4f
                val y = rowGap * (row + 0.4f)
                drawCircle(
                    color = VelvetPalette.Peg,
                    radius = 3.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
        val pillWidth = 28.dp.toPx()
        val pillHeight = 12.dp.toPx()
        val trackStart = 0f
        val trackEnd = size.width - pillWidth
        val pillX = trackStart + (trackEnd - trackStart) * travel
        val pillY = size.height - pillHeight - 4.dp.toPx()
        drawRoundRect(
            color = VelvetPalette.Primary,
            topLeft = Offset(pillX, pillY),
            size = Size(pillWidth, pillHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillHeight / 2f)
        )
        drawLine(
            color = VelvetPalette.Hairline,
            start = Offset(0f, size.height - 2.dp.toPx()),
            end = Offset(size.width, size.height - 2.dp.toPx()),
            strokeWidth = 2.dp.toPx()
        )
    }
}
