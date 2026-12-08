package com.shinewhite.elwen.di

import android.content.Context
import androidx.room.Room
import com.shinewhite.elwen.database.ElwenDatabase
import com.shinewhite.elwen.database.dao.SongDao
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
    fun provideDatabase(@ApplicationContext context: Context): ElwenDatabase =
        Room.databaseBuilder(context, ElwenDatabase::class.java, "elwen.db").build()

    @Provides
    fun provideSongDao(database: ElwenDatabase): SongDao = database.songDao()
}