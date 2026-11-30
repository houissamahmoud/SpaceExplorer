package com.example.spaceexplorer

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.data.local.dao.FavoriteDao
import com.example.spaceexplorer.data.local.entity.FavoriteEntity
import com.example.spaceexplorer.data.repository.FavoritesRepositoryImpl
import com.example.spaceexplorer.domain.use_cases.AddFavoriteUseCase
import com.example.spaceexplorer.domain.use_cases.DeleteFavoriteUseCase
import com.example.spaceexplorer.domain.use_cases.GetFavoritesUseCase
import com.example.spaceexplorer.domain.use_cases.UpdateFavoriteNoteUseCase
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class FavoritesRepositoryAndUseCasesTest {

    private class FakeFavoriteDao : FavoriteDao {
        val store = mutableListOf(
            FavoriteEntity(
                id = 1,
                nasaId = "mars",
                itemType = "Planet",
                name = "Mars",
                description = "Red planet",
                imageUrl = "🔴",
                note = "Initial",
                createdAt = "2026-11-29 12:00:00"
            )
        )
        var shouldThrow = false

        override suspend fun getAllFavorites(): List<FavoriteEntity> {
            if (shouldThrow) throw RuntimeException("SQLite error")
            return store.sortedWith(compareByDescending<FavoriteEntity> { it.createdAt }.thenByDescending { it.id })
        }

        override suspend fun getFavoriteById(id: Int): FavoriteEntity? {
            if (shouldThrow) throw RuntimeException("SQLite error")
            return store.find { it.id == id }
        }

        override suspend fun findByNasaIdAndType(nasaId: String, itemType: String): FavoriteEntity? {
            if (shouldThrow) throw RuntimeException("SQLite error")
            return store.find { it.nasaId == nasaId && it.itemType.equals(itemType, ignoreCase = true) }
        }

        override suspend fun insertFavorite(favorite: FavoriteEntity): Long {
            if (shouldThrow) throw RuntimeException("SQLite error")
            val nextId = if (favorite.id == 0) (store.maxOfOrNull { it.id } ?: 0) + 1 else favorite.id
            store.removeAll { it.id == nextId }
            val entity = favorite.copy(id = nextId)
            store.add(entity)
            return nextId.toLong()
        }

        override suspend fun updateNote(id: Int, note: String?): Int {
            if (shouldThrow) throw RuntimeException("SQLite error")
            val idx = store.indexOfFirst { it.id == id }
            if (idx == -1) return 0
            store[idx] = store[idx].copy(note = note)
            return 1
        }

        override suspend fun deleteById(id: Int): Int {
            if (shouldThrow) throw RuntimeException("SQLite error")
            val removed = store.removeAll { it.id == id }
            return if (removed) 1 else 0
        }
    }

    @Test
    fun `full CRUD lifecycle works across all four use cases`() = runBlocking {
        val dao = FakeFavoriteDao()
        val repo = FavoritesRepositoryImpl(dao)

        // READ
        val readRes = GetFavoritesUseCase(repo)().toList()
        assertTrue(readRes[0] is Resource.Loading)
        assertTrue(readRes[1] is Resource.Success)
        assertEquals(1, readRes[1].data!!.size)

        // CREATE
        val addRes = AddFavoriteUseCase(repo)(
            nasaId = "mercury",
            itemType = "Planet",
            name = "Mercury",
            description = "Closest planet",
            imageUrl = "🪨",
            note = "planet1"
        ).toList()
        assertTrue(addRes[1] is Resource.Success)
        val created = addRes[1].data!!
        assertEquals(2, created.id)
        assertEquals("Mercury", created.name)
        assertEquals("planet1", created.note)

        // UPDATE
        val updateRes = UpdateFavoriteNoteUseCase(repo)(created.id, "Updated note").toList()
        assertTrue(updateRes[1] is Resource.Success)
        assertEquals("Updated note", updateRes[1].data!!.note)

        // DELETE
        val deleteRes = DeleteFavoriteUseCase(repo)(created.id).toList()
        assertTrue(deleteRes[1] is Resource.Success)
        assertEquals(true, deleteRes[1].data)

        // Verify remaining count
        val afterDelete = GetFavoritesUseCase(repo)().toList()
        assertEquals(1, afterDelete[1].data!!.size)
    }

    @Test
    fun `addFavorite deduplicates existing nasaId and itemType`() = runBlocking {
        val dao = FakeFavoriteDao()
        val repo = FavoritesRepositoryImpl(dao)

        val addRes = AddFavoriteUseCase(repo)(
            nasaId = "mars",
            itemType = "planet",
            name = "Mars",
            description = "Red planet",
            imageUrl = "🔴",
            note = "Updated via duplicate add"
        ).toList()

        assertTrue(addRes[1] is Resource.Success)
        assertEquals(1, dao.store.size)
        assertEquals("Updated via duplicate add", addRes[1].data!!.note)
    }

    @Test
    fun `getFavorites emits Error when database throws exception`() = runBlocking {
        val dao = FakeFavoriteDao().apply { shouldThrow = true }
        val useCase = GetFavoritesUseCase(FavoritesRepositoryImpl(dao))

        val emissions = useCase().toList()
        assertTrue(emissions[0] is Resource.Loading)
        assertTrue(emissions[1] is Resource.Error)
        assertEquals("SQLite error", emissions[1].message)
    }
}
