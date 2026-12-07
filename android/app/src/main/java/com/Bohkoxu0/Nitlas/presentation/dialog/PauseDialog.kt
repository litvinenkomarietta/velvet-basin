package com.Bohkoxu0.Nitlas.presentation.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.IntegrityMeter

@Composable
fun PauseDialog(
    stage: Int,
    chain: Int,
    integrity: Int,
    maxIntegrity: Int,
    onResume: () -> Unit,
    onMenu: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onResume,
        containerColor = VelvetPalette.SurfaceRaised,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = stringResource(R.string.relay_paused),
                style = MaterialTheme.typography.titleMedium,
                color = VelvetPalette.TextPrimary
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.pause_context, stage, chain),
                    style = MaterialTheme.typography.bodyLarge,
                    color = VelvetPalette.TextMuted
                )
                Spacer(modifier = Modifier.height(12.dp))
                IntegrityMeter(intact = integrity, total = maxIntegrity)
            }
        },
        confirmButton = {
            TextButton(onClick = onResume) {
                Text(
                    text = stringResource(R.string.resume),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelvetPalette.Secondary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onMenu) {
                Text(
                    text = stringResource(R.string.menu),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelvetPalette.TextMuted
                )
            }
        }
    )
}
