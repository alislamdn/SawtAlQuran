package com.example.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class Ayah(val number: Int, val arabicText: String, val transliteration: String, val translation: String, val words: List<String> = arabicText.split(" "))
data class Surah(val number: Int, val englishName: String, val arabicName: String, val revelationType: String, val numberOfAyahs: Int, val ayahs: List<Ayah>)
data class RecitationVideo(val id: String, val title: String, val reciter: String, val channel: String, val duration: String, val videoUrl: String, val category: String)
data class Reciter(val id: String, val name: String, val style: String, val country: String, val audioFolder: String = "")
data class UserRecitationClip(val id: String, val title: String, val date: String, val duration: String, val audioPath: String)
data class NatureSound(val id: String, val name: String, val iconName: String, var isPlaying: Boolean = false)
data class Contributor(val name: String, val role: String, val channelOrHandle: String, val bio: String)
data class YoutubeChannel(val name: String, val handle: String, val videoCount: Int)

object QuranRepository {
    // The 6 channels (matches web). Removed channels are intentionally absent.
    val channels = listOf(
        YoutubeChannel("SimpleQuran", "@simplequran-tv", 748),
        YoutubeChannel("DAGG Productions", "@dagg_productions", 2146),
        YoutubeChannel("Munnawwar Productions", "@MunawwarProductions", 648),
        YoutubeChannel("Al-Huda Productions", "@AlHudaProductions", 1400),
        YoutubeChannel("MercifulServant", "@MercifulServant", 354),
        YoutubeChannel("FreeQuranEducation", "@FreeQuranEducation", 3714)
    )
    val youtubeChannels = channels.map { it.name }
    const val VIDEOS_JSON_URL = "https://sawt-al-quran.vercel.app/videos.json"

    // 13 reciters, EveryAyah folders verified live 2026-12-27
    val reciters = listOf(
        Reciter("dosari", "Sheikh Yasser Al-Dosari", "Hafs an Asim", "Saudi Arabia", "Yasser_Ad-Dussary_128kbps"),
        Reciter("alafasy", "Sheikh Mishary Rashid Alafasy", "Melodious", "Kuwait", "Alafasy_128kbps"),
        Reciter("muaiqly", "Sheikh Maher Al-Muaiqly", "Serene", "Saudi Arabia", "MaherAlMuaiqly128kbps"),
        Reciter("sudais", "Sheikh Abdul Rahman Al-Sudais", "Imam of Grand Mosque", "Saudi Arabia", "Abdurrahmaan_As-Sudais_192kbps"),
        Reciter("ghamdi", "Sheikh Saad Al-Ghamdi", "Clear Tajweed", "Saudi Arabia", "Ghamadi_40kbps"),
        Reciter("abdulbasit", "Sheikh Abdul Basit", "Murattal", "Egypt", "Abdul_Basit_Murattal_192kbps"),
        Reciter("husary", "Sheikh Mahmoud Khalil Al-Husary", "Murattal", "Egypt", "Husary_128kbps"),
        Reciter("minshawi", "Sheikh Mohamed Siddiq El-Minshawi", "Murattal", "Egypt", "Minshawy_Murattal_128kbps"),
        Reciter("shuraim", "Sheikh Saud Al-Shuraim", "Haramain", "Saudi Arabia", "Saood_ash-Shuraym_128kbps"),
        Reciter("hudhaify", "Sheikh Ali Al-Hudhaify", "Madinah", "Saudi Arabia", "Hudhaify_128kbps"),
        Reciter("ayyoub", "Sheikh Muhammad Ayyoub", "Madinah", "Saudi Arabia", "Muhammad_Ayyoub_128kbps"),
        Reciter("sowaid", "Sheikh Ayman Sowaid", "Tajweed", "Syria", "Ayman_Sowaid_64kbps"),
        Reciter("hajjaj", "Sheikh Ali Hajjaj Al-Suesy", "Murattal", "Saudi Arabia", "Ali_Hajjaj_AlSuesy_128kbps")
    )

