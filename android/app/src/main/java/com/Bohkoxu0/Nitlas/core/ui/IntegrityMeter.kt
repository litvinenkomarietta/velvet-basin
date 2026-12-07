package com.Bohkoxu0.Nitlas.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette

@Composable
fun IntegrityMeter(
    intact: Int,
    total: Int,
    modifier: Modifier = Modifier,
    warn: Boolean = false
) {
    val description = stringResource(R.string.state_integrity, intact, total)
    Row(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            stateDescription = description
        },
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        for (index in 0 until total) {
            val filled = index < intact
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        color = when {
                            filled && warn -> VelvetPalette.AccentAmber
                            filled -> VelvetPalette.Secondary
                            else -> Color.Transparent
                        },
                        shape = RoundedCornerShape(3.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (filled) Color.Transparent else VelvetPalette.Peg,
                        shape = RoundedCornerShape(3.dp)
                    )
            )
        }
    }
}
