package com.fretbook.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val artist: String,
    val description: String,
    val coverUri: String?,
    val lyrics: String,
    val chords: String,
    val chordPhotoUri: String?,
    val referenceUrl: String?,
    val audioUri: String?,
    val bpm: Int,
    val createdAt: Long,
    val updatedAt: Long
)