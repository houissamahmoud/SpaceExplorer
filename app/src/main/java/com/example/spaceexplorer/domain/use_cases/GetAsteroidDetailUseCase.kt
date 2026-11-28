package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.repository.NasaRepository
import com.example.spaceexplorer.ui.model.Asteroid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class GetAsteroidDetailUseCase @Inject constructor(
    private val repository: NasaRepository
) {
    operator fun invoke(asteroidId: String): Flow<Resource<Asteroid>> = flow {
        try {
            emit(Resource.Loading())
            val asteroid = repository.getAsteroidDetail(asteroidId)
            emit(Resource.Success(asteroid))
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur HTTP ${e.code()} lors de la récupération du détail."))
        } catch (e: IOException) {
            emit(Resource.Error("Impossible de joindre le serveur. Vérifiez votre connexion internet."))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Une erreur inattendue est survenue."))
        }
    }
}
