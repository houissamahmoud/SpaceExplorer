package com.example.spaceexplorer.ui.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.model.Apod
import com.example.spaceexplorer.domain.use_cases.GetApodUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class ApodUiState(
    val isLoading: Boolean = false,
    val apod: Apod? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getApodUseCase: GetApodUseCase
) : ViewModel() {

    private val _apodState = MutableStateFlow(ApodUiState(isLoading = true))
    val apodState: StateFlow<ApodUiState> = _apodState.asStateFlow()

    init {
        loadApod()
    }

    fun loadApod() {
        getApodUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _apodState.value = _apodState.value.copy(isLoading = true, errorMessage = null)
                }
                is Resource.Success -> {
                    _apodState.value = ApodUiState(
                        isLoading = false,
                        apod = result.data,
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    _apodState.value = ApodUiState(
                        isLoading = false,
                        apod = _apodState.value.apod ?: Apod(
                            title = "Pillars of Creation — James Webb",
                            date = "2024-11-28",
                            explanation = "These towering columns of cosmic dust and gas, located in the Eagle Nebula 6,500 light-years away, are active star-forming regions beautifully captured by the James Webb Space Telescope.",
                            url = "https://apod.nasa.gov/apod/image/2210/PillarsOfCreation_Webb_960.jpg"
                        ),
                        errorMessage = result.message ?: "Impossible de récupérer l'APOD."
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
