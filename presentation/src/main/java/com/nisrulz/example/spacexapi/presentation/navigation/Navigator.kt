package com.nisrulz.example.spacexapi.presentation.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(private val backStack: NavBackStack<NavKey>) {
    fun navigate(key: NavKey) {
        backStack.add(key)
    }

    fun navigateTopLevel(key: NavKey) {
        val existingIndex = backStack.indexOf(key)
        if (existingIndex >= 0) {
            while (backStack.lastOrNull() != key) {
                backStack.removeLastOrNull()
            }
        } else {
            while (backStack.isNotEmpty() && backStack.lastOrNull() !is LaunchesRoute &&
                backStack.lastOrNull() !is RocketsRoute && backStack.lastOrNull() !is BookmarksRoute
            ) {
                backStack.removeLastOrNull()
            }
            backStack.add(key)
        }
    }

    fun goBack() {
        backStack.removeLastOrNull()
    }
}
