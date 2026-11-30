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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { Text("Launches") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = { Text("Rockets") }
                )
            }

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
