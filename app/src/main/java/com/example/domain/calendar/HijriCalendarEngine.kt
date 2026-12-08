package com.example.domain.calendar

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HijriDateInfo(
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val monthNameAr: String,
    val formattedShort: String,
    val formattedFull: String
)

data class IslamicOccasion(
    val id: String,
    val titleAr: String,
    val descriptionAr: String,
    val hijriLabel: String,
    val daysUntil: Int,
    val isToday: Boolean,
    val gregorianDateFormatted: String
)

object HijriCalendarEngine {

    private val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val weekdaysAr = mapOf(
        Calendar.SATURDAY to "السبت",
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة"
    )

    fun getHijriDate(dateMillis: Long = System.currentTimeMillis(), offsetDays: Int = 0): HijriDateInfo {
        val cal = IslamicCalendar(ULocale("ar_SA@calendar=islamic-umalqura"))
        cal.timeInMillis = dateMillis + offsetDays * 86_400_000L
        val year = cal.get(IslamicCalendar.YEAR)
        val monthIdx = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        val monthName = hijriMonthsAr[monthIdx]
        return HijriDateInfo(
            year = year,
            month = monthIdx + 1,
            day = day,
            monthNameAr = monthName,
            formattedShort = "$day $monthName",
            formattedFull = "$day $monthName $year هـ"
        )
    }

    fun getGregorianFormatted(dateMillis: Long = System.currentTimeMillis()): Pair<String, String> {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val dateStr = SimpleDateFormat("yyyy / MM / dd", Locale.ENGLISH).format(Date(dateMillis))
        val dayName = weekdaysAr[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        return dateStr to dayName
    }

    fun getUpcomingOccasions(
        nowMillis: Long = System.currentTimeMillis(),
        offsetDays: Int = 0
    ): List<IslamicOccasion> {
        val gregFmt = SimpleDateFormat("yyyy/MM/dd", Locale.ENGLISH)
        val results = mutableListOf<IslamicOccasion>()
        val seenIds = mutableSetOf<String>()

        // Scan next 355 days to find upcoming Hijri occasions cleanly
        for (delta in 0..354) {
            val targetMillis = nowMillis + delta * 86_400_000L
            val h = getHijriDate(targetMillis, offsetDays)
            val gregCal = Calendar.getInstance().apply { timeInMillis = targetMillis }
            val dow = gregCal.get(Calendar.DAY_OF_WEEK)
            val gregStr = gregFmt.format(Date(targetMillis))

            fun addOnce(id: String, title: String, desc: String, hijriLbl: String) {
                if (seenIds.add(id)) {
                    results.add(
                        IslamicOccasion(
                            id = id,
                            titleAr = title,
                            descriptionAr = desc,
                            hijriLabel = hijriLbl,
                            daysUntil = delta,
                            isToday = (delta == 0),
                            gregorianDateFormatted = gregStr
                        )
                    )
                }
            }

            if (h.month == 7 && h.day == 1) {
                addOnce("rajab", "دخول شهر رجب المبارك", "من الأشهر الحرم، يُستحب فيه الإكثار من الطاعة والذكر.", "١ رجب ${h.year} هـ")
            }
            if (h.month == 8 && h.day == 1) {
                addOnce("shaban", "دخول شهر شعبان", "شهر تُرفع فيه الأعمال إلى الله، وكان النبي ﷺ يكثر فيه من الصيام.", "١ شعبان ${h.year} هـ")
            }
            if (h.month == 8 && h.day == 15) {
                addOnce("mid_shaban", "ليلة النصف من شعبان", "ليلة مباركة يُستحب فيها الاستغفار وسلامة الصدر.", "١٥ شعبان ${h.year} هـ")
            }
            if (h.month == 9 && h.day == 1) {
                addOnce("ramadan", "حلول شهر رمضان المبارك", "شهر القرآن والصيام والقيام والرحمات.", "١ رمضان ${h.year} هـ")
            }
            if (h.month == 9 && h.day == 21) {
                addOnce("last_ten_ramadan", "العشر الأواخر وليلة القدر", "تحرّوا ليلة القدر في الوتر من العشر الأواخر من رمضان.", "٢١ - ٢٩ رمضان ${h.year} هـ")
            }
            if (h.month == 10 && h.day == 1) {
                addOnce("eid_fitr", "عيد الفطر السعيد", "يوم الفرح والسرور وإخراج زكاة الفطر وصلة الأرحام.", "١ شوال ${h.year} هـ")
            }
            if (h.month == 12 && h.day == 1) {
                addOnce("dhul_hijjah_10", "الأيام العشر من ذي الحجة", "أفضل أيام الدنيا؛ يُستحب فيها التكبير والتهليل والعمل الصالح.", "١ - ١٠ ذو الحجة ${h.year} هـ")
            }
            if (h.month == 12 && h.day == 9) {
                addOnce("arafah", "يوم عرفة", "صيامه يكفّر سنتين لغير الحاج، وأعظم أيام الدعاء.", "٩ ذو الحجة ${h.year} هـ")
            }
            if (h.month == 12 && h.day == 10) {
                addOnce("eid_adha", "عيد الأضحى المبارك", "يوم النحر والتقرب إلى الله بالأضحية والتكبير.", "١٠ ذو الحجة ${h.year} هـ")
            }
            if (h.month == 1 && h.day == 9) {
                addOnce("tasua", "يوم تاسوعاء", "يُستحب صيامه مع يوم عاشوراء.", "٩ محرم ${h.year} هـ")
            }
            if (h.month == 1 && h.day == 10) {
                addOnce("ashura", "يوم عاشوراء", "صيامه يكفّر السنة الماضية كما صحّ عن النبي ﷺ.", "١٠ محرم ${h.year} هـ")
            }
            if (h.day in 13..15) {
                addOnce("white_days_${h.month}_${h.day}", "الأيام البيض (${h.day} ${h.monthNameAr})", "صيام ثلاثة أيام من كل شهر يُعدل صيام الدهر.", "${h.day} ${h.monthNameAr} ${h.year} هـ")
            }
            if (delta <= 7 && (dow == Calendar.MONDAY || dow == Calendar.THURSDAY)) {
                val label = if (dow == Calendar.MONDAY) "صيام يوم الإثنين" else "صيام يوم الخميس"
                addOnce("fast_$delta", label, "تُعرض الأعمال يوم الإثنين والخميس، وصيامهما سنة مستحبة.", "${h.day} ${h.monthNameAr}")
            }
        }
        return results.sortedBy { it.daysUntil }.take(16)
    }
}
