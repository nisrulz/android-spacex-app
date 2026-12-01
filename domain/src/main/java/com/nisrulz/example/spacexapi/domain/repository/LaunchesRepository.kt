package com.nisrulz.example.spacexapi.domain.repository

import androidx.paging.PagingData
import com.nisrulz.example.spacexapi.domain.model.LaunchInfo
import kotlinx.coroutines.flow.Flow

interface LaunchesRepository {
    suspend fun getLaunches(): Flow<List<LaunchInfo>>

    fun getPagedLaunches(): Flow<PagingData<LaunchInfo>>

    suspend fun getBookmarkedLaunches(): Flow<List<LaunchInfo>>

    fun getLaunchDetail(id: String): Flow<LaunchInfo?>

    suspend fun setLaunchBookmark(
        id: String,
        value: Boolean,
    )
}
