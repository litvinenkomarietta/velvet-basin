package com.Bohkoxu0.Nitlas.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Bohkoxu0.Nitlas.core.config.GameConfig
import com.Bohkoxu0.Nitlas.domain.model.BreakReason
import com.Bohkoxu0.Nitlas.domain.model.DropPath
import com.Bohkoxu0.Nitlas.domain.model.OrbColor
import com.Bohkoxu0.Nitlas.domain.model.PegLayout
import com.Bohkoxu0.Nitlas.domain.model.RoundPhase
import com.Bohkoxu0.Nitlas.domain.model.RoundResult
import com.Bohkoxu0.Nitlas.domain.model.StageConfig
import com.Bohkoxu0.Nitlas.domain.repository.ProgressRepository
import com.Bohkoxu0.Nitlas.domain.repository.SettingsRepository
import com.Bohkoxu0.Nitlas.domain.usecase.DeliverOrbUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.GenerateStageUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.ResolveCatchUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SaveProgressUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SimulateDropUseCase
import com.Bohkoxu0.Nitlas.domain.usecase.SwapOrbColorUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val generateStage: GenerateStageUseCase,
    private val simulateDrop: SimulateDropUseCase,
    private val resolveCatch: ResolveCatchUseCase,
    private val deliverOrb: DeliverOrbUseCase,
    private val swapOrbColor: SwapOrbColorUseCase,
    private val saveProgress: SaveProgressUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<RoundResult>(Channel.BUFFERED)
    val events: Flow<RoundResult> = _events.receiveAsFlow()

    private var activeRun = -1L
    private var attempt = 1
    private var loopJob: Job? = null
    private var waitJob: Job? = null
    private var stage: StageConfig? = null
    private var random = Random(1)
    private var path = DropPath(listOf(3.5f))
    private var queueIndex = 0
    private var cleanHandoffs = 0
    private var cleanStreak = 0
    private var bestChain = 1
    private var fallElapsed = 0L
    private var finished = false

    fun startRun(runId: Long) {
        if (activeRun == runId) {
            resume()
            return
        }
        activeRun = runId
        attempt = (runId and 0xFFFF).toInt() + 1
        while (_events.tryReceive().isSuccess) {
            continue
        }
        finished = false
        cleanHandoffs = 0
        cleanStreak = 0
        bestChain = 1
        fallElapsed = 0L
        beginStage(1, true)
    }

    fun pause() {
        loopJob?.cancel()
        waitJob?.cancel()
    }

    fun onPauseRequested() {
        if (finished) return
        pause()
        _state.update { it.copy(paused = true) }
    }

    fun onResumeRequested() {
        _state.update { it.copy(paused = false) }
        resume()
    }

    fun onDrop() {
        val current = _state.value
        if (current.paused || finished) return
        if (current.phase != RoundPhase.IDLE) return
        releaseOrb()
    }

    fun onDrag(deltaColumns: Float) {
        if (finished) return
        _state.update { current ->
            if (current.paused) return@update current
            val tier = current.focusedTier
            if (tier !in current.carriages.indices) return@update current
            val updated = current.carriages.toMutableList()
            updated[tier] = PegLayout.clampColumn(
                updated[tier] + deltaColumns,
                GameConfig.CARRIAGE_HALF_COLUMNS
            )
            current.copy(carriages = updated)
        }
    }

    fun onRelaySwipe() {
        val current = _state.value
        if (current.paused || finished) return
        if (current.phase != RoundPhase.HELD) return
        performRelay()
    }

    fun onSwapRequested() {
        val current = _state.value
        if (current.paused || finished) return
        if (current.phase != RoundPhase.HELD) return
        val required = current.sequence.getOrNull(current.deliveredIndex)
        val swapped = swapOrbColor(
            held = current.heldColor,
            required = required,
            gateAvailable = current.swapAvailable,
            focusedTier = current.focusedTier,
            gateTier = current.swapTier
        ) ?: return
        _state.update { it.copy(heldColor = swapped, swapAvailable = false) }
    }

    private fun resume() {
        if (finished) return
        val current = _state.value
        if (current.paused) return
        when (current.phase) {
            RoundPhase.FALLING -> runFall()
            RoundPhase.IDLE -> armAutoRelease()
            RoundPhase.HELD -> armAutoRelay()
            else -> Unit
        }
    }

    private fun beginStage(stageIndex: Int, resetRun: Boolean) {
        loopJob?.cancel()
        waitJob?.cancel()
        val config = generateStage(stageIndex, attempt)
        stage = config
        random = Random(config.seed)
        queueIndex = 0
        fallElapsed = 0L
        val settings = settingsRepository.settings.value
        val assist = if (stageIndex <= 1) true else settings.relayAssist
        val center = PegLayout.COLUMNS / 2f
        _state.update { current ->
            current.copy(
                stage = stageIndex,
                tierCount = config.tierCount,
                phase = RoundPhase.IDLE,
                sequence = config.sequence,
                deliveredIndex = 0,
                integrity = if (resetRun) GameConfig.MAX_INTEGRITY else current.integrity,
                maxIntegrity = GameConfig.MAX_INTEGRITY,
                chain = if (resetRun) 1 else current.chain,
                score = if (resetRun) 0 else current.score,
                delivered = if (resetRun) 0 else current.delivered,
                carriages = List(config.tierCount) { center },
                focusedTier = 0,
                heldTier = -1,
                heldColor = null,
                orbColor = null,
                orbColumn = center,
                orbTier = 0,
                orbProgress = 0f,
                orbVisible = false,
                previewQueue = previewFrom(0, settings.previewSpeed.previewDepth),
                dampers = config.dampers,
                swapTier = config.swapTier,
                swapAvailable = true,
                assistEnabled = assist,
                assistColumn = -1,
                thumbSide = settings.thumbSide,
                dropEnabled = true,
                paused = false,
                stageClear = false,
                shaking = false
            )
        }
        armAutoRelease()
    }

    private fun armAutoRelease() {
        waitJob?.cancel()
        val window = settingsRepository.settings.value.previewSpeed.idleWindowMillis
        waitJob = viewModelScope.launch {
            delay(window)
            if (_state.value.phase == RoundPhase.IDLE && !_state.value.paused) {
                releaseOrb()
            }
        }
    }

    private fun armAutoRelay() {
        waitJob?.cancel()
        val window = settingsRepository.settings.value.previewSpeed.idleWindowMillis
        waitJob = viewModelScope.launch {
            delay(window)
            if (_state.value.phase == RoundPhase.HELD && !_state.value.paused) {
                performRelay()
            }
        }
    }

    private fun releaseOrb() {
        waitJob?.cancel()
        val color = colorAt(queueIndex)
        queueIndex += 1
        val column = random.nextInt(PegLayout.COLUMNS) + 0.5f
        beginFall(color, 0, column)
    }

    private fun beginFall(color: OrbColor, tier: Int, startColumn: Float) {
        val dropPath = simulateDrop(startColumn, tier, stage?.dampers.orEmpty(), random)
        path = dropPath
        fallElapsed = 0L
        val depth = settingsRepository.settings.value.previewSpeed.previewDepth
        _state.update { current ->
            current.copy(
                phase = RoundPhase.FALLING,
                orbColor = color,
                orbTier = tier,
                orbColumn = dropPath.columnAt(0f),
                orbProgress = 0f,
                orbVisible = true,
                focusedTier = tier,
                heldTier = -1,
                heldColor = null,
                dropEnabled = false,
                stageClear = false,
                shaking = false,
                assistColumn = if (current.assistEnabled) {
                    PegLayout.landingColumn(dropPath.landing)
                } else {
                    -1
                },
                previewQueue = previewFrom(queueIndex, depth)
            )
        }
        runFall()
    }

    private fun runFall() {
        loopJob?.cancel()
        val duration = fallDuration()
        loopJob = viewModelScope.launch {
            while (isActive && fallElapsed < duration) {
                delay(GameConfig.TICK_MS)
                fallElapsed += GameConfig.TICK_MS
                val progress = (fallElapsed.toFloat() / duration).coerceIn(0f, 1f)
                _state.update {
                    it.copy(orbProgress = progress, orbColumn = path.columnAt(progress))
                }
            }
            if (isActive) {
                resolveLanding()
            }
        }
    }

    private fun fallDuration(): Long {
        val base = settingsRepository.settings.value.previewSpeed.fallMillis
        val tempo = maxOf(0.72f, 1f - 0.04f * _state.value.stage)
        return maxOf(240L, (base * tempo).toLong())
    }

    private fun resolveLanding() {
        val current = _state.value
        val tier = current.orbTier
        val carriage = current.carriages.getOrElse(tier) { PegLayout.COLUMNS / 2f }
        val caught = resolveCatch(
            orbColumn = path.landing,
            carriageColumn = carriage,
            halfWidth = GameConfig.CARRIAGE_HALF_COLUMNS,
            forgiveness = GameConfig.CATCH_FORGIVENESS_COLUMNS
        )
        if (!caught) {
            breakRelay()
            return
        }
        _state.update {
            it.copy(
                phase = RoundPhase.HELD,
                heldTier = tier,
                heldColor = it.orbColor,
                orbVisible = false,
                orbColumn = carriage,
                focusedTier = tier,
                assistColumn = -1
            )
        }
        armAutoRelay()
    }

    private fun performRelay() {
        waitJob?.cancel()
        val current = _state.value
        if (current.phase != RoundPhase.HELD) return
        val color = current.heldColor ?: return
        val tier = current.heldTier
        val carriage = current.carriages.getOrElse(tier) { PegLayout.COLUMNS / 2f }
        if (tier >= current.tierCount - 1) {
            deliver(color)
        } else {
            beginFall(color, tier + 1, carriage)
        }
    }

    private fun deliver(color: OrbColor) {
        loopJob?.cancel()
        waitJob?.cancel()
        _state.update {
            it.copy(
                phase = RoundPhase.DELIVERING,
                heldTier = -1,
                heldColor = null,
                orbColor = color,
                orbVisible = true,
                orbTier = it.tierCount - 1,
                orbProgress = 1f,
                dropEnabled = false
            )
        }
        waitJob = viewModelScope.launch {
            delay(GameConfig.DELIVERY_TRAVEL_MS)
            evaluateDelivery(color)
        }
    }

    private fun evaluateDelivery(color: OrbColor) {
        val current = _state.value
        val required = current.sequence.getOrNull(current.deliveredIndex)
        if (required == null) {
            finishRound(BreakReason.BASIN_FILLED)
            return
        }
        val outcome = deliverOrb(
            delivered = color,
            required = required,
            chain = current.chain,
            cleanHandoffs = cleanHandoffs,
            cleanStreak = cleanStreak,
            integrity = current.integrity,
            maxIntegrity = GameConfig.MAX_INTEGRITY,
            maxChain = GameConfig.MAX_CHAIN,
            deliveryScore = GameConfig.DELIVERY_SCORE,
            repairStreak = GameConfig.REPAIR_STREAK
        )
        if (!outcome.correct) {
            cleanHandoffs = 0
            cleanStreak = 0
            _state.update {
                it.copy(
                    phase = RoundPhase.BREAKING,
                    chain = 1,
                    orbVisible = false,
                    shaking = true
                )
            }
            finishRound(BreakReason.WRONG_COLOUR)
            return
        }
        cleanHandoffs = outcome.cleanHandoffs
        cleanStreak = outcome.cleanStreak
        bestChain = maxOf(bestChain, outcome.chain)
        val nextIndex = current.deliveredIndex + 1
        _state.update {
            it.copy(
                score = it.score + outcome.awarded,
                chain = outcome.chain,
                integrity = outcome.integrity,
                delivered = it.delivered + 1,
                deliveredIndex = nextIndex,
                orbVisible = false
            )
        }
        if (nextIndex >= current.sequence.size) {
            completeStage()
        } else {
            queueNext()
        }
    }

    private fun queueNext() {
        val depth = settingsRepository.settings.value.previewSpeed.previewDepth
        _state.update {
            it.copy(
                phase = RoundPhase.IDLE,
                dropEnabled = true,
                focusedTier = 0,
                heldTier = -1,
                heldColor = null,
                orbVisible = false,
                orbProgress = 0f,
                assistColumn = -1,
                shaking = false,
                previewQueue = previewFrom(queueIndex, depth)
            )
        }
        armAutoRelease()
    }

    private fun completeStage() {
        loopJob?.cancel()
        waitJob?.cancel()
        val current = _state.value
        val bonus = GameConfig.STAGE_CLEAR_BONUS * current.stage
        _state.update {
            it.copy(
                phase = RoundPhase.CLEAR,
                stageClear = true,
                score = it.score + bonus,
                dropEnabled = false,
                orbVisible = false
            )
        }
        val reachedEnd = current.stage >= GameConfig.MAX_STAGE
        waitJob = viewModelScope.launch {
            delay(GameConfig.STAGE_CLEAR_OVERLAY_MS)
            if (reachedEnd) {
                finishRound(BreakReason.BASIN_FILLED)
            } else {
                beginStage(current.stage + 1, false)
            }
        }
    }

    private fun breakRelay() {
        loopJob?.cancel()
        waitJob?.cancel()
        cleanHandoffs = 0
        cleanStreak = 0
        val remaining = _state.value.integrity - 1
        _state.update {
            it.copy(
                phase = RoundPhase.BREAKING,
                integrity = maxOf(0, remaining),
                chain = 1,
                orbVisible = false,
                heldTier = -1,
                heldColor = null,
                shaking = true
            )
        }
        if (remaining <= 0) {
            finishRound(BreakReason.RELAY_BROKEN)
            return
        }
        waitJob = viewModelScope.launch {
            delay(GameConfig.BREAK_SETTLE_MS)
            queueNext()
        }
    }

    private fun finishRound(reason: BreakReason) {
        if (finished) return
        finished = true
        loopJob?.cancel()
        waitJob?.cancel()
        val current = _state.value
        val stored = progressRepository.progress.value
        val result = RoundResult(
            reason = reason,
            score = current.score,
            stage = current.stage,
            bestChain = bestChain,
            delivered = current.delivered,
            sequence = current.sequence,
            deliveredCount = current.deliveredIndex,
            brokenIndex = if (reason == BreakReason.WRONG_COLOUR) current.deliveredIndex else -1,
            newBestStage = current.stage > stored.bestStage
        )
        saveProgress(result)
        _state.update { it.copy(phase = RoundPhase.FINISHED, dropEnabled = false) }
        viewModelScope.launch {
            delay(GameConfig.BREAK_SETTLE_MS)
            _events.send(result)
        }
    }

    private fun colorAt(index: Int): OrbColor {
        val queue = stage?.orbQueue.orEmpty()
        if (queue.isEmpty()) return OrbColor.VIOLET
        return queue[index % queue.size]
    }

    private fun previewFrom(index: Int, depth: Int): List<OrbColor> =
        List(depth) { offset -> colorAt(index + offset) }
}
