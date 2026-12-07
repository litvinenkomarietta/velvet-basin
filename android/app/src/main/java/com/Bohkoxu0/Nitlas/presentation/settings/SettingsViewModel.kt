package com.Bohkoxu0.Nitlas.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bohkoxu0.Nitlas.domain.model.GameSettings
import com.Bohkoxu0.Nitlas.domain.model.PreviewSpeed
import com.Bohkoxu0.Nitlas.domain.model.ThumbSide
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import com.Bohkoxu0.Nitlas.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _state.update {
                    it.copy(
                        previewSpeed = settings.previewSpeed,
                        thumbSide = settings.thumbSide,
                        relayAssist = settings.relayAssist
                    )
                }
            }
        }
    }

    fun onSpeedSelected(index: Int) {
        val speed = PreviewSpeed.entries.getOrNull(index) ?: return
        persist(current().copy(previewSpeed = speed))
    }

    fun onSideSelected(index: Int) {
        val side = ThumbSide.entries.getOrNull(index) ?: return
        persist(current().copy(thumbSide = side))
    }

    fun onAssistChanged(enabled: Boolean) {
        persist(current().copy(relayAssist = enabled))
    }

    fun onResetRequested() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun onResetDismissed() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun onResetConfirmed() {
        progressRepository.reset()
        _state.update { it.copy(confirmReset = false) }
    }

    private fun current(): GameSettings = settingsRepository.settings.value

    private fun persist(settings: GameSettings) {
        settingsRepository.update(settings)
    }
}
