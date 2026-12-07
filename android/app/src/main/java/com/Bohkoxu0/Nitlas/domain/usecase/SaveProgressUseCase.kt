package com.Bohkoxu0.Nitlas.domain.usecase

import com.Bohkoxu0.Nitlas.domain.model.RoundResult
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository

class SaveProgressUseCase(private val repository: ProgressRepository) {

    operator fun invoke(result: RoundResult) {
        val current = repository.progress.value
        repository.save(
            current.copy(
                bestStage = maxOf(current.bestStage, result.stage),
                bestChain = maxOf(current.bestChain, result.bestChain),
                totalDelivered = current.totalDelivered + result.delivered
            )
        )
    }
}
