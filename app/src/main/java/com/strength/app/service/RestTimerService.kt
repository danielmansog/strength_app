package com.strength.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.strength.app.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RestTimerService : Service() {

    companion object {
        const val ACTION_START = "com.strength.app.service.ACTION_START"
        const val ACTION_ADD_15 = "com.strength.app.service.ACTION_ADD_15"
        const val ACTION_SUBTRACT_15 = "com.strength.app.service.ACTION_SUBTRACT_15"
        const val ACTION_SKIP = "com.strength.app.service.ACTION_SKIP"
        const val ACTION_STOP = "com.strength.app.service.ACTION_STOP"

        const val EXTRA_DURATION = "extra_duration"
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"
        const val EXTRA_ALERT_ENABLED = "extra_alert_enabled"

        const val CHANNEL_RUNNING_ID = "channel_rest_timer_running"
        const val CHANNEL_FINISHED_ID = "channel_rest_timer_finished"
        const val NOTIFICATION_RUNNING_ID = 1001
        const val NOTIFICATION_FINISHED_ID = 1002
    }

    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var tickerJob: Job? = null
    private var targetEndTime: Long = 0L
    private var exerciseName: String = ""
    private var alertEnabled: Boolean = true

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val duration = intent.getIntExtra(EXTRA_DURATION, 120)
                exerciseName = intent.getStringExtra(EXTRA_EXERCISE_NAME) ?: "Descanso"
                alertEnabled = intent.getBooleanExtra(EXTRA_ALERT_ENABLED, true)
                targetEndTime = SystemClock.elapsedRealtime() + (duration * 1000L)
                startForegroundWithNotification(duration)
                startTicker()
            }
            ACTION_ADD_15 -> {
                targetEndTime += 15_000L
                updateNotification()
            }
            ACTION_SUBTRACT_15 -> {
                targetEndTime -= 15_000L
                if (targetEndTime <= SystemClock.elapsedRealtime()) {
                    onTimerFinished()
                } else {
                    updateNotification()
                }
            }
            ACTION_SKIP, ACTION_STOP -> {
                stopTicker()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = serviceScope.launch {
            while (isActive) {
                val remainingMillis = targetEndTime - SystemClock.elapsedRealtime()
                if (remainingMillis <= 0) {
                    onTimerFinished()
                    break
                }
                val remainingSec = ((remainingMillis + 999L) / 1000L).toInt()
                RestTimerManager.updateTick(remainingSec)
                updateNotification()
                delay(1000L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun onTimerFinished() {
        stopTicker()
        RestTimerManager.notifyFinished()
        // Respeta el ajuste "Alerta al finalizar descanso".
        if (alertEnabled) triggerAlert()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun triggerAlert() {
        // Vibrate
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            vibrator?.let {
                val pattern = longArrayOf(0, 400, 200, 400)
                it.vibrate(VibrationEffect.createWaveform(pattern, -1))
            }
        } catch (_: Exception) {}

        // Sound & Finished Notification
        try {
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            val openAppIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingOpen = PendingIntent.getActivity(
                this,
                0,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(this, CHANNEL_FINISHED_ID)
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setContentTitle("¡Descanso terminado!")
                .setContentText("Es hora de la siguiente serie: $exerciseName")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setSound(soundUri)
                .setAutoCancel(true)
                .setContentIntent(pendingOpen)
                .build()

            notificationManager.notify(NOTIFICATION_FINISHED_ID, notification)
        } catch (_: Exception) {}
    }

    private fun startForegroundWithNotification(initialSeconds: Int) {
        val notification = buildRunningNotification(initialSeconds)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_RUNNING_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_RUNNING_ID, notification)
        }
    }

    private fun updateNotification() {
        val remainingMillis = targetEndTime - SystemClock.elapsedRealtime()
        val remainingSec = if (remainingMillis > 0) ((remainingMillis + 999L) / 1000L).toInt() else 0
        val notification = buildRunningNotification(remainingSec)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_RUNNING_ID, notification)
    }

    private fun buildRunningNotification(remainingSeconds: Int): Notification {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        val timeFormatted = String.format("%02d:%02d", minutes, seconds)

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action -15s
        val subIntent = Intent(this, RestTimerReceiver::class.java).apply {
            action = ACTION_SUBTRACT_15
        }
        val pendingSub = PendingIntent.getBroadcast(
            this,
            1,
            subIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action +15s
        val addIntent = Intent(this, RestTimerReceiver::class.java).apply {
            action = ACTION_ADD_15
        }
        val pendingAdd = PendingIntent.getBroadcast(
            this,
            2,
            addIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Action Skip
        val skipIntent = Intent(this, RestTimerReceiver::class.java).apply {
            action = ACTION_SKIP
        }
        val pendingSkip = PendingIntent.getBroadcast(
            this,
            3,
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_RUNNING_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Descanso: $timeFormatted")
            .setContentText(exerciseName)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pendingOpen)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "-15s", pendingSub)
            .addAction(android.R.drawable.ic_media_next, "+15s", pendingAdd)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Saltar", pendingSkip)
            .build()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val runningChannel = NotificationChannel(
            CHANNEL_RUNNING_ID,
            "Temporizador de descanso en curso",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Muestra la cuenta regresiva del descanso sin sonido persistente"
            setShowBadge(false)
        }

        val finishedChannel = NotificationChannel(
            CHANNEL_FINISHED_ID,
            "Fin de descanso",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisa cuando el tiempo de descanso ha finalizado"
            enableVibration(true)
            setShowBadge(true)
        }

        manager.createNotificationChannel(runningChannel)
        manager.createNotificationChannel(finishedChannel)
    }

    override fun onDestroy() {
        stopTicker()
        super.onDestroy()
    }
}
