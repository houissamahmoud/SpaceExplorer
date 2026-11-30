package com.example.spaceexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.spaceexplorer.data.local.entity.FavoriteEntity

@Dao
interface FavoriteDao {

    @Query("SELECT * FROM favorites ORDER BY created_at DESC, id DESC")
    suspend fun getAllFavorites(): List<FavoriteEntity>

    @Query("SELECT * FROM favorites WHERE id = :id LIMIT 1")
    suspend fun getFavoriteById(id: Int): FavoriteEntity?

    @Query("SELECT * FROM favorites WHERE nasa_id = :nasaId AND LOWER(item_type) = LOWER(:itemType) LIMIT 1")
    suspend fun findByNasaIdAndType(nasaId: String, itemType: String): FavoriteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity): Long

    @Query("UPDATE favorites SET note = :note WHERE id = :id")
    suspend fun updateNote(id: Int, note: String?): Int

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteById(id: Int): Int
}
