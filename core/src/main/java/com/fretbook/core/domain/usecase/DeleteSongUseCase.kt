package com.fretbook.core.domain.usecase

import com.fretbook.core.domain.repository.SongRepository
import javax.inject.Inject

class DeleteSongUseCase @Inject constructor(
    private val repository: SongRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteSong(id)
}