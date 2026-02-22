package com.dualspace.app.presentation.ui.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import com.dualspace.app.R
import com.dualspace.app.core.constant.Constants
import com.dualspace.app.core.runtime.InstanceLifecycleManager
import com.dualspace.app.data.local.preferences.PreferencesManager
import com.dualspace.app.presentation.ui.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Splash screen. Routes to Intro (first run) or Home. No Device Admin step.
 */
@AndroidEntryPoint
class SplashActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var instanceLifecycleManager: InstanceLifecycleManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instanceLifecycleManager.onProcessStart()
        setContentView(R.layout.fragment_splash)
        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, Constants.SPLASH_DELAY_MS)
    }

    private val lockLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            startActivity(Intent(this, HomeActivity::class.java))
        }
        finish()
    }

    private fun navigateNext() {
        when {
            preferencesManager.isLockEnabled() && preferencesManager.getPinHash().isNullOrBlank() -> {
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
            preferencesManager.isLockEnabled() -> {
                lockLauncher.launch(Intent(this, com.dualspace.app.presentation.ui.lock.LockActivity::class.java))
            }
            !preferencesManager.isOnboardingComplete() -> {
                startActivity(Intent(this, com.dualspace.app.presentation.ui.intro.IntroActivity::class.java))
                finish()
            }
            else -> {
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            }
        }
    }
}
