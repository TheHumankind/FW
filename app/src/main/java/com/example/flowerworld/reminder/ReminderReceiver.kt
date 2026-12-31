package com.example.flowerworld.reminder

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.flowerworld.MainActivity
import com.example.flowerworld.R
import com.example.flowerworld.ui.withLanguage
import kotlinx.coroutines.flow.first

/**
 * Fires once a day: shows how many plants are to be watered today, how many are overdue and how many are sick,
 * then makes the automatic backup if the user turned it on.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // alarms of the old per-plant reminders carry another action and are ignored
        if (intent.action != ActionDaily) return
        launchAsync(context) { container ->
            // the next day's summary is planned first, so a failure below cannot break the chain
            container.reminderScheduler.scheduleNextDaily()
            val plants = container.plantRepository.plants.first()
            val summary = DailySummary.of(plants, container.reminderScheduler.nowMillis())
            if (summary.isEmpty) {
                NotificationManagerCompat.from(context).cancel(SummaryNotificationId)
            } else {
                showNotification(context.withLanguage(container.settingsRepository.language.value), summary)
            }
            // last, so a long backup does not hold up the notification
            container.backupRepository.backUpAutomatically()
        }
    }

    /** [context] gives the strings, so it must be in the language chosen in the settings, not the device one. */
    private fun showNotification(context: Context, summary: DailySummary) {
        // false when the user denied the notification permission (Android 13+) or turned the app's notifications off
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return
        createChannel(context)

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val lines = buildList {
            if (summary.dueToday > 0) add(context.getString(R.string.reminder_due_today, summary.dueToday))
            if (summary.overdue > 0) add(context.getString(R.string.reminder_overdue, summary.overdue))
            if (summary.sick > 0) add(context.getString(R.string.reminder_sick, summary.sick))
        }
        val title = if (summary.needsWatering) R.string.reminder_title else R.string.care_reminder_title
        val notification: Notification = NotificationCompat.Builder(context, ChannelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(title))
            .setContentText(lines.joinToString(", "))
            .setStyle(NotificationCompat.BigTextStyle().bigText(lines.joinToString("\n")))
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(SummaryNotificationId, notification)
    }

    companion object {
        const val ActionDaily = "com.example.flowerworld.action.DAILY_SUMMARY"
        const val ChannelId = "watering"
        const val SummaryNotificationId = 1

        /** Creates the notification channel or renames it to the language of [context]; safe to call many times. */
        fun createChannel(context: Context) {
            val channel = NotificationChannel(
                ChannelId,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.notification_channel_description) }
            NotificationManagerCompat.from(context).createNotificationChannel(channel)
        }
    }
}
