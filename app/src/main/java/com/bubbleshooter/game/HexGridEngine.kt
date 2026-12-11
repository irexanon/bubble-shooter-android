package com.bubbleshooter.game

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Pure deterministic hexagonal grid geometry, ray-casted wall-bounce trajectory,
 * cluster matching, Rainbow/Lightning/Bomb/Sun chain reactions, Rescue Pet freeing,
 * ceiling drop shifting, and detached-island drop physics.
 */
object HexGridEngine {

    const val BOARD_WIDTH = 1.0f
    const val BOARD_HEIGHT = 1.56f
    const val CANNON_X = 0.5f
    const val CANNON_Y = 1.38f
    const val DANGER_LINE_Y = 1.16f
    const val TOP_MARGIN = 0.02f
    const val PROJECTILE_SPEED = 2.55f
    const val MIN_AIM_ANGLE_DEG = -166f
    const val MAX_AIM_ANGLE_DEG = -14f

    fun bubbleRadius(columns: Int): Float = BOARD_WIDTH / (columns * 2f)

    fun rowSpacing(radius: Float): Float = radius * sqrt(3f)

    fun maxColsForRow(row: Int, columns: Int): Int {
        return if (row % 2 == 1) columns - 1 else columns
    }

    fun cellCenter(coord: HexCoord, columns: Int): Pair<Float, Float> {
        val r = bubbleRadius(columns)
        val xOffset = if (coord.row % 2 == 1) r * 2f else r
        val x = xOffset + coord.col * (r * 2f)
        val y = TOP_MARGIN + r + coord.row * rowSpacing(r)
        return x to y
    }

    fun neighbors(coord: HexCoord, columns: Int): List<HexCoord> {
        val odd = coord.row % 2 == 1
        val deltas = if (odd) {
            listOf(
                0 to -1, 0 to 1,
                -1 to 0, -1 to 1,
                1 to 0, 1 to 1
            )
        } else {
            listOf(
                0 to -1, 0 to 1,
                -1 to -1, -1 to 0,
                1 to -1, 1 to 0
            )
        }
        return deltas.mapNotNull { (dr, dc) ->
            val nr = coord.row + dr
            val nc = coord.col + dc
            if (nr >= 0 && nc >= 0 && nc < maxColsForRow(nr, columns)) {
                HexCoord(nr, nc)
            } else {
                null
            }
        }
    }

    data class AimTrajectory(
        val dots: List<Pair<Float, Float>>,
        val impactPoint: Pair<Float, Float>?,
        val snapPreviewCoord: HexCoord?
    )

    fun computeTrajectory(
        aimAngleRad: Float,
        grid: Map<HexCoord, BubbleCell>,
        columns: Int,
        extendedGuide: Boolean = false
    ): AimTrajectory {
        val radius = bubbleRadius(columns)
        val minX = radius
        val maxX = BOARD_WIDTH - radius
        val ceilingY = TOP_MARGIN + radius

        var x = CANNON_X
        var y = CANNON_Y - radius * 1.45f
        var dx = cos(aimAngleRad)
        var dy = sin(aimAngleRad)
        if (dy > -0.15f) dy = -0.15f

        val step = 0.008f
        val dotSpacing = if (extendedGuide) 0.036f else 0.042f
        val maxSteps = if (extendedGuide) 520 else 360
        var bounces = 0
        val maxBounces = if (extendedGuide) 3 else 2

        val dots = mutableListOf<Pair<Float, Float>>()
        var distSinceDot = dotSpacing * 0.5f
        var impact: Pair<Float, Float>? = null

        for (i in 0 until maxSteps) {
            x += dx * step
            y += dy * step
            distSinceDot += step

            if (x < minX) {
                x = minX + (minX - x)
                dx = abs(dx)
                bounces++
                if (bounces > maxBounces) break
            } else if (x > maxX) {
                x = maxX - (x - maxX)
                dx = -abs(dx)
                bounces++
                if (bounces > maxBounces) break
            }

            if (y <= ceilingY) {
                impact = x to ceilingY
                break
            }

            val hit = findCollidingCell(x, y, grid, columns, radius * 1.82f)
            if (hit != null) {
                impact = x to y
                break
            }

            if (distSinceDot >= dotSpacing) {
                dots.add(x to y)
                distSinceDot = 0f
            }
        }

        val snapCoord = impact?.let { (ix, iy) ->
            findBestSnapCoord(ix, iy.coerceAtLeast(ceilingY), grid, columns)
        }
        return AimTrajectory(dots = dots, impactPoint = impact, snapPreviewCoord = snapCoord)
    }

