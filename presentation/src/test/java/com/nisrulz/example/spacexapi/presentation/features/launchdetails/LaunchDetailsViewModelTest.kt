package com.nisrulz.example.spacexapi.presentation.features.launchdetails

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.nisrulz.example.spacexapi.analytics.InUseAnalytics
import com.nisrulz.example.spacexapi.domain.usecase.GetLaunchDetail
import com.nisrulz.example.spacexapi.domain.usecase.ToggleLaunchBookmark
import com.nisrulz.example.spacexapi.presentation.common.UiEvent
import com.nisrulz.example.spacexapi.presentation.util.TestFactory
import com.nisrulz.example.spacexapi.presentation.util.runUnconfinedTest
import com.nisrulz.example.spacexapi.presentation.util.testDispatcher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class LaunchDetailsViewModelTest {
    private lateinit var sut: LaunchDetailsViewModel
    private lateinit var getLaunchDetail: GetLaunchDetail
    private lateinit var toggleLaunchBookmark: ToggleLaunchBookmark
    private lateinit var analytics: InUseAnalytics

    @Before
    fun setup() {
        getLaunchDetail = mockk()
        toggleLaunchBookmark = mockk()
        analytics = mockk(relaxed = true)
        sut = LaunchDetailsViewModel(
            coroutineDispatcher = testDispatcher,
            getLaunchDetail = getLaunchDetail,
            toggleLaunchBookmark = toggleLaunchBookmark,
            analytics = analytics
        )
    }

    @Test
    fun `getLaunchInfoDetails() should update uiState with launch details`() = runUnconfinedTest {
        val expected = TestFactory.buildLaunchInfo()
        every { getLaunchDetail("test-id") } returns flowOf(expected)
        sut.getLaunchInfoDetails("test-id").join()
        assertThat(sut.uiState.value.isLoading).isFalse()
        assertThat(sut.uiState.value.data).isEqualTo(expected)
    }

    @Test
    fun `bookmark() should call toggleLaunchBookmark()`() = runUnconfinedTest {
        val launchInfo = TestFactory.buildLaunchInfo()
        coEvery { toggleLaunchBookmark(any()) } returns Unit
        sut.bookmark(launchInfo)
        coVerify { toggleLaunchBookmark(launchInfo) }
    }

    @Test
    fun `getLaunchInfoDetails() should reactively update uiState when launch changes`() = runUnconfinedTest {
        val launchFlow = MutableStateFlow(TestFactory.buildLaunchInfo())
        every { getLaunchDetail("test-id") } returns launchFlow
        val job = sut.getLaunchInfoDetails("test-id")
        launchFlow.value = launchFlow.value.copy(isBookmarked = true)
        assertThat(sut.uiState.value.data?.isBookmarked).isTrue()
        job.cancel()
    }

    @Test
    fun `showError() should update uiEvent with ShowSnackBar`() = runUnconfinedTest {
        sut.eventFlow.test {
            sut.getLaunchInfoDetails(null).join()
            assertThat(awaitItem()).isEqualTo(UiEvent.ShowSnackBar("No Data"))
        }
    }
}
