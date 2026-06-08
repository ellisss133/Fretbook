package com.fretbook.app.ui.practice

import android.view.LayoutInflater
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Lyrics
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fretbook.app.R
import com.fretbook.app.service.MetronomeService
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    songId: Long,
    onBack: () -> Unit,
    viewModel: PracticeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isRunning by MetronomeService.isRunning.collectAsStateWithLifecycle()

    LaunchedEffect(songId) { viewModel.load(songId) }
    LaunchedEffect(Unit) { MetronomeService.preload(context) }
    LaunchedEffect(state.bpm) {
        if (MetronomeService.isRunning.value) {
            MetronomeService.start(context, state.bpm)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.title.ifBlank { stringResource(R.string.practice_title) }, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = {
                        MetronomeService.stop(context)
                        onBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AndroidView(
                        factory = { ctx ->
                            LayoutInflater.from(ctx).inflate(R.layout.view_pendulum, null)
                        },
                        update = { layout ->
                            val pendulum = layout.findViewById<PendulumView>(R.id.pendulum)
                            pendulum.setBpm(state.bpm)
                            pendulum.setRunning(isRunning)
                        },
                        modifier = Modifier.fillMaxWidth().height(170.dp)
                    )

                    Text(
                        "${state.bpm}",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "BPM",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FilledTonalIconButton(onClick = { viewModel.changeBpm(-1) }) { Text("−") }
                        FilledTonalIconButton(onClick = { viewModel.changeBpm(-5) }) { Text("−5") }

                        Button(
                            onClick = {
                                if (isRunning) MetronomeService.stop(context)
                                else MetronomeService.start(context, state.bpm)
                            },
                            modifier = Modifier.height(52.dp)
                        ) {
                            Icon(
                                if (isRunning) Icons.Default.Close else Icons.Default.PlayArrow,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isRunning) stringResource(R.string.stop) else stringResource(R.string.start))
                        }

                        FilledTonalIconButton(onClick = { viewModel.changeBpm(+5) }) { Text("+5") }
                        FilledTonalIconButton(onClick = { viewModel.changeBpm(+1) }) { Text("+") }
                    }
                }
            }

            var autoScroll by remember { mutableStateOf(false) }
            var scrollSpeed by remember { mutableFloatStateOf(1f) }
            val lyricsScroll = rememberScrollState()
            val scope = rememberCoroutineScope()

            LaunchedEffect(autoScroll, scrollSpeed) {
                while (autoScroll && isActive) {
                    if (lyricsScroll.value >= lyricsScroll.maxValue) { autoScroll = false; break }
                    lyricsScroll.animateScrollBy(
                        2f * scrollSpeed,
                        animationSpec = tween(16, easing = LinearEasing)
                    )
                }
            }

            Card(
                Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(Modifier.padding(16.dp).fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Outlined.Lyrics, contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(stringResource(R.string.lyrics), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = {
                            autoScroll = false
                            scope.launch { lyricsScroll.animateScrollTo(0) }
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.to_start))
                        }
                        FilterChip(
                            selected = autoScroll,
                            onClick = { autoScroll = !autoScroll },
                            label = { Text(if (autoScroll) stringResource(R.string.scroll_on) else stringResource(R.string.scroll)) }
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.speed), style = MaterialTheme.typography.labelMedium)
                        Slider(
                            value = scrollSpeed,
                            onValueChange = { scrollSpeed = it },
                            valueRange = 0.5f..3f,
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                        )
                        Text("${"%.1f".format(scrollSpeed)}x", style = MaterialTheme.typography.labelMedium)
                    }

                    Text(
                        state.lyrics.ifBlank { stringResource(R.string.lyrics_empty) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(lyricsScroll)
                            .padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}