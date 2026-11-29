package com.catqueens.cat_queens.domain.solver

import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.domain.level.Difficulty
import kotlin.math.abs

data class SolverResult(
    val solutions: List<List<CellPos>>,
    val branchCount: Int,
    val estimatedDifficulty: Difficulty,
) {
    val hasUniqueSolution: Boolean get() = solutions.size == 1
    val hasNoSolution: Boolean get() = solutions.isEmpty()
    val hasMultipleSolutions: Boolean get() = solutions.size > 1
}

object BacktrackingSolver {
    /**
     * Solves the CatQueens puzzle for grid size [n] and [regionMap].
     * [givens] are pre-placed queens that must be part of the solution.
     * [maxSolutions] caps how many solutions to search for (default 2 for uniqueness testing).
     */
    fun solve(
        n: Int,
        regionMap: List<Int>,
        givens: List<CellPos> = emptyList(),
        maxSolutions: Int = 2,
    ): SolverResult {
        val solutions = mutableListOf<List<CellPos>>()
        val currentQueens = IntArray(n) { -1 }
        var branches = 0

        val givenMap = mutableMapOf<Int, Int>()
        var givenColsMask = 0
        var givenRegionsMask = 0

        for (g in givens) {
            if (givenMap.containsKey(g.row)) return emptyResult()
            if ((givenColsMask and (1 shl g.col)) != 0) return emptyResult()

            val reg = regionMap[g.toIndex(n)]
            if ((givenRegionsMask and (1 shl reg)) != 0) return emptyResult()

            for (other in givens) {
                if (g != other && g.isAdjacent8(other)) return emptyResult()
            }

            givenMap[g.row] = g.col
            givenColsMask = givenColsMask or (1 shl g.col)
            givenRegionsMask = givenRegionsMask or (1 shl reg)
        }

        fun search(row: Int, usedColsMask: Int, usedRegionsMask: Int) {
            if (solutions.size >= maxSolutions) return

            if (row == n) {
                solutions.add((0 until n).map { r -> CellPos(r, currentQueens[r]) })
                return
            }

            val givenCol = givenMap[row]
            if (givenCol != null) {
                val reg = regionMap[row * n + givenCol]
                if ((usedColsMask and (1 shl givenCol)) != 0) return
                if ((usedRegionsMask and (1 shl reg)) != 0) return
                if (row > 0 && abs(currentQueens[row - 1] - givenCol) <= 1) return

                currentQueens[row] = givenCol
                search(
                    row + 1,
                    usedColsMask or (1 shl givenCol),
                    usedRegionsMask or (1 shl reg),
                )
                currentQueens[row] = -1
                return
            }

            val validCols = mutableListOf<Int>()
            for (c in 0 until n) {
                if ((usedColsMask and (1 shl c)) != 0) continue
                val reg = regionMap[row * n + c]
                if ((usedRegionsMask and (1 shl reg)) != 0) continue
                if (row > 0 && abs(currentQueens[row - 1] - c) <= 1) continue
                validCols.add(c)
            }

            if (validCols.size > 1) {
                branches += (validCols.size - 1)
            }

            for (col in validCols) {
                val reg = regionMap[row * n + col]
                currentQueens[row] = col
                search(
                    row + 1,
                    usedColsMask or (1 shl col),
                    usedRegionsMask or (1 shl reg),
                )
                currentQueens[row] = -1

                if (solutions.size >= maxSolutions) return
            }
        }

        search(0, 0, 0)

        val difficulty = when {
            branches <= 1 -> Difficulty.EASY
            branches <= 4 -> Difficulty.MEDIUM
            branches <= 9 -> Difficulty.HARD
            else -> Difficulty.EXPERT
        }

        return SolverResult(
            solutions = solutions,
            branchCount = branches,
            estimatedDifficulty = difficulty,
        )
    }

    private fun emptyResult() = SolverResult(
        solutions = emptyList(),
        branchCount = 0,
        estimatedDifficulty = Difficulty.EASY,
    )

    fun hasUniqueSolution(
        n: Int,
        regionMap: List<Int>,
        givens: List<CellPos> = emptyList(),
    ): Boolean {
        return solve(
            n = n,
            regionMap = regionMap,
            givens = givens,
            maxSolutions = 2,
        ).hasUniqueSolution
    }
}
