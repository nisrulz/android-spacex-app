package com.nisrulz.example.spacexapi.presentation.features.bookmarkedlaunches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.usecase.GetBookmarkedRockets
import com.nisrulz.example.spacexapi.domain.usecase.SetRocketBookmark
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BookmarkedRocketsViewModel @Inject constructor(
    private val dispatcher: CoroutineDispatcher,
    getBookmarkedRockets: GetBookmarkedRockets,
    private val setRocketBookmark: SetRocketBookmark
) : ViewModel() {
    private val _uiState = MutableStateFlow(BookmarkedRocketsUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch(dispatcher) {
            getBookmarkedRockets().catch { error ->
                if (error is CancellationException) throw error
                _uiState.update {
                    it.copy(isLoading = false, error = error.message ?: "Unable to load bookmarked rockets")
                }
            }.collect { rockets ->
                _uiState.update { it.copy(isLoading = false, rockets = rockets, error = null) }
            }
        }
    }

    fun removeBookmark(rocket: RocketInfo) = viewModelScope.launch(dispatcher) {
        try {
            setRocketBookmark(rocket, false)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            _uiState.update {
                it.copy(error = error.message ?: "Unable to update bookmark")
            }
        }
    }

    data class BookmarkedRocketsUiState(
        val isLoading: Boolean = false,
        val rockets: List<RocketInfo> = emptyList(),
        val error: String? = null
    )
}
