package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.OrbColor

data class DeliveryOutcome(
    val correct: Boolean,
    val awarded: Int,
    val chain: Int,
    val cleanHandoffs: Int,
    val cleanStreak: Int,
    val integrity: Int,
    val repaired: Boolean
)

class DeliverOrbUseCase {

    operator fun invoke(
        delivered: OrbColor,
        required: OrbColor,
        chain: Int,
        cleanHandoffs: Int,
        cleanStreak: Int,
        integrity: Int,
        maxIntegrity: Int,
        maxChain: Int,
        deliveryScore: Int,
        repairStreak: Int
    ): DeliveryOutcome {
        if (delivered != required) {
            return DeliveryOutcome(
                correct = false,
                awarded = 0,
                chain = 1,
                cleanHandoffs = 0,
                cleanStreak = 0,
                integrity = integrity,
                repaired = false
            )
        }

        val awarded = deliveryScore * chain
        val handoffs = cleanHandoffs + 1
        val nextChain = minOf(maxChain, 1 + handoffs / 2)
        val streak = cleanStreak + 1
        val canRepair = streak >= repairStreak && integrity < maxIntegrity
        return DeliveryOutcome(
            correct = true,
            awarded = awarded,
            chain = nextChain,
            cleanHandoffs = handoffs,
            cleanStreak = if (canRepair) 0 else streak,
            integrity = if (canRepair) integrity + 1 else integrity,
            repaired = canRepair
        )
    }
}
