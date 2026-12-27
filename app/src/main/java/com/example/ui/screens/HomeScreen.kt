package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranRepository
import com.example.data.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL

// ---------- audio engine: pitch / speed / echo(reverb) / bass / treble / volume ----------
object SawtAudio {
    private var player: MediaPlayer? = null
    private var reverb: PresetReverb? = null
    private var eq: Equalizer? = null
    var onDone: (() -> Unit)? = null

    fun play(url: String, title: String) {
        stop()
        QuranRepository.activeAudioTitle = title
        QuranRepository.isAudioPlaying = true
        player = MediaPlayer().apply {
            setDataSource(url)
            setOnPreparedListener { applyFx(); it.start() }
            setOnCompletionListener { QuranRepository.isAudioPlaying = false; onDone?.invoke() }
            setOnErrorListener { _, _, _ -> QuranRepository.isAudioPlaying = false; true }
            prepareAsync()
        }
    }
    fun applyFx() {
        val p = player ?: return
        try { p.playbackParams = PlaybackParams().setSpeed(QuranRepository.speedLevel).setPitch(QuranRepository.pitchLevel) } catch (_: Exception) {}
        try { p.setVolume(QuranRepository.volumeLevel, QuranRepository.volumeLevel) } catch (_: Exception) {}
        try {
            if (reverb == null) reverb = PresetReverb(0, p.audioSessionId).apply { preset = PresetReverb.PRESET_LARGEHALL }
            reverb?.enabled = QuranRepository.echoLevel > 0.02f
            p.attachAuxEffect(reverb!!.id); p.setAuxEffectSendLevel(QuranRepository.echoLevel)
        } catch (_: Exception) {}
        try {
            if (eq == null) eq = Equalizer(0, p.audioSessionId)
            eq?.enabled = true
            val bands = eq!!.numberOfBands.toInt()
            for (i in 0 until bands) {
                val level = if (i < bands / 2) QuranRepository.bassLevel else QuranRepository.trebleLevel
                eq!!.setBandLevel(i.toShort(), ((level - 0.5f) * 2400).toInt().toShort())
            }
        } catch (_: Exception) {}
    }
    fun toggle() {
        val p = player ?: return
        if (p.isPlaying) { p.pause(); QuranRepository.isAudioPlaying = false }
        else { p.start(); QuranRepository.isAudioPlaying = true }
    }
    fun stop() {
        try { player?.release() } catch (_: Exception) {}
        try { reverb?.release() } catch (_: Exception) {}
        try { eq?.release() } catch (_: Exception) {}
        player = null; reverb = null; eq = null
        QuranRepository.isAudioPlaying = false
    }
}

data class ChannelVideo(val id: String, val title: String, val channel: String, val seconds: Int)
data class MushafAyah(val number: Int, val arabic: String, val translation: String)

suspend fun fetchText(url: String): String = withContext(Dispatchers.IO) { URL(url).readText() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    var tab by remember { mutableIntStateOf(0) }
    var setupDone by remember { mutableStateOf(prefs.getBoolean("setupDone", false)) }

    LaunchedEffect(Unit) {
        QuranRepository.defaultYouTubeChannel = prefs.getString("defChannel", "SimpleQuran") ?: "SimpleQuran"
        if (QuranRepository.youtubeChannels.none { it == QuranRepository.defaultYouTubeChannel })
            QuranRepository.defaultYouTubeChannel = "SimpleQuran"
        QuranRepository.defaultReciterId = prefs.getString("defReciter", "dosari") ?: "dosari"
    }

    if (!setupDone) {
        SetupScreen(onDone = { ch, rec ->
            prefs.edit().putBoolean("setupDone", true).putString("defChannel", ch).putString("defReciter", rec).apply()
            QuranRepository.defaultYouTubeChannel = ch; QuranRepository.defaultReciterId = rec; setupDone = true
        })
        return
    }

    Scaffold(bottomBar = {
        Column {
            if (QuranRepository.activeAudioTitle != null) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Now Playing: ${QuranRepository.activeAudioTitle}", Modifier.weight(1f), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { SawtAudio.toggle() }) {
                            Icon(if (QuranRepository.isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause")
                        }
                        IconButton(onClick = { SawtAudio.stop(); QuranRepository.activeAudioTitle = null }) {
                            Icon(Icons.Default.Close, "Stop")
                        }
                    }
                }
            }
            NavigationBar {
                val pages = listOf("Home" to Icons.Default.Home, "Channels" to Icons.Default.OndemandVideo,
                    "Mushaf" to Icons.Default.MenuBook, "Listen" to Icons.Default.Headphones,
                    "Favorites" to Icons.Default.Star, "Settings" to Icons.Default.Settings)
                pages.forEachIndexed { i, (label, icon) ->
                    NavigationBarItem(selected = tab == i, onClick = { tab = i },
                        icon = { Icon(icon, label) }, label = { Text(label, fontSize = 10.sp) })
                }
            }
        }
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                0 -> HomePage { tab = it }
                1 -> ChannelsPage()
                2 -> MushafPage()
                3 -> ListenPage()
                4 -> FavoritesPage()
                else -> SettingsPage(onResetSetup = { setupDone = false })
            }
        }
    }
}

