package com.catqueens.cat_queens.domain.level

object LevelProgression {
    const val MAX_GRID_SIZE = 9
    const val MIN_GRID_SIZE = 4

    fun getGridSize(levelNumber: Int): Int {
        if (levelNumber <= 5) return 4
        if (levelNumber <= 12) return 5
        if (levelNumber <= 25) return 6
        if (levelNumber <= 45) return 7
        if (levelNumber <= 70) return 8
        return 9
    }

    fun getGivenCount(levelNumber: Int): Int {
        return if (levelNumber == 1) 1 else 0
    }

    fun getExpectedDifficulty(levelNumber: Int): Difficulty {
        if (levelNumber <= 5) return Difficulty.EASY
        if (levelNumber <= 20) return Difficulty.MEDIUM
        if (levelNumber <= 50) return Difficulty.HARD
        return Difficulty.EXPERT
    }
}
