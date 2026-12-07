package com.Bohkoxu0.Nitlas.data.repository

import com.Bohkoxu0.Nitlas.data.local.VelvetPreferences
import com.Bohkoxu0.Nitlas.domain.model.GameSettings
import com.Bohkoxu0.Nitlas.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepositoryImpl(
    private val preferences: VelvetPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(preferences.readSettings())

    override val settings: StateFlow<GameSettings> = state.asStateFlow()

    override fun update(settings: GameSettings) {
        preferences.writeSettings(settings)
        state.value = settings
    }
}
