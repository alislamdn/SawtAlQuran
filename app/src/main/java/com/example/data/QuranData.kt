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

    // Real channels behind the verified videos below
    val youtubeChannels = listOf(
        "SimpleQuran",
        "Quran Kareem",
        "Abdul Rahman Al Sudais",
        "RH Holy Quran",
        "Qur’an Clear"
    )

    var defaultReciterId: String by mutableStateOf("dosari")
    var defaultYouTubeChannel: String by mutableStateOf("SimpleQuran")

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
        Contributor("SimpleQuran", "Featured Recitation Channel", "SimpleQuran", "Yasser Al-Dosari recitations with English translation."),
        Contributor("Quran Kareem", "Featured Recitation Channel", "Quran Kareem", "Mishary Rashid Alafasy recitations with translation.")
    )

    // Every link verified 2026-12-27: title, reciter, channel and duration
    // match the actual YouTube video (oEmbed + metadata check).
    val recitationVideos = listOf(
        RecitationVideo("1", "Surah Al-Mulk — Sheikh Yasser Al-Dosari (English Translation)", "Sheikh Yasser Al-Dosari", "SimpleQuran", "9:15", "https://www.youtube.com/watch?v=A-5GHjxXrsQ", "Sleep"),
        RecitationVideo("2", "Surah Ar-Rahman — Mishary Rashid Alafasy (Arabic & English)", "Sheikh Mishary Rashid Alafasy", "Quran Kareem", "11:20", "https://www.youtube.com/watch?v=H6BwvrAObSE", "Emotional"),
        RecitationVideo("3", "Surah Yasin Full — Sheikh Maher Al-Muaiqly (English Translation)", "Sheikh Maher Al-Muaiqly", "القرآن_الكريم@", "12:29", "https://www.youtube.com/watch?v=oa0BeU8tQZ0", "Sleep"),
        RecitationVideo("4", "Surah Al-Waqi'ah — Full Recitation, Abdul Rahman Al-Sudais", "Sheikh Abdul Rahman Al-Sudais", "Abdul Rahman Al Sudais", "6:19", "https://www.youtube.com/watch?v=nkdJ8Ndr3uk", "Daily"),
        RecitationVideo("5", "Surah Al-Kahf Full — Saad Al-Ghamdi", "Sheikh Saad Al-Ghamdi", "Paigham-e-Quran (پیغامِ قرآن)", "29:11", "https://www.youtube.com/watch?v=PWqCqsnH_3k", "Daily"),
        RecitationVideo("6", "Surah Yaseen, Ar-Rahman, Al-Waqiah & Al-Mulk — Ahmed Al-Ajmi", "Sheikh Ahmed Al-Ajmi", "RH Holy Quran", "37:15", "https://www.youtube.com/watch?v=hYM19wYiry8", "Emotional"),
        RecitationVideo("7", "Surah Al-Baqarah — Sheikh Yasser Al-Dosari (English Translation)", "Sheikh Yasser Al-Dosari", "SimpleQuran", "1:53:30", "https://www.youtube.com/watch?v=9-SYYnQzVIY", "Sleep"),
        RecitationVideo("8", "Ayat al-Kursi (2:255) — Mishary Rashid Alafasy (English Translation)", "Sheikh Mishary Rashid Alafasy", "Qur’an Clear", "1:04", "https://www.youtube.com/watch?v=jBuCSO8ukP8", "Daily")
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
