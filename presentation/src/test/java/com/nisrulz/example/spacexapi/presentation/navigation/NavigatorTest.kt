package com.nisrulz.example.spacexapi.presentation.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class NavigatorTest {
    private lateinit var navigator: Navigator
    private lateinit var backStack: NavBackStack<NavKey>

    @Before
    fun setup() {
        backStack = NavBackStack()
        navigator = Navigator(backStack)
    }

    @Test
    fun `navigate adds key to backStack`() {
        navigator.navigate(LaunchesRoute)
        assertEquals(1, backStack.size)
    }

    @Test
    fun `navigate adds multiple keys to backStack`() {
        navigator.navigate(LaunchesRoute)
        navigator.navigate(BookmarksRoute)
        navigator.navigate(LaunchDetailsRoute("123"))
        assertEquals(3, backStack.size)
    }

    @Test
    fun `goBack removes last key from backStack`() {
        navigator.navigate(LaunchesRoute)
        navigator.navigate(BookmarksRoute)
        navigator.goBack()
        assertEquals(1, backStack.size)
    }

    @Test
    fun `goBack on empty backStack does not crash`() {
        navigator.goBack()
        assertEquals(0, backStack.size)
    }

    @Test
    fun `navigate and goBack maintains correct order`() {
        navigator.navigate(LaunchesRoute)
        navigator.navigate(BookmarksRoute)
        navigator.goBack()
        navigator.navigate(LaunchDetailsRoute("456"))
        assertEquals(2, backStack.size)
    }
}
