package com.example.spaceexplorer.domain.use_cases

import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.repository.NasaRepository
import com.example.spaceexplorer.ui.model.SpaceEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class GetSpaceWeatherUseCase @Inject constructor(
    private val repository: NasaRepository
) {
    operator fun invoke(): Flow<Resource<List<SpaceEvent>>> = flow {
        try {
            emit(Resource.Loading())
            val events = repository.getSpaceWeatherEvents()
            emit(Resource.Success(events))
        } catch (e: HttpException) {
            val msg = if (e.code() == 429) {
                "Quota DEMO_KEY NASA dépassé (HTTP 429). Ajoutez votre clé NASA dans local.properties."
            } else {
                e.localizedMessage ?: "Erreur HTTP ${e.code()} lors de la météo spatiale."
            }
            emit(Resource.Error(msg))
        } catch (e: IOException) {
            emit(Resource.Error("Impossible de joindre le serveur. Vérifiez votre connexion internet."))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Une erreur inattendue est survenue."))
        }
    }
}
