package com.nisrulz.example.spacexapi.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class RocketResponse(
    val height: RocketDimensionResponse? = null,
    val diameter: RocketDimensionResponse? = null,
    val mass: RocketMassResponse? = null,
    val first_stage: RocketStageResponse? = null,
    val second_stage: RocketStageResponse? = null,
    val engines: RocketEnginesResponse? = null,
    val landing_legs: RocketLandingLegsResponse? = null,
    val payload_weights: List<RocketPayloadWeightResponse> = emptyList(),
    val images: List<String> = emptyList(),
    val name: String = "",
    val type: String = "",
    val active: Boolean = false,
    val stages: Int = 0,
    val boosters: Int = 0,
    val cost_per_launch: Long? = null,
    val success_rate_pct: Int = 0,
    val first_flight: String = "",
    val country: String = "",
    val company: String = "",
    val description: String = "",
    val wikipedia: String? = null,
    val id: String = ""
)

@Serializable
data class RocketDimensionResponse(
    val meters: Double? = null
)

@Serializable
data class RocketMassResponse(
    val kg: Double? = null
)

@Serializable
data class RocketEnginesResponse(
    val isp: RocketIspResponse? = null,
    val thrust_sea_level: RocketThrustResponse? = null,
    val thrust_vacuum: RocketThrustResponse? = null,
    val number: Int? = null,
    val type: String? = null,
    val version: String? = null,
    val layout: String? = null,
    val engine_loss_max: Int? = null,
    val propellant_1: String? = null,
    val propellant_2: String? = null,
    val thrust_to_weight: Double? = null
)

@Serializable
data class RocketStageResponse(
    val thrust_sea_level: RocketThrustResponse? = null,
    val thrust_vacuum: RocketThrustResponse? = null,
    val thrust: RocketThrustResponse? = null,
    val reusable: Boolean? = null,
    val engines: Int? = null,
    val fuel_amount_tons: Double? = null,
    val burn_time_sec: Int? = null,
    val payloads: RocketStagePayloadsResponse? = null
)

@Serializable
data class RocketStagePayloadsResponse(
    val composite_fairing: RocketCompositeFairingResponse? = null,
    val option_1: String? = null
)

@Serializable
data class RocketCompositeFairingResponse(
    val height: RocketDimensionResponse? = null,
    val diameter: RocketDimensionResponse? = null
)

@Serializable
data class RocketThrustResponse(
    val kN: Double? = null,
    val lbf: Double? = null
)

@Serializable
data class RocketIspResponse(
    val sea_level: Double? = null,
    val vacuum: Double? = null
)

@Serializable
data class RocketLandingLegsResponse(
    val number: Int? = null,
    val material: String? = null
)

@Serializable
data class RocketPayloadWeightResponse(
    val id: String = "",
    val name: String = "",
    val kg: Double? = null,
    val lb: Double? = null
)
