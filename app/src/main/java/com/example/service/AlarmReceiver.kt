package com.example.service

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        NotificationChannels.createAll(context)
        val action = intent.action ?: return

        when (action) {
            ACTION_ADHAN -> {
                val prayerKey = intent.getStringExtra(EXTRA_PRAYER_KEY) ?: "FAJR"
                val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
                val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "دمشق"
                val muadhinId = intent.getStringExtra(EXTRA_MUADHIN_ID) ?: "makkah"

                // Prevent duplicate Adhan firing for the same prayer on the same day
                val prefs = context.getSharedPreferences("noor_alarm_guard", Context.MODE_PRIVATE)
                val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).format(Date())
                val guardKey = "${todayStr}_$prayerKey"
                if (prefs.getString("last_adhan_key", null) == guardKey) {
                    return
                }
                prefs.edit().putString("last_adhan_key", guardKey).apply()

                val serviceIntent = Intent(context, AdhanService::class.java).apply {
                    this.action = AdhanService.ACTION_START_ADHAN
                    putExtra(EXTRA_PRAYER_KEY, prayerKey)
                    putExtra(EXTRA_PRAYER_NAME, prayerName)
                    putExtra(EXTRA_CITY_NAME, cityName)
                    putExtra(EXTRA_MUADHIN_ID, muadhinId)
                }
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val wakeLock = runCatching {
                    pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "noor:AdhanDispatch")?.apply {
                        acquire(10_000L)
                    }
                }.getOrNull()
                try {
                    ContextCompat.startForegroundService(context, serviceIntent)
                } finally {
                    runCatching { if (wakeLock?.isHeld == true) wakeLock.release() }
                }

                val pendingResult = runCatching { goAsync() }.getOrNull()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        runCatching {
                            val db = AppDatabase.getInstance(context)
                            val prefRepo = UserPreferencesRepository(context)
                            AlarmScheduler(context, db, prefRepo).scheduleAll()
                        }
                    } finally {
                        pendingResult?.finish()
                    }
                }
            }

            ACTION_PRE_PRAYER -> {
                val prayerName = intent.getStringExtra(EXTRA_PRAYER_NAME) ?: "الصلاة"
                val minutesLeft = intent.getIntExtra(EXTRA_MINUTES_LEFT, 10)
                showSimpleNotification(
                    context = context,
                    channelId = NotificationChannels.CHANNEL_PRE_PRAYER,
                    notificationId = 3100 + prayerName.hashCode(),
                    title = "اقترب وقت صلاة $prayerName",
                    body = "متبقي $minutesLeft دقائق على الأذان — تهيّأ للوضوء وذكر الله.",
                    route = "prayer_times"
                )
            }

            ACTION_DAILY_REMINDER -> {
                val route = intent.getStringExtra(EXTRA_REMINDER_ROUTE) ?: "home"
                val title = intent.getStringExtra(EXTRA_REMINDER_TITLE) ?: "نور ورحمة"
                val body = intent.getStringExtra(EXTRA_REMINDER_BODY) ?: ""

                if (route == "surah_18_friday") {
                    val dow = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
                    if (dow != Calendar.FRIDAY) return
                }

                val targetRoute = if (route == "surah_18_friday") "surah_18" else route
                showSimpleNotification(
                    context = context,
                    channelId = NotificationChannels.CHANNEL_REMINDERS,
                    notificationId = 4100 + route.hashCode(),
                    title = title,
                    body = body,
                    route = targetRoute
                )
            }
        }
    }

    private fun showSimpleNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        route: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_NAVIGATE_ROUTE, route)
        }
        val pending = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    companion object {
        const val ACTION_ADHAN = "com.example.ACTION_ADHAN"
        const val ACTION_PRE_PRAYER = "com.example.ACTION_PRE_PRAYER"
        const val ACTION_DAILY_REMINDER = "com.example.ACTION_DAILY_REMINDER"

        const val EXTRA_PRAYER_KEY = "extra_prayer_key"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_MUADHIN_ID = "extra_muadhin_id"
        const val EXTRA_MINUTES_LEFT = "extra_minutes_left"

        const val EXTRA_REMINDER_ROUTE = "extra_reminder_route"
        const val EXTRA_REMINDER_TITLE = "extra_reminder_title"
        const val EXTRA_REMINDER_BODY = "extra_reminder_body"
        const val EXTRA_NAVIGATE_ROUTE = "extra_navigate_route"
    }
}
