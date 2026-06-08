package com.fretbook.app.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.usecase.GetSongByIdUseCase
import com.fretbook.core.domain.usecase.SaveSongUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditorUiState(
    val id: Long = 0,
    val title: String = "",
    val artist: String = "",
    val description: String = "",
    val bpm: String = "120",
    val lyrics: String = "",
    val chords: String = "",
    val coverUri: String? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false,
    val deleted: Boolean = false
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val saveSongUseCase: SaveSongUseCase,
    private val getSongByIdUseCase: GetSongByIdUseCase,
    private val deleteSongUseCase: com.fretbook.core.domain.usecase.DeleteSongUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    fun load(songId: Long) {
        if (songId <= 0) return
        viewModelScope.launch {
            getSongByIdUseCase(songId)?.let { s ->
                _state.update {
                    it.copy(
                        id = s.id,
                        title = s.title,
                        artist = s.artist,
                        description = s.description,
                        bpm = s.bpm.toString(),
                        lyrics = s.lyrics,
                        chords = s.chords,
                        coverUri = s.coverUri
                    )
                }
            }
        }
    }

    fun onTitle(v: String) = _state.update { it.copy(title = v) }
    fun onArtist(v: String) = _state.update { it.copy(artist = v) }
    fun onDescription(v: String) = _state.update { it.copy(description = v) }
    fun onBpm(v: String) = _state.update { it.copy(bpm = v.filter { c -> c.isDigit() }.take(3)) }
    fun onLyrics(v: String) = _state.update { it.copy(lyrics = v) }
    fun onChords(v: String) = _state.update { it.copy(chords = v) }
    fun onCover(uri: String?) = _state.update { it.copy(coverUri = uri) }

    fun save() {
        val s = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            val song = Song(
                id = s.id,
                title = s.title.trim(),
                artist = s.artist.trim(),
                description = s.description.trim(),
                bpm = s.bpm.toIntOrNull()?.coerceIn(40, 300) ?: 120,
                lyrics = s.lyrics,
                chords = s.chords,
                coverUri = s.coverUri
            )
            val result = saveSongUseCase(song)
            result.fold(
                onSuccess = { _state.update { it.copy(isSaving = false, saved = true) } },
                onFailure = { e -> _state.update { it.copy(isSaving = false, error = e.message) } }
            )
        }
    }

    fun delete() {
        val id = _state.value.id
        if (id <= 0) { _state.update { it.copy(deleted = true) }; return }
        viewModelScope.launch {
            deleteSongUseCase(id)
            _state.update { it.copy(deleted = true) }
        }
    }
}