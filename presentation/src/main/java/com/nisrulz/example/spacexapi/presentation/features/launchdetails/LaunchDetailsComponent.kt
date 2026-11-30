package com.nisrulz.example.spacexapi.presentation.features.launchdetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nisrulz.example.spacexapi.common.contract.utils.EmptyCallback
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.features.components.DetailSection
import com.nisrulz.example.spacexapi.presentation.features.components.DetailLinksSection
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme

@Composable
fun LaunchDetailsComponent(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    state: LaunchDetailsViewModel.DetailUiState,
    bookmark: EmptyCallback = {},
    navigateBack: EmptyCallback = {}
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        state.data?.apply {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TitleBar(
                    leftNavButtonIcon = R.drawable.back,
                    leftNavButtonAction = navigateBack,
                    rightNavButtonIcon = if (isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked,
                    rightNavButtonAction = bookmark
                )

                Column(
                    modifier = modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp)
                        .padding(32.dp)
                ) {
                    val formattedDate = getFormattedDate()

                    LaunchArtwork(logo)
                    LaunchHeading(flightNumber = flight_number, name = name)

                    if (formattedDate.isNotBlank()) {
                        Text(
                            text = "Date: $formattedDate",
                            style =
                                TextStyle(
                                    color = MaterialTheme.colorScheme.onBackground,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        Spacer(modifier = Modifier.padding(16.dp))
                    }
                    DetailSection(title = "Details", description = details)

                    Text(
                        text = "Was Successful: ${wasSuccessfulString()}",
                        style =
                            TextStyle(
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                    )

                    DetailSection(
                        title = "Additional Information",
                        fields = extraData.fields
                    )
                    DetailLinksSection(links = extraData.links)
                }
            }
        }

        // Wire in Snackbar Widget
        SnackbarHost(
            hostState = snackbarHostState,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun LaunchArtwork(imageUrl: String?) {
    AsyncImage(
        model =
            ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
        placeholder = painterResource(R.drawable.placeholder),
        contentDescription = stringResource(R.string.logo_description),
        contentScale = ContentScale.Fit,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .padding(24.dp)
    )
}

@Composable
private fun LaunchHeading(flightNumber: Int, name: String) {
    val hasLaunchHeading = flightNumber > 0 || name.isNotBlank()
    if (flightNumber > 0) {
        Text(
            text = "LAUNCH $flightNumber",
            style =
                TextStyle(
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 16.sp,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Bold
                )
        )
    }
    if (name.isNotBlank()) {
        Text(
            text = name,
            style =
                TextStyle(
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
        )
    }
    if (hasLaunchHeading) {
        Spacer(modifier = Modifier.padding(16.dp))
    }
}

@Preview
@Composable
private fun Preview() {
    SpacexAPITheme {
        LaunchDetailsComponent(
            state =
                LaunchDetailsViewModel.DetailUiState(
                    data =
                        LaunchInfo(
                            date_local = "2023-1-19",
                            details = "Some Details",
                            flight_number = 1,
                            id = "1",
                            logo = "",
                            name = "Flight Preview Name",
                            success = false,
                            isBookmarked = false
                        )
                ),
            snackbarHostState = SnackbarHostState()
        )
    }
}
