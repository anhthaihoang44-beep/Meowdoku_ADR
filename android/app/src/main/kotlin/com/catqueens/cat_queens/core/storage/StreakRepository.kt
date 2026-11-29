package com.catqueens.cat_queens.core.storage

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class StreakInfo(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastPlayedDate: String = "",
) {
    fun toJson(): String = MiniJson.encodeObject(
        mapOf(
            "currentStreak" to currentStreak,
            "bestStreak" to bestStreak,
            "lastPlayedDate" to lastPlayedDate,
        )
    )

    companion object {
        fun fromJson(raw: String): StreakInfo {
            val map = MiniJson.parseObject(raw)
            return StreakInfo(
                currentStreak = (map["currentStreak"] as? Number)?.toInt() ?: 0,
                bestStreak = (map["bestStreak"] as? Number)?.toInt() ?: 0,
                lastPlayedDate = map["lastPlayedDate"] as? String ?: "",
            )
        }
    }
}

class StreakRepository(
    private val storage: StorageService,
) {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val _streakFlow = MutableStateFlow(loadStreak())
    val streakFlow: StateFlow<StreakInfo> = _streakFlow.asStateFlow()

    fun loadStreak(): StreakInfo {
        val raw = storage.getString(BOX_NAME, KEY)
        if (raw != null) {
            try {
                return StreakInfo.fromJson(raw)
            } catch (_: Exception) {
            }
        }
        val info = StreakInfo()
        storage.putString(BOX_NAME, KEY, info.toJson())
        return info
    }

    fun saveStreak(info: StreakInfo) {
        storage.putString(BOX_NAME, KEY, info.toJson())
        _streakFlow.value = info
    }

    fun recordDayPlayed(today: LocalDate = LocalDate.now()) {
        val info = loadStreak()
        val todayStr = today.format(formatter)
        if (info.lastPlayedDate == todayStr) return

        val yesterdayStr = today.minusDays(1).format(formatter)
        val newStreak = if (info.lastPlayedDate == yesterdayStr) {
            info.currentStreak + 1
        } else {
            1
        }
        val newBest = maxOf(newStreak, info.bestStreak)
        saveStreak(
            info.copy(
                currentStreak = newStreak,
                bestStreak = newBest,
                lastPlayedDate = todayStr,
            )
        )
    }

    fun resetStreakIfMissed(today: LocalDate = LocalDate.now()) {
        val info = loadStreak()
        val todayStr = today.format(formatter)
        if (info.lastPlayedDate == todayStr) return
        val yesterdayStr = today.minusDays(1).format(formatter)
        if (info.lastPlayedDate != yesterdayStr) {
            saveStreak(info.copy(currentStreak = 0))
        }
    }

    companion object {
        private const val BOX_NAME = "streak_box"
        private const val KEY = "streak"
    }
}
