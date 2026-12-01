package com.nisrulz.example.spacexapi.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LaunchExtraData(
    val fields: List<DetailField> = emptyList(),
    val links: List<DetailLink> = emptyList(),
)

object LaunchExtraDataCodec {
    private val json = Json

    fun encode(value: LaunchExtraData): String? =
        value.takeIf { it.fields.isNotEmpty() || it.links.isNotEmpty() }
            ?.let(json::encodeToString)

    fun decode(value: String?): LaunchExtraData =
        value?.let { encoded ->
            runCatching { json.decodeFromString<LaunchExtraData>(encoded) }.getOrNull()
        } ?: LaunchExtraData()
}
