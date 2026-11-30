package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.usecase.GetRockets
import com.nisrulz.example.spacexapi.domain.usecase.SetRocketBookmark
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class RocketsViewModel @Inject constructor(
    private val dispatcher: CoroutineDispatcher,
    private val getRockets: GetRockets,
    private val setRocketBookmark: SetRocketBookmark
) : ViewModel() {
    private val _uiState = MutableStateFlow(RocketsUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() = viewModelScope.launch(dispatcher) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        try {
            _uiState.update { it.copy(isLoading = false, rockets = getRockets()) }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _uiState.update { it.copy(isLoading = false, error = error.message ?: "Unable to load rockets") }
        }
    }

    fun toggleBookmark(rocket: RocketInfo) = viewModelScope.launch(dispatcher) {
        val bookmarked = !rocket.isBookmarked
        try {
            setRocketBookmark(rocket, bookmarked)
            _uiState.update { state ->
                state.copy(rockets = state.rockets.map {
                    if (it.id == rocket.id) it.copy(isBookmarked = bookmarked) else it
                })
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _uiState.update { it.copy(error = error.message ?: "Unable to update bookmark") }
        }
    }

    data class RocketsUiState(
        val isLoading: Boolean = false,
        val rockets: List<RocketInfo> = emptyList(),
        val error: String? = null
    )
}
