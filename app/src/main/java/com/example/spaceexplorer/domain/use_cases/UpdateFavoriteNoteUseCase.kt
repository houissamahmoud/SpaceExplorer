package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.model.Favorite
import com.example.spaceexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UpdateFavoriteNoteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    operator fun invoke(id: Int, note: String?): Flow<Resource<Favorite>> = flow {
        try {
            emit(Resource.Loading())
            val fav = repository.updateFavoriteNote(id, note)
            emit(Resource.Success(fav))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur lors de la mise à jour de la note"))
        }
    }
}
