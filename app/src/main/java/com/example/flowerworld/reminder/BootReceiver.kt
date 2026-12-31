package com.example.flowerworld.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.first

/** Alarms are lost on reboot: sets the daily one again. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        launchAsync(context) { container ->
            container.reminderScheduler.sync(container.plantRepository.plants.first())
        }
    }
}
