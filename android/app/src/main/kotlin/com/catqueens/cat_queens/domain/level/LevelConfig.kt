package com.catqueens.cat_queens.domain.level

enum class Difficulty(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard"),
    EXPERT("Expert"),
}

data class LevelConfig(
    val levelNumber: Int,
    val n: Int,
    val seed: Int,
    val regionMap: List<Int>,
    val givens: List<CellPos>,
    val solution: List<CellPos>,
    val difficulty: Difficulty,
) {
    fun getRegion(row: Int, col: Int): Int = regionMap[row * n + col]

    fun getRegionAt(pos: CellPos): Int = regionMap[pos.toIndex(n)]
}
