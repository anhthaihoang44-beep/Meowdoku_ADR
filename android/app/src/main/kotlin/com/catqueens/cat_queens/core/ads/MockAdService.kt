package com.catqueens.cat_queens.core.ads

import kotlinx.coroutines.delay

class MockAdService(
    private val simulatedDurationMs: Long = 600L,
    private val alwaysSucceed: Boolean = true,
) : AdService {
    override val isAdAvailable: Boolean
        get() = true

    override suspend fun showRewardedAd(
        type: RewardedAdType,
        onRewardEarned: (() -> Unit)?,
    ): Boolean {
        if (simulatedDurationMs > 0L) {
            delay(simulatedDurationMs)
        }
        if (alwaysSucceed) {
            onRewardEarned?.invoke()
            return true
        }
        return false
    }
}
