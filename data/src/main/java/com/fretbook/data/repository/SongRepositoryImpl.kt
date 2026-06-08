package com.fretbook.data.repository

import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.model.SongSortOrder
import com.fretbook.core.domain.repository.SongRepository
import com.fretbook.data.db.dao.SongDao
import com.fretbook.data.mapper.toDomain
import com.fretbook.data.mapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SongRepositoryImpl @Inject constructor(
    private val dao: SongDao
) : SongRepository {

    override fun getSongs(query: String, sortOrder: SongSortOrder): Flow<List<Song>> =
        dao.getSongs(query).map { list ->
            val mapped = list.map { it.toDomain() }
            when (sortOrder) {
                SongSortOrder.DATE_NEWEST -> mapped.sortedByDescending { it.createdAt }
                SongSortOrder.DATE_OLDEST -> mapped.sortedBy { it.createdAt }
                SongSortOrder.ARTIST_AZ -> mapped.sortedBy { it.artist.lowercase() }
            }
        }

    override suspend fun getSongById(id: Long): Song? =
        dao.getSongById(id)?.toDomain()

    override suspend fun upsertSong(song: Song): Long =
        dao.upsert(song.toEntity())

    override suspend fun deleteSong(id: Long) =
        dao.deleteSong(id)
}