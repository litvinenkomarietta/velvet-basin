package com.Bohkoxu0.Nitlas.domain.model

enum class PreviewSpeed(
    val fallMillis: Long,
    val previewDepth: Int,
    val idleWindowMillis: Long
) {
    SLOW(1300L, 4, 3500L),
    NORMAL(850L, 3, 2500L),
    SWIFT(550L, 2, 1600L)
}

enum class ThumbSide {
    LEFT,
    RIGHT
}

data class GameSettings(
    val previewSpeed: PreviewSpeed = PreviewSpeed.NORMAL,
    val thumbSide: ThumbSide = ThumbSide.RIGHT,
    val relayAssist: Boolean = true
)
