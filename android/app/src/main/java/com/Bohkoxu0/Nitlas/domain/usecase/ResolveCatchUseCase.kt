package com.Bohkoxu0.Nitlas.domain.usecase

import kotlin.math.abs

class ResolveCatchUseCase {

    operator fun invoke(
        orbColumn: Float,
        carriageColumn: Float,
        halfWidth: Float,
        forgiveness: Float
    ): Boolean = abs(orbColumn - carriageColumn) <= halfWidth + forgiveness
}
