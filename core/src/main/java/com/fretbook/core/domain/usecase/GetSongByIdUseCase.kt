package com.fretbook.core.domain.usecase

import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.repository.SongRepository
import javax.inject.Inject

class GetSongByIdUseCase @Inject constructor(
    private val repository: SongRepository
) {
    suspend operator fun invoke(id: Long): Song? = repository.getSongById(id)
}