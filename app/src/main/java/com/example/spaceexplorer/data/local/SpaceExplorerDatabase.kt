package com.example.spaceexplorer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.spaceexplorer.data.local.dao.FavoriteDao
import com.example.spaceexplorer.data.local.entity.FavoriteEntity

@Database(
    entities = [FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SpaceExplorerDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}
