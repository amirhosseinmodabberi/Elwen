package com.shinewhite.elwen.di

import android.content.Context
import androidx.room.Room
import com.shinewhite.elwen.database.ElwenDatabase
import com.shinewhite.elwen.database.MIGRATION_1_2
import com.shinewhite.elwen.database.MIGRATION_2_3
import com.shinewhite.elwen.database.MIGRATION_3_4
import com.shinewhite.elwen.database.MIGRATION_4_5
import com.shinewhite.elwen.database.MIGRATION_5_6
import com.shinewhite.elwen.database.dao.PlaylistDao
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
        Room.databaseBuilder(context, ElwenDatabase::class.java, "elwen.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                MIGRATION_5_6
            )
            .build()

    @Provides
    fun provideSongDao(database: ElwenDatabase): SongDao = database.songDao()

    @Provides
    fun providePlaylistDao(database: ElwenDatabase): PlaylistDao = database.playlistDao()
}