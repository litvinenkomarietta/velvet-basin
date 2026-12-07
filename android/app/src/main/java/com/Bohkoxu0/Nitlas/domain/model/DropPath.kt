package com.Bohkoxu0.Nitlas.domain.model

data class DropPath(val points: List<Float>) {

    val landing: Float
        get() = points.lastOrNull() ?: 0f

    fun columnAt(progress: Float): Float {
        if (points.isEmpty()) return 0f
        if (points.size == 1) return points[0]
        val span = (points.size - 1).toFloat()
        val scaled = progress.coerceIn(0f, 1f) * span
        val index = scaled.toInt().coerceIn(0, points.size - 2)
        val fraction = scaled - index
        return points[index] + (points[index + 1] - points[index]) * fraction
    }
}
