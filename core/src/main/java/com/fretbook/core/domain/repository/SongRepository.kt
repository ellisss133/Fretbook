package com.fretbook.core.domain.repository

import com.fretbook.core.domain.model.Song
import com.fretbook.core.domain.model.SongSortOrder
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun getSongs(query: String, sortOrder: SongSortOrder): Flow<List<Song>>
    suspend fun getSongById(id: Long): Song?
    suspend fun upsertSong(song: Song): Long
    suspend fun deleteSong(id: Long)
}