    var defaultReciterId: String by mutableStateOf("dosari")
    var defaultYouTubeChannel: String by mutableStateOf("SimpleQuran")
    var activeAudioTitle: String? by mutableStateOf(null)
    var isAudioPlaying: Boolean by mutableStateOf(false)
    var audioProgress: Float by mutableStateOf(0f)
    var echoLevel: Float by mutableStateOf(0.3f)
    var reverbLevel: Float by mutableStateOf(0.3f)
    var pitchLevel: Float by mutableStateOf(1f)
    var speedLevel: Float by mutableStateOf(1f)
    var volumeLevel: Float by mutableStateOf(1f)
    var bassLevel: Float by mutableStateOf(0.5f)
    var trebleLevel: Float by mutableStateOf(0.5f)

    fun ayahAudioUrl(reciterId: String, surah: Int, ayah: Int): String {
        val folder = reciters.firstOrNull { it.id == reciterId }?.audioFolder ?: reciters[0].audioFolder
        return "https://everyayah.com/data/$folder/" + surah.toString().padStart(3, '0') + ayah.toString().padStart(3, '0') + ".mp3"
    }

    val natureSounds = mutableListOf(
        NatureSound("rain", "Gentle Rain", "rain"), NatureSound("ocean", "Ocean Waves", "waves"),
        NatureSound("forest", "Forest Breeze", "forest"), NatureSound("night", "Night Ambience", "night")
    )
    val userClips = mutableListOf<UserRecitationClip>()
    val contributors = listOf(
        Contributor("Al-Islam MD", "Publishing Company & Platform Owner", "Al-Islam MD Official", "Parent organization and publisher of SawtAlQuran."),
        Contributor("Dawud Ehtasham", "Founder Of Al-Islam MD", "Founder @ Al-Islam MD", "Founder driving digital Quran education and accessibility.")
    )
    // Bundled starter videos; full 9,010 load from VIDEOS_JSON_URL in the Channels page.
    val recitationVideos = listOf(
        RecitationVideo("A-5GHjxXrsQ", "Surah Al-Mulk - Sheikh Yasser Al-Dosari (English Translation)", "Sheikh Yasser Al-Dosari", "SimpleQuran", "9:15", "https://www.youtube.com/watch?v=A-5GHjxXrsQ", "Sleep"),
        RecitationVideo("9-SYYnQzVIY", "Surah Al-Baqarah - Sheikh Yasser Al-Dosari (English Translation)", "Sheikh Yasser Al-Dosari", "SimpleQuran", "1:53:30", "https://www.youtube.com/watch?v=9-SYYnQzVIY", "Daily")
    )

