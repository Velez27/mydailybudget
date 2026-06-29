package com.mydailybudget.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.mydailybudget.MainActivity
import com.mydailybudget.R
import com.mydailybudget.data.local.PreferencesManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("ReminderReceiver", "onReceive: action=${intent.action}")
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            rescheduleAlarm(context)
        } else {
            showNotification(context)
            rescheduleNextDay(context)
        }
    }

    private fun rescheduleAlarm(context: Context) {
        val prefs = PreferencesManager(context)
        val enabled = runBlocking { prefs.reminderEnabled.first() }
        if (enabled) {
            val hour = runBlocking { prefs.reminderHour.first() }
            val minute = runBlocking { prefs.reminderMinute.first() }
            ReminderManager(context).schedule(hour, minute)
            Log.d("ReminderReceiver", "Alarm rescheduled after boot: $hour:$minute")
        }
    }

    private fun rescheduleNextDay(context: Context) {
        val prefs = PreferencesManager(context)
        val enabled = runBlocking { prefs.reminderEnabled.first() }
        if (enabled) {
            val hour = runBlocking { prefs.reminderHour.first() }
            val minute = runBlocking { prefs.reminderMinute.first() }
            ReminderManager(context).schedule(hour, minute)
            Log.d("ReminderReceiver", "Next day alarm scheduled: $hour:$minute")
        }
    }

    private fun showNotification(context: Context) {
        val prefs = PreferencesManager(context)
        val language = runBlocking { prefs.language.first() }
        val localizedContext = createLocalizedContext(context, language)

        createChannel(localizedContext)

        val customMessage = runBlocking { prefs.reminderMessage.first() }
        val message = customMessage.ifEmpty { localizedContext.getString(R.string.reminder_default_message) }
        val title = localizedContext.getString(R.string.app_name)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            Log.d("ReminderReceiver", "Notification shown: $message")
        } catch (_: SecurityException) {
            Log.w("ReminderReceiver", "POST_NOTIFICATIONS permission not granted")
        }
    }

    private fun createLocalizedContext(context: Context, language: String): Context {
        val locale = Locale.Builder().setLanguage(language).build()
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    private fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "expense_reminders"
        private const val NOTIFICATION_ID = 1
    }
}
