package com.nisrulz.example.spacexapi.presentation.features.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nisrulz.example.spacexapi.common.contract.utils.SingleValueCallback
import com.nisrulz.example.spacexapi.domain.model.RocketInfo

@Composable
fun RocketInfoItem(
    rocket: RocketInfo,
    onClick: SingleValueCallback<String>,
    onBookmark: SingleValueCallback<RocketInfo>,
    modifier: Modifier = Modifier
) {
    val specifications = buildList {
        if (rocket.stages > 0) add("${rocket.stages} stages")
        if (rocket.boosters > 0) add("${rocket.boosters} boosters")
        rocket.engineCount?.takeIf { it > 0 }?.let { add("$it engines") }
        rocket.heightMeters?.takeIf { it > 0 }?.let { add("${it} m") }
    }

    CollectionInfoCard(
        imageUrl = rocket.imageUrls.firstOrNull(String::isNotBlank),
        imageDescription = "${rocket.name} rocket",
        eyebrow = if (rocket.active) "ACTIVE" else "INACTIVE",
        title = rocket.name,
        subtitle = rocket.firstFlight.takeIf(String::isNotBlank)?.let { "First flight: $it" },
        supportingText = specifications.joinToString(" · ").takeIf(String::isNotBlank),
        isBookmarked = rocket.isBookmarked,
        onBookmark = { onBookmark(rocket) },
        onClick = { onClick(rocket.id) },
        modifier = modifier
    )
}
