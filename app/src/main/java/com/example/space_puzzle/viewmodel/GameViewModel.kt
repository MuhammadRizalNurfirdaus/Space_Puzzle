package com.example.space_puzzle.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.space_puzzle.audio.GameAudioManager
import com.example.space_puzzle.data.GamePreferences
import com.example.space_puzzle.game.GameLogic
import com.example.space_puzzle.game.LevelDefinitions
import com.example.space_puzzle.model.BlockType
import com.example.space_puzzle.model.GameState
import com.example.space_puzzle.model.LevelProgress
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel for the game screen. Manages game state, timer, moves,
 * and communicates with GameLogic and GamePreferences.
 */
class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = GamePreferences(application)
    val audioManager = GameAudioManager(application)

    // Grid state
    var grid by mutableStateOf<List<List<BlockType>>>(emptyList())
        private set

    // Game state
    var gameState by mutableStateOf(GameState.PLAYING)
        private set

    // Timer
    var timeRemaining by mutableStateOf(0)
        private set

    // Move counter
    var moveCount by mutableStateOf(0)
        private set

    // Score (updated live during gameplay and finalized on win)
    var score by mutableStateOf(0)
        private set

    // Live estimated score during gameplay
    val liveScore: Int
        get() = if (gameState == GameState.WON) score
        else GameLogic.calculateScore(currentLevelId, timeRemaining, moveCount, parMoves)

    // Current level info
    var currentLevelId by mutableStateOf(1)
        private set
    var currentLevelName by mutableStateOf("")
        private set
    var maxMoves by mutableStateOf(10)
        private set
    var parMoves by mutableStateOf(1)
        private set

    // Selection state
    var selectedRow by mutableStateOf(-1)
        private set
    var selectedCol by mutableStateOf(-1)
        private set

    // Movable target cells (empty cells adjacent to selected block)
    var movableTargets by mutableStateOf<Set<Pair<Int, Int>>>(emptySet())
        private set

    // Connected cells (for visual highlighting)
    var connectedCells by mutableStateOf<Set<Pair<Int, Int>>>(emptySet())
        private set

    // Hint highlight
    var hintFrom by mutableStateOf<Pair<Int, Int>?>(null)
        private set
    var hintTo by mutableStateOf<Pair<Int, Int>?>(null)
        private set

    // Stars earned
    var starsEarned by mutableStateOf(0)
        private set

    // Level progress list
    var levelProgressList by mutableStateOf<List<LevelProgress>>(emptyList())
        private set

    // Timer job
    private var timerJob: Job? = null

    init {
        loadLevelProgress()
    }

    /**
     * Load all level progress from SharedPreferences.
     */
    fun loadLevelProgress() {
        levelProgressList = preferences.getAllLevelProgress()
    }

    /**
     * Start a specific level.
     */
    fun startLevel(levelId: Int) {
        val levelData = LevelDefinitions.getLevel(levelId) ?: return

        currentLevelId = levelId
        currentLevelName = levelData.name
        maxMoves = levelData.maxMoves
        parMoves = levelData.parMoves
        timeRemaining = levelData.timeLimit
        moveCount = 0
        score = 0
        gameState = GameState.PLAYING
        selectedRow = -1
        selectedCol = -1
        movableTargets = emptySet()
        hintFrom = null
        hintTo = null
        starsEarned = 0
        grid = levelData.initialGrid.map { it.toList() }

        updateConnectedCells()
        startTimer()
        audioManager.startBackgroundMusic()
    }

    /**
     * Start the countdown timer.
     */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (timeRemaining > 0 && gameState == GameState.PLAYING) {
                delay(1000L)
                timeRemaining--
                if (timeRemaining <= 0) {
                    gameState = GameState.LOST
                    audioManager.stopBackgroundMusic()
                    audioManager.playLoseSound()
                }
            }
        }
    }

    /**
     * Handle cell tap for block selection and movement.
     */
    fun onCellTapped(row: Int, col: Int) {
        if (gameState != GameState.PLAYING) return

        clearHint()

        // If no block selected, try to select this one
        if (selectedRow == -1 && selectedCol == -1) {
            if (grid[row][col] == BlockType.ENERGY) {
                selectedRow = row
                selectedCol = col
                movableTargets = computeMovableTargets(row, col)
                audioManager.playClickSound()
            }
            return
        }

        // If tapping the same selected block, deselect
        if (row == selectedRow && col == selectedCol) {
            selectedRow = -1
            selectedCol = -1
            movableTargets = emptySet()
            return
        }

        // If tapping another ENERGY block, switch selection
        if (grid[row][col] == BlockType.ENERGY) {
            selectedRow = row
            selectedCol = col
            movableTargets = computeMovableTargets(row, col)
            audioManager.playClickSound()
            return
        }

        // Try to move selected block to tapped cell
        if (GameLogic.isValidMove(grid, selectedRow, selectedCol, row, col)) {
            grid = GameLogic.performMove(grid, selectedRow, selectedCol, row, col)
            moveCount++
            selectedRow = -1
            selectedCol = -1
            movableTargets = emptySet()

            audioManager.playMoveSound()
            updateConnectedCells()

            // Check win condition
            if (GameLogic.isPathConnected(grid)) {
                handleWin()
            }
            // Check if moves exceeded
            else if (moveCount >= maxMoves) {
                gameState = GameState.LOST
                audioManager.stopBackgroundMusic()
                audioManager.playLoseSound()
            }
        } else {
            // Invalid move - deselect
            selectedRow = -1
            selectedCol = -1
            movableTargets = emptySet()
        }
    }

    /**
     * Compute adjacent empty cells where the selected block can move.
     */
    private fun computeMovableTargets(row: Int, col: Int): Set<Pair<Int, Int>> {
        val targets = mutableSetOf<Pair<Int, Int>>()
        val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
        for ((dr, dc) in dirs) {
            val nr = row + dr
            val nc = col + dc
            if (nr in 0 until 5 && nc in 0 until 5 && grid[nr][nc] == BlockType.EMPTY) {
                targets.add(nr to nc)
            }
        }
        return targets
    }

    /**
     * Handle level completion.
     */
    private fun handleWin() {
        gameState = GameState.WON
        timerJob?.cancel()
        audioManager.stopBackgroundMusic()
        audioManager.playWinSound()

        val timeUsed = (LevelDefinitions.getLevel(currentLevelId)?.timeLimit ?: 120) - timeRemaining
        score = GameLogic.calculateScore(currentLevelId, timeRemaining, moveCount, parMoves)
        starsEarned = GameLogic.calculateStars(moveCount, parMoves, timeRemaining)

        // Save progress
        preferences.saveLevelProgress(currentLevelId, score, timeUsed, starsEarned)
        preferences.unlockNextLevel(currentLevelId)
        loadLevelProgress()
    }

    /**
     * Reset the current level.
     */
    fun resetLevel() {
        startLevel(currentLevelId)
    }

    /**
     * Show a hint (highlight suggested move).
     */
    fun showHint() {
        if (gameState != GameState.PLAYING) return
        clearHint()

        val hint = GameLogic.findHint(grid)
        if (hint != null) {
            hintFrom = hint.first
            hintTo = hint.second
        }
    }

    /**
     * Clear hint highlighting.
     */
    private fun clearHint() {
        hintFrom = null
        hintTo = null
    }

    /**
     * Update connected cells for visual highlighting.
     */
    private fun updateConnectedCells() {
        connectedCells = GameLogic.getConnectedCells(grid)
    }

    /**
     * Check if a specific level is unlocked.
     */
    fun isLevelUnlocked(levelId: Int): Boolean {
        return preferences.isLevelUnlocked(levelId)
    }

    /**
     * Get star count for a specific level.
     */
    fun getLevelStars(levelId: Int): Int {
        return preferences.getLevelStars(levelId)
    }

    /**
     * Get total score across all levels.
     */
    fun getTotalScore(): Int {
        return preferences.getTotalScore()
    }

    /**
     * Format time as mm:ss.
     */
    fun formatTime(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return "%02d:%02d".format(mins, secs)
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        audioManager.release()
    }
}
