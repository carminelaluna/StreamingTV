package dev.vixclient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.ui.PlayerView
import dev.vixclient.player.PlayerFactory
import dev.vixclient.vm.PlayerViewModel
import javax.inject.Inject

@Composable
fun PlayerScreen(
    titleId: Long,
    episodeId: Long?,
    name: String,
    image: String,
    onBack: () -> Unit,
    vm: PlayerViewModel = hiltViewModel()
) {
    val ctx = LocalContext.current
    val handle by vm.handle.collectAsState()
    val error by vm.error.collectAsState()
    val startMs by vm.startMs.collectAsState()
    val serverIndex by vm.serverIndex.collectAsState()
    val factory = remember { PlayerFactory() }

    var player by remember { mutableStateOf<androidx.media3.exoplayer.ExoPlayer?>(null) }

    DisposableEffect(handle?.masterUrl) {
        val h = handle ?: return@DisposableEffect onDispose { }
        val p = factory.build(ctx, h.masterUrl, startMs)
        player = p
        onDispose {
            vm.save(p.currentPosition, p.duration.coerceAtLeast(0))
            p.release()
            player = null
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        player?.let { p ->
            AndroidView(
                factory = { c -> PlayerView(c).apply { this.player = p; useController = true } },
                modifier = Modifier.fillMaxSize()
            )
        }
        if (error != null) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(error!!, color = Color(0xFFFF6B6B))
                Spacer(Modifier.height(12.dp))
                FocusButton("Riprova") { vm.resolve() }
                Spacer(Modifier.height(8.dp))
                FocusButton("Indietro", onBack)
            }
        }
        Row(Modifier.align(Alignment.TopEnd).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            handle?.servers?.forEachIndexed { i, s ->
                FocusButton(if (i == serverIndex) "● ${s.name}" else s.name) { vm.switchServer(i) }
            }
        }
    }
}