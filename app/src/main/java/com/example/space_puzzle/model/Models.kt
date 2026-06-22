package com.example.space_puzzle.model

/**
 * Represents the type of block in the 5x5 puzzle grid.
 */
enum class BlockType {
    EMPTY,      // Empty cell - no block present
    ENERGY,     // Movable energy block
    START,      // Fixed start point (energy source)
    PORTAL,     // Fixed portal (target)
    OBSTACLE    // Fixed obstacle (asteroid) - cannot be moved
}

/**
 * Represents the current state of the game.
 */
enum class GameState {
    PLAYING,    // Game is in progress
    WON,        // Level completed - path connected
    LOST        // Time ran out
}

/**
 * Data class representing a single level configuration.
 * @param id Level number (1-10)
 * @param name Display name for the level
 * @param initialGrid Starting grid configuration (5x5)
 * @param timeLimit Time limit in seconds
 * @param maxMoves Maximum allowed moves
 * @param parMoves Optimal number of moves for 3-star rating
 */
data class LevelData(
    val id: Int,
    val name: String,
    val initialGrid: List<List<BlockType>>,
    val timeLimit: Int,
    val maxMoves: Int,
    val parMoves: Int
)

/**
 * Data class for level progress stored in SharedPreferences.
 */
data class LevelProgress(
    val levelId: Int,
    val isUnlocked: Boolean,
    val bestScore: Int,
    val bestTime: Int,
    val stars: Int
)