    fun findCollidingCell(
        x: Float,
        y: Float,
        grid: Map<HexCoord, BubbleCell>,
        columns: Int,
        hitThreshold: Float
    ): BubbleCell? {
        var closest: BubbleCell? = null
        var bestDist = hitThreshold
        for (cell in grid.values) {
            val (cx, cy) = cellCenter(cell.coord, columns)
            val d = hypot(x - cx, y - cy)
            if (d < bestDist) {
                bestDist = d
                closest = cell
            }
        }
        return closest
    }

    fun findBestSnapCoord(
        x: Float,
        y: Float,
        grid: Map<HexCoord, BubbleCell>,
        columns: Int
    ): HexCoord {
        val r = bubbleRadius(columns)
        val approxRow = ((y - TOP_MARGIN - r) / rowSpacing(r)).roundToInt().coerceIn(0, 14)
        var bestCoord: HexCoord? = null
        var bestDist = Float.MAX_VALUE

        val rowRange = (approxRow - 2).coerceAtLeast(0)..(approxRow + 2).coerceAtMost(14)
        for (row in rowRange) {
            val maxCols = maxColsForRow(row, columns)
            for (col in 0 until maxCols) {
                val coord = HexCoord(row, col)
                if (grid.containsKey(coord)) continue
                val anchored = row == 0 || neighbors(coord, columns).any { grid.containsKey(it) }
                if (!anchored) continue
                val (cx, cy) = cellCenter(coord, columns)
                val d = hypot(x - cx, y - cy)
                if (d < bestDist) {
                    bestDist = d
                    bestCoord = coord
                }
            }
        }

        if (bestCoord != null) return bestCoord

        for (col in 0 until columns) {
            val coord = HexCoord(0, col)
            if (!grid.containsKey(coord)) return coord
        }
        return HexCoord(approxRow, 0)
    }

    /**
     * Pushes all bubbles down by 1 row and spawns a fresh top row at row 0!
     * Returns the updated grid and whether any bubble crossed the danger line.
     */
    fun dropCeilingRow(
        existingGrid: Map<HexCoord, BubbleCell>,
        columns: Int,
        palette: List<BubbleColor>,
        seed: Int = Random.nextInt()
    ): Pair<Map<HexCoord, BubbleCell>, Boolean> {
        val rng = Random(seed)
        val shifted = linkedMapOf<HexCoord, BubbleCell>()

        // Shift existing bubbles downward
        existingGrid.values.sortedByDescending { it.coord.row }.forEach { cell ->
            val newRow = cell.coord.row + 1
            val maxCols = maxColsForRow(newRow, columns)
            val newCol = cell.coord.col.coerceIn(0, maxCols - 1)
            val newCoord = HexCoord(newRow, newCol)
            if (!shifted.containsKey(newCoord)) {
                shifted[newCoord] = cell.copy(coord = newCoord)
            }
        }

        // Populate new row 0 with friendly clusters
        val safePalette = palette.ifEmpty { listOf(BubbleColor.BLUE, BubbleColor.PINK, BubbleColor.GREEN) }
        var currentColor = safePalette[rng.nextInt(safePalette.size)]
        for (col in 0 until columns) {
            if (rng.nextFloat() < 0.55f) {
                currentColor = safePalette[rng.nextInt(safePalette.size)]
            }
            shifted[HexCoord(0, col)] = BubbleCell(HexCoord(0, col), currentColor)
        }

        val radius = bubbleRadius(columns)
        val breached = shifted.values.any { cell ->
            val (_, cy) = cellCenter(cell.coord, columns)
            cy + radius >= DANGER_LINE_Y
        }
        return shifted to breached
    }

