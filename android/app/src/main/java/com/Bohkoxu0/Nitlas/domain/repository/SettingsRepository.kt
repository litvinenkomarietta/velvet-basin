package com.Bohkoxu0.Nitlas.domain.repository

import com.Bohkoxu0.Nitlas.domain.model.GameSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<GameSettings>

    fun update(settings: GameSettings)
}
