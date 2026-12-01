package com.nisrulz.example.spacexapi.data.repository

import com.nisrulz.example.spacexapi.data.mapper.toDomainModel
import com.nisrulz.example.spacexapi.data.mapper.toDomainModels
import com.nisrulz.example.spacexapi.domain.model.RocketInfo
import com.nisrulz.example.spacexapi.domain.repository.RocketsRepository
import com.nisrulz.example.spacexapi.network.RocketsRemoteDataSource
import com.nisrulz.example.spacexapi.storage.RocketsLocalDataSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.transformLatest

class RocketsRepositoryImpl(
    private val remoteDataSource: RocketsRemoteDataSource,
    private val localDataSource: RocketsLocalDataSource
) : RocketsRepository {
    override suspend fun getRockets(): List<RocketInfo> {
        val bookmarkedIds = localDataSource.getAllBookmarkedRockets().first().map(RocketInfo::id).toSet()
        return remoteDataSource.getAllRockets().toDomainModels().map { rocket ->
            rocket.copy(isBookmarked = rocket.id in bookmarkedIds)
        }
    }

    override suspend fun getRocket(id: String): RocketInfo {
        val bookmarkedRocket = localDataSource.getAllBookmarkedRockets().first().firstOrNull { it.id == id }
        val rocket = try {
            remoteDataSource.getRocket(id).toDomainModel()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            bookmarkedRocket ?: throw error
        }
        return rocket.copy(isBookmarked = bookmarkedRocket != null)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getBookmarkedRockets(): Flow<List<RocketInfo>> = flow {
        var imagesByRocketId: Map<String, List<String>>? = null
        emitAll(localDataSource.getAllBookmarkedRockets().transformLatest { bookmarks ->
            emit(bookmarks.withMissingImagesFilled(imagesByRocketId.orEmpty()))

            val needsImages = bookmarks.any(RocketInfo::isMissingArtwork)
            if (imagesByRocketId != null || !needsImages) return@transformLatest

            val refreshedImages = fetchRocketImagesOrNull() ?: return@transformLatest
            imagesByRocketId = refreshedImages
            emit(bookmarks.withMissingImagesFilled(refreshedImages))
        })
    }

    private suspend fun fetchRocketImagesOrNull(): Map<String, List<String>>? = try {
        remoteDataSource.getAllRockets().toDomainModels()
            .associate { rocket -> rocket.id to rocket.imageUrls.filter(String::isNotBlank) }
    } catch (error: CancellationException) {
        throw error
    } catch (_: Exception) {
        null
    }

    override suspend fun setRocketBookmark(rocket: RocketInfo, bookmarked: Boolean) {
        localDataSource.setRocketBookmarked(rocket, bookmarked)
    }
}

private fun RocketInfo.isMissingArtwork(): Boolean = imageUrls.none(String::isNotBlank)

private fun List<RocketInfo>.withMissingImagesFilled(
    imagesByRocketId: Map<String, List<String>>
): List<RocketInfo> = map { rocket ->
    val availableImages = imagesByRocketId[rocket.id].orEmpty()
    if (rocket.isMissingArtwork() && availableImages.isNotEmpty()) {
        rocket.copy(imageUrls = availableImages)
    } else {
        rocket
    }
}
