package dev.vixclient.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.vixclient.data.CatalogRepository
import dev.vixclient.data.local.ProgressEntity
import dev.vixclient.domain.Row
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeState(
    val loading: Boolean = true,
    val rows: List<Row> = emptyList(),
    val resume: List<ProgressEntity> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(private val repo: CatalogRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    init { load() }

    fun load() {
        _state.value = HomeState(loading = true)
        viewModelScope.launch {
            runCatching { repo.home() }
                .onSuccess { rows -> _state.value = HomeState(false, rows) }
                .onFailure { e ->
                    _state.value = HomeState(false, error = e.message ?: "Dominio non risolto")
                }
        }
        viewModelScope.launch {
            repo.observeProgress().collect { list ->
                _state.value = _state.value.copy(resume = list)
            }
        }
    }
}