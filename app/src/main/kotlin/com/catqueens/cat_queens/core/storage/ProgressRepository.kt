package com.catqueens.cat_queens.core.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max

interface ProgressRepository {
    val progressFlow: StateFlow<GameProgress>
    fun loadProgress(): GameProgress
    fun saveProgress(progress: GameProgress)
    fun recordLevelVictory(levelNumber: Int, score: Int, timeSeconds: Int)
    fun consumeBooster(autoPlace: Boolean = false, hint: Boolean = false, undo: Boolean = false)
    fun addBoosters(autoPlace: Int = 0, hint: Int = 0, undo: Int = 0)
    fun setAutoX(enabled: Boolean)
}

class LocalProgressRepository(
    private val storage: StorageService,
) : ProgressRepository {
    private var cached: GameProgress? = null
    private val _progressFlow = MutableStateFlow(loadInitial())
    override val progressFlow: StateFlow<GameProgress> = _progressFlow.asStateFlow()

    private fun loadInitial(): GameProgress {
        val raw = storage.getString(BOX_NAME, KEY)
        val loaded = if (raw != null) {
            try {
                GameProgress.fromJson(raw)
            } catch (_: Exception) {
                GameProgress()
            }
        } else {
            GameProgress()
        }
        cached = loaded
        return loaded
    }

    override fun loadProgress(): GameProgress {
        cached?.let { return it }
        val loaded = loadInitial()
        _progressFlow.value = loaded
        return loaded
    }

    override fun saveProgress(progress: GameProgress) {
        cached = progress
        try {
            storage.putString(BOX_NAME, KEY, progress.toJson())
        } catch (_: Exception) {
        }
        _progressFlow.value = progress
    }

    override fun recordLevelVictory(levelNumber: Int, score: Int, timeSeconds: Int) {
        val current = loadProgress()
        val nextLevel = levelNumber + 1
        val highest = max(nextLevel, current.highestLevelUnlocked)

        val updatedScores = current.levelHighScores.toMutableMap()
        val prevBestScore = updatedScores[levelNumber] ?: 0
        if (score > prevBestScore) {
            updatedScores[levelNumber] = score
        }

        val updatedTimes = current.levelBestTimesSeconds.toMutableMap()
        val prevBestTime = updatedTimes[levelNumber] ?: 999999
        if (timeSeconds < prevBestTime) {
            updatedTimes[levelNumber] = timeSeconds
        }

        val undoCount = if (highest >= 21 && current.undoBoosters == 0) {
            3
        } else {
            current.undoBoosters
        }

        val updated = current.copy(
            currentLevel = highest,
            highestLevelUnlocked = highest,
            totalScore = current.totalScore + score,
            levelHighScores = updatedScores,
            levelBestTimesSeconds = updatedTimes,
            undoBoosters = undoCount,
        )
        saveProgress(updated)
    }

    override fun consumeBooster(autoPlace: Boolean, hint: Boolean, undo: Boolean) {
        val current = loadProgress()
        val updated = current.copy(
            autoPlaceBoosters = if (autoPlace) (current.autoPlaceBoosters - 1).coerceIn(0, 999) else current.autoPlaceBoosters,
            hintBoosters = if (hint) (current.hintBoosters - 1).coerceIn(0, 999) else current.hintBoosters,
            undoBoosters = if (undo) (current.undoBoosters - 1).coerceIn(0, 999) else current.undoBoosters,
        )
        saveProgress(updated)
    }

    override fun addBoosters(autoPlace: Int, hint: Int, undo: Int) {
        val current = loadProgress()
        val updated = current.copy(
            autoPlaceBoosters = current.autoPlaceBoosters + autoPlace,
            hintBoosters = current.hintBoosters + hint,
            undoBoosters = current.undoBoosters + undo,
        )
        saveProgress(updated)
    }

    override fun setAutoX(enabled: Boolean) {
        val current = loadProgress()
        saveProgress(current.copy(autoXAfterQueen = enabled))
    }

    companion object {
        const val BOX_NAME = "catqueens_progress"
        const val KEY = "progress_data"
    }
}
