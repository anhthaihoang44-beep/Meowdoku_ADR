package com.catqueens.cat_queens.domain.generator

import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.domain.level.Difficulty
import com.catqueens.cat_queens.domain.level.LevelConfig
import com.catqueens.cat_queens.domain.level.LevelProgression
import com.catqueens.cat_queens.domain.solver.BacktrackingSolver
import kotlin.math.abs
import kotlin.random.Random

object LevelGenerator {
    /**
     * Generates a level configuration deterministically using [levelNumber]
     * and an optional [seedOverride].
     */
    fun generateLevel(
        levelNumber: Int,
        seedOverride: Int? = null,
    ): LevelConfig {
        val seed = seedOverride ?: (levelNumber * 10007 + 42)
        val n = LevelProgression.getGridSize(levelNumber)
        val targetGivensCount = LevelProgression.getGivenCount(levelNumber)

        val rng = Random(seed)

        for (attempt in 0 until 500) {
            val queens = generateValidQueens(n, rng) ?: continue

            val capacities = MutableList(n) { i ->
                if (i < 2) rng.nextInt(2) + 2 else rng.nextInt(n) + 3
            }
            capacities.shuffle(rng)

            val regionMap = growRegions(n, queens, capacities, rng) ?: continue

            if (targetGivensCount > 0) {
                for (q in queens) {
                    val res = BacktrackingSolver.solve(
                        n = n,
                        regionMap = regionMap,
                        givens = listOf(q),
                        maxSolutions = 2,
                    )
                    if (res.hasUniqueSolution) {
                        return LevelConfig(
                            levelNumber = levelNumber,
                            n = n,
                            seed = seed,
                            regionMap = regionMap,
                            givens = listOf(q),
                            solution = queens,
                            difficulty = Difficulty.EASY,
                        )
                    }
                }
                continue
            }

            val res0 = BacktrackingSolver.solve(
                n = n,
                regionMap = regionMap,
                maxSolutions = 2,
            )
            if (res0.hasUniqueSolution) {
                return LevelConfig(
                    levelNumber = levelNumber,
                    n = n,
                    seed = seed,
                    regionMap = regionMap,
                    givens = emptyList(),
                    solution = queens,
                    difficulty = res0.estimatedDifficulty,
                )
            }

            if (attempt > (if (n <= 6) 40 else 15)) {
                for (q in queens) {
                    val res1 = BacktrackingSolver.solve(
                        n = n,
                        regionMap = regionMap,
                        givens = listOf(q),
                        maxSolutions = 2,
                    )
                    if (res1.hasUniqueSolution) {
                        return LevelConfig(
                            levelNumber = levelNumber,
                            n = n,
                            seed = seed,
                            regionMap = regionMap,
                            givens = listOf(q),
                            solution = queens,
                            difficulty = res1.estimatedDifficulty,
                        )
                    }
                }
            }

            if (n >= 8 && attempt > 50) {
                for (i in 0 until n) {
                    for (j in i + 1 until n) {
                        val givens = listOf(queens[i], queens[j])
                        val res2 = BacktrackingSolver.solve(
                            n = n,
                            regionMap = regionMap,
                            givens = givens,
                            maxSolutions = 2,
                        )
                        if (res2.hasUniqueSolution) {
                            return LevelConfig(
                                levelNumber = levelNumber,
                                n = n,
                                seed = seed,
                                regionMap = regionMap,
                                givens = givens,
                                solution = queens,
                                difficulty = res2.estimatedDifficulty,
                            )
                        }
                    }
                }
            }
        }

        return generateFallbackLevel(levelNumber, n, seed)
    }

    private fun generateValidQueens(n: Int, rng: Random): List<CellPos>? {
        val cols = IntArray(n) { -1 }

        fun placeRow(row: Int, usedColsMask: Int): Boolean {
            if (row == n) return true

            val candidates = mutableListOf<Int>()
            for (c in 0 until n) {
                if ((usedColsMask and (1 shl c)) != 0) continue
                if (row > 0 && abs(cols[row - 1] - c) <= 1) continue
                candidates.add(c)
            }

            candidates.shuffle(rng)

            for (c in candidates) {
                cols[row] = c
                if (placeRow(row + 1, usedColsMask or (1 shl c))) {
                    return true
                }
                cols[row] = -1
            }

            return false
        }

        return if (placeRow(0, 0)) {
            (0 until n).map { r -> CellPos(r, cols[r]) }
        } else {
            null
        }
    }

