package com.Bohkoxu0.Nitlas.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import com.Bohkoxu0.Nitlas.domain.repository.SettingsRepository
import com.Bohkoxu0.Nitlas.domain.usecase.DeliverOrbUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.GenerateStageUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.ResolveCatchUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SaveProgressUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SimulateDropUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SwapOrbColorUseCase
import com.Bohkoxu0.Nitlas.presentation.app.AppViewModel
import com.Bohkoxu0.Nitlas.presentation.game.GameViewModel
import com.Bohkoxu0.Nitlas.presentation.gameover.GameOverViewModel
import com.Bohkoxu0.Nitlas.presentation.menu.MenuViewModel
import com.Bohkoxu0.Nitlas.presentation.settings.SettingsViewModel
import com.Bohkoxu0.Nitlas.presentation.splash.SplashViewModel
import com.Bohkoxu0.Nitlas.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateStage: GenerateStageUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val resolveCatch: ResolveCatchUseCase,
    private val deliverOrb: DeliverOrbUseCase,
    private val swapOrbColor: SwapOrbColorUseCase,
    private val saveProgress: SaveProgressUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(
                progressRepository = progressRepository,
                settingsRepository = settingsRepository,
                generateStage = generateStage,
                simulateDrop = simulateDrop,
                resolveCatch = resolveCatch,
                deliverOrb = deliverOrb,
                swapOrbColor = swapOrbColor,
                saveProgress = saveProgress
            )
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progressRepository)
            modelClass.isAssignableFrom(TutorialViewModel::class.java) -> TutorialViewModel(
                progressRepository = progressRepository,
                simulateDrop = simulateDrop,
                resolveCatch = resolveCatch
            )
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(progressRepository, settingsRepository)
            else -> AppViewModel()
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
