package com.Bohkoxu0.Nitlas.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.domain.model.OrbColor

fun orbTint(color: OrbColor): Color = when (color) {
    OrbColor.VIOLET -> VelvetPalette.Secondary
    OrbColor.AMBER -> VelvetPalette.AccentAmber
    OrbColor.MINT -> VelvetPalette.AccentMint
}

private fun orbDrawable(color: OrbColor): Int = when (color) {
    OrbColor.VIOLET -> R.drawable.sprite_1
    OrbColor.AMBER -> R.drawable.sprite_2
    OrbColor.MINT -> R.drawable.sprite_3
}

private fun orbDescription(color: OrbColor): Int = when (color) {
    OrbColor.VIOLET -> R.string.cd_orb_violet
    OrbColor.AMBER -> R.string.cd_orb_amber
    OrbColor.MINT -> R.string.cd_orb_mint
}

@Composable
fun OrbView(
    color: OrbColor,
    size: Dp,
    modifier: Modifier = Modifier,
    describe: Boolean = true
) {
    Image(
        painter = painterResource(orbDrawable(color)),
        contentDescription = if (describe) stringResource(orbDescription(color)) else null,
        contentScale = ContentScale.Fit,
        modifier = modifier.size(size)
    )
}
