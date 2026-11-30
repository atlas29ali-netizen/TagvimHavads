package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.HavadethApplication
import com.example.MainActivity
import com.example.R
import com.example.domain.usecase.BirthdayCalculator
import com.example.utils.PersianCalendarEngine
import com.example.utils.PersianNumberUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!granted) return@launch
                }

                val app = context.applicationContext as? HavadethApplication ?: return@launch
                val repo = app.repository
                val settings = repo.settings.first()
                val today = PersianCalendarEngine.todayPersian()

                ReminderScheduler.ensureNotificationChannel(context)
                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                val contentIntent = PendingIntent.getActivity(
                    context,
                    0,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notifier = NotificationManagerCompat.from(context)

                if (settings.birthdayReminderEnabled) {
                    val profile = repo.getBirthdayProfileSnapshot()
                    if (profile != null) {
                        val calc = BirthdayCalculator.calculate(
                            birthDate = com.example.domain.model.PersianDate(
                                profile.birthYear,
                                profile.birthMonth,
                                profile.birthDay
                            ),
                            today = today
                        )
                        val message = when {
                            calc.isBirthdayToday ->
                                "تولدت مبارک ${profile.name}! امروز ${PersianNumberUtils.formatNumber(calc.ageYears, settings.usePersianDigits)} ساله شدید."
                            calc.daysUntilNextBirthday in listOf(1, 3, 7) ->
                                "${PersianNumberUtils.formatNumber(calc.daysUntilNextBirthday, settings.usePersianDigits)} روز تا تولد ${profile.name} باقی مانده است."
                            else -> null
                        }
                        if (message != null) {
                            val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                                .setSmallIcon(R.mipmap.ic_launcher)
                                .setContentTitle(context.getString(R.string.app_name))
                                .setContentText(message)
                                .setStyle(NotificationCompat.BigTextStyle().bigText(message))
                                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                                .setContentIntent(contentIntent)
                                .setAutoCancel(true)
                                .build()
                            notifier.notify(5001, notification)
                        }
                    }
                }

                if (settings.notesReminderEnabled) {
                    val todaysNotes = repo.getNotesSnapshot().filter {
                        it.persianYear == today.year &&
                            it.persianMonth == today.month &&
                            it.persianDay == today.day &&
                            it.reminderEnabled
                    }
                    if (todaysNotes.isNotEmpty()) {
                        val titles = todaysNotes.joinToString("، ") { it.title }
                        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                            .setSmallIcon(R.mipmap.ic_launcher)
                            .setContentTitle("یادآور یادداشت‌های امروز")
                            .setContentText(titles)
                            .setStyle(NotificationCompat.BigTextStyle().bigText(titles))
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                            .setContentIntent(contentIntent)
                            .setAutoCancel(true)
                            .build()
                        notifier.notify(5002, notification)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
