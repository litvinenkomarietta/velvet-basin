package com.Bohkoxu0.Nitlas.data.repository

import com.Bohkoxu0.Nitlas.data.local.VelvetPreferences
import com.Bohkoxu0.Nitlas.domain.model.PlayerProgress
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProgressRepositoryImpl(
    private val preferences: VelvetPreferences
) : ProgressRepository {

    private val state = MutableStateFlow(preferences.readProgress())

    override val progress: StateFlow<PlayerProgress> = state.asStateFlow()

    override fun save(progress: PlayerProgress) {
        preferences.writeProgress(progress)
        state.value = progress
    }

    override fun reset() {
        val cleared = PlayerProgress()
        preferences.writeProgress(cleared)
        state.value = cleared
    }
}
