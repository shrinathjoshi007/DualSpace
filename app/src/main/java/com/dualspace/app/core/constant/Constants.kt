package com.dualspace.app.core.constant

object Constants {
    const val DATABASE_NAME = "dualspace_database"
    const val PREF_NAME = "dualspace_preferences"
    
    const val PREF_KEY_ONBOARDING_COMPLETE = "onboarding_complete"
    const val PREF_KEY_PERMISSIONS_GRANTED = "permissions_granted"
    const val PREF_KEY_BATTERY_OEM_WARNING_SHOWN = "battery_oem_warning_shown"
    const val PREF_KEY_PREMIUM = "premium"
    const val PREF_KEY_LOCK_ENABLED = "lock_enabled"
    const val PREF_KEY_PIN_HASH = "pin_hash"

    const val SPLASH_DELAY_MS = 1500L
    const val INTRO_PAGE_COUNT = 2
    
    const val FREE_INSTANCE_LIMIT = 1
    const val PRO_UNLIMITED = -1
    
    const val INSTANCE_NAME_MAX_LENGTH = 30
    const val INSTANCE_NAME_MIN_LENGTH = 1
    
    const val SUPPORTED_APPS_CACHE_DURATION_MS = 86400000L // 24 hours

    /** Minimum free space (bytes) in app files dir before allowing new instance creation. */
    const val MIN_FREE_SPACE_FOR_INSTANCE_BYTES = 5L * 1024 * 1024 // 5 MB
}
