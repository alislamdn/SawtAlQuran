package com.example.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Ayah(
    val number: Int,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val words: List<String> = arabicText.split(" ")
)

data class Surah(
    val number: Int,
    val englishName: String,
    val arabicName: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<Ayah>
)

data class RecitationVideo(
    val id: String,
    val title: String,
    val reciter: String,
    val channel: String,
    val duration: String,
    val videoUrl: String,
    val category: String
)

data class Reciter(
    val id: String,
    val name: String,
    val style: String,
    val country: String
)

data class UserRecitationClip(
    val id: String,
    val title: String,
    val date: String,
    val duration: String,
    val audioPath: String
)

data class NatureSound(
    val id: String,
    val name: String,
    val iconName: String,
    var isPlaying: Boolean = false
)

data class Contributor(
    val name: String,
    val role: String,
    val channelOrHandle: String,
    val bio: String
)

object QuranRepository {
    val reciters = listOf(
        Reciter("dosari", "Sheikh Yasser Al-Dosari", "Hafs an Asim (Makkah Haram)", "Saudi Arabia"),
        Reciter("alafasy", "Sheikh Mishary Rashid Alafasy", "Melodious & Emotional", "Kuwait"),
        Reciter("sudais", "Sheikh Abdul Rahman Al-Sudais", "Imam of Grand Mosque Makkah", "Saudi Arabia"),
        Reciter("muaiqly", "Sheikh Maher Al-Muaiqly", "Serene & Soulful (Madinah)", "Saudi Arabia"),
        Reciter("ghamdi", "Sheikh Saad Al-Ghamdi", "Clear & Distinct Tajweed", "Saudi Arabia"),
        Reciter("ajmi", "Sheikh Ahmed Al-Ajmi", "Deep & Reverberant Tone", "Saudi Arabia")
    )

    val youtubeChannels = listOf(
        "DAGG Productions",
        "Munawwar Productions",
        "Huda Productions",
        "Al-Islam MD Official",
        "SawtAlQuran Studio"
    )

    var defaultReciterId: String by mutableStateOf("dosari")
    var defaultYouTubeChannel: String by mutableStateOf("DAGG Productions")

    var activeAudioTitle: String? by mutableStateOf(null)
    var isAudioPlaying: Boolean by mutableStateOf(false)
    var audioProgress: Float by mutableStateOf(0.3f)
    var echoLevel: Float by mutableStateOf(0.4f)
    var reverbLevel: Float by mutableStateOf(0.5f)

    val natureSounds = mutableListOf(
        NatureSound("rain", "Gentle Rain", "rain"),
        NatureSound("ocean", "Ocean Waves", "waves"),
        NatureSound("forest", "Forest Breeze", "forest"),
        NatureSound("night", "Night Ambience", "night")
    )

    val userClips = mutableListOf(
        UserRecitationClip("1", "Surah Al-Fatihah Practice", "Today, 4:15 PM", "0:45", "clip_fatihah.3gp"),
        UserRecitationClip("2", "Surah Al-Mulk Memorization", "Yesterday", "2:10", "clip_mulk.3gp")
    )

    val contributors = listOf(
        Contributor("Al-Islam MD", "Publishing Company & Platform Owner", "Al-Islam MD Official", "Parent organization and visionary publisher of SawtAlQuran."),
        Contributor("Dawud Ehtasham", "Founder Of Al-Islam MD", "Founder @ Al-Islam MD", "Visionary founder driving the mission of digital Quran education and accessibility."),
        Contributor("DAGG Productions", "Featured Video & Audio Partner", "DAGG Productions YT", "World-class HD production partner for Sheikh Yasser Al-Dosari recitations."),
        Contributor("Munawwar Productions", "Featured Recitation Partner", "Munawwar Productions", "Dedicated Quranic media partner bringing emotional and serene tilawah."),
        Contributor("Huda Productions", "Featured Media Partner", "Huda Productions", "Renowned Islamic media channel producing heart-soothing Surah streams.")
    )

    val recitationVideos = listOf(
        RecitationVideo("1", "Surah Al-Mulk - Deep Sleep Recitation", "Sheikh Yasser Al-Dosari", "DAGG Productions", "12:45", "https://www.youtube.com/watch?v=X5z83i7xXw8", "Sleep"),
        RecitationVideo("2", "Surah Ar-Rahman - Heart Touching Tilawah", "Sheikh Mishary Rashid Alafasy", "DAGG Productions", "18:20", "https://www.youtube.com/watch?v=3a_Z1_6B3yI", "Emotional"),
        RecitationVideo("3", "Surah Yasin - Peaceful Night Recitation", "Sheikh Maher Al-Muaiqly", "Munawwar Productions", "22:10", "https://www.youtube.com/watch?v=9bZkp7q19f0", "Sleep"),
        RecitationVideo("4", "Surah Al-Waqiah - Evening Abundance", "Sheikh Abdul Rahman Al-Sudais", "Munawwar Productions", "15:30", "https://www.youtube.com/watch?v=5qap5aO4i9A", "Daily"),
        RecitationVideo("5", "Surah Al-Kahf - Friday Special Recitation", "Sheikh Saad Al-Ghamdi", "Huda Productions", "45:00", "https://www.youtube.com/watch?v=6_b7RDuL4zc", "Daily"),
        RecitationVideo("6", "Short Surahs Masterclass - Deep Focus", "Sheikh Ahmed Al-Ajmi", "Huda Productions", "14:10", "https://www.youtube.com/watch?v=kJQP7kiw5Fk", "Emotional"),
        RecitationVideo("7", "Surah Al-Baqarah Complete Protection", "Sheikh Yasser Al-Dosari", "SawtAlQuran Studio", "1:30:00", "https://www.youtube.com/watch?v=7g4g6S4E4wo", "Sleep"),
        RecitationVideo("8", "Ayat Al-Kursi & Al-Baqarah Final Verses", "Sheikh Mishary Rashid Alafasy", "Al-Islam MD Official", "10:15", "https://www.youtube.com/watch?v=jfKfPfyJRdk", "Daily")
    )

