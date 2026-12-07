package com.Bohkoxu0.Nitlas.core.navigation

import com.Bohkoxu0.Nitlas.domain.model.RoundResult

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data class Game(val runId: Long) : Screen

    data class GameOver(val result: RoundResult) : Screen

    data object Tutorial : Screen

    data object Settings : Screen
}
