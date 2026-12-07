package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.DamperKey
import com.Bohkoxu0.Nitlas.domain.model.OrbColor
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import com.Bohkoxu0.Nitlas.domain.model.StageConfig
import kotlin.random.Random

private const val MAX_PASSES = 20
private const val SEQUENCE_BASE = 3
private const val SEQUENCE_CEILING = 7
private const val DAMPER_BASE = 2
private const val DAMPER_CEILING = 6
private const val QUEUE_MULTIPLIER = 4
private const val QUEUE_PADDING = 6
private const val PRIME_STAGE = 7919L
private const val PRIME_ATTEMPT = 104729L

class GenerateStageUseCase(
    private val validateStage: ValidateStageUseCase,
    private val fallback: (Int) -> StageConfig
) {

    operator fun invoke(stageIndex: Int, attempt: Int): StageConfig {
        val baseSeed = stageIndex * PRIME_STAGE xor (attempt * PRIME_ATTEMPT)
        for (pass in 0 until MAX_PASSES) {
            val seed = baseSeed + pass * PRIME_STAGE
            val candidate = build(stageIndex, seed, Random(seed))
            if (validateStage(candidate)) return candidate
        }
        return fallback(stageIndex)
    }

    private fun build(stageIndex: Int, seed: Long, random: Random): StageConfig {
        val tierCount = if (stageIndex <= 1) 2 else 3
        val palette = if (stageIndex <= 1) {
            listOf(OrbColor.VIOLET, OrbColor.AMBER)
        } else {
            listOf(OrbColor.VIOLET, OrbColor.AMBER, OrbColor.MINT)
        }

        val sequenceLength = minOf(SEQUENCE_BASE + stageIndex, SEQUENCE_CEILING)
        val sequence = List(sequenceLength) { palette[random.nextInt(palette.size)] }

        val damperTarget = minOf(DAMPER_BASE + stageIndex, DAMPER_CEILING)
        val dampers = LinkedHashSet<DamperKey>()
        var guard = 0
        while (dampers.size < damperTarget && guard < 240) {
            guard += 1
            val tier = random.nextInt(tierCount)
            val row = random.nextInt(PegLayout.ROWS_PER_TIER)
            val peg = random.nextInt(PegLayout.pegCount(row))
            dampers.add(DamperKey(tier, row, peg))
        }

        val swapTier = random.nextInt(tierCount)
        val queueLength = sequenceLength * QUEUE_MULTIPLIER + QUEUE_PADDING
        val queue = buildQueue(sequence, palette, queueLength, random)

        return StageConfig(
            index = stageIndex,
            tierCount = tierCount,
            sequence = sequence,
            palette = palette,
            dampers = dampers,
            swapTier = swapTier,
            orbQueue = queue,
            seed = seed
        )
    }

    private fun buildQueue(
        sequence: List<OrbColor>,
        palette: List<OrbColor>,
        length: Int,
        random: Random
    ): List<OrbColor> {
        val slots = MutableList(length) { palette[random.nextInt(palette.size)] }
        var cursor = 0
        for (required in sequence) {
            val span = maxOf(1, (length - cursor) / maxOf(1, sequence.size))
            val target = (cursor + random.nextInt(span)).coerceAtMost(length - 1)
            slots[target] = required
            cursor = target + 1
            if (cursor >= length) break
        }
        return slots
    }
}
