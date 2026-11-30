package com.nisrulz.example.spacexapi.data.mapper

import com.nisrulz.example.spacexapi.data.BuildConfig
import com.nisrulz.example.spacexapi.domain.model.LaunchDetailField
import com.nisrulz.example.spacexapi.domain.model.LaunchExtraData
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.model.LaunchLink
import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse
import java.net.URI

private fun String?.resolveImageUrl(): String? = this?.let { imageUrl ->
    if (imageUrl.startsWith('/')) {
        URI(BuildConfig.API_BASE_URL).resolve(imageUrl).toString()
    } else {
        imageUrl
    }
}

fun LaunchInfoResponse.toDomainModel() = LaunchInfo(
    date_local = date_local,
    details = details,
    flight_number = flight_number,
    id = id,
    logo = (links.images?.small?.firstOrNull() ?: links.patch?.small).resolveImageUrl(),
    name = name,
    success = success,
    extraData = toLaunchExtraData(),
    isBookmarked = false
)

private fun LaunchInfoResponse.toLaunchExtraData(): LaunchExtraData {
    val fields = buildList {
        date_utc.takeIf(String::isNotBlank)?.let {
            add(LaunchDetailField("UTC date", it.substringBefore('T')))
        }
        static_fire_date_utc.takeIf(String::isNotBlank)?.let {
            add(LaunchDetailField("Static fire date", it.substringBefore('T')))
        }
        window.takeIf { it > 0 }?.let {
            add(LaunchDetailField("Launch window", "$it seconds"))
        }
        payloads.size.takeIf { it > 0 }?.let {
            add(LaunchDetailField("Payloads", it.toString()))
        }
        capsules.size.takeIf { it > 0 }?.let {
            add(LaunchDetailField("Capsules", it.toString()))
        }
        ships.size.takeIf { it > 0 }?.let {
            add(LaunchDetailField("Ships", it.toString()))
        }
        crew.mapNotNull { it.role.takeIf(String::isNotBlank) }
            .distinct()
            .takeIf { it.isNotEmpty() }
            ?.let { add(LaunchDetailField("Crew roles", it.joinToString())) }

        val coreFlights = cores.mapNotNull { core -> core.flight.takeIf { it > 0 } }.distinct()
        coreFlights.takeIf { it.isNotEmpty() }?.let {
            add(LaunchDetailField("Core flights", it.joinToString()))
        }

        failures.forEachIndexed { index, failure ->
            val reason = failure.reason.trim()
            if (reason.isNotEmpty()) {
                val context = buildList {
                    failure.time.takeIf { it > 0 }?.let { add("T+$it s") }
                    failure.altitude.takeIf { it > 0 }?.let { add("$it km") }
                }
                val description = if (context.isEmpty()) reason else "$reason (${context.joinToString()})"
                val label = if (failures.size == 1) "Failure" else "Failure ${index + 1}"
                add(LaunchDetailField(label, description))
            }
        }

        fairings?.let { fairings ->
            val status = buildList {
                if (fairings.reused) add("Reused")
                if (fairings.recovery_attempt) add("Recovery attempted")
                if (fairings.recovered) add("Recovered")
            }
            status.takeIf { it.isNotEmpty() }?.let {
                add(LaunchDetailField("Fairings", it.joinToString()))
            }
        }
    }

    val launchLinks = buildList {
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
    }.distinctBy(LaunchLink::url)

    return LaunchExtraData(fields = fields, links = launchLinks)
}

private fun MutableList<LaunchLink>.addHttpLink(label: String, url: String) {
    val value = url.trim()
    if (value.startsWith("https://", ignoreCase = true) || value.startsWith("http://", ignoreCase = true)) {
        add(LaunchLink(label = label, url = value))
    }
}

fun List<LaunchInfoResponse>.toDomainModelList(): List<LaunchInfo> = this.map { it.toDomainModel() }
