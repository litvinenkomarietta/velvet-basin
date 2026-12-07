package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.DamperKey
import com.Bohkoxu0.Nitlas.domain.model.DropPath
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import kotlin.random.Random

private const val DEFLECTION = 0.5f
private const val EDGE_MARGIN = 0.5f

class SimulateDropUseCase {

    operator fun invoke(
        startColumn: Float,
        tier: Int,
        dampers: Set<DamperKey>,
        random: Random
    ): DropPath {
        var column = PegLayout.clampColumn(startColumn, EDGE_MARGIN)
        val points = ArrayList<Float>(PegLayout.ROWS_PER_TIER + 1)
        points.add(column)
        for (row in 0 until PegLayout.ROWS_PER_TIER) {
            val peg = PegLayout.nearestPeg(row, column)
            val damped = DamperKey(tier, row, peg) in dampers
            if (!damped) {
                column += if (random.nextBoolean()) DEFLECTION else -DEFLECTION
            }
            column = PegLayout.clampColumn(column, EDGE_MARGIN)
            points.add(column)
        }
        return DropPath(points)
    }
}
