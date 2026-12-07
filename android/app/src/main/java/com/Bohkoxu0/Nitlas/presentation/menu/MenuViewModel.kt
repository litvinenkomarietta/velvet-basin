package com.Bohkoxu0.Nitlas.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            progressRepository.progress.collect { progress ->
                _state.value = MenuUiState(
                    bestStage = progress.bestStage,
                    bestChain = progress.bestChain,
                    totalDelivered = progress.totalDelivered,
                    tutorialDone = progress.tutorialDone
                )
            }
        }
    }
}
