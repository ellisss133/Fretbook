package com.fretbook.core.domain.model

data class Song(
    val id: Long = 0,
    val title: String,
    val artist: String,
    val description: String = "",
    val coverUri: String? = null,   // путь к обложке (из галереи), null = дефолтная ава
    val lyrics: String = "",        // текст песни
    val chords: String = "",        // аккорды текстом
    val chordPhotoUri: String? = null, // фото аккордов
    val referenceUrl: String? = null,  // ссылка на клип/видеоразбор
    val audioUri: String? = null,      // вставленный mp3 для практики
    val bpm: Int = 120,                // темп для метронома
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)