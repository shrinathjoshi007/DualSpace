package com.dualspace.app.core.clone

import com.dualspace.app.data.local.preferences.PreferencesManager
import com.dualspace.app.domain.repository.IInstanceRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Enforces free-tier limits: max clones per app and max total.
 * Premium users bypass limits (Phase 4 VIP).
 */
@Singleton
class InstanceLimitPolicy @Inject constructor(
    private val instanceRepository: IInstanceRepository,
    private val preferencesManager: PreferencesManager
) {

    fun getMaxClonesPerApp(): Int = if (preferencesManager.isPremium()) MAX_CLONES_PER_APP_PREMIUM else MAX_CLONES_PER_APP_FREE

    fun getMaxTotalClones(): Int = if (preferencesManager.isPremium()) MAX_TOTAL_CLONES_PREMIUM else MAX_TOTAL_CLONES_FREE

    suspend fun canCreateClone(packageName: String): Boolean {
        if (preferencesManager.isPremium()) return true
        val perApp = instanceRepository.getInstancesByPackage(packageName).first().size
        if (perApp >= MAX_CLONES_PER_APP_FREE) return false
        val total = instanceRepository.getTotalInstanceCount()
        if (total >= MAX_TOTAL_CLONES_FREE) return false
        return true
    }

    suspend fun remainingSlotsForPackage(packageName: String): Int {
        if (preferencesManager.isPremium()) return MAX_CLONES_PER_APP_PREMIUM
        val current = instanceRepository.getInstancesByPackage(packageName).first().size
        return (MAX_CLONES_PER_APP_FREE - current).coerceAtLeast(0)
    }

    suspend fun remainingTotalSlots(): Int {
        if (preferencesManager.isPremium()) return MAX_TOTAL_CLONES_PREMIUM
        val total = instanceRepository.getTotalInstanceCount()
        return (MAX_TOTAL_CLONES_FREE - total).coerceAtLeast(0)
    }

    companion object {
        private const val MAX_CLONES_PER_APP_FREE = 2
        private const val MAX_TOTAL_CLONES_FREE = 10
        private const val MAX_CLONES_PER_APP_PREMIUM = 10
        private const val MAX_TOTAL_CLONES_PREMIUM = 50
    }
}
