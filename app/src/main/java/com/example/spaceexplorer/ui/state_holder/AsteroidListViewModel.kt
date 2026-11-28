package com.example.spaceexplorer.ui.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.use_cases.GetAsteroidsUseCase
import com.example.spaceexplorer.ui.model.Asteroid
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class AsteroidListUiState(
    val isLoading: Boolean = false,
    val asteroids: List<Asteroid> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class AsteroidListViewModel @Inject constructor(
    private val getAsteroidsUseCase: GetAsteroidsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AsteroidListUiState(isLoading = true))
    val state: StateFlow<AsteroidListUiState> = _state.asStateFlow()

    init {
        loadAsteroids()
    }

    fun loadAsteroids() {
        getAsteroidsUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                }
                is Resource.Success -> {
                    val list = result.data.orEmpty()
                    _state.value = AsteroidListUiState(
                        isLoading = false,
                        asteroids = if (list.isNotEmpty()) list else AsteroidData.sampleAsteroids,
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    _state.value = AsteroidListUiState(
                        isLoading = false,
                        asteroids = _state.value.asteroids.ifEmpty { AsteroidData.sampleAsteroids },
                        errorMessage = result.message ?: "Impossible de récupérer les astéroïdes."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
