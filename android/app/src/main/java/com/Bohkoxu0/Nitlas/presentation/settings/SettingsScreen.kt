package com.Bohkoxu0.Nitlas.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.R
import com.Bohkoxu0.Nitlas.core.di.AppViewModelFactory
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.core.ui.ScreenBackground
import com.Bohkoxu0.Nitlas.core.ui.SecondaryButton
import com.Bohkoxu0.Nitlas.core.ui.SegmentedSelector
import com.Bohkoxu0.Nitlas.domain.model.PreviewSpeed
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide
import com.Bohkoxu0.Nitlas.presentation.dialog.ResetProgressDialog

@Composable
fun SettingsRoute(
    factory: AppViewModelFactory,
    onMenu: () -> Unit
) {
    val viewModel: SettingsViewModel = viewModel(factory = factory)
    val state by viewModel.state.collectAsStateWithLifecycle()
    SettingsScreen(
        state = state,
        onSpeedSelected = viewModel::onSpeedSelected,
        onSideSelected = viewModel::onSideSelected,
        onAssistChanged = viewModel::onAssistChanged,
        onResetRequested = viewModel::onResetRequested,
        onResetConfirmed = viewModel::onResetConfirmed,
        onResetDismissed = viewModel::onResetDismissed,
        onMenu = onMenu
    )
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onSpeedSelected: (Int) -> Unit,
    onSideSelected: (Int) -> Unit,
    onAssistChanged: (Boolean) -> Unit,
    onResetRequested: () -> Unit,
    onResetConfirmed: () -> Unit,
    onResetDismissed: () -> Unit,
    onMenu: () -> Unit
) {
    val speedOptions = listOf(
        stringResource(R.string.speed_slow),
        stringResource(R.string.speed_normal),
        stringResource(R.string.speed_swift)
    )
    val sideOptions = listOf(
        stringResource(R.string.side_left),
        stringResource(R.string.side_right)
    )
    val assistState = if (state.relayAssist) {
        stringResource(R.string.state_assist_on)
    } else {
        stringResource(R.string.state_assist_off)
    }

    ScreenBackground(
        imageAlpha = 0.30f,
        overlay = Brush.verticalGradient(
            listOf(
                VelvetPalette.BackgroundBase.copy(alpha = 0.93f),
                VelvetPalette.SettingsBleed.copy(alpha = 0.9f),
                VelvetPalette.BackgroundNear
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
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.settings),
                style = MaterialTheme.typography.headlineMedium,
                color = VelvetPalette.TextPrimary
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                OptionCard(
                    title = stringResource(R.string.setting_preview_speed),
                    explanation = stringResource(R.string.setting_preview_speed_hint)
                ) {
                    SegmentedSelector(
                        options = speedOptions,
                        selectedIndex = PreviewSpeed.entries.indexOf(state.previewSpeed),
                        onSelect = onSpeedSelected
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OptionCard(
                    title = stringResource(R.string.setting_thumb_side),
                    explanation = stringResource(R.string.setting_thumb_side_hint)
                ) {
                    SegmentedSelector(
                        options = sideOptions,
                        selectedIndex = ThumbSide.entries.indexOf(state.thumbSide),
                        onSelect = onSideSelected
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                OptionCard(
                    title = stringResource(R.string.setting_relay_assist),
                    explanation = stringResource(R.string.setting_relay_assist_hint)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = state.relayAssist,
                            onCheckedChange = onAssistChanged,
                            modifier = Modifier.semantics { stateDescription = assistState },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = VelvetPalette.BackgroundDeepest,
                                checkedTrackColor = VelvetPalette.Primary,
                                uncheckedThumbColor = VelvetPalette.TextFaint,
                                uncheckedTrackColor = VelvetPalette.SurfaceHighest
                            )
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onResetRequested,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, VelvetPalette.AccentAmber),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = VelvetPalette.AccentAmber
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = stringResource(R.string.reset_progress),
                    style = MaterialTheme.typography.labelSmall,
                    color = VelvetPalette.AccentAmber
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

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

    if (state.confirmReset) {
        ResetProgressDialog(
            onConfirm = onResetConfirmed,
            onDismiss = onResetDismissed
        )
    }
}

@Composable
private fun OptionCard(
    title: String,
    explanation: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = VelvetPalette.SurfaceRaised.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, VelvetPalette.Secondary.copy(alpha = 0.16f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = VelvetPalette.TextPrimary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = explanation,
                style = MaterialTheme.typography.bodyLarge,
                color = VelvetPalette.TextMuted
            )
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}
