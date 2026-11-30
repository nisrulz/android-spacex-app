package com.nisrulz.example.spacexapi.presentation.features.bookmarks

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.features.components.CollectionGrid
import com.nisrulz.example.spacexapi.presentation.features.components.LaunchInfoItem
import com.nisrulz.example.spacexapi.presentation.features.components.collectionCardAnimation

@Composable
fun BookmarkedLaunchesListComponent(
    state: BookmarkedLaunchesViewModel.BookmarkedUiState,
    navigateToLaunchDetails: SingleValueCallback<String> = {},
    bookmark: SingleValueCallback<LaunchInfo> = {},
    modifier: Modifier = Modifier
) {
    CollectionGrid(modifier = modifier.fillMaxSize()) {
        items(
            items = state.data,
            key = LaunchInfo::id,
            contentType = { "launch-bookmark" }
        ) { launch ->
            LaunchInfoItem(
                modifier = collectionCardAnimation(),
                launchInfo = launch,
                onClick = navigateToLaunchDetails,
                onBookmark = bookmark
            )
        }
    }
}
