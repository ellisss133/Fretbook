package com.fretbook.data.mapper

import com.fretbook.core.domain.model.Song
import com.fretbook.data.db.entity.SongEntity

fun SongEntity.toDomain(): Song = Song(
    id = id,
    title = title,
    artist = artist,
    description = description,
    coverUri = coverUri,
    lyrics = lyrics,
    chords = chords,
    chordPhotoUri = chordPhotoUri,
    referenceUrl = referenceUrl,
    audioUri = audioUri,
    bpm = bpm,
    createdAt = createdAt,
    updatedAt = updatedAt
)

fun Song.toEntity(): SongEntity = SongEntity(
    id = id,
    title = title,
    artist = artist,
    description = description,
    coverUri = coverUri,
    lyrics = lyrics,
    chords = chords,
    chordPhotoUri = chordPhotoUri,
    referenceUrl = referenceUrl,
    audioUri = audioUri,
    bpm = bpm,
    createdAt = createdAt,
    updatedAt = updatedAt
)