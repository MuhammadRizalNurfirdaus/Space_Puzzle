package com.example.space_puzzle.data

import android.content.Context
import android.content.SharedPreferences
import com.example.space_puzzle.model.LevelProgress

/**
 * Manages game data persistence using SharedPreferences.
 * Stores level progress, high scores, and game settings.
 */
class GamePreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "space_puzzle_prefs"
        private const val KEY_UNLOCKED_LEVEL = "unlocked_level"
        private const val KEY_TOTAL_SCORE = "total_score"
        private const val KEY_MUSIC_ENABLED = "music_enabled"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_PREFIX_LEVEL_SCORE = "level_score_"
        private const val KEY_PREFIX_LEVEL_TIME = "level_time_"
        private const val KEY_PREFIX_LEVEL_STARS = "level_stars_"
    }

    /**
     * Get the highest unlocked level (1-based).
     */
    fun getUnlockedLevel(): Int {
        return prefs.getInt(KEY_UNLOCKED_LEVEL, 1)
    }

    /**
     * Unlock the next level after completing current one.
     */
    fun unlockNextLevel(currentLevel: Int) {
        val unlocked = getUnlockedLevel()
        if (currentLevel >= unlocked) {
            prefs.edit().putInt(KEY_UNLOCKED_LEVEL, currentLevel + 1).apply()
        }
    }

    /**
     * Check if a specific level is unlocked.
     */
    fun isLevelUnlocked(levelId: Int): Boolean {
        return levelId <= getUnlockedLevel()
    }

    /**
     * Save level completion data.
     */
    fun saveLevelProgress(levelId: Int, score: Int, time: Int, stars: Int) {
        val editor = prefs.edit()
        val prevScore = getLevelBestScore(levelId)
        val prevStars = getLevelStars(levelId)

        // Only save if better
        if (score > prevScore) {
            editor.putInt(KEY_PREFIX_LEVEL_SCORE + levelId, score)
        }
        if (stars > prevStars) {
            editor.putInt(KEY_PREFIX_LEVEL_STARS + levelId, stars)
        }
        val prevTime = getLevelBestTime(levelId)
        if (prevTime == 0 || time < prevTime) {
            editor.putInt(KEY_PREFIX_LEVEL_TIME + levelId, time)
        }

        editor.apply()
        updateTotalScore()
    }

    /**
     * Get best score for a specific level.
     */
    fun getLevelBestScore(levelId: Int): Int {
        return prefs.getInt(KEY_PREFIX_LEVEL_SCORE + levelId, 0)
    }

    /**
     * Get best time for a specific level.
     */
    fun getLevelBestTime(levelId: Int): Int {
        return prefs.getInt(KEY_PREFIX_LEVEL_TIME + levelId, 0)
    }

    /**
     * Get star rating for a specific level.
     */
    fun getLevelStars(levelId: Int): Int {
        return prefs.getInt(KEY_PREFIX_LEVEL_STARS + levelId, 0)
    }

    /**
     * Get total accumulated score across all levels.
     */
    fun getTotalScore(): Int {
        var total = 0
        for (i in 1..10) {
            total += getLevelBestScore(i)
        }
        return total
    }

    private fun updateTotalScore() {
        prefs.edit().putInt(KEY_TOTAL_SCORE, getTotalScore()).apply()
    }

    /**
     * Get progress for all levels.
     */
    fun getAllLevelProgress(): List<LevelProgress> {
        val unlockedLevel = getUnlockedLevel()
        return (1..10).map { levelId ->
            LevelProgress(
                levelId = levelId,
                isUnlocked = levelId <= unlockedLevel,
                bestScore = getLevelBestScore(levelId),
                bestTime = getLevelBestTime(levelId),
                stars = getLevelStars(levelId)
            )
        }
    }

    /**
     * Get music enabled preference.
     */
    fun isMusicEnabled(): Boolean {
        return prefs.getBoolean(KEY_MUSIC_ENABLED, true)
    }

    /**
     * Set music enabled preference.
     */
    fun setMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    /**
     * Get sound effects enabled preference.
     */
    fun isSoundEnabled(): Boolean {
        return prefs.getBoolean(KEY_SOUND_ENABLED, true)
    }

    /**
     * Set sound effects enabled preference.
     */
    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    /**
     * Reset all progress (for testing/debugging).
     */
    fun resetAllProgress() {
        prefs.edit().clear().apply()
    }
}
