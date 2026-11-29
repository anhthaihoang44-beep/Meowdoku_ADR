package com.catqueens.cat_queens.core.ads

enum class RewardedAdType {
    REVIVE,
    EXTRA_BOOSTERS,
}

interface AdService {
    val isAdAvailable: Boolean

    suspend fun showRewardedAd(
        type: RewardedAdType,
        onRewardEarned: (() -> Unit)? = null,
    ): Boolean
}
