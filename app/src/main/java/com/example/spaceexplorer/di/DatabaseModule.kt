package com.example.spaceexplorer.di

import android.content.Context
import androidx.room.Room
import com.example.spaceexplorer.data.local.SpaceExplorerDatabase
import com.example.spaceexplorer.data.local.dao.FavoriteDao
import com.example.spaceexplorer.data.repository.FavoritesRepositoryImpl
import com.example.spaceexplorer.domain.repository.FavoritesRepository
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
    fun provideDatabase(@ApplicationContext context: Context): SpaceExplorerDatabase {
        return Room.databaseBuilder(
            context,
            SpaceExplorerDatabase::class.java,
            "space_explorer.db"
        ).build()
    }

    @Provides
    @Singleton
    fun provideFavoriteDao(database: SpaceExplorerDatabase): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    @Singleton
    fun provideFavoritesRepository(favoriteDao: FavoriteDao): FavoritesRepository {
        return FavoritesRepositoryImpl(favoriteDao)
    }
}
