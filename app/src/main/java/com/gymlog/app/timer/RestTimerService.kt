package com.gymlog.app.timer

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.gymlog.app.GymLogApp
import com.gymlog.app.MainActivity
import com.gymlog.app.R
import com.gymlog.app.util.formatDuration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class RestTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var countdownJob: Job? = null
    private var totalSeconds: Int = 0
    private var remainingSeconds: Int = 0
    private var exerciseName: String = ""

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                totalSeconds = intent.getIntExtra(EXTRA_SECONDS, 90).coerceIn(5, 600)
                remainingSeconds = totalSeconds
                exerciseName = intent.getStringExtra(EXTRA_EXERCISE_NAME).orEmpty()
                startForegroundSafe(buildCountdownNotification(remainingSeconds))
                startCountdown()
            }
            ACTION_ADJUST -> {
                val delta = intent.getIntExtra(EXTRA_DELTA_SECONDS, 0)
                remainingSeconds = (remainingSeconds + delta).coerceAtLeast(1)
                if (remainingSeconds > totalSeconds) {
                    totalSeconds = remainingSeconds
                }
                publishState(running = true)
                updateNotification()
            }
            ACTION_STOP -> {
                cancelTimerAndStop()
            }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundSafe(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceCompat.startForeground(
                this,
                NOTIF_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        publishState(running = true)
        countdownJob = scope.launch {
            while (remainingSeconds > 0) {
                delay(1000L)
                remainingSeconds--
                publishState(running = remainingSeconds > 0)
                if (remainingSeconds > 0) {
                    updateNotification()
                }
            }
            notifyRestComplete()
            cancelTimerAndStop()
        }
    }

    private fun publishState(running: Boolean) {
        RestTimerManager.updateState(
            RestTimerState(
                isRunning = running,
                remainingSeconds = remainingSeconds,
                totalSeconds = totalSeconds,
                exerciseName = exerciseName
            )
        )
    }

    private fun updateNotification() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildCountdownNotification(remainingSeconds))
    }

    private fun buildCountdownNotification(seconds: Int): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val add15Intent = PendingIntent.getService(
            this,
            1,
            Intent(this, RestTimerService::class.java).apply {
                action = ACTION_ADJUST
                putExtra(EXTRA_DELTA_SECONDS, 15)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val skipIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, RestTimerService::class.java).apply {
                action = ACTION_STOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = if (exerciseName.isNotBlank()) "Next set: $exerciseName" else "Time to recover"
        return NotificationCompat.Builder(this, GymLogApp.CHANNEL_REST_TIMER)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Rest: ${formatDuration(seconds.toLong())}")
            .setContentText(subtitle)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setSilent(true)
            .setProgress(totalSeconds.coerceAtLeast(1), seconds.coerceAtLeast(0), false)
            .setContentIntent(contentPending)
            .addAction(0, "+15s", add15Intent)
            .addAction(0, "Skip", skipIntent)
            .build()
    }

    private fun notifyRestComplete() {
        // Vibrate pattern for gym pocket feel
        try {
            val pattern = longArrayOf(0, 220, 120, 220, 120, 320)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                v.vibrate(VibrationEffect.createWaveform(pattern, -1))
            }
        } catch (_: Exception) {
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            3,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val doneNotification = NotificationCompat.Builder(this, GymLogApp.CHANNEL_REST_DONE)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Rest Complete!")
            .setContentText(
                if (exerciseName.isNotBlank()) "Start your next set of $exerciseName."
                else "Ready for your next set."
            )
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentPending)
            .build()
        nm.notify(NOTIF_DONE_ID, doneNotification)
    }

    private fun cancelTimerAndStop() {
        countdownJob?.cancel()
        countdownJob = null
        RestTimerManager.updateState(RestTimerState(isRunning = false, remainingSeconds = 0, totalSeconds = 0))
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.gymlog.app.timer.START"
        const val ACTION_ADJUST = "com.gymlog.app.timer.ADJUST"
        const val ACTION_STOP = "com.gymlog.app.timer.STOP"
        const val EXTRA_SECONDS = "extra_seconds"
        const val EXTRA_DELTA_SECONDS = "extra_delta_seconds"
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"

        private const val NOTIF_ID = 1001
        private const val NOTIF_DONE_ID = 1002
    }
}
