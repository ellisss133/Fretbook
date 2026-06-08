package com.fretbook.core.domain.usecase

import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.model.SongSortOrder
import com.fretbook.core.domain.repository.SongRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSongsUseCase @Inject constructor(
    private val repository: SongRepository
) {
    operator fun invoke(
        query: String = "",
        sortOrder: SongSortOrder = SongSortOrder.DATE_NEWEST
    ): Flow<List<Song>> = repository.getSongs(query, sortOrder)
}