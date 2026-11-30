package com.example.spaceexplorer.data.repository

import com.example.spaceexplorer.data.local.dao.FavoriteDao
import com.example.spaceexplorer.data.local.entity.FavoriteEntity
import com.example.spaceexplorer.domain.model.Favorite
import com.example.spaceexplorer.domain.repository.FavoritesRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao
) : FavoritesRepository {

    override suspend fun getFavorites(): List<Favorite> {
        return favoriteDao.getAllFavorites().map { it.toDomain() }
    }

    override suspend fun addFavorite(
        nasaId: String,
        itemType: String,
        name: String,
        description: String,
        imageUrl: String?,
        note: String?
    ): Favorite {
        val existing = favoriteDao.findByNasaIdAndType(nasaId, itemType)
        if (existing != null) {
            if (note != null) {
                favoriteDao.updateNote(existing.id, note)
            }
            return (favoriteDao.getFavoriteById(existing.id) ?: existing.copy(note = note)).toDomain()
        }

        val createdAt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
        val entity = FavoriteEntity(
            nasaId = nasaId,
            itemType = itemType,
            name = name,
            description = description,
            imageUrl = imageUrl ?: "",
            note = note,
            createdAt = createdAt
        )
        val insertedId = favoriteDao.insertFavorite(entity).toInt()
        return (favoriteDao.getFavoriteById(insertedId) ?: entity.copy(id = insertedId)).toDomain()
    }

    override suspend fun updateFavoriteNote(id: Int, note: String?): Favorite {
        val updatedRows = favoriteDao.updateNote(id, note)
        if (updatedRows == 0) {
            throw IllegalStateException("Favori introuvable (id=$id)")
        }
        val updated = favoriteDao.getFavoriteById(id)
            ?: throw IllegalStateException("Favori introuvable après mise à jour (id=$id)")
        return updated.toDomain()
    }

    override suspend fun deleteFavorite(id: Int): Boolean {
        val deletedRows = favoriteDao.deleteById(id)
        if (deletedRows == 0) {
            throw IllegalStateException("Favori introuvable (id=$id)")
        }
        return true
    }

    private fun FavoriteEntity.toDomain(): Favorite {
        return Favorite(
            id = id,
            nasaId = nasaId,
            itemType = itemType,
            name = name,
            description = description,
            imageUrl = imageUrl,
            note = note,
            createdAt = createdAt
        )
    }
}
