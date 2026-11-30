package com.nisrulz.example.spacexapi.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import com.nisrulz.example.spacexapi.presentation.features.bookmarkedlaunches.BookmarkedLaunchesScreen
import com.nisrulz.example.spacexapi.presentation.features.launchdetail.LaunchDetailScreen
import com.nisrulz.example.spacexapi.presentation.features.listoflaunches.ListOfLaunchesScreen
import com.nisrulz.example.spacexapi.presentation.features.rockets.RocketDetailsScreen
import com.nisrulz.example.spacexapi.presentation.features.rockets.RocketsScreen

@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(Home)
    val navigator = remember { Navigator(backStack) }
    val navigationState = rememberNavigationSuiteScaffoldState()
    val currentRoot = backStack.lastOrNull { it == Home || it == Rockets || it == Bookmarks }
    val isDetail = backStack.lastOrNull() is Details || backStack.lastOrNull() is RocketDetails

    LaunchedEffect(isDetail) {
        if (isDetail) navigationState.hide() else navigationState.show()
    }

    NavigationSuiteScaffold(
        modifier = Modifier.fillMaxSize(),
        state = navigationState,
        navigationItems = {
            NavigationSuiteItem(
                selected = currentRoot == Home,
                onClick = { navigator.navigateTopLevel(Home) },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.list_all),
                        contentDescription = "Launches"
                    )
                },
                label = { Text("Launches") }
            )
            NavigationSuiteItem(
                selected = currentRoot == Rockets,
                onClick = { navigator.navigateTopLevel(Rockets) },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.rockets),
                        contentDescription = "Rockets"
                    )
                },
                label = { Text("Rockets") }
            )
            NavigationSuiteItem(
                selected = currentRoot == Bookmarks,
                onClick = { navigator.navigateTopLevel(Bookmarks) },
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.bookmarks),
                        contentDescription = "Bookmarks"
                    )
                },
                label = { Text("Bookmarks") }
            )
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
                entry<Home> {
                    ListOfLaunchesScreen(
                        navigateToDetails = { id -> navigator.navigate(Details(id)) }
                    )
                }

                entry<Rockets> {
                    RocketsScreen(
                        navigateToDetails = { id -> navigator.navigate(RocketDetails(id)) }
                    )
                }

                entry<Bookmarks> {
                    BookmarkedLaunchesScreen(
                        navigateToDetails = { id -> navigator.navigate(Details(id)) },
                        navigateToRocketDetails = { id -> navigator.navigate(RocketDetails(id)) }
                    )
                }

                entry<Details> { key ->
                    LaunchDetailScreen(
                        launchId = key.launchId,
                        onBackAction = { navigator.goBack() }
                    )
                }

                entry<RocketDetails> { key ->
                    RocketDetailsScreen(
                        rocketId = key.rocketId,
                        onBackAction = { navigator.goBack() }
                    )
                }
            },
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = tween(durationMillis = 300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = tween(durationMillis = 300)
                )
            },
            popTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(durationMillis = 300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(durationMillis = 300)
                )
            },
            predictivePopTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = tween(durationMillis = 300)
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = tween(durationMillis = 300)
                )
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