    data class ResolutionResult(
        val updatedGrid: Map<HexCoord, BubbleCell>,
        val poppedCells: List<BubbleCell>,
        val droppedCells: List<BubbleCell>,
        val explosions: List<Pair<HexCoord, Boolean>>, // coord to isSun
        val lightningRows: List<Int>,
        val targetsClearedNow: Int,
        val petsRescuedNow: Int,
        val scoreGained: Int,
        val breachedDangerLine: Boolean
    )

    fun resolveSnapAndMatches(
        placedCoord: HexCoord,
        placedColor: BubbleColor,
        booster: ActiveBooster,
        existingGrid: Map<HexCoord, BubbleCell>,
        columns: Int,
        comboMultiplier: Int
    ): ResolutionResult {
        val mutableGrid = existingGrid.toMutableMap()
        val poppedMap = linkedMapOf<HexCoord, BubbleCell>()
        val explosions = mutableListOf<Pair<HexCoord, Boolean>>()
        val lightningRows = mutableListOf<Int>()
        val radius = bubbleRadius(columns)
        val triggeredSpecials = ArrayDeque<BubbleCell>()

        when (booster) {
            ActiveBooster.BOMB -> {
                val (px, py) = cellCenter(placedCoord, columns)
                explosions.add(placedCoord to false)
                val blastRadius = radius * 3.2f
                val toBlast = mutableGrid.values.filter { cell ->
                    val (cx, cy) = cellCenter(cell.coord, columns)
                    hypot(cx - px, cy - py) <= blastRadius
                }
                toBlast.forEach { cell ->
                    mutableGrid.remove(cell.coord)
                    poppedMap[cell.coord] = cell
                    if (cell.special == SpecialBubbleType.SKULL_BOMB ||
                        cell.special == SpecialBubbleType.BLAZING_SUN ||
                        cell.special == SpecialBubbleType.LIGHTNING
                    ) {
                        triggeredSpecials.add(cell)
                    }
                }
            }

            ActiveBooster.LIGHTNING -> {
                lightningRows.add(placedCoord.row)
                val sameRow = mutableGrid.values.filter { it.coord.row == placedCoord.row }
                sameRow.forEach { cell ->
                    mutableGrid.remove(cell.coord)
                    poppedMap[cell.coord] = cell
                    if (cell.special == SpecialBubbleType.SKULL_BOMB ||
                        cell.special == SpecialBubbleType.BLAZING_SUN ||
                        cell.special == SpecialBubbleType.LIGHTNING
                    ) {
                        triggeredSpecials.add(cell)
                    }
                }
                poppedMap[placedCoord] = BubbleCell(placedCoord, placedColor, SpecialBubbleType.LIGHTNING)
            }

            ActiveBooster.RAINBOW -> {
                val placedCell = BubbleCell(placedCoord, placedColor, SpecialBubbleType.RAINBOW)
                mutableGrid[placedCoord] = placedCell
                val adjCells = neighbors(placedCoord, columns).mapNotNull { mutableGrid[it] }
                val adjColors = adjCells
                    .filter { it.special == SpecialBubbleType.NONE }
                    .map { it.color }
                    .distinct()

                val allMatched = linkedSetOf(placedCoord)
                adjColors.forEach { color ->
                    val cluster = findColorCluster(placedCoord, color, mutableGrid, columns)
                    if (cluster.size >= 2) {
                        allMatched.addAll(cluster)
                    }
                }
                adjCells.forEach { neighbor ->
                    when (neighbor.special) {
                        SpecialBubbleType.SKULL_BOMB,
                        SpecialBubbleType.BLAZING_SUN,
                        SpecialBubbleType.LIGHTNING -> triggeredSpecials.add(neighbor)
                        SpecialBubbleType.RESCUE_PET -> allMatched.add(neighbor.coord)
                        else -> Unit
                    }
                }
                allMatched.forEach { c ->
                    mutableGrid.remove(c)?.let { poppedMap[c] = it }
                }
            }

            else -> {
                val placedCell = BubbleCell(placedCoord, placedColor)
                mutableGrid[placedCoord] = placedCell

                val touchedNeighbors = neighbors(placedCoord, columns).mapNotNull { mutableGrid[it] }
                touchedNeighbors.forEach { neighbor ->
                    if (neighbor.special == SpecialBubbleType.SKULL_BOMB ||
                        neighbor.special == SpecialBubbleType.BLAZING_SUN ||
                        neighbor.special == SpecialBubbleType.LIGHTNING
                    ) {
                        triggeredSpecials.add(neighbor)
                    }
                }

                val matchedCoords = findColorCluster(placedCoord, placedColor, mutableGrid, columns)
                if (matchedCoords.size >= 3) {
                    matchedCoords.forEach { c ->
                        mutableGrid.remove(c)?.let { poppedMap[c] = it }
                    }
                } else if (triggeredSpecials.isNotEmpty()) {
                    mutableGrid.remove(placedCoord)?.let { poppedMap[placedCoord] = it }
                }
            }
        }

        // Check specials & Rescue Pets adjacent to any popped bubble (and damage Magma Rocks)
        val initialPoppedCoords = poppedMap.keys.toList()
        for (pc in initialPoppedCoords) {
            for (nc in neighbors(pc, columns)) {
                val cell = mutableGrid[nc] ?: continue
                when (cell.special) {
                    SpecialBubbleType.SKULL_BOMB,
                    SpecialBubbleType.BLAZING_SUN,
                    SpecialBubbleType.LIGHTNING -> triggeredSpecials.add(cell)
                    SpecialBubbleType.RESCUE_PET -> {
                        mutableGrid.remove(nc)
                        poppedMap[nc] = cell
                    }
                    SpecialBubbleType.MAGMA_ROCK -> {
                        if (cell.hp > 1) {
                            mutableGrid[nc] = cell.copy(hp = cell.hp - 1)
                        } else {
                            mutableGrid.remove(nc)
                            poppedMap[nc] = cell
                            explosions.add(nc to false)
                        }
                    }
                    else -> Unit
                }
            }
        }

        // Process chain-reaction specials (Skull Bomb = 3x3 blast, Blazing Sun / Lightning = full row)
        val visitedSpecials = mutableSetOf<HexCoord>()
        while (triggeredSpecials.isNotEmpty()) {
            val specialCell = triggeredSpecials.removeFirst()
            if (!visitedSpecials.add(specialCell.coord)) continue
            mutableGrid.remove(specialCell.coord)
            poppedMap[specialCell.coord] = specialCell

            when (specialCell.special) {
                SpecialBubbleType.SKULL_BOMB -> {
                    explosions.add(specialCell.coord to false)
                    val (bx, by) = cellCenter(specialCell.coord, columns)
                    val blastRange = radius * 2.75f
                    val affected = mutableGrid.values.filter { target ->
                        val (tx, ty) = cellCenter(target.coord, columns)
                        hypot(tx - bx, ty - by) <= blastRange
                    }
                    affected.forEach { target ->
                        mutableGrid.remove(target.coord)
                        poppedMap[target.coord] = target
                        if (target.special == SpecialBubbleType.SKULL_BOMB ||
                            target.special == SpecialBubbleType.BLAZING_SUN ||
                            target.special == SpecialBubbleType.LIGHTNING
                        ) {
                            triggeredSpecials.add(target)
                        }
                    }
                }

                SpecialBubbleType.BLAZING_SUN -> {
                    explosions.add(specialCell.coord to true)
                    val sameRow = mutableGrid.values.filter { it.coord.row == specialCell.coord.row }
                    sameRow.forEach { target ->
                        mutableGrid.remove(target.coord)
                        poppedMap[target.coord] = target
                        if (target.special == SpecialBubbleType.SKULL_BOMB ||
                            target.special == SpecialBubbleType.BLAZING_SUN ||
                            target.special == SpecialBubbleType.LIGHTNING
                        ) {
                            triggeredSpecials.add(target)
                        }
                    }
                }

                SpecialBubbleType.LIGHTNING -> {
                    lightningRows.add(specialCell.coord.row)
                    val sameRow = mutableGrid.values.filter { it.coord.row == specialCell.coord.row }
                    sameRow.forEach { target ->
                        mutableGrid.remove(target.coord)
                        poppedMap[target.coord] = target
                        if (target.special == SpecialBubbleType.SKULL_BOMB ||
                            target.special == SpecialBubbleType.BLAZING_SUN ||
                            target.special == SpecialBubbleType.LIGHTNING
                        ) {
                            triggeredSpecials.add(target)
                        }
                    }
                }

                else -> Unit
            }
        }

        // Detached floating bubbles drop cleanly!
        val dropped = findDetachedCells(mutableGrid, columns)
        dropped.forEach { mutableGrid.remove(it.coord) }

        val poppedList = poppedMap.values.toList()
        val combinedCleared = poppedList + dropped
        val targetsClearedNow = combinedCleared.count { it.special == SpecialBubbleType.SKULL_BOMB }
        val petsRescuedNow = combinedCleared.count { it.special == SpecialBubbleType.RESCUE_PET }

        val mult = (1f + comboMultiplier * 0.25f)
        val popScore = (poppedList.size * 100 * mult).roundToInt()
        val dropScore = (dropped.size * 160 * mult).roundToInt()
        val specialBonus = (explosions.size + lightningRows.size) * 250 + petsRescuedNow * 300

        val breached = mutableGrid.values.any { cell ->
            val (_, cy) = cellCenter(cell.coord, columns)
            cy + radius >= DANGER_LINE_Y
        }

        return ResolutionResult(
            updatedGrid = mutableGrid,
            poppedCells = poppedList,
            droppedCells = dropped,
            explosions = explosions,
            lightningRows = lightningRows.distinct(),
            targetsClearedNow = targetsClearedNow,
            petsRescuedNow = petsRescuedNow,
            scoreGained = popScore + dropScore + specialBonus,
            breachedDangerLine = breached
        )
    }

