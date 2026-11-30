package com.nisrulz.example.spacexapi.presentation.features.bookmarks

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.presentation.common.UiEvent
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar
import com.nisrulz.example.spacexapi.presentation.features.rockets.RocketsListComponent
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BookmarksScreen(
    navigateToLaunchDetails: SingleValueCallback<String> = {},
    navigateToRocketDetails: SingleValueCallback<String> = {},
    launchesViewModel: BookmarkedLaunchesViewModel = hiltViewModel(),
    rocketsViewModel: BookmarkedRocketsViewModel = hiltViewModel()
) {
    val launchesState by launchesViewModel.uiState.collectAsStateWithLifecycle()
    val rocketsState by rocketsViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(launchesViewModel) {
        launchesViewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackBar -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            TitleBar()
            BookmarkCategorySelector(selectedTab = selectedTab, onSelect = { selectedTab = it })

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (selectedTab == 0) {
                    when {
                        launchesState.isLoading -> LoadingBookmarkState()
                        launchesState.data.isEmpty() -> BookmarkEmptyState("No bookmarked launches")
                        else -> BookmarkedLaunchesListComponent(
                            state = launchesState,
                            navigateToLaunchDetails = navigateToLaunchDetails,
                            bookmark = { launchesViewModel.bookmark(it) }
                        )
                    }
                } else {
                    when {
                        rocketsState.isLoading -> LoadingBookmarkState()
                        rocketsState.error != null -> BookmarkEmptyState(rocketsState.error!!)
                        rocketsState.rockets.isEmpty() -> BookmarkEmptyState("No bookmarked rockets")
                        else -> RocketsListComponent(
                            rockets = rocketsState.rockets,
                            onRocketClick = navigateToRocketDetails,
                            onBookmark = { rocketsViewModel.removeBookmark(it) }
                        )
                    }
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth()
        )
    }
}

private val bookmarkCategories = listOf("Launches", "Rockets")

@Composable
private fun BookmarkCategorySelector(selectedTab: Int, onSelect: (Int) -> Unit) {
    val palette = MaterialTheme.colorScheme
    val colors = SegmentedButtonDefaults.colors(
        activeContainerColor = palette.primary,
        activeContentColor = palette.onPrimary,
        activeBorderColor = palette.primary,
        inactiveContainerColor = palette.surfaceContainerLow,
        inactiveContentColor = palette.onSurfaceVariant,
        inactiveBorderColor = palette.outlineVariant
    )
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)
    ) {
        bookmarkCategories.forEachIndexed { index, category ->
            SegmentedButton(
                selected = selectedTab == index,
                onClick = { onSelect(index) },
                shape = SegmentedButtonDefaults.itemShape(index, bookmarkCategories.size),
                colors = colors,
                icon = {},
                label = { Text(category) }
            )
        }
    }
}

@Composable
private fun LoadingBookmarkState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun BookmarkEmptyState(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = message, modifier = Modifier.padding(24.dp))
    }
}
