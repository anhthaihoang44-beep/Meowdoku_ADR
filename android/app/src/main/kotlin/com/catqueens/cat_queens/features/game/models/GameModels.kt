package com.catqueens.cat_queens.features.game.models

import com.catqueens.cat_queens.domain.level.CellPos
import com.catqueens.cat_queens.domain.level.LevelConfig

enum class CellMark {
    EMPTY,
    QUEEN,
    X_MARK,
    AUTO_X_MARK;

    val isX: Boolean get() = this == X_MARK || this == AUTO_X_MARK
    val isQueen: Boolean get() = this == QUEEN
    val isEmpty: Boolean get() = this == EMPTY
}

enum class GameStatus {
    PLAYING,
    WON,
    LOST,
}

data class GameState(
    val level: LevelConfig,
    val marks: Map<CellPos, CellMark>,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val score: Int = 0,
    val elapsedSeconds: Int = 0,
    val status: GameStatus = GameStatus.PLAYING,
    val lastErrorCell: CellPos? = null,
    val lastSuccessCell: CellPos? = null,
    val errorKey: Int = 0,
    val autoXAfterQueen: Boolean = true,
    val autoPlaceRemaining: Int = 5,
    val hintsRemaining: Int = 5,
    val hintsUsedCount: Int = 0,
    val highlightedCell: CellPos? = null,
    val hintExplanation: String? = null,
) {
    fun getMarkAt(pos: CellPos): CellMark = marks[pos] ?: CellMark.EMPTY

    fun isGiven(pos: CellPos): Boolean = level.givens.contains(pos)

    val queensPlacedCount: Int
        get() = marks.values.count { it == CellMark.QUEEN }

    val completedRegions: Set<Int>
        get() = buildSet {
            for ((pos, mark) in marks) {
                if (mark == CellMark.QUEEN) {
                    add(level.getRegionAt(pos))
                }
            }
        }
}
