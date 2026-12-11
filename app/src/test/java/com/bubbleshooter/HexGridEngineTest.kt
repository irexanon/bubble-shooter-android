package com.bubbleshooter

import com.bubbleshooter.game.ActiveBooster
import com.bubbleshooter.game.BubbleCell
import com.bubbleshooter.game.BubbleColor
import com.bubbleshooter.game.HexCoord
import com.bubbleshooter.game.HexGridEngine
import com.bubbleshooter.game.LevelCatalog
import com.bubbleshooter.game.SpecialBubbleType
import com.bubbleshooter.game.WorldTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HexGridEngineTest {

    @Test
    fun catalogHas120ValidLevelsAcross4Worlds() {
        assertEquals(120, LevelCatalog.allLevels.size)
        assertEquals(WorldTheme.COSMIC_NIGHT, LevelCatalog.getLevel(1).theme)
        assertEquals(WorldTheme.SUNNY_MEADOW, LevelCatalog.getLevel(31).theme)
        assertEquals(WorldTheme.TWILIGHT_GLACIER, LevelCatalog.getLevel(61).theme)
        assertEquals(WorldTheme.MAGMA_VOLCANO, LevelCatalog.getLevel(91).theme)
        LevelCatalog.allLevels.forEach { level ->
            assertTrue("Level ${level.levelNumber} should not be empty", level.initialCells.isNotEmpty())
            assertTrue("Level ${level.levelNumber} must have shots", level.maxShots >= 20)
        }
    }

    @Test
    fun matchThreePopsAndDropsDetachedCluster() {
        val grid = mapOf(
            HexCoord(0, 0) to BubbleCell(HexCoord(0, 0), BubbleColor.BLUE),
            HexCoord(0, 1) to BubbleCell(HexCoord(0, 1), BubbleColor.BLUE),
            HexCoord(1, 0) to BubbleCell(HexCoord(1, 0), BubbleColor.GREEN)
        )
        val result = HexGridEngine.resolveSnapAndMatches(
            placedCoord = HexCoord(0, 2),
            placedColor = BubbleColor.BLUE,
            booster = ActiveBooster.NONE,
            existingGrid = grid,
            columns = 9,
            comboMultiplier = 0
        )
        assertEquals(3, result.poppedCells.size)
        assertEquals(1, result.droppedCells.size)
        assertTrue(result.updatedGrid.isEmpty())
    }

    @Test
    fun rainbowBoosterMatchesMultipleAdjacentColors() {
        val grid = mapOf(
            HexCoord(0, 0) to BubbleCell(HexCoord(0, 0), BubbleColor.PINK),
            HexCoord(0, 1) to BubbleCell(HexCoord(0, 1), BubbleColor.PINK),
            HexCoord(0, 3) to BubbleCell(HexCoord(0, 3), BubbleColor.GREEN),
            HexCoord(0, 4) to BubbleCell(HexCoord(0, 4), BubbleColor.GREEN)
        )
        val result = HexGridEngine.resolveSnapAndMatches(
            placedCoord = HexCoord(0, 2),
            placedColor = BubbleColor.BLUE,
            booster = ActiveBooster.RAINBOW,
            existingGrid = grid,
            columns = 9,
            comboMultiplier = 0
        )
        assertEquals(5, result.poppedCells.size)
        assertTrue(result.updatedGrid.isEmpty())
    }

    @Test
    fun lightningBoosterClearsEntireRow() {
        val grid = (0 until 9).associate { col ->
            HexCoord(0, col) to BubbleCell(HexCoord(0, col), BubbleColor.entries[col % 4])
        }
        val result = HexGridEngine.resolveSnapAndMatches(
            placedCoord = HexCoord(0, 4),
            placedColor = BubbleColor.BLUE,
            booster = ActiveBooster.LIGHTNING,
            existingGrid = grid,
            columns = 9,
            comboMultiplier = 0
        )
        assertTrue(result.lightningRows.contains(0))
        assertTrue(result.updatedGrid.isEmpty())
    }

    @Test
    fun rescuePetFreedWhenAdjacentClusterPops() {
        val grid = mapOf(
            HexCoord(0, 0) to BubbleCell(HexCoord(0, 0), BubbleColor.ORANGE),
            HexCoord(0, 1) to BubbleCell(HexCoord(0, 1), BubbleColor.ORANGE),
            HexCoord(0, 3) to BubbleCell(HexCoord(0, 3), BubbleColor.PINK, SpecialBubbleType.RESCUE_PET)
        )
        val result = HexGridEngine.resolveSnapAndMatches(
            placedCoord = HexCoord(0, 2),
            placedColor = BubbleColor.ORANGE,
            booster = ActiveBooster.NONE,
            existingGrid = grid,
            columns = 9,
            comboMultiplier = 0
        )
        assertEquals(1, result.petsRescuedNow)
        assertTrue(result.updatedGrid.isEmpty())
    }

    @Test
    fun ceilingDropShiftsExistingRowsDownward() {
        val initial = mapOf(
            HexCoord(0, 2) to BubbleCell(HexCoord(0, 2), BubbleColor.BLUE, SpecialBubbleType.SKULL_BOMB)
        )
        val (shifted, breached) = HexGridEngine.dropCeilingRow(
            existingGrid = initial,
            columns = 9,
            palette = listOf(BubbleColor.BLUE, BubbleColor.GREEN),
            seed = 42
        )
        assertTrue(!breached)
        assertEquals(SpecialBubbleType.SKULL_BOMB, shifted[HexCoord(1, 2)]?.special)
        assertEquals(9, shifted.keys.count { it.row == 0 })
    }

    @Test
    fun trajectoryReflectsOffSideWall() {
        val level1 = LevelCatalog.getLevel(1)
        val angleRad = Math.toRadians(-150.0).toFloat()
        val traj = HexGridEngine.computeTrajectory(
            aimAngleRad = angleRad,
            grid = level1.initialCells,
            columns = level1.columns,
            extendedGuide = false
        )
        assertTrue(traj.dots.isNotEmpty())
        assertNotNull(traj.impactPoint)
    }
}
