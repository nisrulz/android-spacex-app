package com.nisrulz.example.spacexapi.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class RocketInfo(
    val id: String,
    val name: String,
    val description: String,
    val imageUrls: List<String>,
    val active: Boolean,
    val firstFlight: String,
    val stages: Int,
    val boosters: Int,
    val engineCount: Int? = null,
    val successRatePercentage: Int = 0,
    val heightMeters: Double? = null,
    val diameterMeters: Double? = null,
    val massKg: Double? = null,
    val country: String = "",
    val company: String = "",
    val type: String = "",
    val costPerLaunch: Long? = null,
    val firstStage: RocketStageInfo? = null,
    val secondStage: RocketStageInfo? = null,
    val engines: RocketEnginesInfo? = null,
    val landingLegs: RocketLandingLegsInfo? = null,
    val payloadWeights: List<RocketPayloadWeightInfo> = emptyList(),
    val wikipedia: String? = null,
    val isBookmarked: Boolean = false
)

@Serializable
data class RocketStageInfo(
    val reusable: Boolean? = null,
    val engineCount: Int? = null,
    val fuelAmountTons: Double? = null,
    val burnTimeSeconds: Int? = null,
    val thrustSeaLevelKn: Double? = null,
    val thrustVacuumKn: Double? = null,
    val thrustKn: Double? = null,
    val payloadOption: String? = null,
    val fairingHeightMeters: Double? = null,
    val fairingDiameterMeters: Double? = null
)

@Serializable
data class RocketEnginesInfo(
    val number: Int? = null,
    val type: String? = null,
    val version: String? = null,
    val layout: String? = null,
    val engineLossMax: Int? = null,
    val propellant1: String? = null,
    val propellant2: String? = null,
    val thrustToWeight: Double? = null,
    val ispSeaLevel: Double? = null,
    val ispVacuum: Double? = null,
    val thrustSeaLevelKn: Double? = null,
    val thrustVacuumKn: Double? = null
)

@Serializable
data class RocketLandingLegsInfo(
    val number: Int? = null,
    val material: String? = null
)

@Serializable
data class RocketPayloadWeightInfo(
    val id: String,
    val name: String,
    val kg: Double? = null,
    val lb: Double? = null
)
