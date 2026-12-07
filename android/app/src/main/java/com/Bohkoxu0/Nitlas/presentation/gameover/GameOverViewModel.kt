package com.Bohkoxu0.Nitlas.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class GameOverUiState(
    val bestStage: Int = 0,
    val bestChain: Int = 0,
    val totalDelivered: Int = 0
)

class GameOverViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _state.value = GameOverUiState(
                    bestStage = progress.bestStage,
                    bestChain = progress.bestChain,
                    totalDelivered = progress.totalDelivered
                )
            }
        }
    }
}
