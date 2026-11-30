package com.nisrulz.example.spacexapi.data.mapper

import com.nisrulz.example.spacexapi.data.BuildConfig
import com.nisrulz.example.spacexapi.domain.model.RocketEnginesInfo
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.model.RocketLandingLegsInfo
import com.nisrulz.example.spacexapi.domain.model.RocketPayloadWeightInfo
import com.nisrulz.example.spacexapi.domain.model.RocketStageInfo
import com.nisrulz.example.spacexapi.network.dto.RocketEnginesResponse
import com.nisrulz.example.spacexapi.network.dto.RocketResponse
import com.nisrulz.example.spacexapi.network.dto.RocketStageResponse
import java.net.URI

fun RocketResponse.toDomainModel(): RocketInfo = RocketInfo(
    id = id,
    name = name,
    description = description,
    imageUrls = images.map { it.resolveImageUrl() },
    active = active,
    firstFlight = first_flight,
    stages = stages,
    boosters = boosters,
    engineCount = engines?.number,
    successRatePercentage = success_rate_pct,
    heightMeters = height?.meters,
    diameterMeters = diameter?.meters,
    massKg = mass?.kg,
    country = country,
    company = company,
    type = type,
    costPerLaunch = cost_per_launch,
    firstStage = first_stage?.toDomainModel(),
    secondStage = second_stage?.toDomainModel(),
    engines = engines?.toDomainModel(),
    landingLegs = landing_legs?.let { RocketLandingLegsInfo(number = it.number, material = it.material) },
    payloadWeights = payload_weights.map {
        RocketPayloadWeightInfo(id = it.id, name = it.name, kg = it.kg, lb = it.lb)
    },
    wikipedia = wikipedia
)

fun List<RocketResponse>.toDomainModels(): List<RocketInfo> = map(RocketResponse::toDomainModel)

private fun RocketStageResponse.toDomainModel() = RocketStageInfo(
    reusable = reusable,
    engineCount = engines,
    fuelAmountTons = fuel_amount_tons,
    burnTimeSeconds = burn_time_sec,
    thrustSeaLevelKn = thrust_sea_level?.kN,
    thrustVacuumKn = thrust_vacuum?.kN,
    thrustKn = thrust?.kN,
    payloadOption = payloads?.option_1,
    fairingHeightMeters = payloads?.composite_fairing?.height?.meters,
    fairingDiameterMeters = payloads?.composite_fairing?.diameter?.meters
)

private fun RocketEnginesResponse.toDomainModel() = RocketEnginesInfo(
    number = number,
    type = type,
    version = version,
    layout = layout,
    engineLossMax = engine_loss_max,
    propellant1 = propellant_1,
    propellant2 = propellant_2,
    thrustToWeight = thrust_to_weight,
    ispSeaLevel = isp?.sea_level,
    ispVacuum = isp?.vacuum,
    thrustSeaLevelKn = thrust_sea_level?.kN,
    thrustVacuumKn = thrust_vacuum?.kN
)

private fun String.resolveImageUrl(): String =
    if (startsWith('/')) URI(BuildConfig.API_BASE_URL).resolve(this).toString() else this
