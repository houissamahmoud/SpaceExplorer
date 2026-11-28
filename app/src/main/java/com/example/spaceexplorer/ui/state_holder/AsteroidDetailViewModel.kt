package com.example.spaceexplorer.ui.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.use_cases.GetAsteroidDetailUseCase
import com.example.spaceexplorer.ui.model.Asteroid
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class AsteroidDetailUiState(
    val isLoading: Boolean = false,
    val asteroid: Asteroid? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class AsteroidDetailViewModel @Inject constructor(
    private val getAsteroidDetailUseCase: GetAsteroidDetailUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AsteroidDetailUiState(isLoading = true))
    val state: StateFlow<AsteroidDetailUiState> = _state.asStateFlow()

    fun loadAsteroid(id: String) {
        val local = AsteroidData.findById(id)
        if (local != null) {
            _state.value = AsteroidDetailUiState(isLoading = false, asteroid = local)
        }

        getAsteroidDetailUseCase(id).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    if (_state.value.asteroid == null) {
                        _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                    }
                }
                is Resource.Success -> {
                    _state.value = AsteroidDetailUiState(
                        isLoading = false,
                        asteroid = result.data ?: local,
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    _state.value = AsteroidDetailUiState(
                        isLoading = false,
                        asteroid = _state.value.asteroid ?: local,
                        errorMessage = if (_state.value.asteroid == null && local == null) result.message else null
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
