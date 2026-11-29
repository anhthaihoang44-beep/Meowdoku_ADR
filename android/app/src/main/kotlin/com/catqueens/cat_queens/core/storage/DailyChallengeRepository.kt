package com.catqueens.cat_queens.core.storage

import java.time.LocalDate
import java.time.LocalDateTime

data class DailyChallenge(
    val levelNumber: Int,
    val seed: String,
    val bestTimeSeconds: Int? = null,
) {
    fun toJson(): String = MiniJson.encodeObject(
        mapOf(
            "levelNumber" to levelNumber,
            "seed" to seed,
            "bestTimeMs" to bestTimeSeconds?.let { it * 1000L },
        )
    )

    companion object {
        fun fromJson(raw: String): DailyChallenge {
            val map = MiniJson.parseObject(raw)
            val bestMs = (map["bestTimeMs"] as? Number)?.toLong()
            return DailyChallenge(
                levelNumber = (map["levelNumber"] as? Number)?.toInt() ?: 1,
                seed = map["seed"] as? String ?: "",
                bestTimeSeconds = bestMs?.let { (it / 1000L).toInt() },
            )
        }
    }
}

class DailyChallengeRepository(
    private val storage: StorageService,
) {
    fun loadTodayChallenge(today: LocalDate = LocalDate.now()): DailyChallenge {
        val key = todayKey(today)
        val raw = storage.getString(BOX_NAME, key)
        if (raw != null) {
            try {
                return DailyChallenge.fromJson(raw)
            } catch (_: Exception) {
            }
        }
        val dayCode = "${today.monthValue}${today.dayOfMonth}".toInt()
        val levelNumber = (dayCode % 70) + 1
        val challenge = DailyChallenge(
            levelNumber = levelNumber,
            seed = LocalDateTime.now().toString(),
        )
        storage.putString(BOX_NAME, key, challenge.toJson())
        return challenge
    }

    fun recordBestTime(timeSeconds: Int, today: LocalDate = LocalDate.now()) {
        val key = todayKey(today)
        val challenge = loadTodayChallenge(today)
        val prev = challenge.bestTimeSeconds
        if (prev == null || timeSeconds < prev) {
            storage.putString(
                BOX_NAME,
                key,
                challenge.copy(bestTimeSeconds = timeSeconds).toJson(),
            )
        }
    }

    private fun todayKey(today: LocalDate): String =
        "${today.year}-${today.monthValue}-${today.dayOfMonth}"

    companion object {
        private const val BOX_NAME = "daily_challenge_box"
    }
}
