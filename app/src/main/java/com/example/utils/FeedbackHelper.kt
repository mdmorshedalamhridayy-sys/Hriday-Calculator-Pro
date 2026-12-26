package com.example.utils

import android.content.Context
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.View

object FeedbackHelper {
    fun performKeyFeedback(
        view: View,
        context: Context,
        hapticEnabled: Boolean,
        soundEnabled: Boolean,
        strong: Boolean = false
    ) {
        if (hapticEnabled) {
            val constant = if (strong) {
                HapticFeedbackConstants.LONG_PRESS
            } else {
                HapticFeedbackConstants.KEYBOARD_TAP
            }
            view.performHapticFeedback(constant)
        }
        if (soundEnabled) {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            am?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.35f)
        }
    }
}
