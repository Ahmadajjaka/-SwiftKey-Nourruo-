package com.example.domain.prayer

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.CalculationParameters
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.Prayer
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.Qibla
import com.batoulapps.adhan.data.DateComponents
import com.example.data.local.PrayerConfigEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SyrianGovernorate(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double
)

object SyriaGovernorates {
    val all: List<SyrianGovernorate> = listOf(
        SyrianGovernorate("damascus", "دمشق", "الجمهورية العربية السورية", 33.5138, 36.2765),
        SyrianGovernorate("rif_dimashq", "ريف دمشق", "الجمهورية العربية السورية", 33.5167, 36.4000),
        SyrianGovernorate("aleppo", "حلب", "الجمهورية العربية السورية", 36.2021, 37.1343),
        SyrianGovernorate("homs", "حمص", "الجمهورية العربية السورية", 34.7324, 36.7137),
        SyrianGovernorate("hama", "حماة", "الجمهورية العربية السورية", 35.1318, 36.7578),
        SyrianGovernorate("latakia", "اللاذقية", "الجمهورية العربية السورية", 35.5317, 35.7901),
        SyrianGovernorate("tartus", "طرطوس", "الجمهورية العربية السورية", 34.8890, 35.8866),
        SyrianGovernorate("idlib", "إدلب", "الجمهورية العربية السورية", 35.9306, 36.6339),
        SyrianGovernorate("raqqa", "الرقة", "الجمهورية العربية السورية", 35.9500, 39.0167),
        SyrianGovernorate("deir_ez_zor", "دير الزور", "الجمهورية العربية السورية", 35.3359, 40.1408),
        SyrianGovernorate("hasakah", "الحسكة", "الجمهورية العربية السورية", 36.5054, 40.7429),
        SyrianGovernorate("suwayda", "السويداء", "الجمهورية العربية السورية", 32.7090, 36.5695),
        SyrianGovernorate("daraa", "درعا", "الجمهورية العربية السورية", 32.6189, 36.1021),
        SyrianGovernorate("quneitra", "القنيطرة", "الجمهورية العربية السورية", 33.1259, 35.8246)
    )

    fun findById(id: String): SyrianGovernorate =
        all.firstOrNull { it.id == id } ?: all.first()
}

enum class PrayerKey(val key: String, val titleAr: String, val isFard: Boolean) {
    FAJR("FAJR", "الفجر", true),
    SUNRISE("SUNRISE", "الشروق", false),
    DHUHR("DHUHR", "الظهر", true),
    ASR("ASR", "العصر", true),
    MAGHRIB("MAGHRIB", "المغرب", true),
    ISHA("ISHA", "العشاء", true);

    companion object {
        fun fromKey(key: String): PrayerKey =
            entries.firstOrNull { it.key == key } ?: FAJR
    }
}

data class PrayerMethodOption(
    val id: String,
    val titleAr: String
)

data class ComputedPrayerEntry(
    val prayerKey: PrayerKey,
    val timeMillis: Long,
    val formattedTime: String,
    val isNext: Boolean
)

data class DailyPrayerSchedule(
    val locationLabel: String,
    val countryLabel: String,
    val latitude: Double,
    val longitude: Double,
    val qiblaBearing: Double,
    val prayers: List<ComputedPrayerEntry>,
    val nextPrayer: ComputedPrayerEntry,
    val remainingMillis: Long
)

object PrayerTimeEngine {

    val calculationMethods: List<PrayerMethodOption> = listOf(
        PrayerMethodOption("SYRIA_AWQAF", "وزارة الأوقاف السورية (دمشق والمحافظات)"),
        PrayerMethodOption("MWL", "رابطة العالم الإسلامي"),
        PrayerMethodOption("EGYPTIAN", "الهيئة المصرية العامة للمساحة"),
        PrayerMethodOption("UMM_AL_QURA", "أم القرى (مكة المكرمة)"),
        PrayerMethodOption("KARACHI", "جامعة العلوم الإسلامية بكراتشي"),
        PrayerMethodOption("ISNA", "الجمعية الإسلامية لأمريكا الشمالية"),
        PrayerMethodOption("TURKEY", "رئاسة الشؤون الدينية (ديانت)")
    )

    fun getMethodTitle(id: String): String =
        calculationMethods.firstOrNull { it.id == id }?.titleAr ?: "وزارة الأوقاف السورية (دمشق والمحافظات)"

