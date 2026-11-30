package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DeleteFavoriteUseCase @Inject constructor(
    private val repository: FavoritesRepository
) {
    operator fun invoke(id: Int): Flow<Resource<Boolean>> = flow {
        try {
            emit(Resource.Loading())
            val success = repository.deleteFavorite(id)
            emit(Resource.Success(success))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur lors de la suppression du favori"))
        }
    }
}
