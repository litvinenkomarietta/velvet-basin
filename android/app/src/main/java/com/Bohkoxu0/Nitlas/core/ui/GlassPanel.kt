package com.Bohkoxu0.Nitlas.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette

@Composable
fun GlassPanel(
    shape: Shape,
    modifier: Modifier = Modifier,
    container: Color = VelvetPalette.SurfaceSheet.copy(alpha = 0.92f),
    borderColor: Color = VelvetPalette.Secondary.copy(alpha = 0.18f),
    elevation: Dp = 12.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = VelvetPalette.Primary,
            spotColor = VelvetPalette.Secondary
        ),
        shape = shape,
        color = container,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(content = content)
    }
}
