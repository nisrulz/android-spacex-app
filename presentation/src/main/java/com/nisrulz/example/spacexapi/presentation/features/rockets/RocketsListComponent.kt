package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.presentation.features.components.CollectionGrid
import com.nisrulz.example.spacexapi.presentation.features.components.RocketInfoItem
import com.nisrulz.example.spacexapi.presentation.features.components.collectionCardAnimation

@Composable
fun RocketsListComponent(
    rockets: List<RocketInfo>,
    onRocketClick: SingleValueCallback<String>,
    onBookmark: SingleValueCallback<RocketInfo>,
    modifier: Modifier = Modifier
) {
    CollectionGrid(modifier = modifier.fillMaxSize()) {
        items(
            items = rockets,
            key = RocketInfo::id,
            contentType = { "rocket" }
        ) { rocket ->
            RocketInfoItem(
                rocket = rocket,
                onClick = onRocketClick,
                onBookmark = onBookmark,
                modifier = collectionCardAnimation()
            )
        }
    }
}
