package com.Bohkoxu0.Nitlas.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette

@Composable
fun SegmentedSelector(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedLabel = options.getOrElse(selectedIndex) { options.firstOrNull().orEmpty() }
    val description = stringResource(R.string.state_selected, selectedLabel)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .semantics { stateDescription = description },
        shape = RoundedCornerShape(14.dp),
        color = VelvetPalette.SurfaceHighest.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val active = index == selectedIndex
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .background(
                            color = if (active) {
                                VelvetPalette.Primary
                            } else {
                                VelvetPalette.SurfaceRaised.copy(alpha = 0.9f)
                            },
                            shape = RoundedCornerShape(11.dp)
                        )
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) {
                            VelvetPalette.BackgroundDeepest
                        } else {
                            VelvetPalette.TextSecondary
                        }
                    )
                }
            }
        }
    }
}
