package com.fretbook.data.di

import android.content.Context
import androidx.room.Room
import com.fretbook.core.domain.repository.SongRepository
import com.fretbook.data.db.FretbookDatabase
import com.fretbook.data.db.dao.SongDao
import com.fretbook.data.repository.SongRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FretbookDatabase =
        Room.databaseBuilder(
            context,
            FretbookDatabase::class.java,
            "fretbook.db"
        ).build()

    @Provides
    fun provideSongDao(db: FretbookDatabase): SongDao = db.songDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @dagger.Binds
    abstract fun bindSongRepository(impl: SongRepositoryImpl): SongRepository
}