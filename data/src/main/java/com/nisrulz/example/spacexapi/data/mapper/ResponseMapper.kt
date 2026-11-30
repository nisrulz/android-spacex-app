package com.nisrulz.example.spacexapi.data.mapper

import com.nisrulz.example.spacexapi.data.BuildConfig
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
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
    isBookmarked = false
)

fun List<LaunchInfoResponse>.toDomainModelList(): List<LaunchInfo> = this.map { it.toDomainModel() }
