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

    val titleId: Long = saved.get<Long>("id")
        ?: saved.get<Int>("id")?.toLong()
        ?: saved.get<String>("id")?.toLongOrNull()
        ?: 0L
    val titleName: String = saved.get<String>("name").orEmpty()
    val titleName: String = saved.get<String>("name") ?: ""

    private val _episodes = MutableStateFlow<List<Episode>>(emptyList())
    val episodes: StateFlow<List<Episode>> = _episodes

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    init {
        viewModelScope.launch {
            runCatching { repo.episodes(titleId) }
                .onSuccess { _episodes.value = it }
            _loading.value = false
        }
    }
}
