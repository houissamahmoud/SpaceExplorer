package com.example.spaceexplorer.ui.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spaceexplorer.common.Resource
import com.example.spaceexplorer.domain.model.Favorite
import com.example.spaceexplorer.domain.use_cases.AddFavoriteUseCase
import com.example.spaceexplorer.domain.use_cases.DeleteFavoriteUseCase
import com.example.spaceexplorer.domain.use_cases.GetFavoritesUseCase
import com.example.spaceexplorer.domain.use_cases.UpdateFavoriteNoteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

data class FavoritesUiState(
    val isLoading: Boolean = false,
    val isActionLoading: Boolean = false,
    val favorites: List<Favorite> = emptyList(),
    val userMessage: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val addFavoriteUseCase: AddFavoriteUseCase,
    private val updateFavoriteNoteUseCase: UpdateFavoriteNoteUseCase,
    private val deleteFavoriteUseCase: DeleteFavoriteUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(FavoritesUiState(isLoading = true))
    val state: StateFlow<FavoritesUiState> = _state.asStateFlow()

    fun loadFavorites() {
        getFavoritesUseCase().onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        favorites = result.data ?: emptyList(),
                        errorMessage = null
                    )
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun addFavorite(
        nasaId: String,
        itemType: String,
        name: String,
        description: String,
        imageUrl: String?,
        note: String?,
        onSuccess: (() -> Unit)? = null
    ) {
        addFavoriteUseCase(nasaId, itemType, name, description, imageUrl, note).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isActionLoading = true)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        userMessage = "« $name » ajouté aux favoris !"
                    )
                    loadFavorites()
                    onSuccess?.invoke()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun updateFavoriteNote(id: Int, newNote: String?, onSuccess: (() -> Unit)? = null) {
        updateFavoriteNoteUseCase(id, newNote).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isActionLoading = true)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        userMessage = "Note mise à jour avec succès !"
                    )
                    loadFavorites()
                    onSuccess?.invoke()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun deleteFavorite(id: Int, name: String? = null) {
        deleteFavoriteUseCase(id).onEach { result ->
            when (result) {
                is Resource.Loading -> {
                    _state.value = _state.value.copy(isActionLoading = true)
                }
                is Resource.Success -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        userMessage = if (name != null) "« $name » a été retiré des favoris." else "Favori supprimé avec succès."
                    )
                    loadFavorites()
                }
                is Resource.Error -> {
                    _state.value = _state.value.copy(
                        isActionLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }.launchIn(viewModelScope)
    }

    fun isFavorite(nasaId: String, itemType: String): Boolean {
        return _state.value.favorites.any { it.nasaId == nasaId && it.itemType.equals(itemType, ignoreCase = true) }
    }

    fun clearUserMessage() {
        _state.value = _state.value.copy(userMessage = null)
    }

    fun clearErrorMessage() {
        _state.value = _state.value.copy(errorMessage = null)
    }
}
