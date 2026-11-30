package com.catqueens.cat_queens.features

import com.catqueens.cat_queens.core.ads.MockAdService
import com.catqueens.cat_queens.core.ads.RewardedAdType
import com.catqueens.cat_queens.core.storage.InMemoryStorageService
import com.catqueens.cat_queens.core.storage.LocalProgressRepository
import com.catqueens.cat_queens.domain.generator.LevelGenerator
import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.features.game.controllers.GameController
import com.catqueens.cat_queens.features.game.models.CellMark
import com.catqueens.cat_queens.features.game.models.GameStatus
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreAndGameControllerTests {
    @Test
    fun mockAdServiceGrantsReward() = runBlocking {
        val service = MockAdService(simulatedDurationMs = 0L)
        assertTrue(service.isAdAvailable)
        var rewarded = false
        val ok = service.showRewardedAd(RewardedAdType.REVIVE) { rewarded = true }
        assertTrue(ok)
        assertTrue(rewarded)
    }

    @Test
    fun progressRepositoryPersistsAndUnlocksUndoAt21() {
        val storage = InMemoryStorageService()
        val repo = LocalProgressRepository(storage)

        val initial = repo.loadProgress()
        assertEquals(1, initial.currentLevel)
        assertEquals(1, initial.highestLevelUnlocked)
        assertEquals(5, initial.autoPlaceBoosters)
        assertEquals(5, initial.hintBoosters)
        assertEquals(0, initial.undoBoosters)
        assertTrue(initial.autoXAfterQueen)

        repo.recordLevelVictory(levelNumber = 1, score = 1200, timeSeconds = 40)
        var p = repo.loadProgress()
        assertEquals(2, p.highestLevelUnlocked)
        assertEquals(1200, p.levelHighScores[1])
        assertEquals(40, p.levelBestTimesSeconds[1])

        // Re-read from fresh repository backed by same storage to verify JSON roundtrip
        val repo2 = LocalProgressRepository(storage)
        p = repo2.loadProgress()
        assertEquals(2, p.highestLevelUnlocked)
        assertEquals(1200, p.levelHighScores[1])

        repo.recordLevelVictory(levelNumber = 20, score = 1500, timeSeconds = 90)
        p = repo.loadProgress()
        assertEquals(21, p.highestLevelUnlocked)
        assertEquals(3, p.undoBoosters)

        repo.consumeBooster(autoPlace = true)
        repo.consumeBooster(hint = true)
        p = repo.loadProgress()
        assertEquals(4, p.autoPlaceBoosters)
        assertEquals(4, p.hintBoosters)

        repo.setAutoX(false)
        assertFalse(repo.loadProgress().autoXAfterQueen)
    }

    @Test
    fun gameControllerGameplayAndWinFlow() {
        val repo = LocalProgressRepository(InMemoryStorageService())
        val level1 = LevelGenerator.generateLevel(levelNumber = 1)
        val controller = GameController(initialLevel = level1, progressRepo = repo, enableTimer = false)

        assertEquals(3, controller.state.value.lives)
        assertEquals(GameStatus.PLAYING, controller.state.value.status)
        assertEquals(CellMark.QUEEN, controller.state.value.getMarkAt(level1.givens.first()))

        // Tap cycles empty -> xMark -> empty
        val target = if (CellPos(0, 0) == level1.givens.first()) CellPos(0, 1) else CellPos(0, 0)
        controller.tapCell(target)
        assertEquals(CellMark.X_MARK, controller.state.value.getMarkAt(target))
        controller.tapCell(target)
        assertEquals(CellMark.EMPTY, controller.state.value.getMarkAt(target))

        // Hint highlights next unplaced solution cell
        assertTrue(controller.useHint())
        assertEquals(4, controller.state.value.hintsRemaining)
        assertNotNull(controller.state.value.highlightedCell)
        assertTrue(controller.state.value.hintExplanation!!.contains("Hint:"))

        // AutoPlace places 1 queen
        val beforeCount = controller.state.value.queensPlacedCount
        assertTrue(controller.useAutoPlace())
        assertEquals(4, controller.state.value.autoPlaceRemaining)
        assertEquals(beforeCount + 1, controller.state.value.queensPlacedCount)

        // Wrong queen deducts life -> loses at 3 errors -> restart restores
        val wrong = (0 until level1.n).flatMap { r -> (0 until level1.n).map { c -> CellPos(r, c) } }
            .first { !level1.solution.contains(it) }
        controller.doubleTapCell(wrong)
        controller.doubleTapCell(wrong)
        controller.doubleTapCell(wrong)
        assertEquals(GameStatus.LOST, controller.state.value.status)

        controller.restartLevel()
        assertEquals(3, controller.state.value.lives)
        assertEquals(GameStatus.PLAYING, controller.state.value.status)

        // Placing all queens wins
        for (q in level1.solution) {
            if (!level1.givens.contains(q)) {
                controller.doubleTapCell(q)
            }
        }
        assertEquals(GameStatus.WON, controller.state.value.status)
        assertTrue(controller.state.value.score > 300)

        controller.dispose()
    }
}
