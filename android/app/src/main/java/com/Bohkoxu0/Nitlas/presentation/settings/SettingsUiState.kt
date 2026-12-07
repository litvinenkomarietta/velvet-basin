package com.Bohkoxu0.Nitlas.presentation.settings

import com.Bohkoxu0.Nitlas.domain.model.PreviewSpeed
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide

data class SettingsUiState(
    val previewSpeed: PreviewSpeed = PreviewSpeed.NORMAL,
    val thumbSide: ThumbSide = ThumbSide.RIGHT,
    val relayAssist: Boolean = true,
    val confirmReset: Boolean = false
)
