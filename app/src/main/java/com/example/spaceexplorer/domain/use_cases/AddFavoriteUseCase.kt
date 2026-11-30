package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.model.Favorite
import com.example.spaceexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class AddFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    operator fun invoke(
        nasaId: String,
        itemType: String,
        name: String,
        description: String,
        imageUrl: String?,
        note: String?
    ): Flow<Resource<Favorite>> = flow {
        try {
            emit(Resource.Loading())
            val fav = repository.addFavorite(nasaId, itemType, name, description, imageUrl, note)
            emit(Resource.Success(fav))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur lors de l'ajout aux favoris"))
        }
    }
}
