package com.nisrulz.example.spacexapi.presentation.features.rockets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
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
import com.nisrulz.example.spacexapi.domain.model.LaunchDetailField
import com.nisrulz.example.spacexapi.domain.model.LaunchLink
import com.nisrulz.example.spacexapi.domain.model.RocketEnginesInfo
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.model.RocketStageInfo
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.features.components.LaunchDetailSection
import com.nisrulz.example.spacexapi.presentation.features.components.LaunchLinksSection
import com.nisrulz.example.spacexapi.presentation.features.components.TitleBar

@Composable
fun RocketDetailsComponent(
    rocket: RocketInfo,
    onBookmark: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val images = rocket.imageUrls.filter(String::isNotBlank)
    Column(modifier = modifier.verticalScroll(rememberScrollState())) {
        TitleBar(
            leftNavButtonIcon = R.drawable.back,
            leftNavButtonAction = onBack,
            rightNavButtonIcon = if (rocket.isBookmarked) R.drawable.bookmark else R.drawable.not_bookmarked,
            rightNavButtonAction = onBookmark
        )
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
            Text(rocket.name, style = MaterialTheme.typography.headlineMedium)
            if (images.isNotEmpty()) {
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
                                placeholder = painterResource(R.drawable.placeholder),
                                contentDescription = "${rocket.name} rocket",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.width(imageWidth).height(240.dp)
                            )
                        }
                    }
                }
            }
            LaunchDetailSection(
                title = "Overview",
                description = rocket.description,
                fields = rocket.overviewFields()
            )
            LaunchDetailSection(
                title = "First stage",
                fields = rocket.firstStage.toFields()
            )
            LaunchDetailSection(
                title = "Second stage",
                fields = rocket.secondStage.toFields()
            )
            LaunchDetailSection(
                title = "Engines",
                fields = rocket.engines.toFields()
            )
            LaunchDetailSection(
                title = "Landing legs",
                fields = listOfNotNull(
                    rocket.landingLegs?.number?.takeIf { it > 0 }?.let { LaunchDetailField("Number", it.toString()) },
                    rocket.landingLegs?.material?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Material", it) }
                )
            )
            LaunchDetailSection(
                title = "Payload weights",
                fields = rocket.payloadWeights.mapNotNull { payload ->
                    val weight = payload.kg?.takeIf { it > 0 }?.let { "${it.format()} kg" }
                        ?: payload.lb?.takeIf { it > 0 }?.let { "${it.format()} lb" }
                    weight?.let { LaunchDetailField(payload.name.ifBlank { payload.id }, it) }
                }
            )
            LaunchLinksSection(
                links = listOfNotNull(rocket.wikipedia?.takeIf(String::isNotBlank)?.let {
                    LaunchLink("Wikipedia", it)
                })
            )
        }
    }
}

private fun RocketInfo.overviewFields() = buildList {
    add(LaunchDetailField("Status", if (active) "Active" else "Inactive"))
    firstFlight.takeIf(String::isNotBlank)?.let { add(LaunchDetailField("First flight", it)) }
    if (stages > 0) add(LaunchDetailField("Stages", stages.toString()))
    if (boosters > 0) add(LaunchDetailField("Boosters", boosters.toString()))
    engineCount?.takeIf { it > 0 }?.let { add(LaunchDetailField("Engines", it.toString())) }
    successRatePercentage.takeIf { it > 0 }?.let {
        add(LaunchDetailField("Success rate", "$it%"))
    }
    heightMeters?.takeIf { it > 0 }?.let { add(LaunchDetailField("Height", "${it.format()} m")) }
    diameterMeters?.takeIf { it > 0 }?.let { add(LaunchDetailField("Diameter", "${it.format()} m")) }
    massKg?.takeIf { it > 0 }?.let { add(LaunchDetailField("Mass", "${it.format()} kg")) }
    costPerLaunch?.takeIf { it > 0 }?.let { add(LaunchDetailField("Cost per launch", "USD $it")) }
    country.takeIf(String::isNotBlank)?.let { add(LaunchDetailField("Country", it)) }
    company.takeIf(String::isNotBlank)?.let { add(LaunchDetailField("Company", it)) }
    type.takeIf(String::isNotBlank)?.let { add(LaunchDetailField("Type", it)) }
}

private fun RocketStageInfo?.toFields(): List<LaunchDetailField> = this?.let { stage ->
    listOfNotNull(
        stage.reusable?.let { LaunchDetailField("Reusable", if (it) "Yes" else "No") },
        stage.engineCount?.takeIf { it > 0 }?.let { LaunchDetailField("Engines", it.toString()) },
        stage.fuelAmountTons?.takeIf { it > 0 }?.let { LaunchDetailField("Fuel", "${it.format()} tons") },
        stage.burnTimeSeconds?.takeIf { it > 0 }?.let { LaunchDetailField("Burn time", "$it seconds") },
        stage.thrustSeaLevelKn?.takeIf { it > 0 }?.let { LaunchDetailField("Sea level thrust", "${it.format()} kN") },
        stage.thrustVacuumKn?.takeIf { it > 0 }?.let { LaunchDetailField("Vacuum thrust", "${it.format()} kN") },
        stage.thrustKn?.takeIf { it > 0 }?.let { LaunchDetailField("Thrust", "${it.format()} kN") },
        stage.payloadOption?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Payload option", it) },
        stage.fairingHeightMeters?.takeIf { it > 0 }?.let { LaunchDetailField("Fairing height", "${it.format()} m") },
        stage.fairingDiameterMeters?.takeIf { it > 0 }?.let { LaunchDetailField("Fairing diameter", "${it.format()} m") }
    )
} ?: emptyList()

private fun RocketEnginesInfo?.toFields(): List<LaunchDetailField> = this?.let { engines ->
    listOfNotNull(
        engines.number?.takeIf { it > 0 }?.let { LaunchDetailField("Number", it.toString()) },
        engines.type?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Type", it) },
        engines.version?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Version", it) },
        engines.layout?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Layout", it) },
        engines.engineLossMax?.takeIf { it > 0 }?.let { LaunchDetailField("Engine loss max", it.toString()) },
        engines.propellant1?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Propellant 1", it) },
        engines.propellant2?.takeIf(String::isNotBlank)?.let { LaunchDetailField("Propellant 2", it) },
        engines.thrustToWeight?.takeIf { it > 0 }?.let { LaunchDetailField("Thrust to weight", it.format()) },
        engines.ispSeaLevel?.takeIf { it > 0 }?.let { LaunchDetailField("Sea level ISP", it.format()) },
        engines.ispVacuum?.takeIf { it > 0 }?.let { LaunchDetailField("Vacuum ISP", it.format()) },
        engines.thrustSeaLevelKn?.takeIf { it > 0 }?.let { LaunchDetailField("Sea level thrust", "${it.format()} kN") },
        engines.thrustVacuumKn?.takeIf { it > 0 }?.let { LaunchDetailField("Vacuum thrust", "${it.format()} kN") }
    )
} ?: emptyList()

private fun Double.format(): String = if (this % 1.0 == 0.0) toLong().toString() else toString()
