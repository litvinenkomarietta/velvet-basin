package com.Bohkoxu0.Nitlas.presentation.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Bohkoxu0.Nitlas.core.di.ServiceLocator
import com.Bohkoxu0.Nitlas.core.navigation.Screen
import com.Bohkoxu0.Nitlas.core.theme.VelvetPalette
import com.Bohkoxu0.Nitlas.presentation.game.GameRoute
import com.Bohkoxu0.Nitlas.presentation.gameover.GameOverRoute
import com.Bohkoxu0.Nitlas.presentation.menu.MenuRoute
import com.Bohkoxu0.Nitlas.presentation.settings.SettingsRoute
import com.Bohkoxu0.Nitlas.presentation.splash.SplashRoute
import com.Bohkoxu0.Nitlas.presentation.tutorial.TutorialRoute

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val factory = remember(context) { ServiceLocator.viewModelFactory(context) }
    val appViewModel: AppViewModel = viewModel(factory = factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()

    BackHandler(
        enabled = screen is Screen.GameOver ||
            screen is Screen.Tutorial ||
            screen is Screen.Settings
    ) {
        appViewModel.back()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VelvetPalette.BackgroundDeepest)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                fadeIn(animationSpec = tween(durationMillis = 400)) togetherWith
                    fadeOut(animationSpec = tween(durationMillis = 260))
            }
        ) { current ->
            when (current) {
                is Screen.Splash -> SplashRoute(
                    factory = factory,
                    onFinished = { appViewModel.onSplashFinished() }
                )

                is Screen.Menu -> MenuRoute(
                    factory = factory,
                    onPlay = { appViewModel.openGame() },
                    onTutorial = { appViewModel.openTutorial() },
                    onSettings = { appViewModel.openSettings() }
                )

                is Screen.Game -> GameRoute(
                    factory = factory,
                    runId = current.runId,
                    onGameOver = { result -> appViewModel.showResult(result) },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.GameOver -> GameOverRoute(
                    factory = factory,
                    result = current.result,
                    onPlayAgain = { appViewModel.openGame() },
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Tutorial -> TutorialRoute(
                    factory = factory,
                    onMenu = { appViewModel.openMenu() }
                )

                is Screen.Settings -> SettingsRoute(
                    factory = factory,
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
