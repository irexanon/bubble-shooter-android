package com.bubbleshooter.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bubbleshooter.audio.SoundEffectsPlayer
import com.bubbleshooter.data.BoosterInventoryType
import com.bubbleshooter.data.GameProgressRepository
import com.bubbleshooter.data.MissionProgress
import com.bubbleshooter.data.PlayerProgressSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class GameViewModel(
    private val repository: GameProgressRepository,
    private val soundPlayer: SoundEffectsPlayer
) : ViewModel() {

    val progress: StateFlow<PlayerProgressSnapshot> = repository.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlayerProgressSnapshot()
        )

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private var screenBeforeShop: AppScreen = AppScreen.TITLE
    private var modalBeforeLegal: ActiveModal = ActiveModal.NONE

    private val _activeModal = MutableStateFlow(ActiveModal.NONE)
    val activeModal: StateFlow<ActiveModal> = _activeModal.asStateFlow()

    private val _nowMs = MutableStateFlow(System.currentTimeMillis())
    val nowMs: StateFlow<Long> = _nowMs.asStateFlow()

    private val _celebrationBanner = MutableStateFlow<String?>(null)
    val celebrationBanner: StateFlow<String?> = _celebrationBanner.asStateFlow()

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private var appInForeground = true

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
        // Sync audio settings with Room profile
        viewModelScope.launch {
            progress.collect { snap ->
                soundPlayer.enabled = snap.soundEnabled
                soundPlayer.musicEnabled = snap.musicEnabled
                if (snap.musicEnabled && appInForeground) {
                    soundPlayer.startBackgroundMusic()
                } else {
                    soundPlayer.stopBackgroundMusic()
                }
            }
        }
        // Live 1-second timer for Lives refill & Flash Offer countdown
        viewModelScope.launch {
            var tick = 0
            while (true) {
                delay(1000L)
                _nowMs.value = System.currentTimeMillis()
                tick++
                if (tick % 15 == 0) {
                    repository.syncLivesTimer()
                }
            }
        }
    }

    fun onAppResumed() {
        appInForeground = true
        if (progress.value.musicEnabled) {
            soundPlayer.startBackgroundMusic()
        }
    }

    fun onAppPaused() {
        appInForeground = false
        soundPlayer.stopBackgroundMusic()
    }

    fun finishSplash() {
        if (_currentScreen.value == AppScreen.SPLASH) {
            _currentScreen.value = AppScreen.TITLE
        }
    }

    fun openModal(modal: ActiveModal) {
        soundPlayer.playClick()
        if (modal == ActiveModal.PRIVACY_POLICY || modal == ActiveModal.TERMS_OF_SERVICE || modal == ActiveModal.ABOUT_APP) {
            val cur = _activeModal.value
            if (cur == ActiveModal.SETTINGS || cur == ActiveModal.PRIVACY_CONSENT) {
                modalBeforeLegal = cur
            }
        } else if (modal != ActiveModal.DELETE_DATA_CONFIRM) {
            modalBeforeLegal = ActiveModal.NONE
        }
        _activeModal.value = modal
    }

    fun dismissModal() {
        soundPlayer.playClick()
        val cur = _activeModal.value
        if ((cur == ActiveModal.PRIVACY_POLICY || cur == ActiveModal.TERMS_OF_SERVICE || cur == ActiveModal.ABOUT_APP) &&
            modalBeforeLegal != ActiveModal.NONE
        ) {
            val returnTo = modalBeforeLegal
            modalBeforeLegal = ActiveModal.NONE
            _activeModal.value = returnTo
        } else if (cur == ActiveModal.DELETE_DATA_CONFIRM) {
            _activeModal.value = ActiveModal.SETTINGS
        } else {
            _activeModal.value = ActiveModal.NONE
        }
    }

    fun acceptPrivacyPolicy() {
        soundPlayer.playClick()
        modalBeforeLegal = ActiveModal.NONE
        _activeModal.value = ActiveModal.NONE
        viewModelScope.launch {
            repository.acceptPrivacyPolicy()
        }
    }

    fun deleteAllUserData(toastMessage: String) {
        soundPlayer.playClick()
        modalBeforeLegal = ActiveModal.NONE
        _activeModal.value = ActiveModal.NONE
        _currentScreen.value = AppScreen.TITLE
        viewModelScope.launch {
            repository.deleteAllUserData()
            showCelebration(toastMessage)
        }
    }

    fun showCelebration(message: String) {
        _celebrationBanner.value = message
        viewModelScope.launch {
            delay(2400L)
            if (_celebrationBanner.value == message) {
                _celebrationBanner.value = null
            }
        }
    }

    fun dismissCelebration() {
        _celebrationBanner.value = null
    }

    fun openLevelsScreen() {
        soundPlayer.playClick()
        _activeModal.value = ActiveModal.NONE
        _currentScreen.value = AppScreen.LEVELS
    }

    fun openShop(returnTo: AppScreen = _currentScreen.value) {
        soundPlayer.playClick()
        if (returnTo != AppScreen.SHOP) {
            screenBeforeShop = returnTo
        }
        _activeModal.value = ActiveModal.NONE
        _currentScreen.value = AppScreen.SHOP
    }

    fun closeShop() {
        soundPlayer.playClick()
        _currentScreen.value = screenBeforeShop
    }

    fun returnToTitle() {
        soundPlayer.playClick()
        _activeModal.value = ActiveModal.NONE
        _currentScreen.value = AppScreen.TITLE
    }

    fun returnToLevels() {
        soundPlayer.playClick()
        _activeModal.value = ActiveModal.NONE
        _currentScreen.value = AppScreen.LEVELS
    }

    fun startDailyChallenge() {
        val snap = progress.value
        val now = System.currentTimeMillis()
        if (snap.effectiveLives(now) <= 0 && !snap.isUnlimitedLivesActive(now)) {
            openModal(ActiveModal.OUT_OF_LIVES)
            return
        }
        val today = TimeUnit.MILLISECONDS.toDays(now)
        val levelDef = LevelCatalog.getDailyChallengeLevel(today)
        launchLevelDefinition(levelDef, isDailyChallenge = true, consecutiveFails = 0)
    }

    fun startLevel(levelNumber: Int) {
        val snap = progress.value
        val now = System.currentTimeMillis()
        if (snap.effectiveLives(now) <= 0 && !snap.isUnlimitedLivesActive(now)) {
            openModal(ActiveModal.OUT_OF_LIVES)
            return
        }
        val levelDef = LevelCatalog.getLevel(levelNumber)
        val fails = snap.levelRecords[levelNumber]?.consecutiveFails ?: 0
        launchLevelDefinition(levelDef, isDailyChallenge = false, consecutiveFails = fails)
    }

    private fun launchLevelDefinition(
        levelDef: LevelDefinition,
        isDailyChallenge: Boolean,
        consecutiveFails: Int
    ) {
        soundPlayer.playClick()
        val snap = progress.value
        val initialGrid = levelDef.initialCells
        val firstBubble = if (levelDef.levelNumber == 1 && !isDailyChallenge) {
            BubbleColor.BLUE
        } else {
            HexGridEngine.pickAvailableColor(initialGrid, levelDef.palette)
        }
        val secondBubble = if (levelDef.levelNumber == 1 && !isDailyChallenge) {
            BubbleColor.PINK
        } else {
            HexGridEngine.pickAvailableColor(initialGrid, levelDef.palette)
        }
        val antiFrustration = !isDailyChallenge && consecutiveFails >= 3
        val totalShots = levelDef.maxShots + if (antiFrustration) 5 else 0
        val showTutorial = levelDef.levelNumber == 1 && !isDailyChallenge && !snap.tutorialCompleted

        _activeModal.value = ActiveModal.NONE
        _gameState.value = GameUiState(
            level = levelDef,
            grid = initialGrid,
            wobbles = emptyMap(),
            poppingBubbles = emptyList(),
            status = GameStatus.PLAYING,
            score = 0,
            shotsRemaining = totalShots,
            shotsUntilCeilingDrop = levelDef.ceilingDropInterval,
            ceilingWarningFlash = 0f,
            targetsCleared = 0,
            targetsTotal = levelDef.totalTargets,
            comboCount = 0,
            currentBubble = firstBubble,
            nextBubble = secondBubble,
            activeBooster = ActiveBooster.NONE,
            aimAngleRad = (-PI / 2.0).toFloat(),
            isAiming = false,
            cannonRecoil = 0f,
            animTime = 0f,
            flyingBubble = null,
            particles = emptyList(),
            fallingBubbles = emptyList(),
            shockwaves = emptyList(),
            lightningBolts = emptyList(),
            floatingScores = emptyList(),
            comboCallout = null,
            screenShake = 0f,
            earnedStars = 0,
            rewardCoinsEarned = 0,
            rewardGemsEarned = 0,
            showDragHint = !showTutorial,
            undoStack = emptyList(),
            antiFrustrationBoosted = antiFrustration,
            isDailyChallenge = isDailyChallenge,
            tutorialStep = if (showTutorial) 1 else 0
        )
        _currentScreen.value = AppScreen.GAMEPLAY
    }

    fun advanceOrDismissTutorial(completed: Boolean = false) {
        val step = _gameState.value.tutorialStep
        if (step == 0) return
        if (completed || step >= 3) {
            _gameState.update { it.copy(tutorialStep = 0) }
            viewModelScope.launch { repository.markTutorialCompleted() }
        } else {
            _gameState.update { it.copy(tutorialStep = step + 1) }
        }
    }

    fun restartCurrentLevel() {
        val st = _gameState.value
        if (st.isDailyChallenge) {
            startDailyChallenge()
        } else {
            startLevel(st.level.levelNumber)
        }
    }

    fun startNextLevel() {
        val next = (_gameState.value.level.levelNumber + 1).coerceAtMost(LevelCatalog.allLevels.size)
        startLevel(next)
    }

    fun pauseGame() {
        soundPlayer.playClick()
        _gameState.update { state ->
            if (state.status == GameStatus.PLAYING) state.copy(status = GameStatus.PAUSED) else state
        }
    }

    fun resumeGame() {
        soundPlayer.playClick()
        _gameState.update { state ->
            if (state.status == GameStatus.PAUSED) state.copy(status = GameStatus.PLAYING) else state
        }
    }

    // --- Settings Controls ---

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        soundPlayer.enabled = next
        if (next) soundPlayer.playClick()
        viewModelScope.launch { repository.setSoundEnabled(next) }
    }

    fun toggleMusic() {
        val next = !progress.value.musicEnabled
        soundPlayer.musicEnabled = next
        if (next) soundPlayer.startBackgroundMusic() else soundPlayer.stopBackgroundMusic()
        soundPlayer.playClick()
        viewModelScope.launch { repository.setMusicEnabled(next) }
    }

    fun toggleVibration() {
        val next = !progress.value.vibrationEnabled
        soundPlayer.playClick()
        viewModelScope.launch { repository.setVibrationEnabled(next) }
    }

    fun setLanguage(code: String) {
        soundPlayer.playClick()
        viewModelScope.launch { repository.setLanguage(code) }
    }

    // --- Gameplay Actions ---

    fun swapBubbles() {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING || s.flyingBubble != null) return
        soundPlayer.playSwap()
        _gameState.update {
            val nextTut = if (it.tutorialStep == 2) 3 else it.tutorialStep
            it.copy(
                currentBubble = it.nextBubble,
                nextBubble = it.currentBubble,
                activeBooster = ActiveBooster.NONE,
                tutorialStep = nextTut
            )
        }
    }

    fun undoLastMove() {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING || s.flyingBubble != null || s.undoStack.isEmpty()) return
        if (progress.value.undoCount <= 0) {
            openShop(AppScreen.GAMEPLAY)
            return
        }
        val prev = s.undoStack.last()
        soundPlayer.playSwap()
        viewModelScope.launch {
            repository.consumeBooster(BoosterInventoryType.UNDO)
            repository.trackGameplayStats(powerupsUsed = 1)
        }
        _gameState.update {
            it.copy(
                grid = prev.grid,
                score = prev.score,
                shotsRemaining = prev.shotsRemaining,
                targetsCleared = prev.targetsCleared,
                shotsUntilCeilingDrop = prev.shotsUntilCeilingDrop,
                currentBubble = prev.currentBubble,
                nextBubble = prev.nextBubble,
                comboCount = prev.comboCount,
                activeBooster = ActiveBooster.NONE,
                undoStack = it.undoStack.dropLast(1)
            )
        }
    }

    fun buyExtraMovesInGame() {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING && s.status != GameStatus.LOST) return
        val cost = 100
        if (progress.value.coins < cost) {
            openShop(AppScreen.GAMEPLAY)
            return
        }
        viewModelScope.launch {
            if (repository.spendCoins(cost)) {
                soundPlayer.playReward()
                _gameState.update { st ->
                    // If player lost due to danger line, clear bottom row so revive is fair!
                    val cleanedGrid = if (st.status == GameStatus.LOST) {
                        val maxRow = st.grid.keys.maxOfOrNull { it.row } ?: -1
                        if (maxRow >= 8) st.grid.filterKeys { it.row < maxRow } else st.grid
                    } else {
                        st.grid
                    }
                    st.copy(
                        grid = cleanedGrid,
                        shotsRemaining = st.shotsRemaining + 5,
                        status = GameStatus.PLAYING,
                        comboCallout = ComboCallout("+5 SHOTS!")
                    )
                }
            }
        }
    }

    fun toggleBooster(booster: ActiveBooster) {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING || s.flyingBubble != null) return
        val snap = progress.value
        val available = when (booster) {
            ActiveBooster.BOMB -> snap.bombCount
            ActiveBooster.RAINBOW -> snap.rainbowCount
            ActiveBooster.FIREBALL -> snap.fireballCount
            ActiveBooster.LIGHTNING -> snap.lightningCount
            ActiveBooster.NONE -> 1
        }
        if (available <= 0 && s.activeBooster != booster) {
            openShop(AppScreen.GAMEPLAY)
            return
        }

        soundPlayer.playClick()
        _gameState.update {
            val nextBooster = if (it.activeBooster == booster) ActiveBooster.NONE else booster
            val nextTut = if (it.tutorialStep == 3 && nextBooster != ActiveBooster.NONE) 0 else it.tutorialStep
            if (it.tutorialStep == 3 && nextTut == 0) {
                viewModelScope.launch { repository.markTutorialCompleted() }
            }
            it.copy(activeBooster = nextBooster, tutorialStep = nextTut)
        }
    }

    fun updateAim(boardX: Float, boardY: Float) {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING) return
        val dx = boardX - HexGridEngine.CANNON_X
        val dy = boardY - HexGridEngine.CANNON_Y
        val rawDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        val clampedDeg = if (dy >= -0.02f) {
            if (dx < 0f) HexGridEngine.MIN_AIM_ANGLE_DEG else HexGridEngine.MAX_AIM_ANGLE_DEG
        } else {
            rawDeg.coerceIn(HexGridEngine.MIN_AIM_ANGLE_DEG, HexGridEngine.MAX_AIM_ANGLE_DEG)
        }
        val clampedRad = Math.toRadians(clampedDeg.toDouble()).toFloat()
        _gameState.update {
            it.copy(
                aimAngleRad = clampedRad,
                isAiming = true,
                showDragHint = false
            )
        }
    }

    fun cancelAim() {
        _gameState.update { it.copy(isAiming = false) }
    }

    fun fireShot() {
        val s = _gameState.value
        if (s.status != GameStatus.PLAYING || s.flyingBubble != null || s.shotsRemaining <= 0) return

        val snapshot = UndoSnapshot(
            grid = s.grid,
            score = s.score,
            shotsRemaining = s.shotsRemaining,
            targetsCleared = s.targetsCleared,
            shotsUntilCeilingDrop = s.shotsUntilCeilingDrop,
            currentBubble = s.currentBubble,
            nextBubble = s.nextBubble,
            comboCount = s.comboCount
        )

        val boosterUsed = s.activeBooster
        if (boosterUsed != ActiveBooster.NONE) {
            val invType = when (boosterUsed) {
                ActiveBooster.BOMB -> BoosterInventoryType.BOMB
                ActiveBooster.RAINBOW -> BoosterInventoryType.RAINBOW
                ActiveBooster.FIREBALL -> BoosterInventoryType.FIREBALL
                ActiveBooster.LIGHTNING -> BoosterInventoryType.LIGHTNING
                ActiveBooster.NONE -> null
            }
            if (invType != null) {
                viewModelScope.launch {
                    repository.consumeBooster(invType)
                    repository.trackGameplayStats(powerupsUsed = 1)
                }
            }
        }

        soundPlayer.playShoot()
        val radius = HexGridEngine.bubbleRadius(s.level.columns)
        val startX = HexGridEngine.CANNON_X + cos(s.aimAngleRad) * (radius * 1.35f)
        val startY = HexGridEngine.CANNON_Y + sin(s.aimAngleRad) * (radius * 1.35f)
        val vx = cos(s.aimAngleRad) * HexGridEngine.PROJECTILE_SPEED
        val vy = sin(s.aimAngleRad) * HexGridEngine.PROJECTILE_SPEED

        val nextLoaded = s.nextBubble
        val freshReserve = HexGridEngine.pickAvailableColor(s.grid, s.level.palette)

        _gameState.update {
            val nextTut = if (it.tutorialStep == 1) 2 else it.tutorialStep
            it.copy(
                flyingBubble = FlyingBubble(
                    x = startX,
                    y = startY,
                    vx = vx,
                    vy = vy,
                    color = it.currentBubble,
                    booster = boosterUsed,
                    trail = listOf(startX to startY)
                ),
                currentBubble = nextLoaded,
                nextBubble = freshReserve,
                activeBooster = ActiveBooster.NONE,
                shotsRemaining = (it.shotsRemaining - 1).coerceAtLeast(0),
                isAiming = false,
                cannonRecoil = 1f,
                showDragHint = false,
                undoStack = (it.undoStack + snapshot).takeLast(5),
                tutorialStep = nextTut
            )
        }
    }

    fun advanceFrame(dtSec: Float) {
        val state = _gameState.value
        if (state.status != GameStatus.PLAYING) return
        val dt = dtSec.coerceIn(0.001f, 0.04f)

        val nextWobbles = linkedMapOf<HexCoord, BubbleWobble>()
        val stiffness = 240f
        val damping = 14f
        state.wobbles.forEach { (coord, w) ->
            if (state.grid.containsKey(coord)) {
                val ax = -stiffness * w.ox - damping * w.vx
                val ay = -stiffness * w.oy - damping * w.vy
                val nvx = w.vx + ax * dt
                val nvy = w.vy + ay * dt
                val nox = w.ox + nvx * dt
                val noy = w.oy + nvy * dt
                if (abs(nox) > 0.0004f || abs(noy) > 0.0004f || abs(nvx) > 0.004f || abs(nvy) > 0.004f) {
                    nextWobbles[coord] = BubbleWobble(nox, noy, nvx, nvy)
                }
            }
        }

        val spawnedParticles = mutableListOf<PopParticle>()
        val nextPopping = state.poppingBubbles.mapNotNull { pb ->
            if (pb.delay > 0f) {
                pb.copy(delay = (pb.delay - dt).coerceAtLeast(0f))
            } else {
                val newProg = pb.progress + dt * 5.6f
                var spawned = pb.burstSpawned
                if (!spawned && newProg >= 0.45f) {
                    spawned = true
                    spawnedParticles.addAll(
                        spawnPopParticles(
                            pb.x,
                            pb.y,
                            pb.color,
                            isFire = pb.special == SpecialBubbleType.BLAZING_SUN || pb.special == SpecialBubbleType.SKULL_BOMB
                        )
                    )
                }
                if (newProg >= 1f) null else pb.copy(progress = newProg, burstSpawned = spawned)
            }
        }

        val nextCallout = state.comboCallout?.let { c ->
            val rem = c.life - dt * 0.95f
            if (rem <= 0f) null else c.copy(life = rem)
        }

        var updatedState = state.copy(
            animTime = state.animTime + dt,
            wobbles = nextWobbles,
            poppingBubbles = nextPopping,
            comboCallout = nextCallout,
            cannonRecoil = (state.cannonRecoil - dt * 5.5f).coerceAtLeast(0f),
            screenShake = (state.screenShake - dt * 4.5f).coerceAtLeast(0f),
            ceilingWarningFlash = (state.ceilingWarningFlash - dt * 2.2f).coerceAtLeast(0f),
            particles = (state.particles + spawnedParticles).mapNotNull { p ->
                val newLife = p.life - dt * 1.85f
                if (newLife <= 0f) null else p.copy(
                    x = p.x + p.vx * dt,
                    y = p.y + p.vy * dt,
                    vy = p.vy + 1.55f * dt,
                    life = newLife
                )
            },
            fallingBubbles = state.fallingBubbles.mapNotNull { f ->
                val newY = f.y + f.vy * dt
                if (newY > HexGridEngine.BOARD_HEIGHT + 0.15f) null else f.copy(
                    x = f.x + f.vx * dt,
                    y = newY,
                    vy = f.vy + 3.4f * dt,
                    alpha = (1f - ((newY - 1.15f) / 0.45f).coerceIn(0f, 1f))
                )
            },
            shockwaves = state.shockwaves.mapNotNull { ring ->
                val newLife = ring.life - dt * 2.5f
                if (newLife <= 0f) null else ring.copy(
                    radius = ring.maxRadius * (1f - newLife),
                    life = newLife
                )
            },
            lightningBolts = state.lightningBolts.mapNotNull { bolt ->
                val newLife = bolt.life - dt * 2.8f
                if (newLife <= 0f) null else bolt.copy(life = newLife)
            },
            floatingScores = state.floatingScores.mapNotNull { fs ->
                val newLife = fs.life - dt * 1.25f
                if (newLife <= 0f) null else fs.copy(
                    y = fs.y - 0.14f * dt,
                    life = newLife
                )
            }
        )

        val flying = updatedState.flyingBubble
        if (flying != null) {
            updatedState = stepProjectile(updatedState, flying, dt)
        }

        _gameState.value = updatedState
    }

    private fun applyRadialWobble(
        existing: Map<HexCoord, BubbleWobble>,
        grid: Map<HexCoord, BubbleCell>,
        impactX: Float,
        impactY: Float,
        columns: Int,
        strength: Float
    ): Map<HexCoord, BubbleWobble> {
        val result = existing.toMutableMap()
        val radius = HexGridEngine.bubbleRadius(columns)
        val range = radius * 4.4f
        for (cell in grid.values) {
            val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
            val dx = cx - impactX
            val dy = cy - impactY
            val d = hypot(dx, dy)
            if (d in 0.001f..range) {
                val falloff = (1f - d / range) * strength
                val impulseX = (dx / d) * falloff
                val impulseY = (dy / d) * falloff
                val cur = result[cell.coord]
                result[cell.coord] = if (cur != null) {
                    cur.copy(vx = cur.vx + impulseX, vy = cur.vy + impulseY)
                } else {
                    BubbleWobble(0f, 0f, impulseX, impulseY)
                }
            }
        }
        return result
    }

    private fun stepProjectile(
        state: GameUiState,
        initialFlying: FlyingBubble,
        dt: Float
    ): GameUiState {
        val columns = state.level.columns
        val radius = HexGridEngine.bubbleRadius(columns)
        val minX = radius
        val maxX = HexGridEngine.BOARD_WIDTH - radius
        val ceilingY = HexGridEngine.TOP_MARGIN + radius

        val subSteps = 4
        val subDt = dt / subSteps
        var x = initialFlying.x
        var y = initialFlying.y
        var vx = initialFlying.vx
        var vy = initialFlying.vy
        val trail = initialFlying.trail.toMutableList()

        val workingGrid = state.grid.toMutableMap()
        val extraParticles = mutableListOf<PopParticle>()
        val extraShockwaves = mutableListOf<ShockwaveRing>()
        val extraScores = mutableListOf<FloatingScore>()
        var extraScore = 0
        var extraPoppedCount = 0
        var extraPetsRescued = 0
        var bouncedThisFrame = false

        for (step in 0 until subSteps) {
            x += vx * subDt
            y += vy * subDt

            if (x < minX) {
                x = minX + (minX - x)
                vx = abs(vx)
                bouncedThisFrame = true
            } else if (x > maxX) {
                x = maxX - (x - maxX)
                vx = -abs(vx)
                bouncedThisFrame = true
            }

            if (initialFlying.booster == ActiveBooster.FIREBALL) {
                val hits = workingGrid.values.filter { cell ->
                    val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
                    hypot(x - cx, y - cy) <= radius * 2.15f
                }
                if (hits.isNotEmpty()) {
                    soundPlayer.playExplosion()
                    hits.forEach { cell ->
                        workingGrid.remove(cell.coord)
                        val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
                        extraParticles.addAll(spawnPopParticles(cx, cy, cell.color, isFire = true))
                        extraScore += 150
                        extraPoppedCount++
                        if (cell.special == SpecialBubbleType.RESCUE_PET) extraPetsRescued++
                    }
                    extraShockwaves.add(ShockwaveRing(x, y, radius * 0.5f, radius * 2.8f, isSun = true))
                }
                if (y <= ceilingY - radius) {
                    val dropped = HexGridEngine.findDetachedCells(workingGrid, columns)
                    dropped.forEach { workingGrid.remove(it.coord) }
                    val falling = dropped.map { cell ->
                        val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
                        FallingBubble(cx, cy, Random.nextFloat() * 0.28f - 0.14f, -0.25f, cell.color, cell.special)
                    }
                    extraScore += dropped.size * 160
                    extraPetsRescued += dropped.count { it.special == SpecialBubbleType.RESCUE_PET }
                    if (extraScore > 0) {
                        extraScores.add(FloatingScore(x.coerceIn(0.18f, 0.82f), 0.25f, "+$extraScore", isCombo = true))
                    }
                    viewModelScope.launch {
                        repository.trackGameplayStats(
                            popped = extraPoppedCount + dropped.size,
                            combos = 1,
                            petsRescued = extraPetsRescued
                        )
                    }
                    return finalizeAfterShot(
                        state = state.copy(
                            grid = workingGrid,
                            flyingBubble = null,
                            score = state.score + extraScore,
                            particles = state.particles + extraParticles,
                            fallingBubbles = state.fallingBubbles + falling,
                            shockwaves = state.shockwaves + extraShockwaves,
                            floatingScores = state.floatingScores + extraScores,
                            comboCallout = ComboCallout("BLAZE!"),
                            screenShake = 0.7f,
                            hapticEventCounter = state.hapticEventCounter + 1
                        ),
                        breachedDangerLine = false,
                        madeMatch = extraScore > 0
                    )
                }
                continue
            }

            val collided = HexGridEngine.findCollidingCell(x, y, workingGrid, columns, radius * 1.84f)
            if (y <= ceilingY || collided != null) {
                val snapCoord = HexGridEngine.findBestSnapCoord(x, y.coerceAtLeast(ceilingY), workingGrid, columns)
                val (snapX, snapY) = HexGridEngine.cellCenter(snapCoord, columns)
                val resolution = HexGridEngine.resolveSnapAndMatches(
                    placedCoord = snapCoord,
                    placedColor = initialFlying.color,
                    booster = initialFlying.booster,
                    existingGrid = workingGrid,
                    columns = columns,
                    comboMultiplier = state.comboCount
                )

                val newPopping = resolution.poppedCells
                    .map { cell ->
                        val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
                        val dist = hypot(cx - snapX, cy - snapY)
                        Triple(cell, cx to cy, dist)
                    }
                    .sortedBy { it.third }
                    .mapIndexed { idx, (cell, pos, _) ->
                        PoppingBubble(
                            x = pos.first,
                            y = pos.second,
                            color = cell.color,
                            special = cell.special,
                            delay = (idx * 0.026f).coerceAtMost(0.24f)
                        )
                    }

                val newFalling = resolution.droppedCells.map { cell ->
                    val (cx, cy) = HexGridEngine.cellCenter(cell.coord, columns)
                    FallingBubble(
                        x = cx,
                        y = cy,
                        vx = Random.nextFloat() * 0.34f - 0.17f,
                        vy = -0.32f - Random.nextFloat() * 0.22f,
                        color = cell.color,
                        special = cell.special
                    )
                }
                val newShockwaves = resolution.explosions.map { (coord, isSun) ->
                    val (cx, cy) = HexGridEngine.cellCenter(coord, columns)
                    ShockwaveRing(cx, cy, radius * 0.4f, if (isSun) 0.58f else radius * 3.5f, isSun = isSun)
                }
                val newLightning = resolution.lightningRows.map { row ->
                    val (_, rowY) = HexGridEngine.cellCenter(HexCoord(row, 0), columns)
                    LightningBoltEffect(rowY = rowY, life = 1f)
                }

                val wobbleStrength = if (resolution.explosions.isNotEmpty() || newLightning.isNotEmpty()) 0.34f else 0.18f
                val updatedWobbles = applyRadialWobble(
                    existing = state.wobbles,
                    grid = resolution.updatedGrid,
                    impactX = snapX,
                    impactY = snapY,
                    columns = columns,
                    strength = wobbleStrength
                )

                val madeMatch = resolution.poppedCells.isNotEmpty()
                val nextCombo = if (madeMatch) state.comboCount + 1 else 0
                when {
                    newLightning.isNotEmpty() -> soundPlayer.playLightning()
                    resolution.explosions.isNotEmpty() -> soundPlayer.playExplosion()
                    madeMatch -> soundPlayer.playPop(nextCombo)
                    else -> soundPlayer.playSnap()
                }

                val totalCleared = resolution.poppedCells.size + resolution.droppedCells.size
                if (totalCleared > 0 || resolution.petsRescuedNow > 0) {
                    viewModelScope.launch {
                        repository.trackGameplayStats(
                            popped = totalCleared,
                            combos = if (nextCombo >= 2) 1 else 0,
                            petsRescued = resolution.petsRescuedNow
                        )
                    }
                }

                val callout = when {
                    newLightning.isNotEmpty() -> ComboCallout("ZAP STORM!")
                    resolution.petsRescuedNow > 0 -> ComboCallout("PET SAVED!")
                    resolution.explosions.size >= 2 || totalCleared >= 10 -> ComboCallout("MEGA BLAST!")
                    resolution.explosions.isNotEmpty() -> ComboCallout("BOOM!")
                    nextCombo >= 3 || totalCleared >= 7 -> ComboCallout("AWESOME!")
                    nextCombo == 2 || totalCleared >= 5 -> ComboCallout("GREAT!")
                    else -> state.comboCallout
                }

                val newFloating = mutableListOf<FloatingScore>()
                if (resolution.scoreGained > 0) {
                    val label = if (nextCombo >= 2) {
                        "+${resolution.scoreGained}  x$nextCombo!"
                    } else {
                        "+${resolution.scoreGained}"
                    }
                    newFloating.add(
                        FloatingScore(
                            x = snapX.coerceIn(0.2f, 0.8f),
                            y = snapY.coerceIn(0.14f, 1.0f),
                            text = label,
                            isCombo = nextCombo >= 2 || resolution.explosions.isNotEmpty() || newLightning.isNotEmpty()
                        )
                    )
                }

                return finalizeAfterShot(
                    state = state.copy(
                        grid = resolution.updatedGrid,
                        wobbles = updatedWobbles,
                        poppingBubbles = state.poppingBubbles + newPopping,
                        flyingBubble = null,
                        score = state.score + resolution.scoreGained,
                        comboCount = nextCombo,
                        fallingBubbles = state.fallingBubbles + newFalling,
                        shockwaves = state.shockwaves + newShockwaves,
                        lightningBolts = state.lightningBolts + newLightning,
                        floatingScores = state.floatingScores + newFloating,
                        comboCallout = callout,
                        screenShake = if (resolution.explosions.isNotEmpty() || newLightning.isNotEmpty()) 0.85f
                        else if (madeMatch) 0.22f else state.screenShake,
                        hapticEventCounter = if (madeMatch) state.hapticEventCounter + 1 else state.hapticEventCounter
                    ),
                    breachedDangerLine = resolution.breachedDangerLine,
                    madeMatch = madeMatch
                )
            }
        }

        if (bouncedThisFrame) {
            soundPlayer.playBounce()
        }

        trail.add(x to y)
        if (trail.size > 12) trail.removeAt(0)

        return state.copy(
            grid = workingGrid,
            score = state.score + extraScore,
            particles = state.particles + extraParticles,
            shockwaves = state.shockwaves + extraShockwaves,
            floatingScores = state.floatingScores + extraScores,
            flyingBubble = initialFlying.copy(x = x, y = y, vx = vx, vy = vy, trail = trail)
        )
    }

    private fun finalizeAfterShot(
        state: GameUiState,
        breachedDangerLine: Boolean,
        madeMatch: Boolean
    ): GameUiState {
        // Apply Ceiling Drop countdown if enabled on this level!
        var activeGrid = state.grid
        var breached = breachedDangerLine
        var nextDropCounter = state.shotsUntilCeilingDrop
        var warningFlash = state.ceilingWarningFlash
        var shake = state.screenShake

        if (state.level.ceilingDropInterval > 0 && activeGrid.isNotEmpty()) {
            nextDropCounter = (nextDropCounter - 1).coerceAtLeast(0)
            if (nextDropCounter == 0) {
                val (droppedGrid, dropBreached) = HexGridEngine.dropCeilingRow(
                    existingGrid = activeGrid,
                    columns = state.level.columns,
                    palette = state.level.palette
                )
                activeGrid = droppedGrid
                breached = breached || dropBreached
                nextDropCounter = state.level.ceilingDropInterval
                warningFlash = 1f
                shake = maxOf(shake, 0.45f)
                soundPlayer.playSnap()
            }
        }

        val refreshedCurrent = ensureColorRelevant(state.currentBubble, activeGrid, state.level.palette)
        val refreshedNext = ensureColorRelevant(state.nextBubble, activeGrid, state.level.palette)

        val remainingBombs = activeGrid.values.count { it.special == SpecialBubbleType.SKULL_BOMB }
        val remainingPets = activeGrid.values.count { it.special == SpecialBubbleType.RESCUE_PET }

        val clearedTargets = when (state.level.objectiveType) {
            LevelObjectiveType.CLEAR_TARGETS -> (state.level.totalTargets - remainingBombs).coerceIn(0, state.level.totalTargets)
            LevelObjectiveType.RESCUE_PETS -> (state.level.totalTargets - remainingPets).coerceIn(0, state.level.totalTargets)
            LevelObjectiveType.SCORE_TARGET -> state.score.coerceAtMost(state.level.totalTargets)
            LevelObjectiveType.CLEAR_ALL -> (state.level.totalTargets - activeGrid.size).coerceIn(0, state.level.totalTargets)
        }

        val won = when (state.level.objectiveType) {
            LevelObjectiveType.CLEAR_TARGETS -> remainingBombs == 0 || activeGrid.isEmpty()
            LevelObjectiveType.RESCUE_PETS -> remainingPets == 0 || activeGrid.isEmpty()
            LevelObjectiveType.SCORE_TARGET -> state.score >= state.level.totalTargets || activeGrid.isEmpty()
            LevelObjectiveType.CLEAR_ALL -> activeGrid.isEmpty()
        }

        if (won) {
            val shotBonus = state.shotsRemaining * 120
            val finalScore = state.score + shotBonus
            val (_, s2, s3) = state.level.starThresholds
            val stars = when {
                finalScore >= s3 -> 3
                finalScore >= s2 -> 2
                else -> 1
            }
            soundPlayer.playWin()
            val prevRecord = progress.value.levelRecords[state.level.levelNumber]
            val firstClear = !state.isDailyChallenge && (prevRecord == null || !prevRecord.completed)
            val estCoins = if (state.isDailyChallenge) 220 else (if (firstClear) 60 else 25) + stars * 20
            val estGems = if (state.isDailyChallenge) 8 else if (firstClear && state.level.levelNumber % 5 == 0) 5 else if (stars == 3 && firstClear) 2 else 0

            viewModelScope.launch {
                repository.recordLevelVictory(
                    levelNumber = state.level.levelNumber,
                    score = finalScore,
                    starsEarned = stars,
                    isDailyChallenge = state.isDailyChallenge
                )
            }
            return state.copy(
                grid = activeGrid,
                score = finalScore,
                targetsCleared = state.level.totalTargets,
                currentBubble = refreshedCurrent,
                nextBubble = refreshedNext,
                status = GameStatus.WON,
                earnedStars = stars,
                rewardCoinsEarned = estCoins,
                rewardGemsEarned = estGems
            )
        }

        val lost = breached || state.shotsRemaining <= 0
        if (lost) {
            soundPlayer.playLose()
            if (!state.isDailyChallenge) {
                viewModelScope.launch {
                    repository.recordLevelFailure(state.level.levelNumber)
                }
            }
            return state.copy(
                grid = activeGrid,
                shotsUntilCeilingDrop = nextDropCounter,
                ceilingWarningFlash = warningFlash,
                screenShake = shake,
                targetsCleared = clearedTargets,
                currentBubble = refreshedCurrent,
                nextBubble = refreshedNext,
                status = GameStatus.LOST,
                earnedStars = 0
            )
        }

        return state.copy(
            grid = activeGrid,
            shotsUntilCeilingDrop = nextDropCounter,
            ceilingWarningFlash = warningFlash,
            screenShake = shake,
            targetsCleared = clearedTargets,
            currentBubble = refreshedCurrent,
            nextBubble = refreshedNext,
            comboCount = if (madeMatch) state.comboCount else 0
        )
    }

    // --- Economy, Shop & Retention Actions ---

    fun claimDailyLoginReward() {
        viewModelScope.launch {
            val res = repository.claimDailyLoginStreak()
            if (res != null) {
                soundPlayer.playReward()
                val (coins, gems) = res
                val msg = if (gems > 0) "+$coins Coins & +$gems Gems!" else "+$coins Coins!"
                showCelebration(msg)
            }
        }
    }

    fun claimMissionReward(mission: MissionProgress) {
        if (!mission.completed || mission.claimed) return
        viewModelScope.launch {
            if (repository.claimMission(mission.id, mission.rewardCoins, mission.rewardGems)) {
                soundPlayer.playReward()
                showCelebration("+${mission.rewardCoins} Coins & +${mission.rewardGems} Gems!")
            }
        }
    }

    fun recordWheelSpin(
        useFreeSpin: Boolean,
        coinsWon: Int,
        gemsWon: Int,
        boosterWon: BoosterInventoryType?,
        unlimitedMinutes: Int,
        prizeLabel: String
    ) {
        viewModelScope.launch {
            val ok = repository.recordSpinResult(
                usedFreeSpin = useFreeSpin,
                gemCost = 5,
                coinsWon = coinsWon,
                gemsWon = gemsWon,
                boosterWon = boosterWon,
                unlimitedMinutes = unlimitedMinutes
            )
            if (ok) {
                soundPlayer.playReward()
                showCelebration("Won: $prizeLabel!")
            }
        }
    }

    fun playWheelTick() {
        soundPlayer.playWheelTick()
    }

    fun claimFreeRewardedCoins() {
        viewModelScope.launch {
            if (repository.claimFreeRewardCoins(50)) {
                soundPlayer.playCoin()
                showCelebration("+50 Free Coins!")
            }
        }
    }

    fun buyBooster(type: BoosterInventoryType, quantity: Int, coinCost: Int, label: String): Boolean {
        if (progress.value.coins < coinCost) return false
        viewModelScope.launch {
            if (repository.buyBoosterWithCoins(type, quantity, coinCost)) {
                soundPlayer.playCoin()
                showCelebration("+$quantity $label!")
            }
        }
        return true
    }

    fun refillLivesWithCoins(coinCost: Int = 150): Boolean {
        if (progress.value.coins < coinCost) return false
        viewModelScope.launch {
            if (repository.refillLivesWithCoins(coinCost)) {
                soundPlayer.playReward()
                showCelebration("Lives Full (5/5)!")
                if (_activeModal.value == ActiveModal.OUT_OF_LIVES) {
                    _activeModal.value = ActiveModal.NONE
                }
            }
        }
        return true
    }

    fun buyUnlimitedLivesWithGems(minutes: Int, gemCost: Int): Boolean {
        if (progress.value.gems < gemCost) return false
        viewModelScope.launch {
            if (repository.buyUnlimitedLivesWithGems(minutes, gemCost)) {
                soundPlayer.playReward()
                showCelebration("Unlimited Lives (${minutes}m)!")
                if (_activeModal.value == ActiveModal.OUT_OF_LIVES) {
                    _activeModal.value = ActiveModal.NONE
                }
            }
        }
        return true
    }

    fun purchaseStarterPack() {
        if (progress.value.starterPackClaimed) return
        viewModelScope.launch {
            repository.grantShopBundle(
                coinsAdded = 1000,
                gemsAdded = 25,
                bombsAdded = 3,
                rainbowsAdded = 3,
                fireballsAdded = 2,
                lightningsAdded = 2,
                unlimitedMinutes = 60,
                markStarterClaimed = true
            )
            soundPlayer.playWin()
            showCelebration("Welcome Gift Claimed!")
        }
    }

    fun purchaseFlashOffer(gemCost: Int = 15): Boolean {
        if (progress.value.gems < gemCost) return false
        viewModelScope.launch {
            if (repository.spendGemsAndGrantBundle(
                    gemCost = gemCost,
                    coinsAdded = 1200,
                    bombsAdded = 3,
                    rainbowsAdded = 3,
                    lightningsAdded = 3
                )
            ) {
                soundPlayer.playWin()
                showCelebration("Flash Bundle Unlocked!")
            }
        }
        return true
    }

    fun exchangeGemsForCoins(gemCost: Int, coins: Int, title: String): Boolean {
        if (progress.value.gems < gemCost) return false
        viewModelScope.launch {
            if (repository.spendGemsAndGrantBundle(gemCost = gemCost, coinsAdded = coins)) {
                soundPlayer.playCoin()
                showCelebration("+$coins Coins ($title)!")
            }
        }
        return true
    }

    fun purchaseRemoveAds(gemCost: Int = 20): Boolean {
        if (progress.value.adsRemoved) return true
        if (progress.value.gems < gemCost) return false
        viewModelScope.launch {
            if (repository.spendGemsAndGrantBundle(
                    gemCost = gemCost,
                    coinsAdded = 300,
                    markAdsRemoved = true
                )
            ) {
                soundPlayer.playReward()
                showCelebration("VIP Focus Pass Active + 300 Coins!")
            }
        }
        return true
    }

    fun unlockOrEquipCosmetic(category: String, itemId: String, coinCost: Int, label: String): Boolean {
        val snap = progress.value
        val alreadyOwned = itemId in snap.unlockedCosmetics
        if (!alreadyOwned && snap.coins < coinCost) return false
        viewModelScope.launch {
            if (repository.unlockOrEquipCosmetic(category, itemId, coinCost)) {
                soundPlayer.playCoin()
                showCelebration(if (alreadyOwned) "Equipped $label" else "Unlocked $label!")
            }
        }
        return true
    }

    private fun ensureColorRelevant(
        color: BubbleColor,
        grid: Map<HexCoord, BubbleCell>,
        palette: List<BubbleColor>
    ): BubbleColor {
        val boardColors = grid.values
            .filter { it.special == SpecialBubbleType.NONE }
            .map { it.color }
            .toSet()
        return if (boardColors.isEmpty() || color in boardColors) {
            color
        } else {
            boardColors.randomOrNull() ?: palette.first()
        }
    }

    private fun spawnPopParticles(
        x: Float,
        y: Float,
        color: BubbleColor,
        isFire: Boolean
    ): List<PopParticle> {
        val count = if (isFire) 14 else 9
        return List(count) { i ->
            val angle = (2.0 * PI * i / count) + Random.nextDouble(-0.35, 0.35)
            val speed = 0.28f + Random.nextFloat() * 0.60f
            PopParticle(
                x = x,
                y = y,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.22).toFloat(),
                radius = 0.009f + Random.nextFloat() * 0.012f,
                color = color,
                isFire = isFire,
                isStar = i % 3 == 0,
                life = 0.85f + Random.nextFloat() * 0.25f
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundPlayer.release()
    }

    class Factory(
        private val repository: GameProgressRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return GameViewModel(repository, SoundEffectsPlayer()) as T
        }
    }
}
