package com.Bohkoxu0.Nitlas.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bohkoxu0.Nitlas.core.config.GameConfig
import com.Bohkoxu0.Nitlas.domain.model.DropPath
import com.Bohkoxu0.Nitlas.domain.model.OrbColor
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import com.Bohkoxu0.Nitlas.domain.usecase.ResolveCatchUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SimulateDropUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

private const val LAST_STEP = 3
private const val DRAG_TARGET_COLUMNS = 3.3f
private const val PRACTICE_FALL_MS = 1600L

class TutorialViewModel(
    private val progressRepository: ProgressRepository,
    private val simulateDrop: SimulateDropUseCase,
    private val resolveCatch: ResolveCatchUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TutorialUiState())
    val state: StateFlow<TutorialUiState> = _state.asStateFlow()

    private var loopJob: Job? = null
    private var retryJob: Job? = null
    private var path = DropPath(listOf(3.5f))
    private val random = Random(104729)

    fun restart() {
        enterStep(0)
    }

    fun stop() {
        loopJob?.cancel()
        retryJob?.cancel()
    }

    fun onDrag(deltaColumns: Float) {
        _state.update { current ->
            val next = PegLayout.clampColumn(
                current.carriageColumn + deltaColumns,
                GameConfig.CARRIAGE_HALF_COLUMNS
            )
            val covered = current.dragCovered + abs(next - current.carriageColumn)
            current.copy(
                carriageColumn = next,
                dragCovered = covered,
                stepDone = if (current.step == 0) {
                    covered >= DRAG_TARGET_COLUMNS
                } else {
                    current.stepDone
                }
            )
        }
    }

    fun onRelay() {
        val current = _state.value
        val held = current.heldColor ?: return
        when (current.step) {
            2 -> _state.update { it.copy(heldColor = null, stepDone = true) }
            LAST_STEP -> if (held == current.requiredColor) {
                _state.update { it.copy(heldColor = null, deliveredCount = 1, stepDone = true) }
            }
            else -> Unit
        }
    }

    fun onNext() {
        val current = _state.value
        if (!current.stepDone) return
        if (current.step >= LAST_STEP) {
            complete()
        } else {
            enterStep(current.step + 1)
        }
    }

    fun onSkip() {
        enterStep(LAST_STEP)
        _state.update { it.copy(stepDone = true, heldColor = null, deliveredCount = 1) }
    }

    private fun complete() {
        stop()
        val stored = progressRepository.progress.value
        progressRepository.save(stored.copy(tutorialDone = true))
        _state.update { it.copy(finished = true) }
    }

    private fun enterStep(step: Int) {
        stop()
        _state.update {
            TutorialUiState(
                step = step,
                stepDone = false,
                carriageColumn = PegLayout.COLUMNS / 2f,
                requiredColor = OrbColor.AMBER
            )
        }
        when (step) {
            1 -> dropPractice()
            2 -> _state.update { it.copy(heldColor = OrbColor.VIOLET, orbColor = OrbColor.VIOLET) }
            LAST_STEP -> _state.update {
                it.copy(heldColor = OrbColor.AMBER, orbColor = OrbColor.AMBER)
            }
            else -> Unit
        }
    }

    private fun dropPractice() {
        val startColumn = random.nextInt(PegLayout.COLUMNS) + 0.5f
        path = simulateDrop(startColumn, 0, emptySet(), random)
        _state.update {
            it.copy(
                orbVisible = true,
                orbProgress = 0f,
                orbColumn = path.columnAt(0f),
                orbColor = OrbColor.MINT,
                heldColor = null
            )
        }
        loopJob?.cancel()
        loopJob = viewModelScope.launch {
            var elapsed = 0L
            while (isActive && elapsed < PRACTICE_FALL_MS) {
                delay(GameConfig.TICK_MS)
                elapsed += GameConfig.TICK_MS
                val progress = (elapsed.toFloat() / PRACTICE_FALL_MS).coerceIn(0f, 1f)
                _state.update {
                    it.copy(orbProgress = progress, orbColumn = path.columnAt(progress))
                }
            }
            if (isActive) {
                resolvePractice()
            }
        }
    }

    private fun resolvePractice() {
        val current = _state.value
        val caught = resolveCatch(
            orbColumn = path.landing,
            carriageColumn = current.carriageColumn,
            halfWidth = GameConfig.CARRIAGE_HALF_COLUMNS,
            forgiveness = GameConfig.CATCH_FORGIVENESS_COLUMNS
        )
        if (caught) {
            _state.update { it.copy(orbVisible = false, heldColor = it.orbColor, stepDone = true) }
            return
        }
        _state.update { it.copy(orbVisible = false) }
        retryJob?.cancel()
        retryJob = viewModelScope.launch {
            delay(600L)
            if (_state.value.step == 1 && !_state.value.stepDone) {
                dropPractice()
            }
        }
    }
}
