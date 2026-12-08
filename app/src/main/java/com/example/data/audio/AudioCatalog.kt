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
            nameAr = "أذان المسجد الحرام — مكة المكرمة (نقي)",
            locationAr = "صوت واضح مخصص للتطبيق — مضمّن محلياً دون إنترنت",
            rawResId = R.raw.adhan_makkah,
            downloadUrl = null,
            approxSizeKb = 3198
        ),
        MuadhinVoice(
            id = "madinah",
            nameAr = "أذان المسجد النبوي — المدينة المنورة (نقي)",
            locationAr = "صوت واضح مخصص للتطبيق — مضمّن محلياً دون إنترنت",
            rawResId = R.raw.adhan_madinah,
            downloadUrl = null,
            approxSizeKb = 3360
        ),
        MuadhinVoice(
            id = "afasy_adhan",
            nameAr = "أذان الشيخ مشاري راشد العفاسي (استوديو)",
            locationAr = "صوت استوديو قريب وواضح — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/adhan.notifications/Mishary_Rashid_al_Afasy_Fajr_Adhan.mp3",
            approxSizeKb = 3034
        ),
        MuadhinVoice(
            id = "nufais_adhan",
            nameAr = "أذان الشيخ أحمد النفيس (استوديو)",
            locationAr = "صوت استوديو قريب وواضح — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://raw.githubusercontent.com/DBChoco/Muezzin/master/ressources/audio/Adhan%20-%20Ahmed%20Al-Nufais.mp3",
            approxSizeKb = 3019
        ),
        MuadhinVoice(
            id = "alaqsa",
            nameAr = "أذان المسجد الأقصى المبارك (نقي)",
            locationAr = "صوت واضح عالي الجودة — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://raw.githubusercontent.com/DBChoco/Muezzin/master/ressources/audio/Adhan%20-%20al-Aqsa.mp3",
            approxSizeKb = 3926
        ),
        MuadhinVoice(
            id = "qatami_adhan",
            nameAr = "أذان الشيخ ناصر القطامي (استوديو)",
            locationAr = "صوت استوديو قريب وواضح — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://raw.githubusercontent.com/Kiwifu/adhan-mp3/main/Nasser_Al_Qatami_1_-_Saudi_Arabia_(%D9%86%D8%A7%D8%B5%D8%B1_%D8%A7%D9%84%D9%82%D8%B7%D8%A7%D9%85%D9%8A_-_%D8%A7%D9%84%D9%85%D9%85%D9%84%D9%83%D8%A9_%D8%A7%D9%84%D8%B9%D8%B1%D8%A8%D9%8A%D8%A9_%D8%A7%D9%84%D8%B3%D8%B9%D9%88%D8%AF%D9%8A%D8%A9).mp3",
            approxSizeKb = 2068
        ),
        MuadhinVoice(
            id = "numani_madinah",
            nameAr = "الأداء المدني والنعماني — عبد المجيد السريحي (استوديو)",
            locationAr = "صوت استوديو قريب وواضح — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/athan-nasTv/athan-nasTv.mp3",
            approxSizeKb = 2938
        ),
        MuadhinVoice(
            id = "hamathani_adhan",
            nameAr = "أذان الشيخ ماجد الهمذاني (استوديو)",
            locationAr = "صوت استوديو قريب وواضح — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://archive.org/download/adhan.notifications/Majed_al_Hamathani_Adhan.mp3",
            approxSizeKb = 1808
        ),
        MuadhinVoice(
            id = "abdulbasit_adhan",
            nameAr = "أذان الشيخ عبد الباسط عبد الصمد (استوديو)",
            locationAr = "صوت استوديو نقي — يعمل دون إنترنت بعد التحميل",
            rawResId = null,
            downloadUrl = "https://raw.githubusercontent.com/meypod/al-azan-compose/main/app/src/main/res/raw/abdul_basit_abdus_samad.mp3",
            approxSizeKb = 1351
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
