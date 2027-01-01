package com.lianglliu.hermoodbarometer

import com.lianglliu.hermoodbarometer.core.domain.AddEmotionRecordUseCase
import com.lianglliu.hermoodbarometer.core.domain.InitializeEmotionsUseCase
import com.lianglliu.hermoodbarometer.core.model.data.Activity
import com.lianglliu.hermoodbarometer.core.model.data.EmotionRecord
import com.lianglliu.hermoodbarometer.core.model.data.Weather
import com.lianglliu.hermoodbarometer.repository.UserDataRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import java.time.LocalDateTime
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

class MainActivityViewModelTest {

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
    fun saveQuickRecord_closesDialogKeepsSuccessAndPreservesRelaxingActivity() =
        runTest(testDispatcher) {
            val userDataRepository = mockk<UserDataRepository>()
            val addEmotionRecordUseCase = mockk<AddEmotionRecordUseCase>()
            val initializeEmotionsUseCase = mockk<InitializeEmotionsUseCase>()
            val recordSlot = slot<EmotionRecord>()

            every { userDataRepository.userData } returns emptyFlow()
            coEvery { initializeEmotionsUseCase() } returns Result.success(Unit)
            coEvery { addEmotionRecordUseCase(capture(recordSlot)) } returns Result.success(1L)

            val viewModel =
                MainActivityViewModel(
                    userDataRepository = userDataRepository,
                    addEmotionRecordUseCase = addEmotionRecordUseCase,
                    initializeEmotionsUseCase = initializeEmotionsUseCase,
                )

            viewModel.showQuickRecordDialog()
            viewModel.saveQuickRecord(
                emotionId = 12L,
                emotionName = "Confident",
                emotionEmoji = "😎",
                weather = Weather.SUNNY,
                activities = listOf(Activity.WORK, Activity.RELAXING),
                note = "Good day",
                timestamp = LocalDateTime.of(2027, 1, 1, 20, 0),
            )
            advanceUntilIdle()

            assertFalse(viewModel.showQuickRecordDialog.value)
            assertEquals(QuickRecordSaveState.Success, viewModel.quickRecordSaveState.value)
            assertEquals(12L, recordSlot.captured.emotionId)
            assertEquals(Weather.SUNNY, recordSlot.captured.weather)
            assertEquals(listOf(Activity.WORK, Activity.RELAXING), recordSlot.captured.activities)

            viewModel.consumeQuickRecordSaveState()
            assertEquals(QuickRecordSaveState.Idle, viewModel.quickRecordSaveState.value)
        }
}
