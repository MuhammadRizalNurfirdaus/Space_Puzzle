package com.example.space_puzzle.game

import com.example.space_puzzle.model.BlockType

/**
 * Game logic engine for Space Puzzle Explorer.
 * Contains BFS pathfinding and move validation.
 */
object GameLogic {

    private val directions = listOf(
        Pair(-1, 0), // Up
        Pair(1, 0),  // Down
        Pair(0, -1), // Left
        Pair(0, 1)   // Right
    )

    /**
     * Check if a path exists from START to PORTAL using BFS.
     * A valid path consists of connected ENERGY blocks (adjacent horizontally/vertically)
     * forming a continuous chain from START to PORTAL.
     */
    fun isPathConnected(grid: List<List<BlockType>>): Boolean {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        // Find START position
        var startRow = -1
        var startCol = -1
        var portalRow = -1
        var portalCol = -1

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                when (grid[r][c]) {
                    BlockType.START -> { startRow = r; startCol = c }
                    BlockType.PORTAL -> { portalRow = r; portalCol = c }
                    else -> {}
                }
            }
        }

        if (startRow == -1 || portalRow == -1) return false

        // BFS from START
        val visited = Array(rows) { BooleanArray(cols) }
        val queue = ArrayDeque<Pair<Int, Int>>()

        queue.add(Pair(startRow, startCol))
        visited[startRow][startCol] = true

        while (queue.isNotEmpty()) {
            val (currentRow, currentCol) = queue.removeFirst()

            // Check if we reached the portal
            if (currentRow == portalRow && currentCol == portalCol) {
                return true
            }

            // Explore neighbors
            for ((dr, dc) in directions) {
                val newRow = currentRow + dr
                val newCol = currentCol + dc

                if (newRow in 0 until rows && newCol in 0 until cols && !visited[newRow][newCol]) {
                    val cellType = grid[newRow][newCol]
                    // Can traverse through ENERGY blocks and PORTAL
                    if (cellType == BlockType.ENERGY || cellType == BlockType.PORTAL) {
                        visited[newRow][newCol] = true
                        queue.add(Pair(newRow, newCol))
                    }
                }
            }
        }

        return false
    }

    /**
     * Check if a move is valid: moving an ENERGY block from (fromRow, fromCol)
     * to (toRow, toCol). The block must be ENERGY and destination must be EMPTY,
     * and they must be adjacent.
     */
    fun isValidMove(
        grid: List<List<BlockType>>,
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int
    ): Boolean {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        // Bounds check
        if (fromRow !in 0 until rows || fromCol !in 0 until cols) return false
        if (toRow !in 0 until rows || toCol !in 0 until cols) return false

        // Source must be ENERGY block
        if (grid[fromRow][fromCol] != BlockType.ENERGY) return false

        // Destination must be EMPTY
        if (grid[toRow][toCol] != BlockType.EMPTY) return false

        // Must be adjacent (1 cell away, horizontally or vertically)
        val rowDiff = Math.abs(fromRow - toRow)
        val colDiff = Math.abs(fromCol - toCol)
        return (rowDiff + colDiff) == 1
    }

    /**
     * Perform a move: swap ENERGY block with EMPTY cell.
     * Returns a new grid with the move applied.
     */
    fun performMove(
        grid: List<List<BlockType>>,
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int
    ): List<List<BlockType>> {
        val newGrid = grid.map { it.toMutableList() }
        newGrid[fromRow][fromCol] = BlockType.EMPTY
        newGrid[toRow][toCol] = BlockType.ENERGY
        return newGrid
    }

    /**
     * Find a hint: returns a Pair of (fromRow, fromCol) to (toRow, toCol)
     * that would help connect the path. Uses BFS to find an empty cell
     * adjacent to the connected component that would extend it toward the portal.
     * Returns null if no helpful move is found.
     */
    fun findHint(grid: List<List<BlockType>>): Pair<Pair<Int, Int>, Pair<Int, Int>>? {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0

        // Find positions
        var startRow = -1; var startCol = -1
        var portalRow = -1; var portalCol = -1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                when (grid[r][c]) {
                    BlockType.START -> { startRow = r; startCol = c }
                    BlockType.PORTAL -> { portalRow = r; portalCol = c }
                    else -> {}
                }
            }
        }
        if (startRow == -1 || portalRow == -1) return null

        // BFS to find connected component from START
        val connected = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        val visited = Array(rows) { BooleanArray(cols) }

        queue.add(Pair(startRow, startCol))
        visited[startRow][startCol] = true
        connected.add(Pair(startRow, startCol))

        while (queue.isNotEmpty()) {
            val (cr, cc) = queue.removeFirst()
            for ((dr, dc) in directions) {
                val nr = cr + dr
                val nc = cc + dc
                if (nr in 0 until rows && nc in 0 until cols && !visited[nr][nc]) {
                    if (grid[nr][nc] == BlockType.ENERGY || grid[nr][nc] == BlockType.PORTAL) {
                        visited[nr][nc] = true
                        connected.add(Pair(nr, nc))
                        queue.add(Pair(nr, nc))
                    }
                }
            }
        }

        // Find empty cells adjacent to connected component
        val helpfulEmpties = mutableSetOf<Pair<Int, Int>>()
        for ((cr, cc) in connected) {
            for ((dr, dc) in directions) {
                val nr = cr + dr
                val nc = cc + dc
                if (nr in 0 until rows && nc in 0 until cols && grid[nr][nc] == BlockType.EMPTY) {
                    helpfulEmpties.add(Pair(nr, nc))
                }
            }
        }

        // Find ENERGY blocks not in connected component that could be moved
        val movableBlocks = mutableListOf<Pair<Int, Int>>()
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] == BlockType.ENERGY && Pair(r, c) !in connected) {
                    movableBlocks.add(Pair(r, c))
                }
            }
        }

        // Try to find a move that places a block into a helpful position
        for ((fromR, fromC) in movableBlocks) {
            for ((dr, dc) in directions) {
                val toR = fromR + dr
                val toC = fromC + dc
                if (toR in 0 until rows && toC in 0 until cols
                    && grid[toR][toC] == BlockType.EMPTY
                    && Pair(toR, toC) in helpfulEmpties
                ) {
                    return Pair(Pair(fromR, fromC), Pair(toR, toC))
                }
            }
        }

        // Fallback: any valid move toward a helpful empty cell
        for ((fromR, fromC) in movableBlocks) {
            for ((dr, dc) in directions) {
                val toR = fromR + dr
                val toC = fromC + dc
                if (toR in 0 until rows && toC in 0 until cols && grid[toR][toC] == BlockType.EMPTY) {
                    return Pair(Pair(fromR, fromC), Pair(toR, toC))
                }
            }
        }

        // Last fallback: any valid move
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] == BlockType.ENERGY) {
                    for ((dr, dc) in directions) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until rows && nc in 0 until cols && grid[nr][nc] == BlockType.EMPTY) {
                            return Pair(Pair(r, c), Pair(nr, nc))
                        }
                    }
                }
            }
        }

        return null
    }

    /**
     * Get all cells in the connected component from START (for visual highlighting).
     */
    fun getConnectedCells(grid: List<List<BlockType>>): Set<Pair<Int, Int>> {
        val rows = grid.size
        val cols = if (rows > 0) grid[0].size else 0
        val connected = mutableSetOf<Pair<Int, Int>>()

        var startRow = -1; var startCol = -1
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (grid[r][c] == BlockType.START) { startRow = r; startCol = c; break }
            }
            if (startRow != -1) break
        }
        if (startRow == -1) return connected

        val queue = ArrayDeque<Pair<Int, Int>>()
        val visited = Array(rows) { BooleanArray(cols) }
        queue.add(Pair(startRow, startCol))
        visited[startRow][startCol] = true
        connected.add(Pair(startRow, startCol))

        while (queue.isNotEmpty()) {
            val (cr, cc) = queue.removeFirst()
            for ((dr, dc) in directions) {
                val nr = cr + dr
                val nc = cc + dc
                if (nr in 0 until rows && nc in 0 until cols && !visited[nr][nc]) {
                    if (grid[nr][nc] == BlockType.ENERGY || grid[nr][nc] == BlockType.PORTAL) {
                        visited[nr][nc] = true
                        connected.add(Pair(nr, nc))
                        queue.add(Pair(nr, nc))
                    }
                }
            }
        }
        return connected
    }

    /**
     * Calculate score based on level, time remaining, and moves used.
     */
    fun calculateScore(levelId: Int, timeRemaining: Int, movesUsed: Int, parMoves: Int): Int {
        val baseScore = levelId * 100
        val timeBonus = timeRemaining * 5
        val movesBonus = maxOf(0, (parMoves - movesUsed + 3) * 20)
        return baseScore + timeBonus + movesBonus
    }

    /**
     * Calculate star rating (1-3) based on performance.
     * 3 stars: Complete within par moves with time remaining.
     * 2 stars: Complete within par + 5 moves.
     * 1 star: Complete the level.
     */
    fun calculateStars(movesUsed: Int, parMoves: Int, timeRemaining: Int): Int {
        return when {
            movesUsed <= parMoves + 2 -> 3
            movesUsed <= parMoves + 5 -> 2
            else -> 1
        }
    }
}
