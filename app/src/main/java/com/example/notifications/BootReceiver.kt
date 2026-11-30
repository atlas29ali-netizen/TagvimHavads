package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.HavadethApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? HavadethApplication ?: return@launch
                val settings = app.repository.settings.first()
                val anyEnabled = settings.birthdayReminderEnabled || settings.notesReminderEnabled
                ReminderScheduler.scheduleDailyReminderCheck(
                    context = context,
                    enabled = anyEnabled,
                    hour = settings.reminderHour,
                    minute = settings.reminderMinute
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
