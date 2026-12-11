package com.bubbleshooter.game

import kotlin.random.Random

/**
 * 120 handcrafted & architectural puzzle levels spanning 4 distinct Worlds:
 *  - World 1 (Levels 1–30): Cosmic Night
 *  - World 2 (Levels 31–60): Sunny Meadow
 *  - World 3 (Levels 61–90): Twilight Glacier
 *  - World 4 (Levels 91–120): Magma Volcano
 *
 * Legend:
 *  G = Green, O = Orange, P = Pink, B = Blue, V = Purple, R = Red, L = Lime
 *  X = Skull-Bomb Target (3x3 explosion, CLEAR_TARGETS objective)
 *  S = Blazing Sun (row clearer)
 *  W = Water Wildcard (matches any color)
 *  M = Magma Rock (2 HP volcanic rock)
 *  E = Star-Pet trapped in crystal bubble (RESCUE_PETS objective)
 *  Z = Lightning Orb (full-row electric discharge)
 *  A = Rainbow Orb (wildcard)
 *  . = Empty cell
 */
object LevelCatalog {

    val allLevels: List<LevelDefinition> = buildAll120Levels()

    fun getLevel(levelNumber: Int): LevelDefinition {
        return allLevels.getOrNull((levelNumber - 1).coerceIn(0, allLevels.lastIndex)) ?: allLevels.first()
    }

    fun getDailyChallengeLevel(epochDay: Long): LevelDefinition {
        val seed = (epochDay * 7919L + 1337L).toInt()
        val theme = WorldTheme.entries[(epochDay % WorldTheme.entries.size).toInt().coerceAtLeast(0)]
        val objective = when ((epochDay % 3L).toInt()) {
            0 -> LevelObjectiveType.RESCUE_PETS
            1 -> LevelObjectiveType.CLEAR_TARGETS
            else -> LevelObjectiveType.SCORE_TARGET
        }
        return generateProceduralLevel(
            levelNumber = 0,
            title = "Daily Challenge",
            theme = theme,
            objectiveType = objective,
            seed = seed,
            difficulty = 0.55f,
            ceilingInterval = 7
        )
    }

    private fun buildAll120Levels(): List<LevelDefinition> {
        val list = mutableListOf<LevelDefinition>()

        // LEVEL 1 — Faithful homage to Page 3 (Cosmic Night, 2 Skull Bombs, Water, Magma, Sun)
        list += buildLevel(
            number = 1,
            title = "Starlight Harbor",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 25,
            objectiveType = LevelObjectiveType.CLEAR_TARGETS,
            stars = Triple(900, 1700, 2400),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE),
            rows = listOf(
                "GOPBBPOOG",
                "GOPXPPBBG",
                "GOOBBOPXG",
                "GBWGGGGOG",
                "GOPMBPSPG"
            )
        )

