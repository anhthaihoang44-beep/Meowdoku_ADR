package com.catqueens.cat_queens.domain.scoring

import kotlin.math.max

data class ScoreBreakdown(
    val baseScore: Int,
    val timeBonus: Int,
    val livesBonus: Int,
    val hintPenalty: Int,
    val totalScore: Int,
)

object ScoreCalculator {
    /** Computes the score breakdown for completing a level of grid size [n]. */
    fun calculate(
        n: Int,
        elapsedSeconds: Int,
        livesLeft: Int,
        hintsUsed: Int,
    ): ScoreBreakdown {
        val base = n * 100

        val secondsRemaining = max(0, 300 - elapsedSeconds)
        val multiplier = (n / 2) + 1
        val time = secondsRemaining * multiplier

        val lives = max(0, livesLeft) * 100
        val penalty = max(0, hintsUsed) * 50

        val total = max(100, base + time + lives - penalty)

        return ScoreBreakdown(
            baseScore = base,
            timeBonus = time,
            livesBonus = lives,
            hintPenalty = penalty,
            totalScore = total,
        )
    }
}
