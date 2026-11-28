package com.example.spaceexplorer.ui.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.use_cases.GetSpaceWeatherUseCase
import com.example.spaceexplorer.ui.model.SpaceEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class SpaceWeatherUiState(
    val isLoading: Boolean = false,
    val events: List<SpaceEvent> = emptyList(),
    val errorMessage: String? = null
)

@HiltViewModel
class SpaceWeatherViewModel @Inject constructor(
    private val getSpaceWeatherUseCase: GetSpaceWeatherUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(SpaceWeatherUiState(isLoading = true))
    val state: StateFlow<SpaceWeatherUiState> = _state.asStateFlow()

    init {
        loadEvents()
    }

    fun loadEvents() {
        getSpaceWeatherUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                }
                is Resource.Success -> {
                    val list = result.data.orEmpty()
                    _state.value = SpaceWeatherUiState(
                        isLoading = false,
                        events = if (list.isNotEmpty()) list else SpaceWeatherData.sampleEvents,
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    _state.value = SpaceWeatherUiState(
                        isLoading = false,
                        events = _state.value.events.ifEmpty { SpaceWeatherData.sampleEvents },
                        errorMessage = result.message ?: "Impossible de récupérer les événements météo spatiale."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
