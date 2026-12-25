package dev.vixclient.vm

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.vixclient.data.CatalogRepository
import dev.vixclient.domain.Episode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TitleViewModel @Inject constructor(
    private val repo: CatalogRepository,
    saved: SavedStateHandle
) : ViewModel() {

    val titleId: Long = when (val raw = saved.get<Any?>("id")) {
        is Long -> raw
        is Int -> raw.toLong()
        is String -> raw.toLongOrNull() ?: 0L
        else -> 0L
    }

    val titleName: String = saved.get<String>("name").orEmpty()

    private val _episodes = MutableStateFlow<List<Episode>>(emptyList())
    val episodes: StateFlow<List<Episode>> = _episodes

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        viewModelScope.launch {
            runCatching { repo.episodes(titleId) }
                .onSuccess {
                    _error.value = null
                    _episodes.value = it
                }
                .onFailure {
                    _error.value = "${it::class.simpleName}: ${it.message} | titleId=$titleId"
                }
            _loading.value = false
        }
    }
}
