package com.example.space_puzzle.game

import com.example.space_puzzle.model.BlockType
import com.example.space_puzzle.model.BlockType.EMPTY as E
import com.example.space_puzzle.model.BlockType.ENERGY as B
import com.example.space_puzzle.model.BlockType.START as S
import com.example.space_puzzle.model.BlockType.PORTAL as P
import com.example.space_puzzle.model.BlockType.OBSTACLE as O
import com.example.space_puzzle.model.LevelData

/**
 * Berisi 10 level dengan tingkat kesulitan yang meningkat.
 * Setiap level memiliki grid 5x5 di mana pemain harus memindahkan
 * blok ENERGY untuk menghubungkan START ke PORTAL.
 *
 * Prinsip desain:
 * - Level 1-3: Tutorial (1-3 langkah, tanpa rintangan)
 * - Level 4-5: Pengenalan rintangan (3-4 langkah)
 * - Level 6-7: Tantangan menengah (4-5 langkah)
 * - Level 8-10: Sulit (4-5 langkah dengan rintangan kompleks)
 */
object LevelDefinitions {

    fun getAllLevels(): List<LevelData> = listOf(
        level1(), level2(), level3(), level4(), level5(),
        level6(), level7(), level8(), level9(), level10()
    )

    fun getLevel(id: Int): LevelData? = getAllLevels().find { it.id == id }

    // ═══════════════════════════════════════════
    // LEVEL 1: "First Contact" — Tutorial (1 langkah)
    // Pindahkan B(2,1) ke (1,1) untuk menghubungkan jalur vertikal
    // Jalur: S(0,0)→B(0,1)→B(1,1)→B(2,1)→B(3,1)→B(4,1)→P(4,2)
    // ═══════════════════════════════════════════
    private fun level1() = LevelData(
        id = 1,
        name = "First Contact",
        initialGrid = listOf(
            listOf(S, B, E, E, E),
            listOf(E, E, E, E, E),
            listOf(E, B, E, E, E),
            listOf(E, B, B, E, E),
            listOf(E, B, P, E, E)
        ),
        timeLimit = 120,
        maxMoves = 10,
        parMoves = 1
    )

    // ═══════════════════════════════════════════
    // LEVEL 2: "Asteroid Path" — 2 langkah
    // Pindahkan B(0,2)→(1,2) dan B(3,2)→(2,2) untuk mengisi 2 celah
    // Jalur: S(0,0)→B(0,1)→B(1,1)→B(2,1)→B(2,2)→B(2,3)→B(3,3)→P(4,3)
    // ═══════════════════════════════════════════
    private fun level2() = LevelData(
        id = 2,
        name = "Asteroid Path",
        initialGrid = listOf(
            listOf(S, B, B, E, E),
            listOf(E, B, E, E, E),
            listOf(E, B, E, B, E),
            listOf(E, E, B, B, E),
            listOf(E, E, E, P, E)
        ),
        timeLimit = 120,
        maxMoves = 15,
        parMoves = 2
    )

    // ═══════════════════════════════════════════
    // LEVEL 3: "Nebula Trail" — 3 langkah
    // Pindahkan B(2,4)→(2,3), B(3,4)→(3,2), B(4,4)→(4,1)
    // Jalur: S→B(1,0)→B(2,0)→B(3,0)→B(4,0)→B(4,1)→B(4,2)→B(3,2)→B(2,2)→B(2,3)→P(2,4)
    // ═══════════════════════════════════════════
    private fun level3() = LevelData(
        id = 3,
        name = "Nebula Trail",
        initialGrid = listOf(
            listOf(S, E, E, E, E),
            listOf(B, E, E, E, E),
            listOf(B, E, B, E, B),
            listOf(B, E, E, E, B),
            listOf(B, E, E, E, B)
        ),
        timeLimit = 120,
        maxMoves = 20,
        parMoves = 3
    )

