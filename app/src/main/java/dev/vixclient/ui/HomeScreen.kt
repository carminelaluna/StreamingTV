package dev.vixclient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import dev.vixclient.data.local.ProgressEntity
import dev.vixclient.domain.Title
import dev.vixclient.vm.HomeViewModel

@Composable
fun HomeScreen(
    onOpenTitle: (Title) -> Unit,
    onOpenResume: (ProgressEntity) -> Unit,
    onSettings: () -> Unit,
    vm: HomeViewModel = hiltViewModel()
) {
    val state by vm.state.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.Black).padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("VixClient", color = Color(0xFFE50914), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            FocusButton("Impostazioni", onSettings)
        }

        if (state.loading) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Caricamento…", color = Color.Gray) }
            return@Column
        }
        state.error?.let { err ->
            Box(Modifier.fillMaxSize(), Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(err, color = Color(0xFFFF6B6B))
                    Spacer(Modifier.height(12.dp))
                    FocusButton("Riprova") { vm.load() }
                }
            }
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            if (state.resume.isNotEmpty()) {
                item { SectionTitle("Continua a guardare") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.resume, key = { it.key }) { p ->
                            Card16x9(p.image, p.name) { onOpenResume(p) }
                        }
                    }
                }
            }
            items(state.rows, key = { it.label }) { row ->
                SectionTitle(row.label)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(row.titles, key = { it.id }) { t ->
                        Card16x9(t.image, t.name) { onOpenTitle(t) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(bottom = 8.dp))
}

@Composable
fun Card16x9(image: String, label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier
            .width(200.dp)
            .onFocusChanged { focused = it.isFocused }
            .border(if (focused) 3.dp else 1.dp, if (focused) Color.White else Color(0xFF333333), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        AsyncImage(
            model = image, contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(112.dp)
        )
        Text(label, color = Color.White, fontSize = 13.sp, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun FocusButton(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        Modifier
            .onFocusChanged { focused = it.isFocused }
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White else Color(0xFF444444), RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) { Text(label, color = Color.White) }
}