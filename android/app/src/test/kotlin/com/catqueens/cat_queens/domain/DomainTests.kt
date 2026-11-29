package com.catqueens.cat_queens.domain

import com.catqueens.cat_queens.domain.generator.LevelGenerator
import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.domain.level.Difficulty
import com.catqueens.cat_queens.domain.level.LevelProgression
import com.catqueens.cat_queens.domain.rules.RuleChecker
import com.catqueens.cat_queens.domain.rules.RuleViolationType
import com.catqueens.cat_queens.domain.scoring.ScoreCalculator
import com.catqueens.cat_queens.domain.solver.BacktrackingSolver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTests {
    @Test
    fun cellPosIndexAndAdjacency() {
        val pos = CellPos(2, 3)
        assertEquals(13, pos.toIndex(5))
        assertEquals(pos, CellPos.fromIndex(13, 5))

        val center = CellPos(2, 2)
        assertFalse(center.isAdjacent8(CellPos(2, 2)))
        assertTrue(center.isAdjacent8(CellPos(1, 2)))
        assertTrue(center.isAdjacent8(CellPos(1, 1)))
        assertFalse(center.isAdjacent8(CellPos(0, 0)))

        assertEquals(2, CellPos(0, 0).neighbors4(5).size)
        assertEquals(3, CellPos(0, 2).neighbors4(5).size)
        assertEquals(4, center.neighbors4(5).size)
        assertEquals(3, CellPos(0, 0).neighbors8(5).size)
        assertEquals(5, CellPos(0, 2).neighbors8(5).size)
        assertEquals(8, center.neighbors8(5).size)
    }

    @Test
    fun levelProgressionSizesAndGivens() {
        for (l in 1..5) assertEquals(4, LevelProgression.getGridSize(l))
        for (l in 6..12) assertEquals(5, LevelProgression.getGridSize(l))
        for (l in 13..25) assertEquals(6, LevelProgression.getGridSize(l))
        for (l in 26..45) assertEquals(7, LevelProgression.getGridSize(l))
        for (l in 46..70) assertEquals(8, LevelProgression.getGridSize(l))
        assertEquals(9, LevelProgression.getGridSize(71))
        assertEquals(9, LevelProgression.getGridSize(150))

        assertEquals(1, LevelProgression.getGivenCount(1))
        assertEquals(0, LevelProgression.getGivenCount(2))
        assertEquals(Difficulty.EASY, LevelProgression.getExpectedDifficulty(1))
        assertEquals(Difficulty.MEDIUM, LevelProgression.getExpectedDifficulty(10))
        assertEquals(Difficulty.HARD, LevelProgression.getExpectedDifficulty(30))
        assertEquals(Difficulty.EXPERT, LevelProgression.getExpectedDifficulty(60))
    }

    @Test
    fun ruleCheckerDetectsAllCollisions() {
        val n = 4
        val regionMap = listOf(
            0, 0, 1, 1,
            0, 0, 1, 1,
            2, 2, 3, 3,
            2, 2, 3, 3,
        )
        val valid = listOf(CellPos(0, 1), CellPos(1, 3), CellPos(2, 0), CellPos(3, 2))
        assertTrue(RuleChecker.isSolved(n, regionMap, valid))
        assertTrue(RuleChecker.findAllViolations(n, regionMap, valid).isEmpty())

        val rowBad = listOf(CellPos(0, 1), CellPos(0, 3), CellPos(2, 0), CellPos(3, 2))
        assertTrue(RuleChecker.findAllViolations(n, regionMap, rowBad).any { it.type == RuleViolationType.ROW })
        assertFalse(RuleChecker.isSolved(n, regionMap, rowBad))

        val colBad = listOf(CellPos(0, 1), CellPos(1, 1), CellPos(2, 0), CellPos(3, 2))
        assertTrue(RuleChecker.findAllViolations(n, regionMap, colBad).any { it.type == RuleViolationType.COLUMN })

        val regBad = listOf(CellPos(0, 0), CellPos(1, 1), CellPos(2, 2), CellPos(3, 3))
        assertTrue(RuleChecker.findAllViolations(n, regionMap, regBad).any { it.type == RuleViolationType.REGION })

        val adjBad = listOf(CellPos(0, 1), CellPos(1, 2), CellPos(2, 0), CellPos(3, 3))
        assertTrue(RuleChecker.findAllViolations(n, regionMap, adjBad).any { it.type == RuleViolationType.ADJACENCY })

        val current = listOf(CellPos(0, 1))
        assertEquals(RuleViolationType.ADJACENCY, RuleChecker.checkCandidateConflict(n, regionMap, current, CellPos(1, 2))?.type)
        assertEquals(RuleViolationType.ROW, RuleChecker.checkCandidateConflict(n, regionMap, current, CellPos(0, 3))?.type)
        assertEquals(RuleViolationType.COLUMN, RuleChecker.checkCandidateConflict(n, regionMap, current, CellPos(3, 1))?.type)
        assertNull(RuleChecker.checkCandidateConflict(n, regionMap, current, CellPos(2, 0)))
    }

    @Test
    fun scoreCalculatorMatchesSpec() {
        val res4 = ScoreCalculator.calculate(n = 4, elapsedSeconds = 300, livesLeft = 0, hintsUsed = 0)
        assertEquals(400, res4.baseScore)

        val res6 = ScoreCalculator.calculate(n = 6, elapsedSeconds = 100, livesLeft = 3, hintsUsed = 0)
        assertEquals(800, res6.timeBonus)
        assertEquals(300, res6.livesBonus)
        assertEquals(1700, res6.totalScore)

        val res5 = ScoreCalculator.calculate(n = 5, elapsedSeconds = 300, livesLeft = 2, hintsUsed = 3)
        assertEquals(150, res5.hintPenalty)
        assertEquals(550, res5.totalScore)
    }

    @Test
    fun backtrackingSolverWorksFor4To9() {
        val regionMap = listOf(
            0, 0, 1, 1,
            0, 0, 1, 1,
            2, 2, 3, 3,
            2, 2, 3, 3,
        )
        val res = BacktrackingSolver.solve(4, regionMap, givens = listOf(CellPos(0, 1)))
        assertTrue(res.hasUniqueSolution)
        assertEquals(1, res.solutions.size)

        for (n in 4..9) {
            val rowRegions = List(n * n) { i -> i / n }
            val r = BacktrackingSolver.solve(n, rowRegions, maxSolutions = 1)
            assertTrue(r.solutions.isNotEmpty())
            assertEquals(n, r.solutions.first().size)
        }
    }

    @Test
    fun levelGeneratorProducesUniqueContiguousLevels() {
        val level1 = LevelGenerator.generateLevel(levelNumber = 1)
        assertEquals(4, level1.n)
        assertEquals(1, level1.givens.size)
        assertTrue(level1.solution.contains(level1.givens.first()))
        assertTrue(RuleChecker.isSolved(level1.n, level1.regionMap, level1.solution))
        assertTrue(BacktrackingSolver.hasUniqueSolution(level1.n, level1.regionMap, level1.givens))

        for (lvlNum in listOf(1, 7, 15, 28, 50, 75)) {
            val expectedN = LevelProgression.getGridSize(lvlNum)
            val level = LevelGenerator.generateLevel(levelNumber = lvlNum)
            assertEquals(expectedN, level.n)
            assertEquals(expectedN, level.solution.size)
            assertEquals(expectedN, level.regionMap.toSet().size)
            assertTrue(RuleChecker.isSolved(level.n, level.regionMap, level.solution))
            assertTrue(BacktrackingSolver.hasUniqueSolution(level.n, level.regionMap, level.givens))
        }

        val levelA = LevelGenerator.generateLevel(levelNumber = 42, seedOverride = 12345)
        val levelB = LevelGenerator.generateLevel(levelNumber = 42, seedOverride = 12345)
        assertEquals(levelA.regionMap, levelB.regionMap)
        assertEquals(levelA.solution, levelB.solution)
        assertEquals(levelA.givens, levelB.givens)
    }
}