@Composable
fun SetupScreen(onDone: (String, String) -> Unit) {
    var step by remember { mutableIntStateOf(0) }
    var channel by remember { mutableStateOf("SimpleQuran") }
    var reciter by remember { mutableStateOf("dosari") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        // Top header: Back / Next always top-right, visible on every step
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("SawtAlQuran", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Setup ${step + 1} of 3", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (step > 0) OutlinedButton(onClick = { step-- }) { Text("Back") }
            Spacer(Modifier.width(8.dp))
            Button(onClick = { if (step < 2) step++ else onDone(channel, reciter) }) {
                Text(if (step < 2) "Next" else "Start")
            }
        }
        Spacer(Modifier.height(16.dp))
        when (step) {
            0 -> {
                Text("Assalamu alaikum. Choose your default YouTube channel.", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                LazyColumn(Modifier.weight(1f)) { items(QuranRepository.channels) { ch ->
                    ListItem(headlineContent = { Text(ch.name) }, supportingContent = { Text("${ch.handle} - ${ch.videoCount} videos") },
                        trailingContent = { if (channel == ch.name) Icon(Icons.Default.Check, null) },
                        modifier = Modifier.clickable { channel = ch.name })
                } }
            }
            1 -> {
                Text("Choose your default reciter.", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                LazyColumn(Modifier.weight(1f)) { items(QuranRepository.reciters) { r ->
                    ListItem(headlineContent = { Text(r.name) }, supportingContent = { Text("${r.style} - ${r.country}") },
                        trailingContent = { if (reciter == r.id) Icon(Icons.Default.Check, null) },
                        modifier = Modifier.clickable { reciter = r.id })
                } }
            }
            else -> Column(Modifier.weight(1f)) { Text("Your defaults are saved on this device. You can change them anytime in Settings.\n\nDefault channel: $channel\nDefault reciter: ${QuranRepository.reciters.first { it.id == reciter }.name}", fontSize = 16.sp) }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) OutlinedButton(onClick = { step-- }, Modifier.weight(1f)) { Text("Back") }
            Button(onClick = { if (step < 2) step++ else onDone(channel, reciter) }, Modifier.weight(1f)) {
                Text(if (step < 2) "Next" else "Start Listening")
            }
        }
    }
}

@Composable
fun HomePage(go: (Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("SawtAlQuran", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Listen through our side. Default channel: ${QuranRepository.defaultYouTubeChannel}", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item { Card(Modifier.fillMaxWidth().clickable { go(2) }) { Column(Modifier.padding(16.dp)) {
            Text("Our Mushaf", fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("114 surahs, tap an ayah to listen with highlight.") } } }
        item { Card(Modifier.fillMaxWidth().clickable { go(1) }) { Column(Modifier.padding(16.dp)) {
            Text("Channels - 9,010 videos", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(QuranRepository.youtubeChannels.joinToString(", ")) } } }
        item { Card(Modifier.fillMaxWidth().clickable { go(3) }) { Column(Modifier.padding(16.dp)) {
            Text("Listen + Sound Studio", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text("13 reciters. Pitch, echo, speed, bass, treble, volume.") } } }
        item { Text("Made by Al-Islam MD", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelsPage() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    var channel by remember { mutableStateOf(QuranRepository.defaultYouTubeChannel) }
    var query by remember { mutableStateOf("") }
    var all by remember { mutableStateOf<List<ChannelVideo>>(emptyList()) }
    var status by remember { mutableStateOf("Loading all channel videos...") }
    var shown by remember { mutableIntStateOf(60) }
    var favs by remember { mutableStateOf(prefs.getStringSet("favVideos", emptySet()) ?: emptySet()) }

    LaunchedEffect(Unit) {
        try {
            val root = JSONObject(fetchText(QuranRepository.VIDEOS_JSON_URL))
            val list = mutableListOf<ChannelVideo>()
            for (ch in QuranRepository.youtubeChannels) {
                val arr: JSONArray = root.optJSONArray(ch) ?: continue
                for (i in 0 until arr.length()) {
                    val v = arr.getJSONArray(i)
                    list.add(ChannelVideo(v.getString(0), v.getString(1), ch, v.optInt(3)))
                }
            }
            all = list; status = "${list.size} videos loaded"
        } catch (e: Exception) {
            all = QuranRepository.recitationVideos.map { ChannelVideo(it.id, it.title, it.channel, 0) }
            status = "Offline: showing bundled videos. Connect to load all 9,010."
        }
    }
    val filtered = all.filter { it.channel == channel && (query.isBlank() || it.title.contains(query, true)) }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Channels", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(status, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuranRepository.channels) { ch ->
                FilterChip(selected = channel == ch.name, onClick = { channel = ch.name; shown = 60 },
                    label = { Text("${ch.name} (${ch.videoCount})") })
            }
        }
        OutlinedTextField(query, { query = it; shown = 60 }, label = { Text("Search videos") }, modifier = Modifier.fillMaxWidth())
        Text("${filtered.size} videos in $channel", fontSize = 12.sp)
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filtered.take(shown)) { v ->
                Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).clickable {
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${v.id}")))
                        prefs.edit().putString("lastVideo", "${v.id}|${v.title}").apply()
                    }) {
                        Text(v.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${v.channel}" + if (v.seconds > 0) " - ${v.seconds / 60}:${(v.seconds % 60).toString().padStart(2, '0')}" else "",
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = {
                        val key = "${v.id}|${v.title}|${v.channel}"
                        favs = if (key in favs) favs - key else favs + key
                        prefs.edit().putStringSet("favVideos", favs).apply()
                    }) { Icon(if (favs.any { it.startsWith(v.id + "|") }) Icons.Default.Star else Icons.Default.StarBorder, "Favorite") }
                } }
            }
            if (filtered.size > shown) item {
                Button(onClick = { shown += 60 }, Modifier.fillMaxWidth()) { Text("Load more (${filtered.size - shown} left)") }
            }
        }
    }
}

