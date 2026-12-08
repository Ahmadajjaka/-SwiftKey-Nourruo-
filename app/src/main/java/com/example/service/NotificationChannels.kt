package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val CHANNEL_ADHAN = "noor_adhan_channel"
    const val CHANNEL_PRE_PRAYER = "noor_pre_prayer_channel"
    const val CHANNEL_REMINDERS = "noor_reminders_channel"
    const val CHANNEL_MEDIA = "noor_media_channel"

    fun createAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val adhan = NotificationChannel(
            CHANNEL_ADHAN,
            "تنبيهات الأذان",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات الأذان وشاشة الأذان الكاملة عند دخول وقت الصلاة"
            setSound(null, null)
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val prePrayer = NotificationChannel(
            CHANNEL_PRE_PRAYER,
            "التذكير قبل الصلاة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيهات قبل دخول وقت الصلاة بـ 5 أو 10 دقائق"
            enableVibration(true)
        }

        val reminders = NotificationChannel(
            CHANNEL_REMINDERS,
            "الأذكار والمناسبات الإسلامية",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تذكيرات الأذكار اليومية والصلاة على النبي ﷺ وسورة الكهف والملك والمناسبات"
        }

        val media = NotificationChannel(
            CHANNEL_MEDIA,
            "مشغل القرآن الكريم",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "التحكم بتلاوة القرآن الكريم في الخلفية"
        }

        nm.createNotificationChannels(listOf(adhan, prePrayer, reminders, media))
    }
}
