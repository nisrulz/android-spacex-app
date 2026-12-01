package com.nisrulz.example.spacexapi.presentation.features.launches

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.features.components.CollectionGrid
import com.nisrulz.example.spacexapi.presentation.features.components.LaunchInfoItem
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar
import com.nisrulz.example.spacexapi.presentation.features.components.collectionCardAnimation
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme
import kotlinx.coroutines.flow.flowOf

@Composable
fun LaunchesListComponent(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    launches: LazyPagingItems<LaunchInfo>,
    navigateToLaunchDetails: SingleValueCallback<String>,
    bookmark: SingleValueCallback<LaunchInfo>
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column {
            TitleBar()
            CollectionGrid(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(
                    count = launches.itemCount,
                    key = launches.itemKey { it.id },
                    contentType = { "launch" }
                ) { index ->
                    launches[index]?.let { launch ->
                        LaunchInfoItem(
                            modifier = collectionCardAnimation(),
                            launchInfo = launch,
                            onClick = navigateToLaunchDetails,
                            onBookmark = bookmark
                        )
                    }
                }

                item(
                    key = "paging-footer",
                    contentType = "paging-footer",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        when (launches.loadState.append) {
                            is LoadState.Loading -> CircularProgressIndicator()
                            is LoadState.Error -> TextButton(onClick = launches::retry) {
                                Text("Retry")
                            }
                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }

        // Wire in Snackbar Widget
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )
    }
}

@Preview
@Composable
private fun Preview() {
    val testLaunchInfo = LaunchInfo(
        date_local = "",
        details = "",
        flight_number = 1,
        id = "1",
        logo = "",
        name = "Name 1",
        success = false,
        isBookmarked = false
    )
    SpacexAPITheme {
        val launches = flowOf(
            PagingData.from(
                listOf(
                    testLaunchInfo,
                    testLaunchInfo.copy(name = "Name 2")
                )
            )
        ).collectAsLazyPagingItems()
        LaunchesListComponent(
            launches = launches,
            snackbarHostState = SnackbarHostState(),
            navigateToLaunchDetails = {},
            bookmark = { })
    }
}
