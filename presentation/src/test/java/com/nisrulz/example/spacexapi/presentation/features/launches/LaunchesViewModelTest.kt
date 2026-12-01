package com.nisrulz.example.spacexapi.presentation.features.launches

import androidx.paging.PagingData
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nisrulz.example.spacexapi.analytics.InUseAnalytics
import com.nisrulz.example.spacexapi.domain.usecase.GetLaunches
import com.nisrulz.example.spacexapi.domain.usecase.ToggleLaunchBookmark
import com.nisrulz.example.spacexapi.logger.InUseLoggers
import com.nisrulz.example.spacexapi.presentation.common.UiEvent
import com.nisrulz.example.spacexapi.presentation.util.TestFactory
import com.nisrulz.example.spacexapi.presentation.util.runUnconfinedTest
import com.nisrulz.example.spacexapi.presentation.util.testDispatcher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class LaunchesViewModelTest {
    private lateinit var sut: LaunchesViewModel
    private lateinit var getAllLaunches: GetLaunches
    private lateinit var toggleLaunchBookmark: ToggleLaunchBookmark
    private lateinit var logger: InUseLoggers
    private lateinit var analytics: InUseAnalytics

    @Before
    fun setup() {
        getAllLaunches = mockk()
        toggleLaunchBookmark = mockk()
        logger = mockk { every { log(any<String>()) } just runs }
        analytics = mockk(relaxed = true)
        coEvery { getAllLaunches() } returns flowOf(emptyList())
        every { getAllLaunches.paged() } returns flowOf(PagingData.empty())

        sut = LaunchesViewModel(
            coroutineDispatcher = testDispatcher,
            getAllLaunches = getAllLaunches,
            toggleLaunchBookmark = toggleLaunchBookmark,
            logger = logger,
            analytics = analytics
        )
    }

    @Test
    fun `getLaunches() should update uiState with list of launches`() = runUnconfinedTest {
        val list = TestFactory.buildListOfLaunchInfo()
        coEvery { getAllLaunches() } returns flowOf(list)
        sut.getLaunches().join()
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
        coEvery { getAllLaunches() } returns flow { throw Exception(message) }
        sut.eventFlow.test {
            sut.getLaunches().join()
            assertThat(awaitItem()).isEqualTo(UiEvent.ShowSnackBar(message))
        }
    }
}