@Composable
fun MushafPage() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    var surah by remember { mutableStateOf<Surah?>(null) }
    var query by remember { mutableStateOf("") }
    if (surah == null) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("Mushaf", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            prefs.getString("lastRead", null)?.let { Text("Last read: $it", fontSize = 12.sp) }
            OutlinedTextField(query, { query = it }, label = { Text("Search surah") }, modifier = Modifier.fillMaxWidth())
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranRepository.allSurahs.filter {
                    query.isBlank() || it.englishName.contains(query, true) || it.number.toString() == query
                }) { s ->
                    Card(Modifier.fillMaxWidth().clickable { surah = s }) { Row(Modifier.padding(14.dp)) {
                        Text("${s.number}. ${s.englishName}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text("${s.arabicName}  ${s.numberOfAyahs} ayat")
                    } }
                }
            }
        }
    } else {
        MushafReader(surah!!) { surah = null }
    }
}

@Composable
fun MushafReader(surah: Surah, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    var ayahs by remember { mutableStateOf<List<MushafAyah>>(emptyList()) }
    var status by remember { mutableStateOf("Loading surah...") }
    var current by remember { mutableIntStateOf(0) }
    var showTranslation by remember { mutableStateOf(true) }
    var fontSize by remember { mutableFloatStateOf(26f) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    fun playAyah(n: Int) {
        if (n < 1 || n > surah.numberOfAyahs) return
        current = n
        prefs.edit().putString("lastRead", "${surah.englishName} ayah $n").apply()
        SawtAudio.onDone = { if (n < surah.numberOfAyahs) playAyah(n + 1) }
        SawtAudio.play(QuranRepository.ayahAudioUrl(QuranRepository.defaultReciterId, surah.number, n),
            "${surah.englishName} ayah $n")
        scope.launch { listState.animateScrollToItem((n - 1).coerceAtLeast(0)) }
    }

    LaunchedEffect(surah.number) {
        try {
            val root = JSONObject(fetchText(
                "https://api.alquran.cloud/v1/surah/${surah.number}/editions/quran-uthmani,en.sahih"))
            val data = root.getJSONArray("data")
            val ar = data.getJSONObject(0).getJSONArray("ayahs")
            val en = data.getJSONObject(1).getJSONArray("ayahs")
            ayahs = (0 until ar.length()).map { i ->
                MushafAyah(ar.getJSONObject(i).getInt("numberInSurah"),
                    ar.getJSONObject(i).getString("text"), en.getJSONObject(i).getString("text"))
            }
            status = ""
        } catch (e: Exception) { status = "Could not load. Check internet and reopen." }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { SawtAudio.stop(); onBack() }) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("${surah.number}. ${surah.englishName}", Modifier.weight(1f), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { if (current > 1) playAyah(current - 1) }) { Icon(Icons.Default.SkipPrevious, "Prev") }
            IconButton(onClick = { if (current == 0) playAyah(1) else SawtAudio.toggle() }) {
                Icon(if (QuranRepository.isAudioPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play") }
            IconButton(onClick = { playAyah(if (current == 0) 1 else current + 1) }) { Icon(Icons.Default.SkipNext, "Next") }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Translation", Modifier.weight(1f)); Switch(showTranslation, { showTranslation = it })
            Text("A"); Slider(fontSize, { fontSize = it }, valueRange = 18f..40f, modifier = Modifier.weight(1f))
        }
        if (status.isNotEmpty()) Text(status)
        LazyColumn(state = listState, verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.background(Color(0xFFF3E8CF), RoundedCornerShape(12.dp)).padding(10.dp)) {
            items(ayahs) { a ->
                val active = a.number == current
                Column(Modifier.fillMaxWidth()
                    .background(if (active) Color(0xFFE3B959) else Color.Transparent, RoundedCornerShape(8.dp))
                    .clickable { playAyah(a.number) }.padding(10.dp)) {
                    Text("${a.arabic}  \uFD3F${a.number}\uFD3E", fontSize = fontSize.sp,
                        color = Color(0xFF1E2A26), textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                    if (showTranslation) Text("${a.number}. ${a.translation}", fontSize = 14.sp, color = Color(0xFF33413B))
                }
            }
        }
    }
}

@Composable
fun SoundSliders() {
    @Composable fun row(label: String, value: Float, range: ClosedFloatingPointRange<Float>, set: (Float) -> Unit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.width(80.dp), fontSize = 13.sp)
            Slider(value, { set(it); SawtAudio.applyFx() }, valueRange = range, modifier = Modifier.weight(1f))
            Text(String.format("%.2f", value), fontSize = 12.sp)
        }
    }
    row("Volume", QuranRepository.volumeLevel, 0f..1f) { QuranRepository.volumeLevel = it }
    row("Pitch", QuranRepository.pitchLevel, 0.5f..1.5f) { QuranRepository.pitchLevel = it }
    row("Echo", QuranRepository.echoLevel, 0f..1f) { QuranRepository.echoLevel = it; QuranRepository.reverbLevel = it }
    row("Speed", QuranRepository.speedLevel, 0.5f..1.5f) { QuranRepository.speedLevel = it }
    row("Bass", QuranRepository.bassLevel, 0f..1f) { QuranRepository.bassLevel = it }
    row("Treble", QuranRepository.trebleLevel, 0f..1f) { QuranRepository.trebleLevel = it }
    Text("Pitch/echo apply to built-in audio. YouTube blocks them inside its player.",
        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListenPage() {
    var surahNum by remember { mutableIntStateOf(36) }
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Listen", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Default reciter", fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(QuranRepository.reciters) { r ->
                FilterChip(selected = QuranRepository.defaultReciterId == r.id,
                    onClick = { QuranRepository.defaultReciterId = r.id }, label = { Text(r.name.removePrefix("Sheikh ")) })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Surah: ${QuranRepository.allSurahs[surahNum - 1].englishName}", fontWeight = FontWeight.Bold)
        Slider(surahNum.toFloat(), { surahNum = it.toInt().coerceIn(1, 114) }, valueRange = 1f..114f, steps = 112)
        Button(onClick = {
            val s = QuranRepository.allSurahs[surahNum - 1]
            var n = 1
            fun next() {
                if (n > s.numberOfAyahs) return
                SawtAudio.onDone = { n++; next() }
                SawtAudio.play(QuranRepository.ayahAudioUrl(QuranRepository.defaultReciterId, s.number, n),
                    "${s.englishName} ayah $n")
            }
            next()
        }, Modifier.fillMaxWidth()) { Text("Play Surah (ayah by ayah)") }
        Spacer(Modifier.height(12.dp))
        Text("All Sounds", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        SoundSliders()
    }
}

@Composable
fun FavoritesPage() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    val favs = (prefs.getStringSet("favVideos", emptySet()) ?: emptySet()).sorted()
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Text("Favorites", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        prefs.getString("lastVideo", null)?.let { Text("Continue watching: ${it.substringAfter("|")}", fontSize = 13.sp) }
        prefs.getString("lastRead", null)?.let { Text("Last read: $it", fontSize = 13.sp) }
        if (favs.isEmpty()) Text("Tap the star on any video in Channels to save it here.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(favs) { f ->
                val parts = f.split("|")
                Card(Modifier.fillMaxWidth().clickable {
                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${parts[0]}")))
                }) { Column(Modifier.padding(12.dp)) {
                    Text(parts.getOrElse(1) { f }, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(parts.getOrElse(2) { "" }, fontSize = 12.sp)
                } }
            }
        }
    }
}

@Composable
fun SettingsPage(onResetSetup: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("sawt", Context.MODE_PRIVATE) }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Settings", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
        item { Text("Default YouTube Channel", fontWeight = FontWeight.Bold) }
        items(QuranRepository.channels) { ch ->
            ListItem(headlineContent = { Text(ch.name) }, supportingContent = { Text(ch.handle) },
                trailingContent = { if (QuranRepository.defaultYouTubeChannel == ch.name) Icon(Icons.Default.Check, null) },
                modifier = Modifier.clickable {
                    QuranRepository.defaultYouTubeChannel = ch.name
                    prefs.edit().putString("defChannel", ch.name).apply()
                })
        }
        item { Text("Default Reciter", fontWeight = FontWeight.Bold) }
        items(QuranRepository.reciters) { r ->
            ListItem(headlineContent = { Text(r.name) }, supportingContent = { Text("${r.style} - ${r.country}") },
                trailingContent = { if (QuranRepository.defaultReciterId == r.id) Icon(Icons.Default.Check, null) },
                modifier = Modifier.clickable {
                    QuranRepository.defaultReciterId = r.id
                    prefs.edit().putString("defReciter", r.id).apply()
                })
        }
        item { Text("All Sounds", fontSize = 18.sp, fontWeight = FontWeight.Bold); SoundSliders() }
        item { Button(onClick = {
            prefs.edit().putBoolean("setupDone", false).apply(); onResetSetup()
        }, Modifier.fillMaxWidth()) { Text("Run Setup Again") } }
        item { Text("SawtAlQuran v2.0 - Made by Al-Islam MD", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
    }
}
