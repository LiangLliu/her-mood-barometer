package com.lianglliu.hermoodbarometer.core.model.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PredefinedEmotionsTest {

    @Test
    fun emotions_hasTwentyOneUniqueEntriesInOrder() {
        val emotions = PredefinedEmotions.emotions
        assertEquals(21, emotions.size)
        assertEquals((1L..21L).toList(), emotions.map { it.id })
        assertEquals(21, emotions.map { it.resourceKey }.toSet().size)
        assertEquals((1..21).toList(), emotions.map { it.sortOrder })
        assertTrue(emotions.all { it.emoji.isNotBlank() })
    }

    @Test
    fun descriptionResourceName_usesDescSuffix() {
        val happy = PredefinedEmotions.getById(1L)
        assertEquals("emotion_happy", happy?.getNameResourceName())
        assertEquals("emotion_happy_desc", happy?.getDescriptionResourceName())
    }
}
