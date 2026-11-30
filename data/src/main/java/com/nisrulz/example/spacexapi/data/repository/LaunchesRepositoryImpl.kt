package com.nisrulz.example.spacexapi.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.nisrulz.example.spacexapi.common.contract.utils.NetworkUtils
import com.nisrulz.example.spacexapi.data.mapper.toDomainModelList
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import com.nisrulz.example.spacexapi.domain.repository.LaunchesRepository
import com.nisrulz.example.spacexapi.network.LaunchesRemoteDataSource
import com.nisrulz.example.spacexapi.storage.LaunchesLocalDataSource
import kotlinx.coroutines.flow.Flow

class LaunchesRepositoryImpl(
    private val localDataSource: LaunchesLocalDataSource,
    private val remoteDataSource: LaunchesRemoteDataSource,
    private val networkUtils: NetworkUtils
) : LaunchesRepository {
    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedLaunches() = Pager(
        config = PagingConfig(pageSize = 20, enablePlaceholders = false),
        remoteMediator = LaunchesRemoteMediator(
            remoteDataSource = remoteDataSource,
            localDataSource = localDataSource,
        ),
        pagingSourceFactory = {
            localDataSource.getPagedLaunches()
        },
    ).flow

    override suspend fun getLaunches(): Flow<List<LaunchInfo>> {
        if (networkUtils.isInternetAvailable()) {
            runCatching {
                val apiResponse = remoteDataSource.getAllLaunches()

                if (apiResponse.isNotEmpty()) {
                    localDataSource.replaceAllPreservingBookmarks(apiResponse.toDomainModelList())
                }
            }
        }

        return localDataSource.getAll()
    }

    override fun getLaunchDetail(id: String): Flow<LaunchInfo?> =
        localDataSource.observeById(id)

    override suspend fun getBookmarkedLaunches(): Flow<List<LaunchInfo>> {
        return localDataSource.getBookmarkedLaunches()
    }

    override suspend fun setLaunchBookmark(id: String, value: Boolean) {
        val launch = localDataSource.getById(id)
        launch?.copy(isBookmarked = value)?.let {
            localDataSource.update(it)
        }
    }
}
