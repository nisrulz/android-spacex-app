package com.nisrulz.example.spacexapi.domain.usecase

import com.nisrulz.example.spacexapi.domain.repository.LaunchesRepository
import com.nisrulz.example.spacexapi.domain.util.TestFactory
import com.nisrulz.example.spacexapi.domain.util.runUnconfinedTest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Before
import org.junit.Test

class ToggleLaunchBookmarkTest {
    private lateinit var repository: LaunchesRepository
    private lateinit var toggleLaunchBookmark: ToggleLaunchBookmark

    @Before
    fun setUp() {
        repository = mockk()
        toggleLaunchBookmark = ToggleLaunchBookmark(repository)
    }

    @Test
    fun `invoke should call true setBookmarkState on repository`() =
        runUnconfinedTest {
            // Given
            val launchInfo = TestFactory.buildLaunchInfo()
            coEvery { repository.setLaunchBookmark(any(), true) } returns Unit

            // When
            toggleLaunchBookmark(launchInfo)

            // Then
            coVerify { repository.setLaunchBookmark(any(), true) }
        }
}