        // LEVEL 2 — First Star-Pet Rescue Mission!
        list += buildLevel(
            number = 2,
            title = "Starlight Rescue",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 26,
            objectiveType = LevelObjectiveType.RESCUE_PETS,
            stars = Triple(1100, 2000, 2900),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE),
            rows = listOf(
                "BBGOOOGBB",
                "BPPEBEPPB",
                "GGOOWOOGG",
                "PPB.E.BPP",
                ".OGPPGOO."
            )
        )

        // LEVEL 3 — Score Target Blitz with Lightning Orbs!
        list += buildLevel(
            number = 3,
            title = "Nebula Surge",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 24,
            objectiveType = LevelObjectiveType.SCORE_TARGET,
            stars = Triple(1500, 2400, 3400),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE, BubbleColor.LIME),
            targetScore = 1500,
            rows = listOf(
                "LLGGOOGLL",
                "LPPZBZPP.",
                "BBOOAOBBB",
                "GGOOWOOGG",
                "PPB.S.BPP",
                ".LLGGLL.."
            )
        )

        // LEVEL 4 — Clear All Clusters
        list += buildLevel(
            number = 4,
            title = "Comet Arch",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 28,
            objectiveType = LevelObjectiveType.CLEAR_ALL,
            stars = Triple(1400, 2500, 3600),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE),
            rows = listOf(
                "OOOBBBOOO",
                "OOGGBBGOO",
                ".PPPWPPP.",
                ".GLLBLLG.",
                "..BP.PB.."
            )
        )

        // LEVEL 5 — Triple Bomb Vault
        list += buildLevel(
            number = 5,
            title = "Meteor Reef",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 28,
            objectiveType = LevelObjectiveType.CLEAR_TARGETS,
            stars = Triple(1600, 2700, 3800),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE, BubbleColor.LIME),
            rows = listOf(
                "GGPPBPPGG",
                "GXPPBPPXG",
                "OOWBBBWO.",
                "LLOSZSOLL",
                "PPGMXMGPP",
                ".BBLLBB.."
            )
        )

        // LEVEL 6 — First Ceiling Drop Pressure Level!
        list += buildLevel(
            number = 6,
            title = "Gravity Pulse",
            theme = WorldTheme.COSMIC_NIGHT,
            columns = 9,
            maxShots = 26,
            objectiveType = LevelObjectiveType.RESCUE_PETS,
            stars = Triple(1700, 2900, 4100),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE, BubbleColor.LIME),
            ceilingDropInterval = 7,
            rows = listOf(
                "BBOOGGOBB",
                "BEPMWMPEB",
                "LLGGBGGLL",
                "PPZSESZPP",
                ".GGPPPG.."
            )
        )

        // Levels 7–30: World 1 (Cosmic Night)
        for (lvl in 7..30) {
            list += generateWorldLevel(lvl, WorldTheme.COSMIC_NIGHT)
        }

        // LEVEL 31 — Faithful homage to Page 4 (Sunny Meadow, 10-col iconic V-Pyramid honeycomb!)
        list += buildLevel(
            number = 31,
            title = "Sunny Meadow",
            theme = WorldTheme.SUNNY_MEADOW,
            columns = 10,
            maxShots = 34,
            objectiveType = LevelObjectiveType.CLEAR_ALL,
            stars = Triple(1800, 3200, 4600),
            palette = listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.BLUE, BubbleColor.PURPLE, BubbleColor.RED),
            rows = listOf(
                "GOBVVRVBOG",
                "RGOVRVBOGR",
                ".ROBVBRBO.",
                "VRGOGVVROG",
                ".VRGOBVGR.",
                ".ORGBGORG.",
                "..VGOBVR..",
                "..VGOGRV..",
                "...VRGVR..",
                "...VRGBV.."
            )
        )

        // Levels 32–60: World 2 (Sunny Meadow)
        for (lvl in 32..60) {
            list += generateWorldLevel(lvl, WorldTheme.SUNNY_MEADOW)
        }

        // Levels 61–90: World 3 (Twilight Glacier)
        for (lvl in 61..90) {
            list += generateWorldLevel(lvl, WorldTheme.TWILIGHT_GLACIER)
        }

        // Levels 91–120: World 4 (Magma Volcano)
        for (lvl in 91..120) {
            list += generateWorldLevel(lvl, WorldTheme.MAGMA_VOLCANO)
        }

        return list
    }

    private fun generateWorldLevel(levelNumber: Int, theme: WorldTheme): LevelDefinition {
        val difficulty = ((levelNumber - 1) / 119f).coerceIn(0f, 1f)
        val objective = when (levelNumber % 4) {
            0 -> LevelObjectiveType.CLEAR_TARGETS
            1 -> LevelObjectiveType.RESCUE_PETS
            2 -> LevelObjectiveType.SCORE_TARGET
            else -> LevelObjectiveType.CLEAR_ALL
        }
        val ceilingInterval = when {
            levelNumber < 6 -> 0
            levelNumber % 5 == 0 -> (8 - (levelNumber / 30)).coerceIn(4, 7)
            levelNumber >= 45 && levelNumber % 3 == 0 -> (9 - (levelNumber / 35)).coerceIn(5, 8)
            else -> 0
        }
        val names = when (theme) {
            WorldTheme.COSMIC_NIGHT -> listOf(
                "Orion Drift", "Lunar Crest", "Nebula Gate", "Stardust Bay",
                "Eclipse Spire", "Astral Core", "Quasar Ring", "Galaxy Bridge"
            )
            WorldTheme.SUNNY_MEADOW -> listOf(
                "Clover Ridge", "Orchard Pop", "Twin Petals", "Sunburst Glade",
                "Honeycomb Vale", "Blossom Arch", "Meadow Crown", "Golden Breeze"
            )
            WorldTheme.TWILIGHT_GLACIER -> listOf(
                "Aurora Peak", "Crystal Fjord", "Frost Cavern", "Glacier Spire",
                "Polar Prism", "Iceberg Reef", "Snowfall Vault", "Borealis Crown"
            )
            WorldTheme.MAGMA_VOLCANO -> listOf(
                "Ember Caldera", "Obsidian Gate", "Lava Falls", "Cinder Spire",
                "Pyro Citadel", "Magma Vault", "Inferno Ring", "Phoenix Summit"
            )
        }
        val title = names[levelNumber % names.size]
        return generateProceduralLevel(
            levelNumber = levelNumber,
            title = title,
            theme = theme,
            objectiveType = objective,
            seed = levelNumber * 4999 + 317,
            difficulty = difficulty,
            ceilingInterval = ceilingInterval
        )
    }

    private fun generateProceduralLevel(
        levelNumber: Int,
        title: String,
        theme: WorldTheme,
        objectiveType: LevelObjectiveType,
        seed: Int,
        difficulty: Float,
        ceilingInterval: Int
    ): LevelDefinition {
        val rng = Random(seed)
        val columns = if (theme == WorldTheme.SUNNY_MEADOW || levelNumber >= 61) 10 else 9
        val fullPalette = when (theme) {
            WorldTheme.COSMIC_NIGHT -> listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.PINK, BubbleColor.BLUE, BubbleColor.LIME, BubbleColor.PURPLE)
            WorldTheme.SUNNY_MEADOW -> listOf(BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.BLUE, BubbleColor.PURPLE, BubbleColor.RED, BubbleColor.LIME)
            WorldTheme.TWILIGHT_GLACIER -> listOf(BubbleColor.BLUE, BubbleColor.PINK, BubbleColor.PURPLE, BubbleColor.GREEN, BubbleColor.ORANGE, BubbleColor.LIME)
            WorldTheme.MAGMA_VOLCANO -> listOf(BubbleColor.RED, BubbleColor.ORANGE, BubbleColor.PURPLE, BubbleColor.BLUE, BubbleColor.LIME, BubbleColor.PINK)
        }
        val colorCount = when {
            difficulty < 0.2f -> 4
            difficulty < 0.65f -> 5
            else -> 6
        }
        val palette = fullPalette.take(colorCount)

        val rowCount = when (objectiveType) {
            LevelObjectiveType.CLEAR_ALL -> (5 + (difficulty * 2.5f).toInt()).coerceIn(5, 7)
            else -> (5 + (difficulty * 2.5f).toInt()).coerceIn(5, 8)
        }

        val patternType = (if (levelNumber == 0) rng.nextInt(6) else levelNumber % 6)
        val cells = linkedMapOf<HexCoord, BubbleCell>()

        // Build symmetric clustered formations so combos & drops feel genuinely fun!
        for (r in 0 until rowCount) {
            val maxCols = if (r % 2 == 1) columns - 1 else columns
            var runColor = palette[rng.nextInt(palette.size)]
            for (c in 0 until maxCols) {
                val mirroredCol = minOf(c, maxCols - 1 - c)
                val include = when (patternType) {
                    0 -> r <= 2 || (c in (r / 2)..(maxCols - 1 - r / 2)) // V-Pyramid
                    1 -> r == 0 || (c < 3 || c >= maxCols - 3) || r == 2 // Twin Pillars + Bridge
                    2 -> r == 0 || (mirroredCol >= (if (r > 3) r - 3 else 0) && (r + c) % 4 != 3) // Diamond Fortress
                    3 -> r <= 1 || c == 0 || c == maxCols - 1 || (c in 2..(maxCols - 3) && r % 2 == 0) // Archway Vault
                    4 -> r == 0 || (c + r) % 2 == 0 || r <= 2 // Honeycomb Cascade
                    else -> r <= 3 || (c in 1..(maxCols - 2)) // Starburst Crown
                }
                if (!include) continue
                if (rng.nextFloat() < 0.58f) {
                    runColor = palette[rng.nextInt(palette.size)]
                }
                cells[HexCoord(r, c)] = BubbleCell(HexCoord(r, c), runColor)
            }
        }

        // Ensure row 0 always has anchors
        if (cells.keys.none { it.row == 0 }) {
            for (c in 0 until columns) {
                cells[HexCoord(0, c)] = BubbleCell(HexCoord(0, c), palette[c % palette.size])
            }
        }

        // Remove any unanchored pockets from procedural shape
        val detached = HexGridEngine.findDetachedCells(cells, columns)
        detached.forEach { cells.remove(it.coord) }

        val candidateCoords = cells.keys.filter { it.row in 1..(rowCount - 1) }.shuffled(rng).toMutableList()

        // Inject objective targets
        when (objectiveType) {
            LevelObjectiveType.CLEAR_TARGETS -> {
                val targetCount = (2 + (difficulty * 3f).toInt()).coerceIn(2, 5)
                repeat(targetCount) {
                    val coord = candidateCoords.removeFirstOrNull() ?: return@repeat
                    cells[coord] = BubbleCell(coord, BubbleColor.BLUE, SpecialBubbleType.SKULL_BOMB)
                }
            }
            LevelObjectiveType.RESCUE_PETS -> {
                val petCount = (2 + (difficulty * 3f).toInt()).coerceIn(2, 5)
                repeat(petCount) {
                    val coord = candidateCoords.removeFirstOrNull() ?: return@repeat
                    cells[coord] = BubbleCell(coord, BubbleColor.PINK, SpecialBubbleType.RESCUE_PET)
                }
            }
            else -> Unit
        }

        // Inject tactical power orbs (Lightning, Sun, Rainbow, Magma Rock)
        val helperSpecials = listOf(
            SpecialBubbleType.BLAZING_SUN,
            SpecialBubbleType.LIGHTNING,
            SpecialBubbleType.WATER_WILDCARD,
            SpecialBubbleType.RAINBOW
        )
        repeat(2) {
            val coord = candidateCoords.removeFirstOrNull() ?: return@repeat
            val sp = helperSpecials[rng.nextInt(helperSpecials.size)]
            cells[coord] = BubbleCell(coord, palette.first(), sp)
        }
        if (difficulty >= 0.25f) {
            val rockCount = (1 + (difficulty * 2.5f).toInt()).coerceIn(1, 3)
            repeat(rockCount) {
                val coord = candidateCoords.removeFirstOrNull() ?: return@repeat
                cells[coord] = BubbleCell(coord, BubbleColor.RED, SpecialBubbleType.MAGMA_ROCK, hp = 2)
            }
        }

        val maxShots = (24 + (cells.size / 6) - (difficulty * 3f).toInt()).coerceIn(20, 36)
        val baseScore = (1200 + levelNumber * 35 + cells.size * 22)
        val stars = Triple(baseScore, (baseScore * 1.65f).toInt(), (baseScore * 2.35f).toInt())
        val scoreGoal = if (objectiveType == LevelObjectiveType.SCORE_TARGET) baseScore else 0

        return LevelDefinition(
            levelNumber = levelNumber,
            title = title,
            theme = theme,
            columns = columns,
            maxShots = maxShots,
            objectiveType = objectiveType,
            starThresholds = stars,
            palette = palette,
            initialCells = cells,
            ceilingDropInterval = ceilingInterval,
            targetScore = scoreGoal
        )
    }

    private fun buildLevel(
        number: Int,
        title: String,
        theme: WorldTheme,
        columns: Int,
        maxShots: Int,
        objectiveType: LevelObjectiveType,
        stars: Triple<Int, Int, Int>,
        palette: List<BubbleColor>,
        rows: List<String>,
        ceilingDropInterval: Int = 0,
        targetScore: Int = 0
    ): LevelDefinition {
        val cells = linkedMapOf<HexCoord, BubbleCell>()
        rows.forEachIndexed { r, rowStr ->
            val maxCols = if (r % 2 == 1) columns - 1 else columns
            rowStr.take(maxCols).forEachIndexed { c, ch ->
                val coord = HexCoord(r, c)
                val cell = when (ch) {
                    'G' -> BubbleCell(coord, BubbleColor.GREEN)
                    'O' -> BubbleCell(coord, BubbleColor.ORANGE)
                    'P' -> BubbleCell(coord, BubbleColor.PINK)
                    'B' -> BubbleCell(coord, BubbleColor.BLUE)
                    'V' -> BubbleCell(coord, BubbleColor.PURPLE)
                    'R' -> BubbleCell(coord, BubbleColor.RED)
                    'L' -> BubbleCell(coord, BubbleColor.LIME)
                    'X' -> BubbleCell(coord, BubbleColor.BLUE, SpecialBubbleType.SKULL_BOMB)
                    'S' -> BubbleCell(coord, BubbleColor.ORANGE, SpecialBubbleType.BLAZING_SUN)
                    'W' -> BubbleCell(coord, BubbleColor.BLUE, SpecialBubbleType.WATER_WILDCARD)
                    'M' -> BubbleCell(coord, BubbleColor.RED, SpecialBubbleType.MAGMA_ROCK, hp = 2)
                    'E' -> BubbleCell(coord, BubbleColor.PINK, SpecialBubbleType.RESCUE_PET)
                    'Z' -> BubbleCell(coord, BubbleColor.BLUE, SpecialBubbleType.LIGHTNING)
                    'A' -> BubbleCell(coord, BubbleColor.PINK, SpecialBubbleType.RAINBOW)
                    else -> null
                }
                if (cell != null) {
                    cells[coord] = cell
                }
            }
        }
        return LevelDefinition(
            levelNumber = number,
            title = title,
            theme = theme,
            columns = columns,
            maxShots = maxShots,
            objectiveType = objectiveType,
            starThresholds = stars,
            palette = palette,
            initialCells = cells,
            ceilingDropInterval = ceilingDropInterval,
            targetScore = targetScore
        )
    }
}
