package com.example.service

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.domain.calendar.HijriCalendarEngine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        NotificationChannels.createAll(applicationContext)
        val db = AppDatabase.getInstance(applicationContext)
        val prefsRepo = UserPreferencesRepository(applicationContext)
        val prefs = prefsRepo.getOnce()

        // Ensure alarms remain scheduled
        AlarmScheduler(applicationContext, db, prefsRepo).scheduleAll()

        if (prefs.occasionsReminderEnabled) {
            val occasions = HijriCalendarEngine.getUpcomingOccasions(
                nowMillis = System.currentTimeMillis(),
                offsetDays = prefs.hijriDayOffset
            )
            val guard = applicationContext.getSharedPreferences("noor_occasions_guard", Context.MODE_PRIVATE)
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())

            occasions.filter {
                it.isToday || it.daysUntil == prefs.occasionAdvanceDays
            }.forEach { occasion ->
                val guardKey = "${today}_${occasion.id}"
                if (!guard.getBoolean(guardKey, false)) {
                    guard.edit().putBoolean(guardKey, true).apply()
                    val title = if (occasion.isToday) {
                        "اليوم: ${occasion.titleAr}"
                    } else {
                        "اقتربت مناسبة: ${occasion.titleAr}"
                    }
                    val body = if (occasion.isToday) {
                        "${occasion.hijriLabel} — ${occasion.descriptionAr}"
                    } else {
                        "متبقي ${occasion.daysUntil} أيام (${occasion.hijriLabel}) — ${occasion.descriptionAr}"
                    }
                    postOccasionNotification(occasion.id.hashCode(), title, body)
                }
            }
        }
        return Result.success()
    }

    private fun postOccasionNotification(id: Int, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AlarmReceiver.EXTRA_NAVIGATE_ROUTE, "occasions")
        }
        val pending = PendingIntent.getActivity(
            applicationContext,
            6000 + id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(applicationContext, NotificationChannels.CHANNEL_REMINDERS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(applicationContext).notify(6000 + id, notification)
    }

    companion object {
        private const val WORK_NAME = "noor_periodic_reminders"

        fun enqueuePeriodic(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(12, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
