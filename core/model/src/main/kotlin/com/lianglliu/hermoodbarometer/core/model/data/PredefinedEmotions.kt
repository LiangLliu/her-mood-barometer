package com.lianglliu.hermoodbarometer.core.model.data

/** Predefined emotions with resource keys for localization. */
object PredefinedEmotions {

    const val EMOTION_NAME_PREFIX = "emotion_"

    const val EMOTION_DESCRIPTION_SUFFIX = "_desc"

    val emotions =
        listOf(
            PredefinedEmotion(id = 1L, resourceKey = "happy", emoji = "😊", sortOrder = 1),
            PredefinedEmotion(id = 2L, resourceKey = "sad", emoji = "😢", sortOrder = 2),
            PredefinedEmotion(id = 3L, resourceKey = "angry", emoji = "😡", sortOrder = 3),
            PredefinedEmotion(id = 4L, resourceKey = "anxious", emoji = "😰", sortOrder = 4),
            PredefinedEmotion(id = 5L, resourceKey = "calm", emoji = "😌", sortOrder = 5),
            PredefinedEmotion(id = 6L, resourceKey = "excited", emoji = "🤩", sortOrder = 6),
            PredefinedEmotion(id = 7L, resourceKey = "tired", emoji = "😴", sortOrder = 7),
            PredefinedEmotion(id = 8L, resourceKey = "confused", emoji = "😕", sortOrder = 8),
            PredefinedEmotion(id = 9L, resourceKey = "grateful", emoji = "🙏", sortOrder = 9),
            PredefinedEmotion(id = 10L, resourceKey = "lonely", emoji = "😔", sortOrder = 10),
            PredefinedEmotion(id = 11L, resourceKey = "thinking", emoji = "🤔", sortOrder = 11),
            PredefinedEmotion(id = 12L, resourceKey = "confident", emoji = "😎", sortOrder = 12),
            PredefinedEmotion(id = 13L, resourceKey = "celebrating", emoji = "🥳", sortOrder = 13),
            PredefinedEmotion(id = 14L, resourceKey = "fearful", emoji = "😨", sortOrder = 14),
            PredefinedEmotion(id = 15L, resourceKey = "dissatisfied", emoji = "😤", sortOrder = 15),
            PredefinedEmotion(id = 16L, resourceKey = "stressed", emoji = "😓", sortOrder = 16),
            PredefinedEmotion(id = 17L, resourceKey = "wronged", emoji = "🥺", sortOrder = 17),
            PredefinedEmotion(id = 18L, resourceKey = "satisfied", emoji = "😇", sortOrder = 18),
            PredefinedEmotion(id = 19L, resourceKey = "helpless", emoji = "🙃", sortOrder = 19),
            PredefinedEmotion(id = 20L, resourceKey = "embarrassed", emoji = "😬", sortOrder = 20),
            PredefinedEmotion(id = 21L, resourceKey = "silent", emoji = "🤐", sortOrder = 21),
        )

    fun getById(id: Long): PredefinedEmotion? = emotions.find { it.id == id }

    fun getAllIds(): List<Long> = emotions.map { it.id }
}

data class PredefinedEmotion(
    val id: Long,
    val resourceKey: String,
    val emoji: String,
    val sortOrder: Int,
) {
    fun getNameResourceName(): String = "${PredefinedEmotions.EMOTION_NAME_PREFIX}$resourceKey"

    fun getDescriptionResourceName(): String =
        "${PredefinedEmotions.EMOTION_NAME_PREFIX}${resourceKey}${PredefinedEmotions.EMOTION_DESCRIPTION_SUFFIX}"
}
