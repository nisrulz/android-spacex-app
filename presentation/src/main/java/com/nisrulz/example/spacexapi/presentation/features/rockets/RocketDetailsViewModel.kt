package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.usecase.GetRocket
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
class RocketDetailsViewModel @Inject constructor(
    private val dispatcher: CoroutineDispatcher,
    private val getRocket: GetRocket,
    private val setRocketBookmark: SetRocketBookmark
) : ViewModel() {
    private val _uiState = MutableStateFlow(RocketDetailsUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    fun load(rocketId: String) = viewModelScope.launch(dispatcher) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        try {
            _uiState.update { it.copy(isLoading = false, rocket = getRocket(rocketId)) }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _uiState.update { it.copy(isLoading = false, error = error.message ?: "Unable to load rocket") }
        }
    }

    fun toggleBookmark() = viewModelScope.launch(dispatcher) {
        val rocket = _uiState.value.rocket ?: return@launch
        val bookmarked = !rocket.isBookmarked
        try {
            setRocketBookmark(rocket, bookmarked)
            _uiState.update { it.copy(rocket = rocket.copy(isBookmarked = bookmarked), error = null) }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _uiState.update { it.copy(error = error.message ?: "Unable to update bookmark") }
        }
    }

    data class RocketDetailsUiState(
        val isLoading: Boolean = false,
        val rocket: RocketInfo? = null,
        val error: String? = null
    )
}
