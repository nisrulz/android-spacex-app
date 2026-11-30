package com.nisrulz.example.spacexapi.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed class NavigationRoute : NavKey

@Serializable
@SerialName("com.nisrulz.example.spacexapi.presentation.navigation.Home")
data object LaunchesRoute : NavigationRoute()

@Serializable
@SerialName("com.nisrulz.example.spacexapi.presentation.navigation.Bookmarks")
data object BookmarksRoute : NavigationRoute()

@Serializable
@SerialName("com.nisrulz.example.spacexapi.presentation.navigation.Rockets")
data object RocketsRoute : NavigationRoute()

@Serializable
@SerialName("com.nisrulz.example.spacexapi.presentation.navigation.Details")
data class LaunchDetailsRoute(val launchId: String) : NavigationRoute()

@Serializable
@SerialName("com.nisrulz.example.spacexapi.presentation.navigation.RocketDetails")
data class RocketDetailsRoute(val rocketId: String) : NavigationRoute()

