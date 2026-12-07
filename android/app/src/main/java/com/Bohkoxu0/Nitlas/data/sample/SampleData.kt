package com.Bohkoxu0.Nitlas.data.sample

import com.Bohkoxu0.Nitlas.domain.model.DamperKey
import com.Bohkoxu0.Nitlas.domain.model.OrbColor
import com.Bohkoxu0.Nitlas.domain.model.StageConfig

object SampleData {

    val openingSequence: List<OrbColor> = listOf(
        OrbColor.VIOLET,
        OrbColor.AMBER,
        OrbColor.MINT
    )

    val openingQueue: List<OrbColor> = listOf(
        OrbColor.VIOLET,
        OrbColor.MINT,
        OrbColor.AMBER,
        OrbColor.VIOLET,
        OrbColor.MINT,
        OrbColor.AMBER,
        OrbColor.VIOLET,
        OrbColor.AMBER,
        OrbColor.MINT,
        OrbColor.VIOLET,
        OrbColor.AMBER,
        OrbColor.MINT
    )

    val velvetDampers: Set<DamperKey> = setOf(
        DamperKey(0, 0, 3),
        DamperKey(1, 1, 2),
        DamperKey(2, 2, 4)
    )

    val tutorialSequence: List<OrbColor> = listOf(OrbColor.AMBER)

    val tutorialQueue: List<OrbColor> = listOf(
        OrbColor.AMBER,
        OrbColor.VIOLET,
        OrbColor.AMBER
    )

    fun fallbackStage(stageIndex: Int): StageConfig = StageConfig(
        index = stageIndex,
        tierCount = 3,
        sequence = openingSequence,
        palette = listOf(OrbColor.VIOLET, OrbColor.AMBER, OrbColor.MINT),
        dampers = velvetDampers,
        swapTier = 1,
        orbQueue = openingQueue,
        seed = stageIndex.toLong()
    )
}