    // ═══════════════════════════════════════════
    // LEVEL 4: "Dark Matter" — 3 langkah dengan rintangan
    // Pindahkan B(3,2)→(3,1), B(1,4)→(1,3), B(2,4)→(2,3)
    // Jalur: S→B(0,1)→B(1,1)→B(2,1)→B(3,1)→B(4,1)→B(4,2)→B(4,3)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level4() = LevelData(
        id = 4,
        name = "Dark Matter",
        initialGrid = listOf(
            listOf(S, B, E, E, E),
            listOf(E, B, O, E, B),
            listOf(E, B, E, E, B),
            listOf(E, E, B, E, E),
            listOf(E, B, B, B, P)
        ),
        timeLimit = 120,
        maxMoves = 20,
        parMoves = 3
    )

    // ═══════════════════════════════════════════
    // LEVEL 5: "Warp Zone" — 4 langkah
    // Pindahkan B(1,4)→(2,4), B(3,4)→(3,3), B(4,4)→(4,2), B(0,2)→(0,3)
    // Jalur: S→B(1,0)→B(2,0)→B(3,0)→B(3,1)→B(3,2)→B(4,2)→B(4,3)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level5() = LevelData(
        id = 5,
        name = "Warp Zone",
        initialGrid = listOf(
            listOf(S, E, B, E, E),
            listOf(B, E, E, E, B),
            listOf(B, E, E, E, E),
            listOf(B, B, B, E, B),
            listOf(E, E, E, E, B)
        ),
        timeLimit = 150,
        maxMoves = 25,
        parMoves = 4
    )

    // ═══════════════════════════════════════════
    // LEVEL 6: "Gravity Well" — 4 langkah
    // Pindahkan B(2,3)→(2,0), B(3,3)→(3,1), B(4,4)→(4,1), B(0,2)→(1,1)
    // Jalur: S→B(0,1)→B(1,1)→B(2,0)→B(3,0)→B(4,0)→B(4,1)→B(4,2)→P
    // ═══════════════════════════════════════════
    private fun level6() = LevelData(
        id = 6,
        name = "Gravity Well",
        initialGrid = listOf(
            listOf(S, B, B, E, E),
            listOf(E, E, E, E, E),
            listOf(E, E, E, B, E),
            listOf(E, E, B, B, E),
            listOf(B, E, B, E, B)
        ),
        timeLimit = 150,
        maxMoves = 25,
        parMoves = 4
    )

    // ═══════════════════════════════════════════
    // LEVEL 7: "Solar Flare" — 4 langkah dengan rintangan ganda
    // Pindahkan B(1,1)→(2,1), B(3,4)→(3,3), B(4,3)→(4,2), B(0,4)→(0,3)
    // Jalur: S→B(0,1)→B(1,1)→B(2,0)→B(3,0)→B(4,0)→B(4,1)→B(4,2)→B(4,3)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level7() = LevelData(
        id = 7,
        name = "Solar Flare",
        initialGrid = listOf(
            listOf(S, B, E, E, B),
            listOf(E, B, O, O, E),
            listOf(B, E, E, E, E),
            listOf(B, E, E, E, B),
            listOf(B, B, E, B, P)
        ),
        timeLimit = 150,
        maxMoves = 30,
        parMoves = 4
    )

    // ═══════════════════════════════════════════
    // LEVEL 8: "Cosmic Maze" — 3 langkah dengan strategi
    // Pindahkan B(3,3)→(3,0), B(1,4)→(1,3), B(2,4)→(2,3)
    // Jalur: S→B(0,1)→B(1,1)→B(2,1)→B(3,0)→B(4,0)→B(4,1)→B(4,2)→B(4,3)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level8() = LevelData(
        id = 8,
        name = "Cosmic Maze",
        initialGrid = listOf(
            listOf(S, B, E, E, E),
            listOf(E, B, O, E, B),
            listOf(E, B, E, E, B),
            listOf(E, E, O, B, E),
            listOf(E, B, B, B, P)
        ),
        timeLimit = 150,
        maxMoves = 25,
        parMoves = 3
    )

    // ═══════════════════════════════════════════
    // LEVEL 9: "Event Horizon" — 4 langkah
    // Pindahkan B(2,3)→(2,1), B(3,3)→(3,1), B(4,3)→(4,1), B(0,4)→(0,3)
    // Jalur: S→B(0,1)→B(0,2)→B(0,3)→B(1,3)→B(1,4)→B(2,4)→B(3,4)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level9() = LevelData(
        id = 9,
        name = "Event Horizon",
        initialGrid = listOf(
            listOf(S, B, B, E, B),
            listOf(E, O, E, B, B),
            listOf(E, E, O, B, B),
            listOf(E, E, E, B, B),
            listOf(E, E, E, B, P)
        ),
        timeLimit = 150,
        maxMoves = 30,
        parMoves = 4
    )

    // ═══════════════════════════════════════════
    // LEVEL 10: "Singularity" — 5 langkah (terakhir & tersulit)
    // Pindahkan B(0,2)→(1,2), B(0,3)→(1,3), B(2,4)→(2,3), B(3,4)→(3,3), B(3,2)→(4,2)
    // Jalur: S→B(0,1)→B(1,1)→B(1,2)→B(1,3)→B(1,4)→B(2,3)→B(3,3)→B(4,3)→B(4,4)→P
    // ═══════════════════════════════════════════
    private fun level10() = LevelData(
        id = 10,
        name = "Singularity",
        initialGrid = listOf(
            listOf(S, B, B, B, E),
            listOf(E, B, E, E, B),
            listOf(E, E, E, E, B),
            listOf(E, E, B, E, B),
            listOf(E, E, E, B, P)
        ),
        timeLimit = 180,
        maxMoves = 35,
        parMoves = 5
    )
}
