package dev.vixclient.vm

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.vixclient.data.remote.DomainResolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(private val resolver: DomainResolver) : ViewModel() {
    private val _current = MutableStateFlow(resolver.override())
    val current: StateFlow<String?> = _current

    fun save(url: String) {
        resolver.setOverride(url.ifBlank { null })
        _current.value = resolver.override()
    }
}