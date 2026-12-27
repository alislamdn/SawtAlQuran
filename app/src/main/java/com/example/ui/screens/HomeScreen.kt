package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.QuranRepository
import com.example.data.Surah
import com.example.ui.components.AlIslamBadge

@Composable
fun HomeScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedSurah by remember { mutableStateOf<Surah?>(null) }

    val activeAudio = QuranRepository.activeAudioTitle
    val isPlaying = QuranRepository.isAudioPlaying

    // Infinite transition for animated waveform visualizer
    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val anim1 by infiniteTransition.animateFloat(
        initialValue = 0.3f, targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Reverse),
        label = "w1"
    )
    val anim2 by infiniteTransition.animateFloat(
        initialValue = 0.8f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(300, easing = LinearEasing), RepeatMode.Reverse),
        label = "w2"
    )
    val anim3 by infiniteTransition.animateFloat(
        initialValue = 0.5f, targetValue = 0.9f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "w3"
    )

    if (selectedSurah != null) {
        SurahDetailScreen(
            surah = selectedSurah!!,
            onBack = { selectedSurah = null }
        )
    } else {
        Scaffold(
            bottomBar = {
                Column {
                    // Persistent Floating Mini-Player with Dynamic Waveform Visualizer
                    if (activeAudio != null) {
                        Surface(
                            tonalElevation = 12.dp,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Now Playing: $activeAudio",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = "Reciter: ${QuranRepository.reciters.find { it.id == QuranRepository.defaultReciterId }?.name ?: "Sheikh Yasser Al-Dosari"}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                        )
                                    }

                                    // Dynamic Audio Waveform Visualizer
                                    if (isPlaying) {
                                        val barColor = MaterialTheme.colorScheme.secondary
                                        Canvas(modifier = Modifier.width(36.dp).height(24.dp)) {
                                            val barWidth = 4.dp.toPx()
                                            val spacing = 3.dp.toPx()
                                            val heights = listOf(anim1, anim2, anim3, anim2)
                                            heights.forEachIndexed { index, mult ->
                                                val x = index * (barWidth + spacing)
                                                val h = size.height * mult
                                                drawLine(
                                                    color = barColor,
                                                    start = Offset(x, size.height),
                                                    end = Offset(x, size.height - h),
                                                    strokeWidth = barWidth
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }

                                    IconButton(onClick = {
                                        QuranRepository.isAudioPlaying = !isPlaying
                                    }) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Play/Pause Mini Player",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { QuranRepository.audioProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surface
                                )
                            }
                        }
                    }

                    // Bottom Navigation Bar
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Dashboard") },
                            label = { Text("Home") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Icon(imageVector = Icons.Default.Book, contentDescription = "Quran") },
                            label = { Text("Quran") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = { Icon(imageVector = Icons.Default.RecordVoiceOver, contentDescription = "Reciters") },
                            label = { Text("Reciters") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Icon(imageVector = Icons.Default.GraphicEq, contentDescription = "Studio") },
                            label = { Text("Studio") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 4,
                            onClick = { selectedTab = 4 },
                            icon = { Icon(imageVector = Icons.Default.Psychology, contentDescription = "Mistakes") },
                            label = { Text("Mistakes") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == 5,
                            onClick = { selectedTab = 5 },
                            icon = { Icon(imageVector = Icons.Default.Videocam, contentDescription = "Videos") },
                            label = { Text("Videos") }
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        onNavigateTab = { tab -> selectedTab = tab },
                        onSelectSurah = { surah -> selectedSurah = surah }
                    )
                    1 -> QuranReaderScreen(onSurahClick = { surah -> selectedSurah = surah })
                    2 -> RecitersScreen()
                    3 -> StudioScreen()
                    4 -> MistakeCatchingScreen()
                    5 -> VideosScreen()
                }

                // Bottom Right Made By Al-Islam MD badge
                AlIslamBadge(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                )
            }
        }
    }
}
