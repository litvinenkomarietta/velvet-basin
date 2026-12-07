package com.Bohkoxu0.Nitlas.presentation.game

import com.Bohkoxu0.Nitlas.domain.model.DamperKey
import com.Bohkoxu0.Nitlas.domain.model.OrbColor
import com.Bohkoxu0.Nitlas.domain.model.RoundPhase
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide

data class GameUiState(
    val stage: Int = 1,
    val tierCount: Int = 2,
    val phase: RoundPhase = RoundPhase.IDLE,
    val sequence: List<OrbColor> = emptyList(),
    val deliveredIndex: Int = 0,
    val integrity: Int = 3,
    val maxIntegrity: Int = 3,
    val chain: Int = 1,
    val score: Int = 0,
    val delivered: Int = 0,
    val carriages: List<Float> = emptyList(),
    val focusedTier: Int = 0,
    val heldTier: Int = -1,
    val heldColor: OrbColor? = null,
    val orbColor: OrbColor? = null,
    val orbColumn: Float = 3.5f,
    val orbTier: Int = 0,
    val orbProgress: Float = 0f,
    val orbVisible: Boolean = false,
    val previewQueue: List<OrbColor> = emptyList(),
    val dampers: Set<DamperKey> = emptySet(),
    val swapTier: Int = -1,
    val swapAvailable: Boolean = false,
    val assistEnabled: Boolean = true,
    val assistColumn: Int = -1,
    val thumbSide: ThumbSide = ThumbSide.RIGHT,
    val dropEnabled: Boolean = true,
    val paused: Boolean = false,
    val stageClear: Boolean = false,
    val shaking: Boolean = false
)
