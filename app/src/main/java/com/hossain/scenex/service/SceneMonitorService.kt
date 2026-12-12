package com.hossain.scenex.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.hossain.scenex.root.ScenePrefs
import com.hossain.scenex.root.SystemProbe
import kotlinx.coroutines.*

class SceneMonitorService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val prefs = ScenePrefs(applicationContext)
        if (intent?.action == ACTION_STOP) {
            prefs.setNotifEnabled(false)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        prefs.setNotifEnabled(true)
        val channelId = "scenex_live_bar"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                channelId,
                "SceneX Live Status Bar",
                NotificationManager.IMPORTANCE_LOW
            )
            ch.setShowBadge(false)
            nm.createNotificationChannel(ch)
        }

        val initialMode = intent?.getStringExtra(EXTRA_MODE) ?: prefs.getGlobalMode()
        startForeground(NOTIF_ID, buildNotification(channelId, "Syncing live telemetry...", initialMode))

        job?.cancel()
        job = scope.launch {
            while (isActive) {
                val fgPkg = SystemProbe.getForegroundPackage(applicationContext)
                val targetMode = prefs.getAppMode(fgPkg) ?: prefs.getGlobalMode()
                if (SystemProbe.checkRoot()) {
                    SystemProbe.applyGovernor(targetMode, force = false)
                }
                val snap = SystemProbe.readSnapshot(applicationContext, targetMode, fgPkg)
                val shortApp = fgPkg.substringAfterLast('.')
                val body = "[$shortApp] ${snap.maxTempC}°C | ${snap.batteryPct} | FPS ${snap.fpsText} | ${snap.littleMhz}MHz"
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIF_ID, buildNotification(channelId, body, targetMode))
                delay(450L)
            }
        }
        return START_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val prefs = ScenePrefs(applicationContext)
        if (prefs.isNotifEnabled()) {
            start(applicationContext, prefs.getGlobalMode())
        }
        super.onTaskRemoved(rootIntent)
    }

    private fun buildNotification(channelId: String, content: String, mode: String): Notification {
        return NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setContentTitle("SceneX • $mode")
            .setContentText(content)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        job?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val NOTIF_ID = 7071
        const val ACTION_STOP = "com.hossain.scenex.STOP_BAR"
        const val EXTRA_MODE = "extra_mode"

        fun start(context: Context, mode: String) {
            val i = Intent(context, SceneMonitorService::class.java).putExtra(EXTRA_MODE, mode)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(i)
            else context.startService(i)
        }

        fun stop(context: Context) {
            val i = Intent(context, SceneMonitorService::class.java).setAction(ACTION_STOP)
            context.startService(i)
        }
    }
}
