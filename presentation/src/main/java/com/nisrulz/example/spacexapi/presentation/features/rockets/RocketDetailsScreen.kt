package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RocketDetailsScreen(
    rocketId: String,
    onBackAction: () -> Unit,
    viewModel: RocketDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(rocketId) { viewModel.load(rocketId) }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            state.isLoading && state.rocket == null -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            state.rocket != null -> RocketDetailsComponent(
                rocket = state.rocket!!,
                onBookmark = { viewModel.toggleBookmark() },
                onBack = onBackAction,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            )
            state.error != null -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ErrorState(message = state.error!!, onRetry = { viewModel.load(rocketId) })
            }
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Rocket details are unavailable")
            }
        }
    }
}
