package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.theme.SpacexAPITheme

@Composable
fun LaunchInfoItem(
    modifier: Modifier = Modifier,
    launchInfo: LaunchInfo,
    onBookmark: SingleValueCallback<LaunchInfo>,
    onClick: SingleValueCallback<String>
) {
    val configuration = LocalConfiguration.current
    val formattedDate = remember(launchInfo.date_local, configuration) {
        launchInfo.getFormattedDate()
    }

    CollectionInfoCard(
        imageUrl = launchInfo.logo,
        imageDescription = stringResource(R.string.logo_description),
        eyebrow = "LAUNCH ${launchInfo.flight_number}",
        title = launchInfo.name,
        subtitle = formattedDate,
        isBookmarked = launchInfo.isBookmarked,
        onBookmark = { onBookmark(launchInfo) },
        onClick = { onClick(launchInfo.id) },
        modifier = modifier
    )
}

@Preview
@Composable
private fun Preview() {
    SpacexAPITheme {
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
        LaunchInfoItem(
            launchInfo = testLaunchInfo,
            onClick = {},
            onBookmark = {}
        )
    }
}
