package com.dualspace.app.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import com.dualspace.app.core.constant.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        Constants.PREF_NAME,
        Context.MODE_PRIVATE
    )

    fun isOnboardingComplete(): Boolean {
        return prefs.getBoolean(Constants.PREF_KEY_ONBOARDING_COMPLETE, false)
    }

    fun setOnboardingComplete(complete: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_KEY_ONBOARDING_COMPLETE, complete).apply()
    }

    fun arePermissionsGranted(): Boolean {
        return prefs.getBoolean(Constants.PREF_KEY_PERMISSIONS_GRANTED, false)
    }

    fun setPermissionsGranted(granted: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_KEY_PERMISSIONS_GRANTED, granted).apply()
    }

    fun hasBatteryOemWarningBeenShown(): Boolean {
        return prefs.getBoolean(Constants.PREF_KEY_BATTERY_OEM_WARNING_SHOWN, false)
    }

    fun setBatteryOemWarningShown() {
        prefs.edit().putBoolean(Constants.PREF_KEY_BATTERY_OEM_WARNING_SHOWN, true).apply()
    }

    fun isPremium(): Boolean = prefs.getBoolean(Constants.PREF_KEY_PREMIUM, false)

    fun setPremium(premium: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_KEY_PREMIUM, premium).apply()
    }

    fun isLockEnabled(): Boolean = prefs.getBoolean(Constants.PREF_KEY_LOCK_ENABLED, false)

    fun setLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(Constants.PREF_KEY_LOCK_ENABLED, enabled).apply()
    }

    fun getPinHash(): String? = prefs.getString(Constants.PREF_KEY_PIN_HASH, null)

    fun setPinHash(hash: String?) {
        prefs.edit().putString(Constants.PREF_KEY_PIN_HASH, hash).apply()
    }
}
