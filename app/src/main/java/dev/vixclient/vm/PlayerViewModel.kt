package dev.vixclient.vm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.vixclient.data.CatalogRepository
import dev.vixclient.data.local.ProgressEntity
import dev.vixclient.domain.StreamHandle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repo: CatalogRepository,
    saved: SavedStateHandle
) : ViewModel() {

    val titleId: Long = saved.get<String>("titleId")?.toLongOrNull() ?: 0L
    val episodeId: Long? = saved.get<String>("episodeId")?.toLongOrNull()
    val titleName: String = saved.get<String>("name") ?: ""
    val image: String = saved.get<String>("image") ?: ""

    private val _handle = MutableStateFlow<StreamHandle?>(null)
    val handle: StateFlow<StreamHandle?> = _handle

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _startMs = MutableStateFlow(0L)
    val startMs: StateFlow<Long> = _startMs

    private val _serverIndex = MutableStateFlow(0)
    val serverIndex: StateFlow<Int> = _serverIndex

    val key get() = "$titleId:${episodeId ?: 0}"

    init {
        viewModelScope.launch { _startMs.value = repo.progress(key)?.positionMs ?: 0L }
        resolve()
    }

    fun resolve(index: Int = 0) {
        _error.value = null
        _handle.value = null
        viewModelScope.launch {
            runCatching { repo.resolve(titleId, episodeId) }
                .onSuccess {
                    _serverIndex.value = index.coerceIn(0, it.servers.lastIndex)
                    _handle.value = it
                }
                .onFailure { _error.value = it.message ?: "Errore di risoluzione" }
        }
    }

    fun switchServer(index: Int) {
        val h = _handle.value ?: return
        if (index !in h.servers.indices) return
        _serverIndex.value = index
        _handle.value = h.copy(masterUrl = h.servers[index].url)
    }

    fun save(positionMs: Long, durationMs: Long) {
        if (positionMs < 5000) return
        viewModelScope.launch {
            repo.saveProgress(
                ProgressEntity(key, titleId, episodeId, positionMs, durationMs,
                    System.currentTimeMillis(), titleName, image)
            )
        }
    }
}