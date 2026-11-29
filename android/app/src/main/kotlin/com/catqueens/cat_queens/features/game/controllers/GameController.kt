package com.catqueens.cat_queens.features.game.controllers

import com.catqueens.cat_queens.core.audio.SoundService
import com.catqueens.cat_queens.core.storage.ProgressRepository
import com.catqueens.cat_queens.core.storage.StreakRepository
import com.catqueens.cat_queens.domain.generator.LevelGenerator
import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.domain.level.LevelConfig
import com.catqueens.cat_queens.domain.scoring.ScoreCalculator
import com.catqueens.cat_queens.features.game.models.CellMark
import com.catqueens.cat_queens.features.game.models.GameState
import com.catqueens.cat_queens.features.game.models.GameStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameController(
    initialLevel: LevelConfig,
    private val progressRepo: ProgressRepository,
    private val streakRepo: StreakRepository? = null,
    enableTimer: Boolean = true,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var timerJob: Job? = null
    private val _state = MutableStateFlow(createInitialState(initialLevel))
    val state: StateFlow<GameState> = _state.asStateFlow()

    private val timersEnabled = enableTimer

    init {
        initFromStorage()
        if (timersEnabled) {
            startTimer()
        }
    }

    private fun initFromStorage() {
        val progress = progressRepo.loadProgress()
        _state.value = _state.value.copy(
            autoPlaceRemaining = progress.autoPlaceBoosters,
            hintsRemaining = progress.hintBoosters,
            autoXAfterQueen = progress.autoXAfterQueen,
        )
    }

    private fun startTimer() {
        timerJob?.cancel()
        if (!timersEnabled) return
        timerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                val current = _state.value
                if (current.status == GameStatus.PLAYING) {
                    _state.value = current.copy(elapsedSeconds = current.elapsedSeconds + 1)
                }
            }
        }
    }

    fun loadLevel(levelNumber: Int) {
        val level = LevelGenerator.generateLevel(levelNumber = levelNumber)
        val current = _state.value
        _state.value = createInitialState(level).copy(
            autoPlaceRemaining = current.autoPlaceRemaining,
            hintsRemaining = current.hintsRemaining,
            autoXAfterQueen = current.autoXAfterQueen,
        )
        startTimer()
    }

    fun restartLevel() {
        loadLevel(_state.value.level.levelNumber)
    }

    fun tapCell(pos: CellPos) {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return
        if (current.isGiven(pos)) return

        val currentMark = current.getMarkAt(pos)
        val newMarks = current.marks.toMutableMap()

        if (currentMark.isX || currentMark == CellMark.QUEEN) {
            newMarks.remove(pos)
        } else {
            newMarks[pos] = CellMark.X_MARK
        }

        _state.value = current.copy(
            marks = newMarks,
            lastErrorCell = null,
            highlightedCell = null,
            hintExplanation = null,
        )
    }

    fun doubleTapCell(pos: CellPos) {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return
        if (current.isGiven(pos)) return

        val currentMark = current.getMarkAt(pos)
        if (currentMark == CellMark.QUEEN) {
            val newMarks = current.marks.toMutableMap()
            newMarks.remove(pos)
            _state.value = current.copy(marks = newMarks)
            return
        }

        val isCorrect = current.level.solution.contains(pos)
        if (isCorrect) {
            applyCorrectQueen(pos)
        } else {
            applyIncorrectQueen(pos)
        }
    }

    fun dragMarkX(pos: CellPos) {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return
        if (current.isGiven(pos)) return
        if (current.getMarkAt(pos) != CellMark.EMPTY) return

        val newMarks = current.marks.toMutableMap()
        newMarks[pos] = CellMark.X_MARK
        _state.value = current.copy(marks = newMarks)
    }

    private fun applyCorrectQueen(pos: CellPos) {
        val current = _state.value
        val newMarks = current.marks.toMutableMap()
        newMarks[pos] = CellMark.QUEEN

        if (current.autoXAfterQueen) {
            autoFillX(newMarks, pos, current.level)
        }

        val won = current.level.solution.all { newMarks[it] == CellMark.QUEEN }

        var newScore = current.score + 100
        if (won) {
            SoundService.playWin()
            for (r in 0 until current.level.n) {
                for (c in 0 until current.level.n) {
                    val p = CellPos(r, c)
                    if (newMarks[p] != CellMark.QUEEN) {
                        newMarks[p] = CellMark.AUTO_X_MARK
                    }
                }
            }

            timerJob?.cancel()
            val breakdown = ScoreCalculator.calculate(
                n = current.level.n,
                elapsedSeconds = current.elapsedSeconds,
                livesLeft = current.lives,
                hintsUsed = current.hintsUsedCount,
            )
            newScore = breakdown.totalScore

            progressRepo.recordLevelVictory(
                levelNumber = current.level.levelNumber,
                score = newScore,
                timeSeconds = current.elapsedSeconds,
            )
            streakRepo?.recordDayPlayed()
        } else {
            SoundService.playQueen()
            SoundService.playMeow()
        }

        _state.value = _state.value.copy(
            marks = newMarks,
            score = newScore,
            lastSuccessCell = pos,
            lastErrorCell = null,
            status = if (won) GameStatus.WON else GameStatus.PLAYING,
        )
    }

    private fun applyIncorrectQueen(pos: CellPos) {
        SoundService.playError()
        SoundService.heavyHaptic()
        val current = _state.value
        val newLives = current.lives - 1
        val isLost = newLives <= 0
        if (isLost) {
            timerJob?.cancel()
        }

        _state.value = current.copy(
            lives = newLives,
            lastErrorCell = pos,
            errorKey = current.errorKey + 1,
            status = if (isLost) GameStatus.LOST else GameStatus.PLAYING,
        )

        if (!isLost && timersEnabled) {
            scope.launch {
                delay(900L)
                val latest = _state.value
                if (latest.lastErrorCell == pos) {
                    _state.value = latest.copy(lastErrorCell = null)
                }
            }
        }
    }

    private fun autoFillX(
        marksMap: MutableMap<CellPos, CellMark>,
        queenPos: CellPos,
        level: LevelConfig,
    ) {
        val n = level.n
        val qRegion = level.getRegionAt(queenPos)

        for (r in 0 until n) {
            for (c in 0 until n) {
                val p = CellPos(r, c)
                if (p == queenPos) continue
                if (marksMap[p] == CellMark.QUEEN) continue

                if (r == queenPos.row ||
                    c == queenPos.col ||
                    level.getRegionAt(p) == qRegion ||
                    queenPos.isAdjacent8(p)
                ) {
                    marksMap[p] = CellMark.AUTO_X_MARK
                }
            }
        }
    }

    fun useAutoPlace(): Boolean {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return false
        if (current.autoPlaceRemaining <= 0) return false

        val targetQueen = current.level.solution.firstOrNull {
            current.getMarkAt(it) != CellMark.QUEEN
        } ?: return false

        _state.value = current.copy(autoPlaceRemaining = current.autoPlaceRemaining - 1)
        progressRepo.consumeBooster(autoPlace = true)
        applyCorrectQueen(targetQueen)
        return true
    }

    fun useHint(): Boolean {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return false
        if (current.hintsRemaining <= 0) return false

        val targetQueen = current.level.solution.firstOrNull {
            current.getMarkAt(it) != CellMark.QUEEN
        } ?: return false

        val reg = current.level.getRegionAt(targetQueen)
        val explanation =
            "Hint: Color region ${reg + 1} needs 1 cat at row ${targetQueen.row + 1}, col ${targetQueen.col + 1}!"

        _state.value = current.copy(
            hintsRemaining = current.hintsRemaining - 1,
            hintsUsedCount = current.hintsUsedCount + 1,
            highlightedCell = targetQueen,
            hintExplanation = explanation,
        )
        progressRepo.consumeBooster(hint = true)
        return true
    }

    fun toggleAutoX(enabled: Boolean) {
        _state.value = _state.value.copy(autoXAfterQueen = enabled)
        progressRepo.setAutoX(enabled)
    }

    fun dispose() {
        timerJob?.cancel()
        scope.cancel()
    }

    companion object {
        private fun createInitialState(level: LevelConfig): GameState {
            val marks = mutableMapOf<CellPos, CellMark>()
            for (given in level.givens) {
                marks[given] = CellMark.QUEEN
            }
            return GameState(
                level = level,
                marks = marks,
                lives = 3,
                maxLives = 3,
                score = 0,
                elapsedSeconds = 0,
                status = GameStatus.PLAYING,
            )
        }
    }
}
