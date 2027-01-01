package com.lianglliu.hermoodbarometer.repository.mapper

import com.lianglliu.hermoodbarometer.core.model.data.PredefinedEmotions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class EmotionMappersTest {

    @Test
    fun allPredefinedEmotions_haveValidStringResourceIds() {
        PredefinedEmotions.emotions.forEach { emotion ->
            val nameResId = getEmotionNameResourceId(emotion.resourceKey)
            val descResId = getEmotionDescriptionResourceId(emotion.resourceKey)
            assertNotEquals(0, nameResId, "Missing name resource for ${emotion.resourceKey}")
            assertNotEquals(0, descResId, "Missing description resource for ${emotion.resourceKey}")
        }
    }

    @Test
    fun unknownResourceKey_returnsZero() {
        assertEquals(0, getEmotionNameResourceId("unknown_emotion"))
        assertEquals(0, getEmotionDescriptionResourceId("unknown_emotion"))
    }
}