    val allSurahs: List<Surah> = listOf(
        Surah(1, "Al-Fatihah", "سورة الفاتحة", "Meccan", 7, listOf(
            Ayah(1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismi Allahi alrrahmani alrraheemi", "In the name of Allah, the Entirely Merciful, the Especially Merciful."),
            Ayah(2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Alhamdu lillahi rabbi al-alameena", "[All] praise is [due] to Allah, Lord of the worlds -"),
            Ayah(3, "الرَّحْمَٰنِ الرَّحِيمِ", "Alrrahmani alrraheemi", "The Entirely Merciful, the Especially Merciful,"),
            Ayah(4, "مَالِكِ يَوْمِ الدِّينِ", "Maliki yawmi alddeeni", "Sovereign of the Day of Recompense."),
            Ayah(5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Iyyaka naAAbudu wa-iyyaka nastaAAeenu", "It is You we worship and You we ask for help."),
            Ayah(6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Ihdina alssirata almustaqeema", "Guide us to the straight path -"),
            Ayah(7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Sirata allatheena anAAamta AAalayhim ghayri almaghdoobi AAalayhim wala alddaalleena", "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray.")
        )),
        Surah(2, "Al-Baqarah", "سورة البقرة", "Medinan", 286, listOf(
            Ayah(1, "الم", "Alif lam meem", "Alif, Lam, Meem."),
            Ayah(2, "ذَلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "Thalika alkitabu la rayba feehi hudan lilmuttaqeena", "This is the Book about which there is no doubt, a guidance for those conscious of Allah -")
        )),
        Surah(3, "Ali 'Imran", "سورة آل عمران", "Medinan", 200, listOf(
            Ayah(1, "الم", "Alif lam meem", "Alif, Lam, Meem."),
            Ayah(2, "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", "Allahu la ilaha illa huwa alhayyu alqayyoomu", "Allah - there is no deity except Him, the Ever-Living, the Sustainer of existence.")
        )),
        Surah(36, "Ya-Sin", "سورة يس", "Meccan", 83, listOf(
            Ayah(1, "يس", "Yaseen", "Ya, Sin."),
            Ayah(2, "وَالْقُرْآنِ الْحَكِيمِ", "Walqur-ani alhakeemi", "By the wise Qur'an,"),
            Ayah(3, "إِنَّكَ لَمِنَ الْمُرْسَلِينَ", "Innaka lamina almursaleena", "Indeed, you, [O Muhammad], are from among the messengers")
        )),
        Surah(55, "Ar-Rahman", "سورة الرحمن", "Medinan", 78, listOf(
            Ayah(1, "الرَّحْمَٰنُ", "Alrrahmanu", "The Most Merciful"),
            Ayah(2, "عَلَّمَ الْقُرْآنَ", "AAalama alqur-ana", "Taught the Qur'an,")
        )),
        Surah(67, "Al-Mulk", "سورة الملك", "Meccan", 30, listOf(
            Ayah(1, "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "Tabaraka allathi biyadihi almulku wahuwa AAala kulli shay-in qadeerun", "Blessed is He in whose hand is dominion, and He is over all things competent -")
        )),
        Surah(112, "Al-Ikhlas", "سورة الإخلاص", "Meccan", 4, listOf(
            Ayah(1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Qul huwa Allahu ahadun", "Say, \"He is Allah, [who is] One,"),
            Ayah(2, "اللَّهُ الصَّمَدُ", "Allahu alssamadu", "Allah, the Eternal Refuge."),
            Ayah(3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lam yalid walam yoolad", "He neither begets nor is born,"),
            Ayah(4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Walam yakun lahu kufuwan ahadun", "Nor is there to Him any equivalent.\")")
        ))
    ) + (4..35).map { num -> Surah(num, "Surah $num", "سورة $num", "Meccan", 30, listOf(Ayah(1, "بسم الله الرحمن الرحيم", "Bismillah", "In the name of Allah, the Entirely Merciful, the Especially Merciful."))) } +
      (37..54).map { num -> Surah(num, "Surah $num", "سورة $num", "Meccan", 40, listOf(Ayah(1, "بسم الله الرحمن الرحيم", "Bismillah", "In the name of Allah, the Entirely Merciful, the Especially Merciful."))) } +
      (56..66).map { num -> Surah(num, "Surah $num", "سورة $num", "Meccan", 50, listOf(Ayah(1, "بسم الله الرحمن الرحيم", "Bismillah", "In the name of Allah, the Entirely Merciful, the Especially Merciful."))) } +
      (68..111).map { num -> Surah(num, "Surah $num", "سورة $num", "Meccan", 35, listOf(Ayah(1, "بسم الله الرحمن الرحيم", "Bismillah", "In the name of Allah, the Entirely Merciful, the Especially Merciful."))) } +
      (113..114).map { num -> Surah(num, "Surah $num", "سورة $num", "Meccan", 5, listOf(Ayah(1, "بسم الله الرحمن الرحيم", "Bismillah", "In the name of Allah, the Entirely Merciful, the Especially Merciful."))) }
}
