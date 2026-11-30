package com.nisrulz.example.spacexapi.storage.roomdb.mapper

import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.model.LaunchExtraDataCodec
import com.nisrulz.example.spacexapi.storage.roomdb.entity.LaunchInfoEntity

fun LaunchInfoEntity.toDomainModel(): LaunchInfo {
    return LaunchInfo(
        date_local = date_local,
        details = details,
        extraData = LaunchExtraDataCodec.decode(extraDataJson),
        flight_number = flight_number,
        id = id,
        logo = logo,
        name = name,
        success = success,
        isBookmarked = isBookmarked
    )
}

fun LaunchInfo.toEntity(position: Int = 0, isInLaunchFeed: Boolean = true): LaunchInfoEntity {
    return LaunchInfoEntity(
        date_local = date_local,
        details = details,
        extraDataJson = LaunchExtraDataCodec.encode(extraData),
        flight_number = flight_number,
        id = id,
        logo = logo,
        name = name,
        success = success,
        isBookmarked = isBookmarked,
        position = position,
        isInLaunchFeed = isInLaunchFeed,
    )
}

fun List<LaunchInfoEntity>.toDomainModelList(): List<LaunchInfo> {
    return map { it.toDomainModel() }
}

fun List<LaunchInfo>.toEntityList(startPosition: Int = 0): List<LaunchInfoEntity> {
    return mapIndexed { index, launchInfo -> launchInfo.toEntity(startPosition + index) }
}
