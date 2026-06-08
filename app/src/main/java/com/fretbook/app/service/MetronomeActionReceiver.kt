package com.fretbook.app.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class MetronomeActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == MetronomeService.ACTION_STOP) {
            MetronomeService.stop(context)
        }
    }
}