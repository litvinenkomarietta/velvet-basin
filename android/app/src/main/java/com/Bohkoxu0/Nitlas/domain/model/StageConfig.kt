package com.Bohkoxu0.Nitlas.domain.model

data class DamperKey(
    val tier: Int,
    val row: Int,
    val peg: Int
)

data class StageConfig(
    val index: Int,
    val tierCount: Int,
    val sequence: List<OrbColor>,
    val palette: List<OrbColor>,
    val dampers: Set<DamperKey>,
    val swapTier: Int,
    val orbQueue: List<OrbColor>,
    val seed: Long
)
