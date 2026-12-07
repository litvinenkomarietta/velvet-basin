package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.StageConfig

class ValidateStageUseCase {

    operator fun invoke(stage: StageConfig): Boolean {
        if (stage.sequence.isEmpty() || stage.orbQueue.isEmpty()) return false
        if (stage.tierCount < 1) return false
        if (!stage.palette.containsAll(stage.sequence.toSet())) return false
        if (stage.swapTier !in 0 until stage.tierCount) return false

        var cursor = 0
        var rescues = 1
        for (required in stage.sequence) {
            var found = -1
            for (index in cursor until stage.orbQueue.size) {
                if (stage.orbQueue[index] == required) {
                    found = index
                    break
                }
            }
            if (found < 0) {
                if (rescues > 0 && cursor < stage.orbQueue.size) {
                    rescues -= 1
                    found = cursor
                } else {
                    return false
                }
            }
            cursor = found + 1
        }
        return true
    }
}