    private fun growRegions(
        n: Int,
        queens: List<CellPos>,
        capacities: List<Int>,
        rng: Random,
    ): List<Int>? {
        val totalCells = n * n
        val regionMap = MutableList(totalCells) { -1 }
        val regionSizes = IntArray(n)
        val frontiers = List(n) { mutableListOf<CellPos>() }

        for (i in 0 until n) {
            val q = queens[i]
            val idx = q.toIndex(n)
            regionMap[idx] = i
            regionSizes[i] = 1
            for (nb in q.neighbors4(n)) {
                frontiers[i].add(nb)
            }
        }

        var assignedCount = n

        while (assignedCount < totalCells) {
            val eligible = mutableListOf<Int>()
            for (i in 0 until n) {
                frontiers[i].removeAll { p -> regionMap[p.toIndex(n)] != -1 }
                if (frontiers[i].isNotEmpty() && regionSizes[i] < capacities[i]) {
                    eligible.add(i)
                }
            }

            if (eligible.isEmpty()) {
                for (i in 0 until n) {
                    if (frontiers[i].isNotEmpty()) eligible.add(i)
                }
            }

            if (eligible.isEmpty()) break

            val chosenReg = eligible[rng.nextInt(eligible.size)]
            val frontier = frontiers[chosenReg]
            val cell = frontier.removeAt(rng.nextInt(frontier.size))
            val idx = cell.toIndex(n)

            if (regionMap[idx] == -1) {
                regionMap[idx] = chosenReg
                regionSizes[chosenReg]++
                assignedCount++
                for (nb in cell.neighbors4(n)) {
                    if (regionMap[nb.toIndex(n)] == -1) {
                        frontiers[chosenReg].add(nb)
                    }
                }
            }
        }

        for (i in 0 until totalCells) {
            if (regionMap[i] == -1) {
                val pos = CellPos.fromIndex(i, n)
                for (nb in pos.neighbors4(n)) {
                    val r = regionMap[nb.toIndex(n)]
                    if (r != -1) {
                        regionMap[i] = r
                        break
                    }
                }
            }
        }

        if (regionMap.contains(-1)) return null

        for (r in 0 until n) {
            val cells = mutableListOf<CellPos>()
            for (i in 0 until totalCells) {
                if (regionMap[i] == r) cells.add(CellPos.fromIndex(i, n))
            }
            if (cells.isEmpty()) return null

            val visited = mutableSetOf(cells.first())
            val queue = ArrayDeque<CellPos>()
            queue.add(cells.first())
            while (queue.isNotEmpty()) {
                val curr = queue.removeFirst()
                for (nb in curr.neighbors4(n)) {
                    if (regionMap[nb.toIndex(n)] == r && visited.add(nb)) {
                        queue.add(nb)
                    }
                }
            }
            if (visited.size != cells.size) return null
        }

        return regionMap
    }

    private fun generateFallbackLevel(levelNumber: Int, n: Int, seed: Int): LevelConfig {
        val cols = IntArray(n) { i -> (i * 2 + if (i >= n / 2) 1 else 0) % n }
        for (r in 0 until n - 1) {
            if (abs(cols[r] - cols[r + 1]) <= 1) {
                val tmp = cols[r + 1]
                cols[r + 1] = cols[n - 1]
                cols[n - 1] = tmp
            }
        }
        val queens = (0 until n).map { r -> CellPos(r, cols[r]) }
        val regionMap = List(n * n) { i -> i / n }

        return LevelConfig(
            levelNumber = levelNumber,
            n = n,
            seed = seed,
            regionMap = regionMap,
            givens = queens.take(n - 2),
            solution = queens,
            difficulty = Difficulty.EASY,
        )
    }
}
