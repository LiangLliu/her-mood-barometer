package com.lianglliu.hermoodbarometer.feature.statistics

import com.lianglliu.hermoodbarometer.core.domain.GetEmotionStatisticsUseCase
import com.lianglliu.hermoodbarometer.repository.EmotionRepository
import io.mockk.every
import io.mockk.mockk
import java.time.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

class StatisticsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun statisticsUiState_emitsErrorWhenUseCaseFails() =
        runTest(testDispatcher) {
            val getEmotionStatisticsUseCase = mockk<GetEmotionStatisticsUseCase>()
            val emotionRepository = mockk<EmotionRepository>()

            every { emotionRepository.getRecordCount() } returns flowOf(3)
            every {
                getEmotionStatisticsUseCase(any<LocalDateTime>(), any<LocalDateTime>())
            } returns flow { throw IllegalStateException("DB read failed") }

            val viewModel =
                StatisticsViewModel(
                    getEmotionStatisticsUseCase = getEmotionStatisticsUseCase,
                    emotionRepository = emotionRepository,
                    defaultDispatcher = testDispatcher,
                )

            val job =
                backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
                    viewModel.statisticsUiState.collect {}
                }
            advanceUntilIdle()

            val state = viewModel.statisticsUiState.value
            val error = assertIs<StatisticsUiState.Error>(state)
            assertEquals("DB read failed", error.message)
            job.cancel()
        }
}
