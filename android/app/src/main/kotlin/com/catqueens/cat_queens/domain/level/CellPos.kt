package com.catqueens.cat_queens.domain.level

import kotlin.math.abs

data class CellPos(
    val row: Int,
    val col: Int,
) {
    fun toIndex(n: Int): Int = row * n + col

    fun isAdjacent8(other: CellPos): Boolean {
        val dr = abs(row - other.row)
        val dc = abs(col - other.col)
        return dr <= 1 && dc <= 1 && !(dr == 0 && dc == 0)
    }

    fun neighbors4(n: Int): List<CellPos> {
        val list = mutableListOf<CellPos>()
        if (row > 0) list.add(CellPos(row - 1, col))
        if (row < n - 1) list.add(CellPos(row + 1, col))
        if (col > 0) list.add(CellPos(row, col - 1))
        if (col < n - 1) list.add(CellPos(row, col + 1))
        return list
    }

    fun neighbors8(n: Int): List<CellPos> {
        val list = mutableListOf<CellPos>()
        for (dr in -1..1) {
            for (dc in -1..1) {
                if (dr == 0 && dc == 0) continue
                val nr = row + dr
                val nc = col + dc
                if (nr in 0 until n && nc in 0 until n) {
                    list.add(CellPos(nr, nc))
                }
            }
        }
        return list
    }

    override fun toString(): String = "($row, $col)"

    companion object {
        fun fromIndex(index: Int, n: Int): CellPos = CellPos(index / n, index % n)
    }
}
