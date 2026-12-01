package com.nisrulz.example.spacexapi.data.mapper

import com.nisrulz.example.spacexapi.domain.model.DetailField
import com.nisrulz.example.spacexapi.domain.model.LaunchExtraData
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.model.DetailLink
import com.nisrulz.example.spacexapi.network.dto.Failure
import com.nisrulz.example.spacexapi.network.dto.Fairings
import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse

fun LaunchInfoResponse.toDomainModel() = LaunchInfo(
    date_local = date_local,
    details = details,
    flight_number = flight_number,
    id = id,
    logo = preferredImagePath()?.resolveImageUrl(),
    name = name,
    success = success,
    extraData = toLaunchExtraData(),
    isBookmarked = false
)

private fun LaunchInfoResponse.preferredImagePath(): String? =
    links.images?.small?.firstOrNull() ?: links.patch?.small

private fun LaunchInfoResponse.toLaunchExtraData() = LaunchExtraData(
    fields = detailFields(),
    links = detailLinks()
)

private fun LaunchInfoResponse.detailFields(): List<DetailField> = buildList {
    date_utc.takeIf(String::isNotBlank)?.let {
        add(DetailField("UTC date", it.substringBefore('T')))
    }
    static_fire_date_utc.takeIf(String::isNotBlank)?.let {
        add(DetailField("Static fire date", it.substringBefore('T')))
    }
    window.takeIf { it > 0 }?.let {
        add(DetailField("Launch window", "$it seconds"))
    }
    payloads.size.takeIf { it > 0 }?.let {
        add(DetailField("Payloads", it.toString()))
    }
    capsules.size.takeIf { it > 0 }?.let {
        add(DetailField("Capsules", it.toString()))
    }
    ships.size.takeIf { it > 0 }?.let {
        add(DetailField("Ships", it.toString()))
    }
    crew.mapNotNull { it.role.takeIf(String::isNotBlank) }
        .distinct()
        .takeIf { it.isNotEmpty() }
        ?.let { add(DetailField("Crew roles", it.joinToString())) }

    val coreFlights = cores.mapNotNull { core -> core.flight.takeIf { it > 0 } }.distinct()
    coreFlights.takeIf { it.isNotEmpty() }?.let {
        add(DetailField("Core flights", it.joinToString()))
    }

    failures.forEachIndexed { index, failure ->
        val label = if (failures.size == 1) "Failure" else "Failure ${index + 1}"
        failure.toDetailField(label)?.let(::add)
    }
    fairings?.toDetailField()?.let(::add)
}

private fun Failure.toDetailField(label: String): DetailField? {
    val reasonText = reason.trim()
    if (reasonText.isEmpty()) return null

    val context = buildList {
        if (time > 0) add("T+$time s")
        if (altitude > 0) add("$altitude km")
    }
    val description = if (context.isEmpty()) reasonText else "$reasonText (${context.joinToString()})"
    return DetailField(label, description)
}

private fun Fairings.toDetailField(): DetailField? {
    val status = buildList {
        if (reused) add("Reused")
        if (recovery_attempt) add("Recovery attempted")
        if (recovered) add("Recovered")
    }
    if (status.isEmpty()) return null
    return DetailField("Fairings", status.joinToString())
}

private fun LaunchInfoResponse.detailLinks(): List<DetailLink> = buildList {
    addHttpLink("Webcast", links.webcast)
    addHttpLink("Article", links.article)
    addHttpLink("Press kit", links.presskit)
    addHttpLink("Wikipedia", links.wikipedia)
    if (links.webcast.isBlank() && links.youtube_id.isNotBlank()) {
        addHttpLink("YouTube", "https://youtu.be/${links.youtube_id}")
    }
    links.reddit?.let { reddit ->
        addHttpLink("Reddit campaign", reddit.campaign)
        addHttpLink("Reddit launch", reddit.launch)
        addHttpLink("Reddit media", reddit.media)
        addHttpLink("Reddit recovery", reddit.recovery)
    }
}.distinctBy(DetailLink::url)

private fun MutableList<DetailLink>.addHttpLink(label: String, url: String) {
    val value = url.trim()
    if (value.startsWith("https://", ignoreCase = true) || value.startsWith("http://", ignoreCase = true)) {
        add(DetailLink(label = label, url = value))
    }
}

fun List<LaunchInfoResponse>.toDomainModelList(): List<LaunchInfo> = map(LaunchInfoResponse::toDomainModel)
