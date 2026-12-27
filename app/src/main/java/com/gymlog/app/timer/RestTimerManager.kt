package com.gymlog.app.timer

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RestTimerState(
    val isRunning: Boolean = false,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val exerciseName: String = ""
)

object RestTimerManager {
    private val _state = MutableStateFlow(RestTimerState())
    val state: StateFlow<RestTimerState> = _state.asStateFlow()

    fun updateState(newState: RestTimerState) {
        _state.value = newState
    }

    fun start(context: Context, seconds: Int, exerciseName: String = "") {
        val safeSeconds = seconds.coerceIn(5, 600)
        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_START
            putExtra(RestTimerService.EXTRA_SECONDS, safeSeconds)
            putExtra(RestTimerService.EXTRA_EXERCISE_NAME, exerciseName)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun adjust(context: Context, deltaSeconds: Int) {
        if (!_state.value.isRunning) return
        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_ADJUST
            putExtra(RestTimerService.EXTRA_DELTA_SECONDS, deltaSeconds)
        }
        context.startService(intent)
    }

    fun stop(context: Context) {
        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_STOP
        }
        context.startService(intent)
    }
}