    private fun findColorCluster(
        start: HexCoord,
        targetColor: BubbleColor,
        grid: Map<HexCoord, BubbleCell>,
        columns: Int
    ): Set<HexCoord> {
        val visited = linkedSetOf<HexCoord>()
        val queue = ArrayDeque<HexCoord>()
        visited.add(start)
        queue.add(start)

        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (next in neighbors(current, columns)) {
                if (next in visited) continue
                val cell = grid[next] ?: continue
                val matches = when (cell.special) {
                    SpecialBubbleType.NONE -> cell.color == targetColor
                    SpecialBubbleType.WATER_WILDCARD,
                    SpecialBubbleType.RAINBOW -> true
                    else -> false
                }
                if (matches) {
                    visited.add(next)
                    queue.add(next)
                }
            }
        }
        return visited
    }

    fun findDetachedCells(
        grid: Map<HexCoord, BubbleCell>,
        columns: Int
    ): List<BubbleCell> {
        val anchored = mutableSetOf<HexCoord>()
        val queue = ArrayDeque<HexCoord>()

        for (coord in grid.keys) {
            if (coord.row == 0) {
                anchored.add(coord)
                queue.add(coord)
            }
        }

        while (queue.isNotEmpty()) {
            val curr = queue.removeFirst()
            for (next in neighbors(curr, columns)) {
                if (next !in anchored && grid.containsKey(next)) {
                    anchored.add(next)
                    queue.add(next)
                }
            }
        }

        return grid.values.filter { it.coord !in anchored }
    }

    fun pickAvailableColor(
        grid: Map<HexCoord, BubbleCell>,
        fallbackPalette: List<BubbleColor>
    ): BubbleColor {
        val activeColors = grid.values
            .filter { it.special == SpecialBubbleType.NONE }
            .map { it.color }
            .distinct()
        val pool = if (activeColors.isNotEmpty()) activeColors else fallbackPalette
        return pool.random()
    }
}
