package com.nisrulz.example.spacexapi.presentation.features.bookmarkedlaunches

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.presentation.features.components.RocketInfoItem
import com.nisrulz.example.spacexapi.presentation.theme.dimens

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BookmarkedRocketsComponent(
    rockets: List<RocketInfo>,
    navigateToDetails: SingleValueCallback<String>,
    onBookmark: SingleValueCallback<RocketInfo>,
    modifier: Modifier = Modifier
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 360.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(MaterialTheme.dimens.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.small)
    ) {
        items(
            items = rockets,
            key = RocketInfo::id,
            contentType = { "rocket-bookmark" }
        ) { rocket ->
            RocketInfoItem(
                rocket = rocket,
                onClick = navigateToDetails,
                onBookmark = onBookmark,
                modifier = Modifier.animateItem(
                    fadeInSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
                )
            )
        }
    }
}
