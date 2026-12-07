package com.Bohkoxu0.Nitlas.core.di

import android.content.Context
import com.Bohkoxu0.Nitlas.data.local.VelvetPreferences
import com.Bohkoxu0.Nitlas.data.repository.ProgressRepositoryImpl
import com.Bohkoxu0.Nitlas.data.repository.SettingsRepositoryImpl
import com.Bohkoxu0.Nitlas.data.sample.SampleData
import com.Bohkoxu0.Nitlas.domain.usecase.DeliverOrbUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.GenerateStageUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.ResolveCatchUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SaveProgressUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SimulateDropUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SwapOrbColorUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.ValidateStageUseCase

object ServiceLocator {

    private var cached: AppViewModelFactory? = null

    fun viewModelFactory(context: Context): AppViewModelFactory {
        val existing = cached
        if (existing != null) return existing

        val preferences = VelvetPreferences(context.applicationContext)
        val progress = ProgressRepositoryImpl(preferences)
        val settings = SettingsRepositoryImpl(preferences)
        val created = AppViewModelFactory(
            progressRepository = progress,
            settingsRepository = settings,
            generateStage = GenerateStageUseCase(
                validateStage = ValidateStageUseCase(),
                fallback = { stageIndex -> SampleData.fallbackStage(stageIndex) }
            ),
            simulateDrop = SimulateDropUseCase(),
            resolveCatch = ResolveCatchUseCase(),
            deliverOrb = DeliverOrbUseCase(),
            swapOrbColor = SwapOrbColorUseCase(),
            saveProgress = SaveProgressUseCase(progress)
        )
        cached = created
        return created
    }
}
