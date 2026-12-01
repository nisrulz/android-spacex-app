package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nisrulz.example.spacexapi.presentation.theme.dimens

private val MinimumCardWidth = 360.dp

@Composable
internal fun CollectionGrid(
    modifier: Modifier,
    content: LazyGridScope.() -> Unit
) {
    val cardSpacing = MaterialTheme.dimens.small
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = MinimumCardWidth),
        modifier = modifier,
        contentPadding = PaddingValues(cardSpacing),
        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
        verticalArrangement = Arrangement.spacedBy(cardSpacing),
        content = content
    )
}

internal fun LazyGridItemScope.collectionCardAnimation(): Modifier =
    Modifier.animateItem(
        fadeInSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing)
    )
