package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.AppDatabase
import com.example.data.local.PrayerConfigEntity
import com.example.data.local.UserPreferencesRepository
import com.example.domain.prayer.PrayerKey
import com.example.domain.prayer.PrayerTimeEngine
import com.example.domain.prayer.SyriaGovernorates
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class AlarmScheduler(
    private val context: Context,
    private val db: AppDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    suspend fun scheduleAll() = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getOnce()
        val configsList = db.noorDao().getPrayerConfigsOnce()
        val configs = configsList.associateBy { it.prayerKey }

        val (lat, lon, cityLabel, countryLabel) = if (prefs.useGpsLocation) {
            Quad(prefs.gpsLat, prefs.gpsLon, prefs.gpsCityLabel, "الموقع الحالي")
        } else {
            val gov = SyriaGovernorates.findById(prefs.selectedGovernorateId)
            Quad(gov.latitude, gov.longitude, gov.nameAr, gov.countryAr)
        }

        val now = System.currentTimeMillis()
        val todaySchedule = PrayerTimeEngine.computeSchedule(
            latitude = lat,
            longitude = lon,
            locationLabel = cityLabel,
            countryLabel = countryLabel,
            methodId = prefs.calculationMethodId,
            asrMadhhab = prefs.asrMadhhab,
            configs = configs,
            nowMillis = now
        )

        val fardKeys = listOf(
            PrayerKey.FAJR, PrayerKey.DHUHR, PrayerKey.ASR, PrayerKey.MAGHRIB, PrayerKey.ISHA
        )

        // Cancel previous prayer alarms first to avoid duplicates
        fardKeys.forEachIndexed { idx, key ->
            cancelAlarm(1000 + idx)
            cancelAlarm(1100 + idx)
            cancelAlarm(1200 + idx)
        }

        if (prefs.adhanEnabledGlobal) {
            todaySchedule.prayers.filter { it.prayerKey.isFard }.forEachIndexed { idx, entry ->
                val cfg = configs[entry.prayerKey.key] ?: PrayerConfigEntity(entry.prayerKey.key)
                var triggerMs = entry.timeMillis
                if (triggerMs <= now + 5_000L) {
                    // Schedule for tomorrow (+24h approximate or exact tomorrow Fajr)
                    triggerMs += 86_400_000L
                }

                if (cfg.adhanEnabled) {
                    val intent = Intent(context, AlarmReceiver::class.java).apply {
                        action = AlarmReceiver.ACTION_ADHAN
                        putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, entry.prayerKey.key)
                        putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, entry.prayerKey.titleAr)
                        putExtra(AlarmReceiver.EXTRA_CITY_NAME, cityLabel)
                        putExtra(AlarmReceiver.EXTRA_MUADHIN_ID, cfg.muadhinId.ifBlank { prefs.selectedMuadhinId })
                    }
                    scheduleExactOrInexact(1000 + idx, triggerMs, intent, isAlarmClock = true)
                }

                if (cfg.preReminder10Min) {
                    val pre10 = triggerMs - 10 * 60_000L
                    if (pre10 > now + 5_000L) {
                        val intent = Intent(context, AlarmReceiver::class.java).apply {
                            action = AlarmReceiver.ACTION_PRE_PRAYER
                            putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, entry.prayerKey.key)
                            putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, entry.prayerKey.titleAr)
                            putExtra(AlarmReceiver.EXTRA_MINUTES_LEFT, 10)
                        }
                        scheduleExactOrInexact(1100 + idx, pre10, intent, isAlarmClock = false)
                    }
                }

                if (cfg.preReminder5Min) {
                    val pre5 = triggerMs - 5 * 60_000L
                    if (pre5 > now + 5_000L) {
                        val intent = Intent(context, AlarmReceiver::class.java).apply {
                            action = AlarmReceiver.ACTION_PRE_PRAYER
                            putExtra(AlarmReceiver.EXTRA_PRAYER_KEY, entry.prayerKey.key)
                            putExtra(AlarmReceiver.EXTRA_PRAYER_NAME, entry.prayerKey.titleAr)
                            putExtra(AlarmReceiver.EXTRA_MINUTES_LEFT, 5)
                        }
                        scheduleExactOrInexact(1200 + idx, pre5, intent, isAlarmClock = false)
                    }
                }
            }
        }

        // Daily scheduled reminders
        scheduleDailySlot(2001, 6, 30, prefs.morningAzkarReminder, "morning_azkar", "أذكار الصباح", "ابدأ يومك بنور الذكر وحفظ الله.")
        scheduleDailySlot(2002, 17, 0, prefs.eveningAzkarReminder, "evening_azkar", "أذكار المساء", "حصّن مساءك بأذكار المساء الطيبة.")
        scheduleDailySlot(2003, 12, 30, prefs.kursiReminderEnabled, "kursi", "تذكير آية الكرسي", "اقرأ أعظم آية في كتاب الله: ﴿اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ﴾.")
        scheduleDailySlot(2004, 21, 30, prefs.mulkReminderEnabled, "surah_67", "سورة الملك قبل النوم", "سورة الملك المنجية؛ حافظ على قراءتها كل ليلة.")
        scheduleDailySlot(2005, 19, 30, prefs.deceasedReminderEnabled, "deceased", "دعاء للحجة نفّوس يوسف شيخو النبهان", "اذكرها بدعوة صادقة بالرحمة والمغفرة ونور القبر.")
        scheduleDailySlot(2006, 10, 0, prefs.kahfReminderEnabled, "surah_18_friday", "سورة الكهف يوم الجمعة", "نورٌ ما بين الجمعتين؛ افتح سورة الكهف الآن.")

        // 5x daily Salawat on Prophet Muhammad ﷺ
        val salawatTimes = listOf(9 to 0, 11 to 30, 14 to 30, 16 to 45, 20 to 15)
        salawatTimes.forEachIndexed { idx, (h, m) ->
            val salawatMsgs = listOf(
                "اللهم صلِّ وسلم على نبينا محمد ﷺ",
                "أكثروا من الصلاة على النبي ﷺ فإن صلاتكم معروضة عليه",
                "اللهم صلِّ على محمد وعلى آل محمد كما صليت على إبراهيم",
                "من صلى عليَّ صلاة صلى الله عليه بها عشراً — ﷺ",
                "طابت أوقاتكم بذكر الله والصلاة على رسول الله ﷺ"
            )
            scheduleDailySlot(
                requestCode = 2100 + idx,
                hour = h,
                minute = m,
                enabled = prefs.salawatReminderEnabled,
                targetRoute = "salawat",
                title = "الصلاة على النبي ﷺ",
                body = salawatMsgs[idx]
            )
        }
    }

    private fun scheduleDailySlot(
        requestCode: Int,
        hour: Int,
        minute: Int,
        enabled: Boolean,
        targetRoute: String,
        title: String,
        body: String
    ) {
        if (!enabled) {
            cancelAlarm(requestCode)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_DAILY_REMINDER
            putExtra(AlarmReceiver.EXTRA_REMINDER_ROUTE, targetRoute)
            putExtra(AlarmReceiver.EXTRA_REMINDER_TITLE, title)
            putExtra(AlarmReceiver.EXTRA_REMINDER_BODY, body)
        }
        scheduleExactOrInexact(requestCode, cal.timeInMillis, intent, isAlarmClock = false)
    }

    private fun scheduleExactOrInexact(
        requestCode: Int,
        triggerAtMillis: Long,
        intent: Intent,
        isAlarmClock: Boolean
    ) {
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            val scheduledExact = runCatching {
                if (isAlarmClock) {
                    val showIntent = PendingIntent.getActivity(
                        context,
                        requestCode + 5000,
                        Intent(context, com.example.MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                        pending
                    )
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pending
                    )
                }
            }.isSuccess
            if (!scheduledExact) {
                runCatching {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAtMillis,
                        pending
                    )
                }
            }
        } else {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pending
                )
            }
        }
    }

    private fun cancelAlarm(requestCode: Int) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            alarmManager.cancel(pending)
            pending.cancel()
        }
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
