package com.fretbook.core.domain.usecase

import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.repository.SongRepository
import javax.inject.Inject

class SaveSongUseCase @Inject constructor(
    private val repository: SongRepository
) {
    suspend operator fun invoke(song: Song): Result<Long> {
        if (song.title.isBlank()) {
            return Result.failure(IllegalArgumentException("Название не может быть пустым"))
        }
        val toSave = song.copy(updatedAt = System.currentTimeMillis())
        return Result.success(repository.upsertSong(toSave))
    }
}