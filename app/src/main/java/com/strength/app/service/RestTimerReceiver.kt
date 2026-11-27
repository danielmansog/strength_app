package com.strength.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class RestTimerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            RestTimerService.ACTION_ADD_15 -> RestTimerManager.addSeconds(context, 15)
            RestTimerService.ACTION_SUBTRACT_15 -> RestTimerManager.subtractSeconds(context, 15)
            RestTimerService.ACTION_SKIP -> RestTimerManager.skip(context)
        }
    }
}
