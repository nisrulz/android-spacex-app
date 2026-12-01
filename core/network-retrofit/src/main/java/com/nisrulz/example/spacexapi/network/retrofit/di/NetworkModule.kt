package com.nisrulz.example.spacexapi.network.retrofit.di

import com.nisrulz.example.spacexapi.network.ApiTimeoutSeconds
import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.LaunchesRemoteDataSource
import com.nisrulz.example.spacexapi.network.RocketsRemoteDataSource
import com.nisrulz.example.spacexapi.network.apiResponseJson
import com.nisrulz.example.spacexapi.network.retrofit.BuildConfig
import com.nisrulz.example.spacexapi.network.retrofit.SpaceXApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkModule {

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(impl: SpaceXApi): RemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLaunchesRemoteDataSource(impl: SpaceXApi): LaunchesRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindRocketsRemoteDataSource(impl: SpaceXApi): RocketsRemoteDataSource

    companion object {
        @Provides
        @Singleton
        fun provideApiService(retrofit: Retrofit): SpaceXApi {
            return retrofit.create(SpaceXApi::class.java)
        }

        @Provides
        @Singleton
        fun provideRetrofit(okHttpClient: OkHttpClient, jsonConverter: Converter.Factory): Retrofit {
            return Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
                .addConverterFactory(jsonConverter).client(okHttpClient).build()
        }

        @Provides
        @Singleton
        fun provideConvertorFactory(): Converter.Factory {
            return apiResponseJson.asConverterFactory("application/json".toMediaType())
        }

        @Provides
        @Singleton
        internal fun provideOkhttpClient(
            cacheLoggingInterceptor: CacheLoggingInterceptor,
            httpLoggingInterceptor: JSONPrettyPrintHttpLoggingInterceptor,
        ): OkHttpClient {
            val okhttpBuilder = OkHttpClient.Builder()

            with(okhttpBuilder) {
                connectTimeout(ApiTimeoutSeconds, TimeUnit.SECONDS)
                readTimeout(ApiTimeoutSeconds, TimeUnit.SECONDS)
                writeTimeout(ApiTimeoutSeconds, TimeUnit.SECONDS)
                addInterceptor(cacheLoggingInterceptor)
                addInterceptor(httpLoggingInterceptor)
            }

            return okhttpBuilder.build()
        }

        @Provides
        @Singleton
        internal fun provideLoggingInterceptor(): JSONPrettyPrintHttpLoggingInterceptor {
            return JSONPrettyPrintHttpLoggingInterceptor(enabled = BuildConfig.DEBUG)
        }

        @Provides
        @Singleton
        internal fun provideCacheLoggingInterceptor(): CacheLoggingInterceptor {
            return CacheLoggingInterceptor()
        }
    }
}
