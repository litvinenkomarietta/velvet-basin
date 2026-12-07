package com.Bohkoxu0.Nitlas.domain.model

enum class BreakReason {
    RELAY_BROKEN,
    WRONG_COLOUR,
    BASIN_FILLED
}

enum class RoundPhase {
    IDLE,
    FALLING,
    HELD,
    DELIVERING,
    CLEAR,
    BREAKING,
    FINISHED
}

data class RoundResult(
    val reason: BreakReason = BreakReason.RELAY_BROKEN,
    val score: Int = 0,
    val stage: Int = 1,
    val bestChain: Int = 1,
    val delivered: Int = 0,
    val sequence: List<OrbColor> = emptyList(),
    val deliveredCount: Int = 0,
    val brokenIndex: Int = -1,
    val newBestStage: Boolean = false
)
