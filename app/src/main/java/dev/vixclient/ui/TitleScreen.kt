package dev.vixclient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.vixclient.vm.TitleViewModel

@Composable
fun TitleScreen(
    titleId: Long,
    titleName: String,
    onPlay: (Long?, String, String) -> Unit,
    onBack: () -> Unit,
    vm: TitleViewModel = hiltViewModel()
) {
    val episodes by vm.episodes.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.Black).padding(24.dp)) {
        FocusButton("Indietro", onBack)
        Spacer(Modifier.height(16.dp))
        Text(titleName, color = Color.White, fontSize = 28.sp)
        Spacer(Modifier.height(16.dp))

        if (loading) {
            Text("Caricamento…", color = Color.Gray)
        } else {
            error?.let { Text(it, color = Color(0xFFFF6B6B), fontSize = 12.sp) }
            if (episodes.isEmpty()) {
                FocusButton("Riproduci") { onPlay(null, titleName, "") }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(episodes, key = { it.id }) { ep ->
                        FocusButton(ep.label) { onPlay(ep.id, titleName, "") }
                    }
                }
            }
        }
    }
}
