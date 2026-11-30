package com.nisrulz.example.spacexapi.data.repository

import com.nisrulz.example.spacexapi.data.mapper.toDomainModels
import com.nisrulz.example.spacexapi.data.mapper.toDomainModel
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
            fun withCurrentImages(images: Map<String, List<String>>) = bookmarks.map { rocket ->
                val currentImages = images[rocket.id].orEmpty()
                if (rocket.imageUrls.none(String::isNotBlank) && currentImages.isNotEmpty()) {
                    rocket.copy(imageUrls = currentImages)
                } else {
                    rocket
                }
            }

            val availableImages = imagesByRocketId
            emit(withCurrentImages(availableImages.orEmpty()))
            if (availableImages == null && bookmarks.any { it.imageUrls.none(String::isNotBlank) }) {
                val refreshedImages = try {
                    remoteDataSource.getAllRockets().toDomainModels()
                        .associate { it.id to it.imageUrls.filter(String::isNotBlank) }
                } catch (error: CancellationException) {
                    throw error
                } catch (_: Exception) {
                    return@transformLatest
                }
                imagesByRocketId = refreshedImages
                emit(withCurrentImages(refreshedImages))
            }
        })
    }

    override suspend fun setRocketBookmark(rocket: RocketInfo, bookmarked: Boolean) {
        localDataSource.setRocketBookmarked(rocket, bookmarked)
    }
}
