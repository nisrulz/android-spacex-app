package com.nisrulz.example.spacexapi.presentation.features.bookmarks

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nisrulz.example.spacexapi.domain.usecase.GetBookmarkedLaunches
import com.nisrulz.example.spacexapi.domain.usecase.ToggleLaunchBookmark
import com.nisrulz.example.spacexapi.presentation.common.UiEvent
import com.nisrulz.example.spacexapi.presentation.util.TestFactory
import com.nisrulz.example.spacexapi.presentation.util.runUnconfinedTest
import com.nisrulz.example.spacexapi.presentation.util.testDispatcher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class BookmarkedLaunchesViewModelTest {
    private lateinit var sut: BookmarkedLaunchesViewModel
    private lateinit var toggleLaunchBookmark: ToggleLaunchBookmark
    private lateinit var getBookmarkedLaunches: GetBookmarkedLaunches

    @Before
    fun setup() {
        toggleLaunchBookmark = mockk()
        getBookmarkedLaunches = mockk()
        coEvery { getBookmarkedLaunches() } returns flowOf(emptyList())

        sut = BookmarkedLaunchesViewModel(
            coroutineDispatcher = testDispatcher,
            toggleLaunchBookmark = toggleLaunchBookmark,
            getBookmarkedLaunches = getBookmarkedLaunches
        )
    }

    @Test
    fun `getListOfBookmarkedLaunches() should update uiState with list of bookmarked launches`() =
        runUnconfinedTest {
            val list = TestFactory.buildListOfBookmarkedLaunchInfo()
            coEvery { getBookmarkedLaunches() } returns flowOf(list)
            sut.getListOfBookmarkedLaunches().join()
            assertThat(sut.uiState.value.isLoading).isFalse()
            assertThat(sut.uiState.value.data).isEqualTo(list)
        }

    @Test
    fun `bookmark() should call toggleLaunchBookmark()`() = runUnconfinedTest {
        val launchInfo = TestFactory.buildLaunchInfo()
        coEvery { toggleLaunchBookmark(any()) } returns Unit
        sut.bookmark(launchInfo)
        coVerify { toggleLaunchBookmark(launchInfo) }
    }

    @Test
    fun `showError() should update uiEvent with ShowSnackBar`() = runUnconfinedTest {
        val message = "Test Error"
        coEvery { getBookmarkedLaunches() } returns flow { throw Exception(message) }
        sut.eventFlow.test {
            sut.getListOfBookmarkedLaunches().join()
            assertThat(awaitItem()).isEqualTo(UiEvent.ShowSnackBar(message))
        }
    }
}
