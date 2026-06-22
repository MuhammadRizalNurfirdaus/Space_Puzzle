package com.example.space_puzzle.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.media.ToneGenerator
import android.media.AudioManager as AndroidAudioManager

/**
 * Manages all audio for the game: background music and sound effects.
 * Uses ToneGenerator for simple tones and SoundPool for effects.
 */
class GameAudioManager(private val context: Context) {

    private var toneGenerator: ToneGenerator? = null
    private var soundPool: SoundPool? = null
    private var isMuted = false

    // Sound IDs
    private var moveSoundId = 0
    private var winSoundId = 0
    private var loseSoundId = 0
    private var clickSoundId = 0

    // Background music state
    private var isBgmPlaying = false

    init {
        initializeSoundPool()
        initializeToneGenerator()
    }

    private fun initializeSoundPool() {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()
    }

    private fun initializeToneGenerator() {
        try {
            toneGenerator = ToneGenerator(AndroidAudioManager.STREAM_MUSIC, 60)
        } catch (e: Exception) {
            toneGenerator = null
        }
    }

    /**
     * Play a move sound effect.
     */
    fun playMoveSound() {
        if (isMuted) return
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 100)
    }

    /**
     * Play a click/select sound effect.
     */
    fun playClickSound() {
        if (isMuted) return
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 50)
    }

    /**
     * Play a win/level complete sound effect.
     */
    fun playWinSound() {
        if (isMuted) return
        // Play ascending tones for victory
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 150)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_CONFIRM, 200)
        }, 180)
    }

    /**
     * Play a lose/game over sound effect.
     */
    fun playLoseSound() {
        if (isMuted) return
        toneGenerator?.startTone(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 300)
    }

    /**
     * Start background music (simple ambient tone loop).
     */
    fun startBackgroundMusic() {
        if (isMuted || isBgmPlaying) return
        isBgmPlaying = true
        // Play a subtle ambient tone periodically
        bgmHandler.post(bgmRunnable)
    }

    /**
     * Stop background music.
     */
    fun stopBackgroundMusic() {
        isBgmPlaying = false
        bgmHandler.removeCallbacks(bgmRunnable)
    }

    private val bgmHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val bgmRunnable = object : Runnable {
        override fun run() {
            if (isBgmPlaying && !isMuted) {
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_NETWORK_BUSY, 400)
                bgmHandler.postDelayed(this, 8000)
            }
        }
    }

    /**
     * Toggle mute state.
     */
    fun toggleMute(): Boolean {
        isMuted = !isMuted
        if (isMuted) {
            stopBackgroundMusic()
        }
        return isMuted
    }

    fun isMuted(): Boolean = isMuted

    /**
     * Release all audio resources.
     */
    fun release() {
        stopBackgroundMusic()
        toneGenerator?.release()
        toneGenerator = null
        soundPool?.release()
        soundPool = null
    }
}
