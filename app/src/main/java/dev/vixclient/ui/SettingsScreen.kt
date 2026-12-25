package dev.vixclient.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import dev.vixclient.vm.SettingsViewModel

@Composable
fun SettingsScreen(onBack: () -> Unit, vm: SettingsViewModel = hiltViewModel()) {
    val current by vm.current.collectAsState()
    var text by remember { mutableStateOf(current.orEmpty()) }

    Column(Modifier.fillMaxSize().background(Color.Black).padding(24.dp)) {
        FocusButton("Indietro", onBack)
        Spacer(Modifier.height(24.dp))
        Text("Dominio", color = Color.White, fontSize = 24.sp)
        Spacer(Modifier.height(8.dp))
        Text("Vuoto = risoluzione automatica dai mirror.", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = text, onValueChange = { text = it },
            singleLine = true,
            label = { Text("https://…") }
        )
        Spacer(Modifier.height(12.dp))
        FocusButton("Salva") { vm.save(text) }
        current?.let {
            Spacer(Modifier.height(8.dp))
            Text("Attivo: $it", color = Color(0xFF9BE79B), fontSize = 13.sp)
        }
    }
}