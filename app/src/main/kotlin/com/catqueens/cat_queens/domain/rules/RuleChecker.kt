package com.catqueens.cat_queens.domain.rules

import com.catqueens.cat_queens.domain.level.CellPos

enum class RuleViolationType {
    ROW,
    COLUMN,
    REGION,
    ADJACENCY,
}

data class RuleViolation(
    val type: RuleViolationType,
    val message: String,
    val involvedCells: List<CellPos>,
)

object RuleChecker {
    /**
     * Checks if placing a queen at [candidate] conflicts with any of the [existingQueens]
     * with respect to row, column, region, or 8-way adjacency.
     */
    fun checkCandidateConflict(
        n: Int,
        regionMap: List<Int>,
        existingQueens: List<CellPos>,
        candidate: CellPos,
    ): RuleViolation? {
        val candidateRegion = regionMap[candidate.toIndex(n)]

        for (q in existingQueens) {
            if (q == candidate) continue

            if (q.row == candidate.row) {
                return RuleViolation(
                    type = RuleViolationType.ROW,
                    message = "Row ${candidate.row + 1} already has a cat.",
                    involvedCells = listOf(q, candidate),
                )
            }

            if (q.col == candidate.col) {
                return RuleViolation(
                    type = RuleViolationType.COLUMN,
                    message = "Col ${candidate.col + 1} already has a cat.",
                    involvedCells = listOf(q, candidate),
                )
            }

            val qRegion = regionMap[q.toIndex(n)]
            if (qRegion == candidateRegion) {
                return RuleViolation(
                    type = RuleViolationType.REGION,
                    message = "This color region already has a cat.",
                    involvedCells = listOf(q, candidate),
                )
            }

            if (candidate.isAdjacent8(q)) {
                return RuleViolation(
                    type = RuleViolationType.ADJACENCY,
                    message = "Cats cannot touch each other (including diagonals).",
                    involvedCells = listOf(q, candidate),
                )
            }
        }

        return null
    }

    /** Finds all rule violations among the given list of queens. */
    fun findAllViolations(
        n: Int,
        regionMap: List<Int>,
        queens: List<CellPos>,
    ): List<RuleViolation> {
        val violations = mutableListOf<RuleViolation>()

        // Check rows
        val rowMap = queens.groupBy { it.row }
        for ((row, list) in rowMap) {
            if (list.size > 1) {
                violations.add(
                    RuleViolation(
                        type = RuleViolationType.ROW,
                        message = "Row ${row + 1} has more than 1 cat.",
                        involvedCells = list,
                    )
                )
            }
        }

        // Check columns
        val colMap = queens.groupBy { it.col }
        for ((col, list) in colMap) {
            if (list.size > 1) {
                violations.add(
                    RuleViolation(
                        type = RuleViolationType.COLUMN,
                        message = "Col ${col + 1} has more than 1 cat.",
                        involvedCells = list,
                    )
                )
            }
        }

        // Check regions
        val regMap = queens.groupBy { regionMap[it.toIndex(n)] }
        for ((regId, list) in regMap) {
            if (list.size > 1) {
                violations.add(
                    RuleViolation(
                        type = RuleViolationType.REGION,
                        message = "Color region ${regId + 1} has more than 1 cat.",
                        involvedCells = list,
                    )
                )
            }
        }

        // Check 8-way adjacency
        for (i in queens.indices) {
            for (j in i + 1 until queens.size) {
                if (queens[i].isAdjacent8(queens[j])) {
                    violations.add(
                        RuleViolation(
                            type = RuleViolationType.ADJACENCY,
                            message = "Two cats touch each other at ${queens[i]} and ${queens[j]}.",
                            involvedCells = listOf(queens[i], queens[j]),
                        )
                    )
                }
            }
        }

        return violations
    }

    /**
     * Checks if the board is completely and correctly solved:
     * - Exactly N queens placed
     * - No violations
     * - Exactly 1 queen per row, column, and region
     */
    fun isSolved(
        n: Int,
        regionMap: List<Int>,
        queens: List<CellPos>,
    ): Boolean {
        if (queens.size != n) return false
        return findAllViolations(n = n, regionMap = regionMap, queens = queens).isEmpty()
    }
}
