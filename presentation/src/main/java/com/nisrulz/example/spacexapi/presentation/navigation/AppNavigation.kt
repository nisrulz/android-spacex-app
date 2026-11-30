package com.nisrulz.example.spacexapi.presentation.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.nisrulz.example.spacexapi.presentation.R
import com.nisrulz.example.spacexapi.presentation.features.bookmarks.BookmarksScreen
import com.nisrulz.example.spacexapi.presentation.features.launchdetails.LaunchDetailsScreen
import com.nisrulz.example.spacexapi.presentation.features.launches.LaunchesScreen
import com.nisrulz.example.spacexapi.presentation.features.rockets.RocketDetailsScreen
import com.nisrulz.example.spacexapi.presentation.features.rockets.RocketsScreen

private data class NavigationDestination(
    val route: NavigationRoute,
    val label: String,
    @DrawableRes val icon: Int
)

private val topLevelDestinations = listOf(
    NavigationDestination(LaunchesRoute, "Launches", R.drawable.list_all),
    NavigationDestination(RocketsRoute, "Rockets", R.drawable.rockets),
    NavigationDestination(BookmarksRoute, "Bookmarks", R.drawable.bookmarks)
)
private val topLevelRoutes = topLevelDestinations.map { it.route }.toSet()
private const val SlideDurationMillis = 300

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(LaunchesRoute)
    val navigator = remember(backStack) { Navigator(backStack) }
    val navigationState = rememberNavigationSuiteScaffoldState()
    val currentRoot = backStack.lastOrNull { it in topLevelRoutes }
    val currentRoute = backStack.lastOrNull()
    val isDetail = currentRoute is LaunchDetailsRoute || currentRoute is RocketDetailsRoute

    LaunchedEffect(isDetail) {
        if (isDetail) navigationState.hide() else navigationState.show()
    }

    val palette = MaterialTheme.colorScheme
    val navigationItemColors = ShortNavigationBarItemDefaults.colors(
        selectedIndicatorColor = palette.primary,
        selectedIconColor = palette.onPrimary,
        selectedTextColorTopIconPosition = palette.onSurface,
        selectedTextColorStartIconPosition = palette.onPrimary,
        unselectedIconColor = palette.onSurfaceVariant,
        unselectedTextColor = palette.onSurfaceVariant
    )

    NavigationSuiteScaffold(
        modifier = Modifier.fillMaxSize(),
        state = navigationState,
        navigationSuiteColors = NavigationSuiteDefaults.colors(
            shortNavigationBarContainerColor = palette.surfaceContainer,
            shortNavigationBarContentColor = palette.onSurface,
            navigationBarContainerColor = palette.surfaceContainer,
            navigationRailContainerColor = palette.surfaceContainer
        ),
        navigationItems = {
            topLevelDestinations.forEach { destination ->
                NavigationSuiteItem(
                    selected = currentRoot == destination.route,
                    colors = navigationItemColors,
                    onClick = { navigator.navigateTopLevel(destination.route) },
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) }
                )
            }
        }
    ) {
        NavDisplay(
            backStack = backStack,
            onBack = { navigator.goBack() },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
            entryProvider = entryProvider {
                entry<LaunchesRoute> {
                    LaunchesScreen(
                        navigateToLaunchDetails = { id -> navigator.navigate(LaunchDetailsRoute(id)) }
                    )
                }

                entry<RocketsRoute> {
                    RocketsScreen(
                        navigateToRocketDetails = { id -> navigator.navigate(RocketDetailsRoute(id)) }
                    )
                }

                entry<BookmarksRoute> {
                    BookmarksScreen(
                        navigateToLaunchDetails = { id -> navigator.navigate(LaunchDetailsRoute(id)) },
                        navigateToRocketDetails = { id -> navigator.navigate(RocketDetailsRoute(id)) }
                    )
                }

                entry<LaunchDetailsRoute> { key ->
                    LaunchDetailsScreen(
                        launchId = key.launchId,
                        onBackAction = { navigator.goBack() }
                    )
                }

                entry<RocketDetailsRoute> { key ->
                    RocketDetailsScreen(
                        rocketId = key.rocketId,
                        onBackAction = { navigator.goBack() }
                    )
                }
            },
            transitionSpec = { slideBetweenDestinations(forward = true) },
            popTransitionSpec = { slideBetweenDestinations(forward = false) },
            predictivePopTransitionSpec = { slideBetweenDestinations(forward = false) },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun slideBetweenDestinations(forward: Boolean): ContentTransform {
    val direction = if (forward) 1 else -1
    return slideInHorizontally(
        initialOffsetX = { width -> width * direction },
        animationSpec = tween(durationMillis = SlideDurationMillis)
    ) togetherWith slideOutHorizontally(
        targetOffsetX = { width -> -width * direction },
        animationSpec = tween(durationMillis = SlideDurationMillis)
    )
}
