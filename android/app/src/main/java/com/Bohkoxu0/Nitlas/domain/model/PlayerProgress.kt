package com.Bohkoxu0.Nitlas.domain.model

data class PlayerProgress(
    val bestStage: Int = 0,
    val bestChain: Int = 0,
    val totalDelivered: Int = 0,
    val tutorialDone: Boolean = false
)
