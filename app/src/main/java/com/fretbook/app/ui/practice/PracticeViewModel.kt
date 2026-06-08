package com.fretbook.app.ui.practice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fretbook.core.domain.usecase.GetSongByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PracticeUiState(
    val title: String = "",
    val lyrics: String = "",
    val bpm: Int = 120
)

@HiltViewModel
class PracticeViewModel @Inject constructor(
    private val getSongByIdUseCase: GetSongByIdUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PracticeUiState())
    val state: StateFlow<PracticeUiState> = _state.asStateFlow()

    fun load(songId: Long) {
        viewModelScope.launch {
            getSongByIdUseCase(songId)?.let { s ->
                _state.update { it.copy(title = s.title, lyrics = s.lyrics, bpm = s.bpm) }
            }
        }
    }

    fun changeBpm(delta: Int) {
        _state.update { it.copy(bpm = (it.bpm + delta).coerceIn(40, 300)) }
    }
}