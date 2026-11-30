package com.nisrulz.example.spacexapi.presentation.features.launchdetails

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.nisrulz.example.spacexapi.common.contract.utils.EmptyCallback
import com.nisrulz.example.spacexapi.domain.model.DetailField
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.features.components.DetailLinksSection
import com.nisrulz.example.spacexapi.presentation.features.components.DetailScreenLayout
import com.nisrulz.example.spacexapi.presentation.features.components.DetailSection
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme

@Composable
fun LaunchDetailsComponent(
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState,
    state: LaunchDetailsViewModel.DetailUiState,
    bookmark: EmptyCallback = {},
    navigateBack: EmptyCallback = {}
) {
    val launch = state.data ?: return
    val launchNumber = launch.flight_number.takeIf { it > 0 }?.let { "LAUNCH $it" }

    DetailScreenLayout(
        title = launch.name,
        eyebrow = launchNumber,
        imageUrls = listOfNotNull(launch.logo),
        imageDescription = stringResource(R.string.logo_description),
        isBookmarked = launch.isBookmarked,
        onBookmark = bookmark,
        onBack = navigateBack,
        modifier = modifier,
        snackbarHostState = snackbarHostState
    ) {
        DetailSection(
            title = "Overview",
            description = launch.details,
            fields = listOf(
                DetailField("Date", launch.getFormattedDate()),
                DetailField("Was successful", launch.wasSuccessfulString())
            )
        )
        DetailSection(title = "Launch facts", fields = launch.extraData.fields)
        DetailLinksSection(links = launch.extraData.links)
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
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
