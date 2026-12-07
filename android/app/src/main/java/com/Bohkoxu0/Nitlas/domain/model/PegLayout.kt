package com.Bohkoxu0.Nitlas.domain.model

import kotlin.math.abs
import kotlin.math.floor

object PegLayout {
    const val COLUMNS = 7
    const val ROWS_PER_TIER = 3

    fun pegCount(row: Int): Int = if (row % 2 == 0) COLUMNS else COLUMNS - 1

    fun pegCenter(row: Int, index: Int): Float =
        if (row % 2 == 0) index + 0.5f else index + 1.0f

    fun nearestPeg(row: Int, column: Float): Int {
        val last = pegCount(row) - 1
        var best = 0
        var bestDistance = Float.MAX_VALUE
        for (index in 0..last) {
            val distance = abs(column - pegCenter(row, index))
            if (distance < bestDistance) {
                bestDistance = distance
                best = index
            }
        }
        return best
    }

    fun clampColumn(column: Float, half: Float): Float =
        column.coerceIn(half, COLUMNS - half)

    fun landingColumn(column: Float): Int =
        floor(column).toInt().coerceIn(0, COLUMNS - 1)
}
