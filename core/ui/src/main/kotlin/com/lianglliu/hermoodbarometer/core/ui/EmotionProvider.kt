package com.lianglliu.hermoodbarometer.core.ui

import android.content.Context
import com.lianglliu.hermoodbarometer.core.locales.R
import com.lianglliu.hermoodbarometer.core.model.data.Emotion
import com.lianglliu.hermoodbarometer.core.model.data.PredefinedEmotions

/** Provides localized predefined emotions backed by [PredefinedEmotions]. */
object EmotionProvider {

    fun getLocalizedDefaultEmotions(context: Context): List<Emotion> =
        PredefinedEmotions.emotions.map { predefined ->
            val (nameRes, descRes) = stringResFor(predefined.resourceKey)
            Emotion(
                id = predefined.id,
                nameResId = nameRes,
                name = context.getString(nameRes),
                emoji = predefined.emoji,
                descriptionResId = descRes,
                description = context.getString(descRes),
                sortOrder = predefined.sortOrder,
            )
        }

    fun getLocalizedEmotionById(context: Context, id: Long): Emotion? =
        getLocalizedDefaultEmotions(context).find { it.id == id }

    private fun stringResFor(resourceKey: String): Pair<Int, Int> =
        when (resourceKey) {
            "happy" -> R.string.emotion_happy to R.string.emotion_happy_desc
            "sad" -> R.string.emotion_sad to R.string.emotion_sad_desc
            "angry" -> R.string.emotion_angry to R.string.emotion_angry_desc
            "anxious" -> R.string.emotion_anxious to R.string.emotion_anxious_desc
            "calm" -> R.string.emotion_calm to R.string.emotion_calm_desc
            "excited" -> R.string.emotion_excited to R.string.emotion_excited_desc
            "tired" -> R.string.emotion_tired to R.string.emotion_tired_desc
            "confused" -> R.string.emotion_confused to R.string.emotion_confused_desc
            "grateful" -> R.string.emotion_grateful to R.string.emotion_grateful_desc
            "lonely" -> R.string.emotion_lonely to R.string.emotion_lonely_desc
            "thinking" -> R.string.emotion_thinking to R.string.emotion_thinking_desc
            "confident" -> R.string.emotion_confident to R.string.emotion_confident_desc
            "celebrating" -> R.string.emotion_celebrating to R.string.emotion_celebrating_desc
            "fearful" -> R.string.emotion_fearful to R.string.emotion_fearful_desc
            "dissatisfied" -> R.string.emotion_dissatisfied to R.string.emotion_dissatisfied_desc
            "stressed" -> R.string.emotion_stressed to R.string.emotion_stressed_desc
            "wronged" -> R.string.emotion_wronged to R.string.emotion_wronged_desc
            "satisfied" -> R.string.emotion_satisfied to R.string.emotion_satisfied_desc
            "helpless" -> R.string.emotion_helpless to R.string.emotion_helpless_desc
            "embarrassed" -> R.string.emotion_embarrassed to R.string.emotion_embarrassed_desc
            "silent" -> R.string.emotion_silent to R.string.emotion_silent_desc
            else -> error("Missing string resources for predefined emotion '$resourceKey'")
        }
}
