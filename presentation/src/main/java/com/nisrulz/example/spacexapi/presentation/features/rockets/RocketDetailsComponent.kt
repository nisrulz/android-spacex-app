package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nisrulz.example.spacexapi.domain.model.DetailField
import com.nisrulz.example.spacexapi.domain.model.DetailLink
import com.nisrulz.example.spacexapi.domain.model.RocketEnginesInfo
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.model.RocketStageInfo
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.features.components.DetailSection
import com.nisrulz.example.spacexapi.presentation.features.components.DetailLinksSection
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar

@Composable
fun RocketDetailsComponent(
    rocket: RocketInfo,
    onBookmark: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        TitleBar(
            leftNavButtonIcon = R.drawable.back,
            leftNavButtonAction = onBack,
            rightNavButtonIcon = if (rocket.isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked,
            rightNavButtonAction = onBookmark
        )
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
            Text(rocket.name, style = MaterialTheme.typography.headlineMedium)
            RocketArtworkGallery(
                imageUrls = rocket.imageUrls,
                imageDescription = "${rocket.name} rocket"
            )
            DetailSection(
                title = "Overview",
                description = rocket.description,
                fields = rocket.overviewFields()
            )
            DetailSection(
                title = "First stage",
                fields = rocket.firstStage.toFields()
            )
            DetailSection(
                title = "Second stage",
                fields = rocket.secondStage.toFields()
            )
            DetailSection(
                title = "Engines",
                fields = rocket.engines.toFields()
            )
            DetailSection(
                title = "Landing legs",
                fields = listOfNotNull(
                    rocket.landingLegs?.number?.takeIf { it > 0 }?.let { DetailField("Number", it.toString()) },
                    rocket.landingLegs?.material?.takeIf(String::isNotBlank)?.let { DetailField("Material", it) }
                )
            )
            DetailSection(
                title = "Payload weights",
                fields = rocket.payloadWeights.mapNotNull { payload ->
                    val weight = payload.kg?.takeIf { it > 0 }?.let { "${it.format()} kg" }
                        ?: payload.lb?.takeIf { it > 0 }?.let { "${it.format()} lb" }
                    weight?.let { DetailField(payload.name.ifBlank { payload.id }, it) }
                }
            )
            DetailLinksSection(
                links = listOfNotNull(rocket.wikipedia?.takeIf(String::isNotBlank)?.let {
                    DetailLink("Wikipedia", it)
                })
            )
        }
    }
}

@Composable
private fun RocketArtworkGallery(imageUrls: List<String>, imageDescription: String) {
    val images = imageUrls.filter(String::isNotBlank)
    if (images.isEmpty()) return

    val context = LocalContext.current
    val placeholder = painterResource(R.drawable.placeholder)
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val imageWidth = maxWidth.coerceAtMost(560.dp)
        LazyRow(
            contentPadding = PaddingValues(vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(images) { imageUrl ->
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(imageUrl)
                        .crossfade(true)
                        .build(),
                    placeholder = placeholder,
                    contentDescription = imageDescription,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.width(imageWidth).height(240.dp)
                )
            }
        }
    }
}

private fun RocketInfo.overviewFields() = buildList {
    add(DetailField("Status", if (active) "Active" else "Inactive"))
    firstFlight.takeIf(String::isNotBlank)?.let { add(DetailField("First flight", it)) }
    if (stages > 0) add(DetailField("Stages", stages.toString()))
    if (boosters > 0) add(DetailField("Boosters", boosters.toString()))
    engineCount?.takeIf { it > 0 }?.let { add(DetailField("Engines", it.toString())) }
    successRatePercentage.takeIf { it > 0 }?.let {
        add(DetailField("Success rate", "$it%"))
    }
    heightMeters?.takeIf { it > 0 }?.let { add(DetailField("Height", "${it.format()} m")) }
    diameterMeters?.takeIf { it > 0 }?.let { add(DetailField("Diameter", "${it.format()} m")) }
    massKg?.takeIf { it > 0 }?.let { add(DetailField("Mass", "${it.format()} kg")) }
    costPerLaunch?.takeIf { it > 0 }?.let { add(DetailField("Cost per launch", "USD $it")) }
    country.takeIf(String::isNotBlank)?.let { add(DetailField("Country", it)) }
    company.takeIf(String::isNotBlank)?.let { add(DetailField("Company", it)) }
    type.takeIf(String::isNotBlank)?.let { add(DetailField("Type", it)) }
}

private fun RocketStageInfo?.toFields(): List<DetailField> = this?.let { stage ->
    listOfNotNull(
        stage.reusable?.let { DetailField("Reusable", if (it) "Yes" else "No") },
        stage.engineCount?.takeIf { it > 0 }?.let { DetailField("Engines", it.toString()) },
        stage.fuelAmountTons?.takeIf { it > 0 }?.let { DetailField("Fuel", "${it.format()} tons") },
        stage.burnTimeSeconds?.takeIf { it > 0 }?.let { DetailField("Burn time", "$it seconds") },
        stage.thrustSeaLevelKn?.takeIf { it > 0 }?.let { DetailField("Sea level thrust", "${it.format()} kN") },
        stage.thrustVacuumKn?.takeIf { it > 0 }?.let { DetailField("Vacuum thrust", "${it.format()} kN") },
        stage.thrustKn?.takeIf { it > 0 }?.let { DetailField("Thrust", "${it.format()} kN") },
        stage.payloadOption?.takeIf(String::isNotBlank)?.let { DetailField("Payload option", it) },
        stage.fairingHeightMeters?.takeIf { it > 0 }?.let { DetailField("Fairing height", "${it.format()} m") },
        stage.fairingDiameterMeters?.takeIf { it > 0 }?.let { DetailField("Fairing diameter", "${it.format()} m") }
    )
} ?: emptyList()

private fun RocketEnginesInfo?.toFields(): List<DetailField> = this?.let { engines ->
    listOfNotNull(
        engines.number?.takeIf { it > 0 }?.let { DetailField("Number", it.toString()) },
        engines.type?.takeIf(String::isNotBlank)?.let { DetailField("Type", it) },
        engines.version?.takeIf(String::isNotBlank)?.let { DetailField("Version", it) },
        engines.layout?.takeIf(String::isNotBlank)?.let { DetailField("Layout", it) },
        engines.engineLossMax?.takeIf { it > 0 }?.let { DetailField("Engine loss max", it.toString()) },
        engines.propellant1?.takeIf(String::isNotBlank)?.let { DetailField("Propellant 1", it) },
        engines.propellant2?.takeIf(String::isNotBlank)?.let { DetailField("Propellant 2", it) },
        engines.thrustToWeight?.takeIf { it > 0 }?.let { DetailField("Thrust to weight", it.format()) },
        engines.ispSeaLevel?.takeIf { it > 0 }?.let { DetailField("Sea level ISP", it.format()) },
        engines.ispVacuum?.takeIf { it > 0 }?.let { DetailField("Vacuum ISP", it.format()) },
        engines.thrustSeaLevelKn?.takeIf { it > 0 }?.let { DetailField("Sea level thrust", "${it.format()} kN") },
        engines.thrustVacuumKn?.takeIf { it > 0 }?.let { DetailField("Vacuum thrust", "${it.format()} kN") }
    )
} ?: emptyList()

private fun Double.format(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()
