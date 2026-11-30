package com.catqueens.cat_queens.core.storage

data class GameProgress(
    val currentLevel: Int = 1,
    val highestLevelUnlocked: Int = 1,
    val totalScore: Int = 0,
    val autoPlaceBoosters: Int = 5,
    val hintBoosters: Int = 5,
    val undoBoosters: Int = 0,
    val autoXAfterQueen: Boolean = true,
    val levelHighScores: Map<Int, Int> = emptyMap(),
    val levelBestTimesSeconds: Map<Int, Int> = emptyMap(),
) {
    fun toJson(): String = MiniJson.encodeObject(
        mapOf(
            "currentLevel" to currentLevel,
            "highestLevelUnlocked" to highestLevelUnlocked,
            "totalScore" to totalScore,
            "autoPlaceBoosters" to autoPlaceBoosters,
            "hintBoosters" to hintBoosters,
            "undoBoosters" to undoBoosters,
            "autoXAfterQueen" to autoXAfterQueen,
            "levelHighScores" to levelHighScores.mapKeys { it.key.toString() },
            "levelBestTimesSeconds" to levelBestTimesSeconds.mapKeys { it.key.toString() },
        )
    )

    companion object {
        fun fromJson(raw: String): GameProgress {
            val map = MiniJson.parseObject(raw)
            val rawScores = map["levelHighScores"] as? Map<*, *> ?: emptyMap<String, Any>()
            val scores = buildMap {
                for ((k, v) in rawScores) {
                    val level = k?.toString()?.toIntOrNull()
                    val score = (v as? Number)?.toInt()
                    if (level != null && score != null) put(level, score)
                }
            }
            val rawTimes = map["levelBestTimesSeconds"] as? Map<*, *> ?: emptyMap<String, Any>()
            val times = buildMap {
                for ((k, v) in rawTimes) {
                    val level = k?.toString()?.toIntOrNull()
                    val sec = (v as? Number)?.toInt()
                    if (level != null && sec != null) put(level, sec)
                }
            }
            return GameProgress(
                currentLevel = (map["currentLevel"] as? Number)?.toInt() ?: 1,
                highestLevelUnlocked = (map["highestLevelUnlocked"] as? Number)?.toInt() ?: 1,
                totalScore = (map["totalScore"] as? Number)?.toInt() ?: 0,
                autoPlaceBoosters = (map["autoPlaceBoosters"] as? Number)?.toInt() ?: 5,
                hintBoosters = (map["hintBoosters"] as? Number)?.toInt() ?: 5,
                undoBoosters = (map["undoBoosters"] as? Number)?.toInt() ?: 0,
                autoXAfterQueen = map["autoXAfterQueen"] as? Boolean ?: true,
                levelHighScores = scores,
                levelBestTimesSeconds = times,
            )
        }
    }
}
