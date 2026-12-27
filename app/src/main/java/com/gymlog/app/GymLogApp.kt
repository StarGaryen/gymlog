package com.gymlog.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import com.gymlog.app.data.local.GymLogDatabase
import com.gymlog.app.data.repository.BackupManager
import com.gymlog.app.data.repository.GymLogRepository
import com.gymlog.app.data.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class GymLogApp : Application() {

    lateinit var database: GymLogDatabase
        private set
    lateinit var repository: GymLogRepository
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var backupManager: BackupManager
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        database = GymLogDatabase.getInstance(this)
        repository = GymLogRepository(database.dao())
        settingsRepository = SettingsRepository(this)
        backupManager = BackupManager(this, database.dao())

        // Safety seed check in case process restarted right after DB creation
        appScope.launch {
            GymLogDatabase.seedIfEmpty(database.dao())
        }
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val timerChannel = NotificationChannel(
            CHANNEL_REST_TIMER,
            getString(R.string.rest_timer_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.rest_timer_channel_desc)
            setShowBadge(false)
        }

        val alertSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val doneChannel = NotificationChannel(
            CHANNEL_REST_DONE,
            getString(R.string.rest_done_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = getString(R.string.rest_done_channel_desc)
            enableVibration(true)
            setSound(alertSound, audioAttrs)
        }

        nm.createNotificationChannel(timerChannel)
        nm.createNotificationChannel(doneChannel)
    }

    companion object {
        const val CHANNEL_REST_TIMER = "rest_timer_ongoing"
        const val CHANNEL_REST_DONE = "rest_timer_done"
    }
}
