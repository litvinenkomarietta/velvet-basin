package com.Bohkoxu0.Nitlas.presentation.app

import androidx.lifecycle.ViewModel
import com.Bohkoxu0.Nitlas.core.navigation.Screen
import com.Bohkoxu0.Nitlas.domain.model.RoundResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val backStack = ArrayDeque<Screen>()
    private var runCounter = 0L

    fun onSplashFinished() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun openGame() {
        push(Screen.Menu)
        runCounter += 1
        _screen.value = Screen.Game(runCounter)
    }

    fun openTutorial() {
        push(_screen.value)
        _screen.value = Screen.Tutorial
    }

    fun openSettings() {
        push(_screen.value)
        _screen.value = Screen.Settings
    }

    fun showResult(result: RoundResult) {
        while (backStack.isNotEmpty() && backStack.last() is Screen.Game) {
            backStack.removeLast()
        }
        push(Screen.Menu)
        _screen.value = Screen.GameOver(result)
    }

    fun openMenu() {
        backStack.clear()
        _screen.value = Screen.Menu
    }

    fun back() {
        if (backStack.isEmpty()) {
            _screen.value = Screen.Menu
            return
        }
        _screen.value = backStack.removeLast()
    }

    private fun push(screen: Screen) {
        if (screen is Screen.Splash) return
        if (backStack.lastOrNull() == screen) return
        backStack.addLast(screen)
    }
}
