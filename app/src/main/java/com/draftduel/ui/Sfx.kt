package com.draftduel.ui

import android.media.AudioManager
import android.media.ToneGenerator
import com.draftduel.game.Game

/**
 * Tiny generated sound effects — no audio assets required.
 * Respects the "Sound effects" setting and fails silently on devices
 * where a tone cannot be played.
 */
object Sfx {
    private var tone: ToneGenerator? = null

    fun click() = play(ToneGenerator.TONE_PROP_BEEP, 35)
    fun success() = play(ToneGenerator.TONE_PROP_ACK, 120)

    private fun play(type: Int, ms: Int) {
        if (!Game.settings.sound) return
        runCatching {
            val t = tone ?: ToneGenerator(AudioManager.STREAM_MUSIC, 30).also { tone = it }
            t.startTone(type, ms)
        }
    }
}
