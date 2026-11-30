package com.nisrulz.example.spacexapi.presentation.features.listoflaunches

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.features.components.LaunchInfoItem
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme
import com.nisrulz.example.spacexapi.presentation.theme.dimens
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListOfLaunchesSuccessComponent(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    launches: LazyPagingItems<LaunchInfo>,
    navigateToDetails: SingleValueCallback<String>,
    bookmark: SingleValueCallback<LaunchInfo>
) {
    Box(modifier = modifier.fillMaxSize()) {
        Column {
            TitleBar()
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 360.dp),
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = MaterialTheme.dimens.small,
                    vertical = MaterialTheme.dimens.small
                ),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.small),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.small)
            ) {
                items(
                    count = launches.itemCount,
                    key = launches.itemKey { it.id },
                    contentType = { "launch" }
                ) { index ->
                    launches[index]?.let { launch ->
                        LaunchInfoItem(
                            modifier = Modifier.animateItem(
                                fadeInSpec = tween(
                                    durationMillis = 250, easing = LinearOutSlowInEasing
                                )
                            ),
                            launchInfo = launch,
                            onClick = navigateToDetails,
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
        ListOfLaunchesSuccessComponent(
            launches = launches,
            snackbarHostState = SnackbarHostState(),
            navigateToDetails = {},
            bookmark = { })
    }
}