    // 114 surahs metadata (AlQuran Cloud); ayah text loads live in Mushaf page.
    val allSurahs: List<Surah> = listOf(
        Surah(1, "Al-Faatiha", "سُورَةُ ٱلْفَاتِحَةِ", "Meccan", 7, emptyList()),
        Surah(2, "Al-Baqara", "سُورَةُ البَقَرَةِ", "Medinan", 286, emptyList()),
        Surah(3, "Aal-i-Imraan", "سُورَةُ آلِ عِمۡرَانَ", "Medinan", 200, emptyList()),
        Surah(4, "An-Nisaa", "سُورَةُ النِّسَاءِ", "Medinan", 176, emptyList()),
        Surah(5, "Al-Maaida", "سُورَةُ المَائـِدَةِ", "Medinan", 120, emptyList()),
        Surah(6, "Al-An'aam", "سُورَةُ الأَنۡعَامِ", "Meccan", 165, emptyList()),
        Surah(7, "Al-A'raaf", "سُورَةُ الأَعۡرَافِ", "Meccan", 206, emptyList()),
        Surah(8, "Al-Anfaal", "سُورَةُ الأَنفَالِ", "Medinan", 75, emptyList()),
        Surah(9, "At-Tawba", "سُورَةُ التَّوۡبَةِ", "Medinan", 129, emptyList()),
        Surah(10, "Yunus", "سُورَةُ يُونُسَ", "Meccan", 109, emptyList()),
        Surah(11, "Hud", "سُورَةُ هُودٍ", "Meccan", 123, emptyList()),
        Surah(12, "Yusuf", "سُورَةُ يُوسُفَ", "Meccan", 111, emptyList()),
        Surah(13, "Ar-Ra'd", "سُورَةُ الرَّعۡدِ", "Medinan", 43, emptyList()),
        Surah(14, "Ibrahim", "سُورَةُ إِبۡرَاهِيمَ", "Meccan", 52, emptyList()),
        Surah(15, "Al-Hijr", "سُورَةُ الحِجۡرِ", "Meccan", 99, emptyList()),
        Surah(16, "An-Nahl", "سُورَةُ النَّحۡلِ", "Meccan", 128, emptyList()),
        Surah(17, "Al-Israa", "سُورَةُ الإِسۡرَاءِ", "Meccan", 111, emptyList()),
        Surah(18, "Al-Kahf", "سُورَةُ الكَهۡفِ", "Meccan", 110, emptyList()),
        Surah(19, "Maryam", "سُورَةُ مَرۡيَمَ", "Meccan", 98, emptyList()),
        Surah(20, "Taa-Haa", "سُورَةُ طه", "Meccan", 135, emptyList()),
        Surah(21, "Al-Anbiyaa", "سُورَةُ الأَنبِيَاءِ", "Meccan", 112, emptyList()),
        Surah(22, "Al-Hajj", "سُورَةُ الحَجِّ", "Medinan", 78, emptyList()),
        Surah(23, "Al-Muminoon", "سُورَةُ المُؤۡمِنُونَ", "Meccan", 118, emptyList()),
        Surah(24, "An-Noor", "سُورَةُ النُّورِ", "Medinan", 64, emptyList()),
        Surah(25, "Al-Furqaan", "سُورَةُ الفُرۡقَانِ", "Meccan", 77, emptyList()),
        Surah(26, "Ash-Shu'araa", "سُورَةُ الشُّعَرَاءِ", "Meccan", 227, emptyList()),
        Surah(27, "An-Naml", "سُورَةُ النَّمۡلِ", "Meccan", 93, emptyList()),
        Surah(28, "Al-Qasas", "سُورَةُ القَصَصِ", "Meccan", 88, emptyList()),
        Surah(29, "Al-Ankaboot", "سُورَةُ العَنكَبُوتِ", "Meccan", 69, emptyList()),
        Surah(30, "Ar-Room", "سُورَةُ الرُّومِ", "Meccan", 60, emptyList()),
        Surah(31, "Luqman", "سُورَةُ لُقۡمَانَ", "Meccan", 34, emptyList()),
        Surah(32, "As-Sajda", "سُورَةُ السَّجۡدَةِ", "Meccan", 30, emptyList()),
        Surah(33, "Al-Ahzaab", "سُورَةُ الأَحۡزَابِ", "Medinan", 73, emptyList()),
        Surah(34, "Saba", "سُورَةُ سَبَإٍ", "Meccan", 54, emptyList()),
        Surah(35, "Faatir", "سُورَةُ فَاطِرٍ", "Meccan", 45, emptyList()),
        Surah(36, "Yaseen", "سُورَةُ يسٓ", "Meccan", 83, emptyList()),
        Surah(37, "As-Saaffaat", "سُورَةُ الصَّافَّاتِ", "Meccan", 182, emptyList()),
        Surah(38, "Saad", "سُورَةُ صٓ", "Meccan", 88, emptyList()),
        Surah(39, "Az-Zumar", "سُورَةُ الزُّمَرِ", "Meccan", 75, emptyList()),
        Surah(40, "Ghafir", "سُورَةُ غَافِرٍ", "Meccan", 85, emptyList()),
        Surah(41, "Fussilat", "سُورَةُ فُصِّلَتۡ", "Meccan", 54, emptyList()),
        Surah(42, "Ash-Shura", "سُورَةُ الشُّورَىٰ", "Meccan", 53, emptyList()),
        Surah(43, "Az-Zukhruf", "سُورَةُ الزُّخۡرُفِ", "Meccan", 89, emptyList()),
        Surah(44, "Ad-Dukhaan", "سُورَةُ الدُّخَانِ", "Meccan", 59, emptyList()),
        Surah(45, "Al-Jaathiya", "سُورَةُ الجَاثِيَةِ", "Meccan", 37, emptyList()),
        Surah(46, "Al-Ahqaf", "سُورَةُ الأَحۡقَافِ", "Meccan", 35, emptyList()),
        Surah(47, "Muhammad", "سُورَةُ مُحَمَّدٍ", "Medinan", 38, emptyList()),
        Surah(48, "Al-Fath", "سُورَةُ الفَتۡحِ", "Medinan", 29, emptyList()),
        Surah(49, "Al-Hujuraat", "سُورَةُ الحُجُرَاتِ", "Medinan", 18, emptyList()),
        Surah(50, "Qaaf", "سُورَةُ قٓ", "Meccan", 45, emptyList()),
        Surah(51, "Adh-Dhaariyat", "سُورَةُ الذَّارِيَاتِ", "Meccan", 60, emptyList()),
        Surah(52, "At-Tur", "سُورَةُ الطُّورِ", "Meccan", 49, emptyList()),
        Surah(53, "An-Najm", "سُورَةُ النَّجۡمِ", "Meccan", 62, emptyList()),
        Surah(54, "Al-Qamar", "سُورَةُ القَمَرِ", "Meccan", 55, emptyList()),
        Surah(55, "Ar-Rahmaan", "سُورَةُ الرَّحۡمَٰن", "Medinan", 78, emptyList()),
        Surah(56, "Al-Waaqia", "سُورَةُ الوَاقِعَةِ", "Meccan", 96, emptyList()),
        Surah(57, "Al-Hadid", "سُورَةُ الحَدِيدِ", "Medinan", 29, emptyList()),
        Surah(58, "Al-Mujaadila", "سُورَةُ المُجَادلَةِ", "Medinan", 22, emptyList()),
        Surah(59, "Al-Hashr", "سُورَةُ الحَشۡرِ", "Medinan", 24, emptyList()),
        Surah(60, "Al-Mumtahana", "سُورَةُ المُمۡتَحنَةِ", "Medinan", 13, emptyList()),
        Surah(61, "As-Saff", "سُورَةُ الصَّفِّ", "Medinan", 14, emptyList()),
        Surah(62, "Al-Jumu'a", "سُورَةُ الجُمُعَةِ", "Medinan", 11, emptyList()),
        Surah(63, "Al-Munaafiqoon", "سُورَةُ المُنَافِقُونَ", "Medinan", 11, emptyList()),
        Surah(64, "At-Taghaabun", "سُورَةُ التَّغَابُنِ", "Medinan", 18, emptyList()),
        Surah(65, "At-Talaaq", "سُورَةُ الطَّلَاقِ", "Medinan", 12, emptyList()),
        Surah(66, "At-Tahrim", "سُورَةُ التَّحۡرِيمِ", "Medinan", 12, emptyList()),
        Surah(67, "Al-Mulk", "سُورَةُ المُلۡكِ", "Meccan", 30, emptyList()),
        Surah(68, "Al-Qalam", "سُورَةُ القَلَمِ", "Meccan", 52, emptyList()),
        Surah(69, "Al-Haaqqa", "سُورَةُ الحَاقَّةِ", "Meccan", 52, emptyList()),
        Surah(70, "Al-Ma'aarij", "سُورَةُ المَعَارِجِ", "Meccan", 44, emptyList()),
        Surah(71, "Nooh", "سُورَةُ نُوحٍ", "Meccan", 28, emptyList()),
        Surah(72, "Al-Jinn", "سُورَةُ الجِنِّ", "Meccan", 28, emptyList()),
        Surah(73, "Al-Muzzammil", "سُورَةُ المُزَّمِّلِ", "Meccan", 20, emptyList()),
        Surah(74, "Al-Muddaththir", "سُورَةُ المُدَّثِّرِ", "Meccan", 56, emptyList()),
        Surah(75, "Al-Qiyaama", "سُورَةُ القِيَامَةِ", "Meccan", 40, emptyList()),
        Surah(76, "Al-Insaan", "سُورَةُ الإِنسَانِ", "Medinan", 31, emptyList()),
        Surah(77, "Al-Mursalaat", "سُورَةُ المُرۡسَلَاتِ", "Meccan", 50, emptyList()),
        Surah(78, "An-Naba", "سُورَةُ النَّبَإِ", "Meccan", 40, emptyList()),
        Surah(79, "An-Naazi'aat", "سُورَةُ النَّازِعَاتِ", "Meccan", 46, emptyList()),
        Surah(80, "Abasa", "سُورَةُ عَبَسَ", "Meccan", 42, emptyList()),
        Surah(81, "At-Takwir", "سُورَةُ التَّكۡوِيرِ", "Meccan", 29, emptyList()),
        Surah(82, "Al-Infitaar", "سُورَةُ الانفِطَارِ", "Meccan", 19, emptyList()),
        Surah(83, "Al-Mutaffifin", "سُورَةُ المُطَفِّفِينَ", "Meccan", 36, emptyList()),
        Surah(84, "Al-Inshiqaaq", "سُورَةُ الانشِقَاقِ", "Meccan", 25, emptyList()),
        Surah(85, "Al-Burooj", "سُورَةُ البُرُوجِ", "Meccan", 22, emptyList()),
        Surah(86, "At-Taariq", "سُورَةُ الطَّارِقِ", "Meccan", 17, emptyList()),
        Surah(87, "Al-A'laa", "سُورَةُ الأَعۡلَىٰ", "Meccan", 19, emptyList()),
        Surah(88, "Al-Ghaashiya", "سُورَةُ الغَاشِيَةِ", "Meccan", 26, emptyList()),
        Surah(89, "Al-Fajr", "سُورَةُ الفَجۡرِ", "Meccan", 30, emptyList()),
        Surah(90, "Al-Balad", "سُورَةُ البَلَدِ", "Meccan", 20, emptyList()),
        Surah(91, "Ash-Shams", "سُورَةُ الشَّمۡسِ", "Meccan", 15, emptyList()),
        Surah(92, "Al-Lail", "سُورَةُ اللَّيۡلِ", "Meccan", 21, emptyList()),
        Surah(93, "Ad-Dhuhaa", "سُورَةُ الضُّحَىٰ", "Meccan", 11, emptyList()),
        Surah(94, "Ash-Sharh", "سُورَةُ الشَّرۡحِ", "Meccan", 8, emptyList()),
        Surah(95, "At-Tin", "سُورَةُ التِّينِ", "Meccan", 8, emptyList()),
        Surah(96, "Al-Alaq", "سُورَةُ العَلَقِ", "Meccan", 19, emptyList()),
        Surah(97, "Al-Qadr", "سُورَةُ القَدۡرِ", "Meccan", 5, emptyList()),
        Surah(98, "Al-Bayyina", "سُورَةُ البَيِّنَةِ", "Medinan", 8, emptyList()),
        Surah(99, "Az-Zalzala", "سُورَةُ الزَّلۡزَلَةِ", "Medinan", 8, emptyList()),
        Surah(100, "Al-Aadiyaat", "سُورَةُ العَادِيَاتِ", "Meccan", 11, emptyList()),
        Surah(101, "Al-Qaari'a", "سُورَةُ القَارِعَةِ", "Meccan", 11, emptyList()),
        Surah(102, "At-Takaathur", "سُورَةُ التَّكَاثُرِ", "Meccan", 8, emptyList()),
        Surah(103, "Al-Asr", "سُورَةُ العَصۡرِ", "Meccan", 3, emptyList()),
        Surah(104, "Al-Humaza", "سُورَةُ الهُمَزَةِ", "Meccan", 9, emptyList()),
        Surah(105, "Al-Fil", "سُورَةُ الفِيلِ", "Meccan", 5, emptyList()),
        Surah(106, "Quraish", "سُورَةُ قُرَيۡشٍ", "Meccan", 4, emptyList()),
        Surah(107, "Al-Maa'un", "سُورَةُ المَاعُونِ", "Meccan", 7, emptyList()),
        Surah(108, "Al-Kawthar", "سُورَةُ الكَوۡثَرِ", "Meccan", 3, emptyList()),
        Surah(109, "Al-Kaafiroon", "سُورَةُ الكَافِرُونَ", "Meccan", 6, emptyList()),
        Surah(110, "An-Nasr", "سُورَةُ النَّصۡرِ", "Medinan", 3, emptyList()),
        Surah(111, "Al-Masad", "سُورَةُ المَسَدِ", "Meccan", 5, emptyList()),
        Surah(112, "Al-Ikhlaas", "سُورَةُ الإِخۡلَاصِ", "Meccan", 4, emptyList()),
        Surah(113, "Al-Falaq", "سُورَةُ الفَلَقِ", "Meccan", 5, emptyList()),
        Surah(114, "An-Naas", "سُورَةُ النَّاسِ", "Meccan", 6, emptyList())
    )
}
