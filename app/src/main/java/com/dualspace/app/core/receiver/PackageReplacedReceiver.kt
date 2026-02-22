package com.dualspace.app.core.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.dualspace.app.core.util.Logger
import com.dualspace.app.core.util.PackageReplacedEntryPoint
import com.dualspace.app.data.model.RuntimeState
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * When a package we have instances for is updated, mark those instances as CORRUPTED.
 */
class PackageReplacedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_PACKAGE_REPLACED) return
        val packageName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getStringExtra(Intent.EXTRA_PACKAGE_NAME)
        } else {
            @Suppress("DEPRECATION")
            intent.data?.schemeSpecificPart
        } ?: return
        val pendingResult = goAsync()
        try {
            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                PackageReplacedEntryPoint::class.java
            )
            val repository = entryPoint.instanceRepository()
            runBlocking {
                withContext(Dispatchers.IO) {
                    val instances = repository.getInstancesByPackage(packageName).first()
                    instances.forEach { instance ->
                        repository.updateRuntimeState(instance.id, RuntimeState.CORRUPTED)
                        Logger.d("PackageReplacedReceiver: Marked instance ${instance.id} as CORRUPTED (package $packageName updated)")
                    }
                }
            }
        } catch (e: Exception) {
            Logger.e(e, "PackageReplacedReceiver: Error handling package replaced for $packageName")
        } finally {
            pendingResult.finish()
        }
    }
}
