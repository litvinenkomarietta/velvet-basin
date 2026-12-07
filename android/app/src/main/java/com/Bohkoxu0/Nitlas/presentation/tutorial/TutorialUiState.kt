package com.Bohkoxu0.Nitlas.presentation.tutorial

import com.Bohkoxu0.Nitlas.domain.model.OrbColor

data class TutorialUiState(
    val step: Int = 0,
    val stepDone: Boolean = false,
    val carriageColumn: Float = 3.5f,
    val dragCovered: Float = 0f,
    val orbColumn: Float = 3.5f,
    val orbProgress: Float = 0f,
    val orbVisible: Boolean = false,
    val orbColor: OrbColor = OrbColor.VIOLET,
    val heldColor: OrbColor? = null,
    val requiredColor: OrbColor = OrbColor.AMBER,
    val deliveredCount: Int = 0,
    val finished: Boolean = false
)
