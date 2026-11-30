package com.example.spaceexplorer.domain.repository

import com.example.spaceexplorer.domain.model.Favorite

interface FavoritesRepository {
    suspend fun getFavorites(): List<Favorite>
    suspend fun addFavorite(
        nasaId: String,
        itemType: String,
        name: String,
        description: String,
        imageUrl: String?,
        note: String?
    ): Favorite
    suspend fun updateFavoriteNote(id: Int, note: String?): Favorite
    suspend fun deleteFavorite(id: Int): Boolean
}
