package com.dualspace.app.core.clone

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.dualspace.app.core.util.Logger
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Value of ApplicationInfo.FLAG_REQUIRE_SECURE_ENV (API 34). */
private const val FLAG_REQUIRE_SECURE_ENV = 0x80000000L

/**
 * Checks whether an app can be cloned (e.g. does not require secure environment).
 * Phase 1: REQUIRE_SECURE_ENV and similar flags (API 34+).
 */
@Singleton
class CloneabilityChecker @Inject constructor(
    @ApplicationContext private val context: Context
) {

    fun canClone(packageName: String): Boolean {
        return try {
            val applicationInfo = context.packageManager.getApplicationInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= 34 && hasRequireSecureEnv(applicationInfo)) {
                Logger.d("CloneabilityChecker: $packageName declares REQUIRE_SECURE_ENV, not clonable")
                return false
            }
            true
        } catch (e: PackageManager.NameNotFoundException) {
            Logger.w("CloneabilityChecker: Package not found $packageName")
            false
        } catch (e: Exception) {
            Logger.e(e, "CloneabilityChecker: Error checking $packageName")
            false
        }
    }

    private fun hasRequireSecureEnv(applicationInfo: ApplicationInfo): Boolean {
        return try {
            val privateFlagsField = ApplicationInfo::class.java.getField("privateFlags")
            val privateFlags = (privateFlagsField.get(applicationInfo) as? Int) ?: 0
            (privateFlags.toLong() and FLAG_REQUIRE_SECURE_ENV) != 0L
        } catch (e: Exception) {
            Logger.w("CloneabilityChecker: Could not read privateFlags: ${e.message}")
            false
        }
    }
}
