package com.bubbleshooter.game

enum class AppScreen {
    SPLASH,
    TITLE,
    LEVELS,
    GAMEPLAY,
    SHOP
}

enum class ActiveModal {
    NONE,
    DAILY_REWARD,
    LUCKY_SPIN,
    MISSIONS,
    LEADERBOARD,
    SETTINGS,
    OUT_OF_LIVES,
    PRIVACY_CONSENT,
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    ABOUT_APP,
    DELETE_DATA_CONFIRM
}

enum class WorldTheme {
    COSMIC_NIGHT,
    SUNNY_MEADOW,
    TWILIGHT_GLACIER,
    MAGMA_VOLCANO
}

enum class BubbleSkin {
    MARBLED,
    JEWEL,
    NEON
}

enum class CannonStyle {
    COSMIC_GOLD,
    WINGED_WOOD,
    CYBER_CRYSTAL
}

enum class BubbleColor {
    GREEN,
    ORANGE,
    PINK,
    BLUE,
    PURPLE,
    RED,
    LIME
}

enum class SpecialBubbleType {
    NONE,
    SKULL_BOMB,
    BLAZING_SUN,
    WATER_WILDCARD,
    MAGMA_ROCK,
    RAINBOW,
    LIGHTNING,
    RESCUE_PET
}

enum class ActiveBooster {
    NONE,
    BOMB,
    RAINBOW,
    FIREBALL,
    LIGHTNING
}

enum class LevelObjectiveType {
    CLEAR_TARGETS,
    RESCUE_PETS,
    SCORE_TARGET,
    CLEAR_ALL
}

enum class GameStatus {
    PLAYING,
    PAUSED,
    WON,
    LOST
}

data class HexCoord(
    val row: Int,
    val col: Int
)

data class BubbleCell(
    val coord: HexCoord,
    val color: BubbleColor,
    val special: SpecialBubbleType = SpecialBubbleType.NONE,
    val hp: Int = 1
)

/**
 * Radial damped spring offset applied to nearby bubbles when a shot snaps or explodes!
 */
data class BubbleWobble(
    val ox: Float,
    val oy: Float,
    val vx: Float,
    val vy: Float
)

/**
 * Staggered swell-and-flash burst animation before a matched bubble pops into droplets.
 */
data class PoppingBubble(
    val x: Float,
    val y: Float,
    val color: BubbleColor,
    val special: SpecialBubbleType,
    val delay: Float,
    val progress: Float = 0f,
    val burstSpawned: Boolean = false
)

data class FlyingBubble(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: BubbleColor,
    val booster: ActiveBooster = ActiveBooster.NONE,
    val trail: List<Pair<Float, Float>> = emptyList()
)

data class PopParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: BubbleColor,
    val isFire: Boolean = false,
    val isStar: Boolean = false,
    val life: Float = 1f
)

data class FallingBubble(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: BubbleColor,
    val special: SpecialBubbleType = SpecialBubbleType.NONE,
    val alpha: Float = 1f
)

data class ShockwaveRing(
    val x: Float,
    val y: Float,
    val radius: Float,
    val maxRadius: Float,
    val isSun: Boolean = false,
    val life: Float = 1f
)

data class LightningBoltEffect(
    val rowY: Float,
    val life: Float = 1f
)

data class FloatingScore(
    val x: Float,
    val y: Float,
    val text: String,
    val isCombo: Boolean = false,
    val life: Float = 1f
)

data class ComboCallout(
    val text: String,
    val life: Float = 1f
)

data class UndoSnapshot(
    val grid: Map<HexCoord, BubbleCell>,
    val score: Int,
    val shotsRemaining: Int,
    val targetsCleared: Int,
    val shotsUntilCeilingDrop: Int,
    val currentBubble: BubbleColor,
    val nextBubble: BubbleColor,
    val comboCount: Int
)

data class LevelDefinition(
    val levelNumber: Int,
    val title: String,
    val theme: WorldTheme,
    val columns: Int,
    val maxShots: Int,
    val objectiveType: LevelObjectiveType,
    val starThresholds: Triple<Int, Int, Int>,
    val palette: List<BubbleColor>,
    val initialCells: Map<HexCoord, BubbleCell>,
    val ceilingDropInterval: Int = 0,
    val targetScore: Int = 0
) {
    val totalTargets: Int
        get() = when (objectiveType) {
            LevelObjectiveType.CLEAR_TARGETS -> initialCells.values.count {
                it.special == SpecialBubbleType.SKULL_BOMB
            }.coerceAtLeast(1)
            LevelObjectiveType.RESCUE_PETS -> initialCells.values.count {
                it.special == SpecialBubbleType.RESCUE_PET
            }.coerceAtLeast(1)
            LevelObjectiveType.SCORE_TARGET -> if (targetScore > 0) targetScore else starThresholds.first
            LevelObjectiveType.CLEAR_ALL -> initialCells.size.coerceAtLeast(1)
        }
}

data class GameUiState(
    val level: LevelDefinition = LevelCatalog.getLevel(1),
    val grid: Map<HexCoord, BubbleCell> = emptyMap(),
    val wobbles: Map<HexCoord, BubbleWobble> = emptyMap(),
    val poppingBubbles: List<PoppingBubble> = emptyList(),
    val status: GameStatus = GameStatus.PLAYING,
    val score: Int = 0,
    val shotsRemaining: Int = 24,
    val shotsUntilCeilingDrop: Int = 0,
    val ceilingWarningFlash: Float = 0f,
    val targetsCleared: Int = 0,
    val targetsTotal: Int = 2,
    val comboCount: Int = 0,
    val currentBubble: BubbleColor = BubbleColor.BLUE,
    val nextBubble: BubbleColor = BubbleColor.PINK,
    val activeBooster: ActiveBooster = ActiveBooster.NONE,
    val aimAngleRad: Float = (-Math.PI / 2.0).toFloat(),
    val isAiming: Boolean = false,
    val cannonRecoil: Float = 0f,
    val animTime: Float = 0f,
    val flyingBubble: FlyingBubble? = null,
    val particles: List<PopParticle> = emptyList(),
    val fallingBubbles: List<FallingBubble> = emptyList(),
    val shockwaves: List<ShockwaveRing> = emptyList(),
    val lightningBolts: List<LightningBoltEffect> = emptyList(),
    val floatingScores: List<FloatingScore> = emptyList(),
    val comboCallout: ComboCallout? = null,
    val screenShake: Float = 0f,
    val earnedStars: Int = 0,
    val rewardCoinsEarned: Int = 0,
    val rewardGemsEarned: Int = 0,
    val showDragHint: Boolean = true,
    val undoStack: List<UndoSnapshot> = emptyList(),
    val antiFrustrationBoosted: Boolean = false,
    val isDailyChallenge: Boolean = false,
    val tutorialStep: Int = 0, // 0 = off, 1 = drag aim, 2 = swap bubble, 3 = power-up
    val hapticEventCounter: Int = 0
) {
    val liveStars: Int
        get() {
            val (s1, s2, s3) = level.starThresholds
            return when {
                score >= s3 -> 3
                score >= s2 -> 2
                score >= s1 -> 1
                else -> 0
            }
        }

    val starProgressFraction: Float
        get() = (score.toFloat() / level.starThresholds.third.coerceAtLeast(1)).coerceIn(0f, 1f)
}
