package com.example.flowerworld.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.first

/**
 * Sets the daily alarm again when it is lost (reboot) or would fire at the wrong hour: an alarm is a moment, not a time
 * of the day, so it has to move when the user changes the clock or the time zone.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in Actions) return
        launchAsync(context) { container ->
            container.reminderScheduler.sync(container.plantRepository.plants.first())
        }
    }

    private companion object {
        val Actions = setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)
    }
}
