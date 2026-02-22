package com.dualspace.app.core.runtime

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.dualspace.app.R
import com.dualspace.app.data.model.RuntimeState
import com.dualspace.app.domain.repository.IInstanceRepository
import com.dualspace.app.presentation.ui.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

/**
 * Foreground service shown while a clone is active. Starts when launch succeeds; stops when user
 * taps Stop or the service is stopped. Notification shows instance name when available (e.g.
 * "Running: WhatsApp (Work)").
 */
@AndroidEntryPoint
class InstanceForegroundService : Service() {

    @Inject
    lateinit var instanceRepository: IInstanceRepository

    private var instanceId: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        instanceId = intent?.getStringExtra(EXTRA_INSTANCE_ID)
        val contentText = runBlocking {
            instanceId?.let { id ->
                instanceRepository.getInstanceById(id)?.instanceName
                    ?.takeIf { it.isNotBlank() }
            }?.let { name ->
                getString(R.string.fgs_notification_running_with_name, name)
            } ?: getString(R.string.fgs_notification_content)
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_myplaces)
            .setContentIntent(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, HomeActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        instanceId?.let { id ->
            runBlocking {
                try {
                    instanceRepository.updateRuntimeState(id, RuntimeState.STOPPED)
                } catch (e: Exception) {
                    // ignore
                }
            }
        }
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager)
                .createNotificationChannel(channel)
        }
    }

    companion object {
        const val EXTRA_INSTANCE_ID = "instance_id"
        private const val CHANNEL_ID = "dualspace_instance_channel"
        private const val NOTIFICATION_ID = 1001
    }
}
