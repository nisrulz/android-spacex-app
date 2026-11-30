package com.nisrulz.example.spacexapi.network.retrofit.di

import com.nisrulz.example.spacexapi.network.RemoteDataSource
import com.nisrulz.example.spacexapi.network.LaunchesRemoteDataSource
import com.nisrulz.example.spacexapi.network.RocketsRemoteDataSource
import com.nisrulz.example.spacexapi.network.retrofit.BuildConfig
import com.nisrulz.example.spacexapi.network.retrofit.SpaceXLaunchesApi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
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
    abstract fun bindRemoteDataSource(impl: SpaceXLaunchesApi): RemoteDataSource

    @Binds
    @Singleton
    abstract fun bindLaunchesRemoteDataSource(impl: SpaceXLaunchesApi): LaunchesRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindRocketsRemoteDataSource(impl: SpaceXLaunchesApi): RocketsRemoteDataSource

    companion object {
        @Provides
        @Singleton
        fun provideApiService(retrofit: Retrofit): SpaceXLaunchesApi {
            return retrofit.create(SpaceXLaunchesApi::class.java)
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
            val json = Json {
                coerceInputValues = true
                ignoreUnknownKeys = true
            }
            return json.asConverterFactory("application/json".toMediaType())
        }

        @Provides
        @Singleton
        internal fun provideOkhttpClient(
            cacheLoggingInterceptor: CacheLoggingInterceptor,
            httpLoggingInterceptor: JSONPrettyPrintHttpLoggingInterceptor,
        ): OkHttpClient {
            val okhttpBuilder = OkHttpClient.Builder()

            with(okhttpBuilder) {
                val timeOutInSeconds = 10L
                connectTimeout(timeOutInSeconds, TimeUnit.SECONDS)
                readTimeout(timeOutInSeconds, TimeUnit.SECONDS)
                writeTimeout(timeOutInSeconds, TimeUnit.SECONDS)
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
