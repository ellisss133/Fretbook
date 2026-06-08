package com.fretbook.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.model.SongSortOrder
import com.fretbook.core.domain.usecase.GetSongsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HomeUiState(
    val songs: List<Song> = emptyList(),
    val query: String = "",
    val sortOrder: SongSortOrder = SongSortOrder.DATE_NEWEST,
    val isLoading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getSongsUseCase: GetSongsUseCase
) : ViewModel() {

    private val _query = MutableStateFlow("")
    private val _sortOrder = MutableStateFlow(SongSortOrder.DATE_NEWEST)

    val uiState: StateFlow<HomeUiState> =
        combine(_query, _sortOrder) { q, sort -> q to sort }
            .flatMapLatest { (q, sort) ->
                getSongsUseCase(q, sort).map { songs ->
                    HomeUiState(
                        songs = songs,
                        query = q,
                        sortOrder = sort,
                        isLoading = false
                    )
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = HomeUiState()
            )

    fun onQueryChange(value: String) { _query.value = value }
    fun onSortChange(order: SongSortOrder) { _sortOrder.value = order }
}