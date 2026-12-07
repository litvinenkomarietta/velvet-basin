package com.Bohkoxu0.Nitlas.presentation.splash

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.di.AppViewModelFactory
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.ScreenBackground
import kotlin.math.sin

@Composable
fun SplashRoute(
    factory: AppViewModelFactory,
    onFinished: () -> Unit
) {
    val viewModel: SplashViewModel = viewModel(factory = factory)
    val finished by viewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(finished) {
        if (finished) {
            onFinished()
        }
    }

    SplashScreen()
}

@Composable
fun SplashScreen() {
    val transition = rememberInfiniteTransition()
    val ringPulse by transition.animateFloat(
        initialValue = 0.30f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val moteTravel by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )
    val breathe by transition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    ScreenBackground(
        imageAlpha = 0.35f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundDeepest,
                VelvetPalette.BackgroundBase.copy(alpha = 0.94f),
                VelvetPalette.BackgroundDeepest
            )
        )
    ) {
        MoteField(progress = moteTravel, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRings(ringPulse)
                }
                Surface(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer {
                            scaleX = breathe
                            scaleY = breathe
                        }
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(32.dp),
                            ambientColor = VelvetPalette.Primary,
                            spotColor = VelvetPalette.Secondary
                        ),
                    shape = RoundedCornerShape(32.dp),
                    color = VelvetPalette.SurfaceSheet.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.22f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(136.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = stringResource(R.string.app_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    shadow = Shadow(
                        color = VelvetPalette.Primary,
                        offset = Offset(0f, 0f),
                        blurRadius = 42f
                    )
                ),
                color = VelvetPalette.TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.loader_subtitle),
                style = MaterialTheme.typography.labelSmall,
                color = VelvetPalette.Secondary.copy(alpha = 0.78f)
            )

            Spacer(modifier = Modifier.height(44.dp))

            LinearProgressIndicator(
                modifier = Modifier
                    .width(168.dp)
                    .height(4.dp),
                color = VelvetPalette.Secondary,
                trackColor = VelvetPalette.SurfaceHighest
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.labelSmall,
                color = VelvetPalette.TextFaint
            )
        }
    }
}

@Composable
private fun MoteField(progress: Float, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val columns = 5
        for (index in 0 until columns) {
            val phase = (progress + index * 0.21f) % 1f
            val x = size.width * (0.16f + index * 0.17f) +
                sin((phase + index) * 6.283f) * size.width * 0.035f
            val y = size.height * (phase * 1.1f - 0.05f)
            val tint = when (index % 3) {
                0 -> VelvetPalette.Secondary
                1 -> VelvetPalette.AccentAmber
                else -> VelvetPalette.AccentMint
            }
            drawCircle(
                color = tint.copy(alpha = 0.22f),
                radius = 8.dp.toPx() * 0.5f,
                center = Offset(x, y)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRings(pulse: Float) {
    val radius = size.minDimension
    val stroke = Stroke(width = 1.5.dp.toPx())
    val factors = listOf(0.34f, 0.44f, 0.54f)
    factors.forEachIndexed { index, factor ->
        val alpha = (pulse * (1f - index * 0.22f)).coerceIn(0.04f, 0.34f)
        drawCircle(
            color = VelvetPalette.Primary.copy(alpha = alpha),
            radius = radius * factor,
            center = center,
            style = stroke
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                VelvetPalette.Primary.copy(alpha = 0.16f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 0.62f
        ),
        radius = radius * 0.62f,
        center = center
    )
}
