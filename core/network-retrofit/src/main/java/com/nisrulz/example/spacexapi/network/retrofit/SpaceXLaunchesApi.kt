package com.nisrulz.example.spacexapi.network.retrofit

import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.dto.LaunchInfoResponse
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryRequest
import com.nisrulz.example.spacexapi.network.dto.LaunchesQueryResponse
import com.nisrulz.example.spacexapi.network.dto.RocketResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SpaceXLaunchesApi : RemoteDataSource {
    @GET("v5/launches")
    override suspend fun getAllLaunches(): List<LaunchInfoResponse>

    @POST("v5/launches/query")
    override suspend fun getLaunchesPage(@Body request: LaunchesQueryRequest): LaunchesQueryResponse

    @GET("v4/rockets")
    override suspend fun getAllRockets(): List<RocketResponse>

    @GET("v4/rockets/{id}")
    override suspend fun getRocket(@Path("id") id: String): RocketResponse
}
