package com.nisrulz.example.spacexapi.presentation.features.listoflaunches

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.nisrulz.example.spacexapi.common.contract.utils.EmptyCallback
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.presentation.features.components.EmptyComponent
import com.nisrulz.example.spacexapi.presentation.features.components.LoadingComponent
import com.nisrulz.example.spacexapi.presentation.common.UiEvent
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ListOfLaunchesScreen(
    viewModel: ListOfLaunchesViewModel = hiltViewModel(),
    navigateToDetails: SingleValueCallback<String>,
    navigateToBookmarks: EmptyCallback
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val launches = viewModel.launchPagingFlow.collectAsLazyPagingItems()

    LaunchedEffect(viewModel) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is UiEvent.ShowSnackBar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message
                    )
                }
            }
        }
    }

    when {
        launches.itemCount == 0 && launches.loadState.refresh is LoadState.Loading -> {
            LoadingComponent()
        }

        launches.itemCount == 0 && launches.loadState.refresh is LoadState.Error -> {
            val error = (launches.loadState.refresh as LoadState.Error).error
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error.message ?: "Unable to load launches")
                    Button(onClick = launches::retry) {
                        Text("Retry")
                    }
                }
            }
        }

        launches.itemCount == 0 -> {
            EmptyComponent(message = "No launches to show")
        }

        else -> {
            ListOfLaunchesSuccessComponent(
                launches = launches,
                snackbarHostState = snackbarHostState,
                navigateToDetails = navigateToDetails,
                bookmark = { launch ->
                    viewModel.bookmark(launch).invokeOnCompletion { launches.refresh() }
                },
                navigateToBookmarks = navigateToBookmarks
            )
        }
    }
}
