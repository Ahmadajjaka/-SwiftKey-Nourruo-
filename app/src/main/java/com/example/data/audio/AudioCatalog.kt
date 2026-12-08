package com.example.data.audio

import com.example.R

data class QuranReciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val baseUrl: String, // Format: $baseUrl/{paddedSurah3}.mp3
    val everyAyahFolder: String // Format: https://everyayah.com/data/$everyAyahFolder/{SSS}{AAA}.mp3
)

data class MuadhinVoice(
    val id: String,
    val nameAr: String,
    val locationAr: String,
    val rawResId: Int? = null,
    val downloadUrl: String? = null,
    val approxSizeKb: Int = 650
)

object AudioCatalog {
    // Public Islamic audio CDN mirrors from MP3Quran (standard 001.mp3 .. 114.mp3 naming)
    val reciters: List<QuranReciter> = listOf(
        QuranReciter(
            id = "alafasy",
            nameAr = "مشاري راشد العفاسي",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server8.mp3quran.net/afs",
            everyAyahFolder = "Alafasy_128kbps"
        ),
        QuranReciter(
            id = "abdulbasit",
            nameAr = "عبد الباسط عبد الصمد",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server7.mp3quran.net/basit",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
        ),
        QuranReciter(
            id = "husary",
            nameAr = "محمود خليل الحصري",
            styleAr = "مرتل — المصحف المعلم",
            baseUrl = "https://server13.mp3quran.net/husr",
            everyAyahFolder = "Husary_128kbps"
        ),
        QuranReciter(
            id = "minshawi",
            nameAr = "محمد صديق المنشاوي",
            styleAr = "مرتل — حفص عن عاصم",
            baseUrl = "https://server10.mp3quran.net/minsh",
            everyAyahFolder = "Minshawy_Murattal_128kbps"
        ),
        QuranReciter(
            id = "sudais",
            nameAr = "عبد الرحمن السديس",
            styleAr = "مرتل — الحرم المكي",
            baseUrl = "https://server11.mp3quran.net/sds",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps"
        )
    )

    val muadhins: List<MuadhinVoice> = listOf(
        MuadhinVoice(
            id = "makkah",
            nameAr = "أذان المسجد الحرام (مكة المكرمة)",
            locationAr = "مضمّن محلياً — يعمل دون إنترنت فوراً",
            rawResId = R.raw.adhan_makkah,
            downloadUrl = null,
            approxSizeKb = 656
        ),
        MuadhinVoice(
            id = "madinah",
            nameAr = "أذان المسجد النبوي (المدينة المنورة — عصام بخاري)",
            locationAr = "مضمّن محلياً — يعمل دون إنترنت فوراً",
            rawResId = R.raw.adhan_madinah,
            downloadUrl = null,
            approxSizeKb = 2832
        ),
        MuadhinVoice(
            id = "ali_mullah",
            nameAr = "أذان المسجد الحرام (الشيخ علي أحمد ملا)",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/LiveAdhan/Sheikh%20Ali%20Bin%20Ahmed%20Mullah.mp3",
            approxSizeKb = 2063
        ),
        MuadhinVoice(
            id = "alaqsa",
            nameAr = "أذان المسجد الأقصى المبارك",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3",
            approxSizeKb = 958
        ),
        MuadhinVoice(
            id = "afasy_adhan",
            nameAr = "أذان بصوت الشيخ مشاري راشد العفاسي",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan.mp3",
            approxSizeKb = 3034
        ),
        MuadhinVoice(
            id = "qatami_adhan",
            nameAr = "أذان بصوت الشيخ ناصر القطامي",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/adhan.notifications/Nasser_al_Qatami_Adhan.mp3",
            approxSizeKb = 1131
        ),
        MuadhinVoice(
            id = "numani_madinah",
            nameAr = "أذان الأداء المدني والنعماني (عبد المجيد السريحي)",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/athan-nasTv/athan-nasTv.mp3",
            approxSizeKb = 2938
        ),
        MuadhinVoice(
            id = "hamathani_adhan",
            nameAr = "أذان بصوت الشيخ ماجد الهمذاني",
            locationAr = "تنزيل اختياري — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3",
            approxSizeKb = 1808
        )
    )

    fun surahUrl(reciter: QuranReciter, surahNumber: Int): String {
        val padded = surahNumber.toString().padStart(3, '0')
        return "${reciter.baseUrl}/$padded.mp3"
    }

    fun ayahUrl(reciter: QuranReciter, surahNumber: Int, ayahNumber: Int): String {
        val sPad = surahNumber.toString().padStart(3, '0')
        val aPad = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/${reciter.everyAyahFolder}/$sPad$aPad.mp3"
    }

    fun findReciter(id: String): QuranReciter =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    fun findMuadhin(id: String): MuadhinVoice =
        muadhins.firstOrNull { it.id == id } ?: muadhins.first()
}
