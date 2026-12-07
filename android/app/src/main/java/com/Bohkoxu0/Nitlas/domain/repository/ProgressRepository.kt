package com.Bohkoxu0.Nitlas.domain.repository

import com.Bohkoxu0.Nitlas.domain.model.PlayerProgress
import kotlinx.coroutines.flow.StateFlow

interface ProgressRepository {
    val progress: StateFlow<PlayerProgress>

    fun save(progress: PlayerProgress)

    fun reset()
}