    fun computeSchedule(
        latitude: Double,
        longitude: Double,
        locationLabel: String,
        countryLabel: String,
        methodId: String,
        asrMadhhab: String,
        configs: Map<String, PrayerConfigEntity>,
        nowMillis: Long = System.currentTimeMillis(),
        use24HourFormat: Boolean = false
    ): DailyPrayerSchedule {
        val coordinates = Coordinates(latitude, longitude)
        val params = buildParams(methodId, asrMadhhab)

        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val todayTimes = PrayerTimes(coordinates, DateComponents.from(cal.time), params)

        fun adjustedMillis(base: Date, key: PrayerKey): Long {
            val offset = configs[key.key]?.offsetMinutes ?: 0
            return base.time + offset * 60_000L
        }

        val todayPairs = listOf(
            PrayerKey.FAJR to adjustedMillis(todayTimes.fajr, PrayerKey.FAJR),
            PrayerKey.SUNRISE to adjustedMillis(todayTimes.sunrise, PrayerKey.SUNRISE),
            PrayerKey.DHUHR to adjustedMillis(todayTimes.dhuhr, PrayerKey.DHUHR),
            PrayerKey.ASR to adjustedMillis(todayTimes.asr, PrayerKey.ASR),
            PrayerKey.MAGHRIB to adjustedMillis(todayTimes.maghrib, PrayerKey.MAGHRIB),
            PrayerKey.ISHA to adjustedMillis(todayTimes.isha, PrayerKey.ISHA)
        )

        var nextPair = todayPairs.firstOrNull { (k, t) -> k.isFard && t > nowMillis }
        if (nextPair == null) {
            val tomorrow = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowTimes = PrayerTimes(coordinates, DateComponents.from(tomorrow.time), params)
            val tomorrowFajr = adjustedMillis(tomorrowTimes.fajr, PrayerKey.FAJR)
            nextPair = PrayerKey.FAJR to tomorrowFajr
        }

        val entries = todayPairs.map { (key, timeMs) ->
            ComputedPrayerEntry(
                prayerKey = key,
                timeMillis = timeMs,
                formattedTime = formatPrayerTime(timeMs, use24HourFormat),
                isNext = (key == nextPair.first && timeMs == nextPair.second)
            )
        }

        val nextEntry = ComputedPrayerEntry(
            prayerKey = nextPair.first,
            timeMillis = nextPair.second,
            formattedTime = formatPrayerTime(nextPair.second, use24HourFormat),
            isNext = true
        )

        val bearing = Qibla(coordinates).direction
        return DailyPrayerSchedule(
            locationLabel = locationLabel,
            countryLabel = countryLabel,
            latitude = latitude,
            longitude = longitude,
            qiblaBearing = bearing,
            prayers = entries,
            nextPrayer = nextEntry,
            remainingMillis = (nextPair.second - nowMillis).coerceAtLeast(0L)
        )
    }

    fun computeTomorrowFajr(
        latitude: Double,
        longitude: Double,
        methodId: String,
        asrMadhhab: String,
        configs: Map<String, PrayerConfigEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val coordinates = Coordinates(latitude, longitude)
        val params = buildParams(methodId, asrMadhhab)
        val tomorrow = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val times = PrayerTimes(coordinates, DateComponents.from(tomorrow.time), params)
        val offset = configs[PrayerKey.FAJR.key]?.offsetMinutes ?: 0
        return times.fajr.time + offset * 60_000L
    }

    private fun buildParams(methodId: String, asrMadhhab: String): CalculationParameters {
        val base = when (methodId) {
            "SYRIA_AWQAF" -> CalculationParameters(18.5, 17.5)
            "EGYPTIAN" -> CalculationMethod.EGYPTIAN.parameters
            "UMM_AL_QURA" -> CalculationMethod.UMM_AL_QURA.parameters
            "KARACHI" -> CalculationMethod.KARACHI.parameters
            "ISNA" -> CalculationMethod.NORTH_AMERICA.parameters
            "TURKEY" -> CalculationParameters(18.0, 17.0)
            "MWL" -> CalculationMethod.MUSLIM_WORLD_LEAGUE.parameters
            else -> CalculationParameters(18.5, 17.5)
        }
        base.madhab = if (asrMadhhab == "HANAFI") Madhab.HANAFI else Madhab.SHAFI
        return base
    }

    fun formatPrayerTime(timeMillis: Long, use24HourFormat: Boolean): String {
        return if (use24HourFormat) {
            SimpleDateFormat("HH:mm", Locale.ENGLISH).format(Date(timeMillis))
        } else {
            val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
            val hhmm = SimpleDateFormat("hh:mm", Locale.ENGLISH).format(Date(timeMillis))
            val period = if (cal.get(Calendar.AM_PM) == Calendar.AM) "ص" else "م"
            "$hhmm $period"
        }
    }

    fun formatCountdown(millis: Long): Triple<String, String, String> {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return Triple(
            String.format(Locale.ENGLISH, "%02d", hours),
            String.format(Locale.ENGLISH, "%02d", minutes),
            String.format(Locale.ENGLISH, "%02d", seconds)
        )
    }
}
