package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.repository.NasaRepository
import com.example.spaceexplorer.ui.model.Asteroid
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class GetAsteroidsUseCase @Inject constructor(
    private val repository: NasaRepository
) {
    operator fun invoke(startDate: String? = null, endDate: String? = null): Flow<Resource<List<Asteroid>>> = flow {
        try {
            emit(Resource.Loading())
            val asteroids = repository.getAsteroids(startDate, endDate)
            emit(Resource.Success(asteroids))
        } catch (e: HttpException) {
            val msg = if (e.code() == 429) {
                "Quota DEMO_KEY NASA dépassé (HTTP 429). Ajoutez votre clé NASA dans local.properties."
            } else {
                e.localizedMessage ?: "Erreur HTTP ${e.code()} lors de la récupération des astéroïdes."
            }
            emit(Resource.Error(msg))
        } catch (e: IOException) {
            emit(Resource.Error("Impossible de joindre le serveur. Vérifiez votre connexion internet."))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Une erreur inattendue est survenue."))
        }
    }
}
