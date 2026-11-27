package com.strength.app.service

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object RestTimerManager {

    private val _timerState = MutableStateFlow(RestTimerState())
    val timerState: StateFlow<RestTimerState> = _timerState.asStateFlow()

    private var targetElapsedRealtime: Long = 0L

    fun startTimer(
        context: Context,
        totalSeconds: Int,
        exerciseName: String,
        alertEnabled: Boolean = true
    ) {
        if (totalSeconds <= 0) return
        targetElapsedRealtime = SystemClock.elapsedRealtime() + (totalSeconds * 1000L)
        _timerState.value = RestTimerState(
            isRunning = true,
            remainingSeconds = totalSeconds,
            totalSeconds = totalSeconds,
            exerciseName = exerciseName
        )

        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_START
            putExtra(RestTimerService.EXTRA_DURATION, totalSeconds)
            putExtra(RestTimerService.EXTRA_EXERCISE_NAME, exerciseName)
            putExtra(RestTimerService.EXTRA_ALERT_ENABLED, alertEnabled)
        }
        ContextCompat.startForegroundService(context, intent)
    }

    fun addSeconds(context: Context, seconds: Int = 15) {
        if (!_timerState.value.isRunning) return
        targetElapsedRealtime += (seconds * 1000L)
        val remaining = calculateRemainingSeconds()
        val newTotal = maxOf(_timerState.value.totalSeconds + seconds, remaining)
        _timerState.value = _timerState.value.copy(
            remainingSeconds = remaining,
            totalSeconds = newTotal
        )

        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_ADD_15
        }
        context.startService(intent)
    }

    fun subtractSeconds(context: Context, seconds: Int = 15) {
        if (!_timerState.value.isRunning) return
        targetElapsedRealtime -= (seconds * 1000L)
        val remaining = calculateRemainingSeconds()
        if (remaining <= 0) {
            skip(context)
        } else {
            _timerState.value = _timerState.value.copy(remainingSeconds = remaining)
            val intent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_SUBTRACT_15
            }
            context.startService(intent)
        }
    }

    fun skip(context: Context) {
        _timerState.value = RestTimerState()
        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_SKIP
        }
        context.startService(intent)
    }

    fun stop(context: Context) {
        _timerState.value = RestTimerState()
        val intent = Intent(context, RestTimerService::class.java).apply {
            action = RestTimerService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun calculateRemainingSeconds(): Int {
        val diff = targetElapsedRealtime - SystemClock.elapsedRealtime()
        return if (diff > 0) ((diff + 999L) / 1000L).toInt() else 0
    }

    fun updateTick(remaining: Int) {
        if (_timerState.value.isRunning) {
            _timerState.value = _timerState.value.copy(remainingSeconds = remaining)
        }
    }

    fun notifyFinished() {
        _timerState.value = RestTimerState()
    }
}
