package com.bubbleshooter.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.R
import com.bubbleshooter.data.PlayerProgressSnapshot
import com.bubbleshooter.game.ActiveBooster
import com.bubbleshooter.game.BubbleColor
import com.bubbleshooter.game.BubbleSkin
import com.bubbleshooter.game.CannonStyle
import com.bubbleshooter.game.GameStatus
import com.bubbleshooter.game.GameUiState
import com.bubbleshooter.game.HexGridEngine
import com.bubbleshooter.game.LevelCatalog
import com.bubbleshooter.game.LevelObjectiveType
import com.bubbleshooter.game.WorldTheme
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.components.CoralRoundActionButton
import com.bubbleshooter.ui.components.GameResultCrestModal
import com.bubbleshooter.ui.components.PauseCrestModal
import com.bubbleshooter.ui.components.WorldBackdrop
import com.bubbleshooter.ui.components.colorTriplet
import com.bubbleshooter.ui.components.drawCosmicCannon
import com.bubbleshooter.ui.components.drawCyberCrystalCannon
import com.bubbleshooter.ui.components.drawGameBubble
import com.bubbleshooter.ui.components.drawGlossyStar
import com.bubbleshooter.ui.components.drawLightningRowArc
import com.bubbleshooter.ui.components.drawMeadowWingedCannon
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldDeep
import com.bubbleshooter.ui.theme.GoldMid
import com.bubbleshooter.ui.theme.MeadowGrassBottom
import com.bubbleshooter.ui.theme.WoodPlankBase
import com.bubbleshooter.ui.theme.WoodPlankDark
import com.bubbleshooter.ui.theme.WoodPlankLight
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameplayScreen(
    state: GameUiState,
    progress: PlayerProgressSnapshot,
    onFrameTick: (Float) -> Unit,
    onUpdateAim: (Float, Float) -> Unit,
    onCancelAim: () -> Unit,
    onFireShot: () -> Unit,
    onSwapBubbles: () -> Unit,
    onUndoMove: () -> Unit,
    onToggleBooster: (ActiveBooster) -> Unit,
    onBuyExtraMoves: () -> Unit,
    onDismissTutorial: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onReturnHome: () -> Unit,
    onReturnLevels: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val haptic = LocalHapticFeedback.current

    // Resolve equipped cosmetics cleanly (AUTO follows each level's world theme!)
    val effectiveTheme = remember(progress.selectedThemeId, state.level.theme) {
        WorldTheme.entries.firstOrNull { it.name == progress.selectedThemeId } ?: state.level.theme
    }
    val effectiveSkin: BubbleSkin? = remember(progress.selectedBubbleSkinId) {
        BubbleSkin.entries.firstOrNull { it.name == progress.selectedBubbleSkinId }
    }
    val effectiveCannon = remember(progress.selectedCannonId, effectiveTheme) {
        CannonStyle.entries.firstOrNull { it.name == progress.selectedCannonId }
            ?: if (effectiveTheme == WorldTheme.SUNNY_MEADOW) CannonStyle.WINGED_WOOD else CannonStyle.COSMIC_GOLD
    }
    val isMeadow = effectiveTheme == WorldTheme.SUNNY_MEADOW

    BackHandler {
        when (state.status) {
            GameStatus.PLAYING -> onPause()
            GameStatus.PAUSED -> onResume()
            GameStatus.WON, GameStatus.LOST -> onReturnLevels()
        }
    }

    // 60 FPS frame-paced physics, spring wobble, and particle loop
    LaunchedEffect(state.status) {
        if (state.status == GameStatus.PLAYING) {
            var lastNanos = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                val dt = ((now - lastNanos) / 1_000_000_000.0).toFloat()
                lastNanos = now
                onFrameTick(dt)
            }
        }
    }

    LaunchedEffect(state.hapticEventCounter) {
        if (state.hapticEventCounter > 0 && progress.vibrationEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val shakeX = if (state.screenShake > 0.05f) {
        ((Random.nextFloat() * 2f - 1f) * 9f * state.screenShake).roundToInt()
    } else 0
    val shakeY = if (state.screenShake > 0.05f) {
        ((Random.nextFloat() * 2f - 1f) * 9f * state.screenShake).roundToInt()
    } else 0

    Box(
        modifier = modifier
            .fillMaxSize()
            .offset { IntOffset(shakeX, shakeY) }
    ) {
        // 1. Dynamic 4-World Backdrop
        WorldBackdrop(theme = effectiveTheme, modifier = Modifier.fillMaxSize())

        // Red flash border when ceiling drops!
        if (state.ceilingWarningFlash > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFF3D57).copy(alpha = state.ceilingWarningFlash * 0.25f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Top HUD (Sunny Meadow Wooden Plank vs Cosmic/Glacier/Volcano Glass Bar)
            if (isMeadow) {
                SunnyMeadowTopHud(
                    starsEarned = state.liveStars,
                    score = state.score,
                    shotsRemaining = state.shotsRemaining,
                    targetsCleared = state.targetsCleared,
                    targetsTotal = state.targetsTotal,
                    objectiveType = state.level.objectiveType
                )
            } else {
                ArcadeGlassTopHud(
                    progressFraction = state.starProgressFraction,
                    shotsRemaining = state.shotsRemaining,
                    targetsCleared = state.targetsCleared,
                    targetsTotal = state.targetsTotal,
                    objectiveType = state.level.objectiveType,
                    score = state.score
                )
            }

            // Secondary Status Strip: Ceiling Drop Countdown & Anti-Frustration Easy Boost Badge
            if (state.level.ceilingDropInterval > 0 || state.antiFrustrationBoosted || state.isDailyChallenge) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (state.level.ceilingDropInterval > 0) {
                        val urgent = state.shotsUntilCeilingDrop <= 2
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (urgent) Color(0xCCFF2E54) else Color(0x990A1657))
                                .border(1.2.dp, if (urgent) Color.White else Color(0x8884B8FF), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${strings.ceilingDropIn} ${state.shotsUntilCeilingDrop}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                    if (state.antiFrustrationBoosted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xCC1EB980))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = strings.easyBoostActive,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 3. Responsive 60 FPS Playfield Canvas
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                val density = LocalDensity.current
                val maxW = with(density) { maxWidth.toPx() }
                val maxH = with(density) { maxHeight.toPx() }

                val boardScale = minOf(
                    maxW / HexGridEngine.BOARD_WIDTH,
                    maxH / HexGridEngine.BOARD_HEIGHT
                )
                val boardPixelW = boardScale * HexGridEngine.BOARD_WIDTH
                val boardOffsetX = (maxW - boardPixelW) * 0.5f

                val trajectory = remember(
                    state.aimAngleRad,
                    state.grid,
                    state.activeBooster,
                    state.level.columns
                ) {
                    HexGridEngine.computeTrajectory(
                        aimAngleRad = state.aimAngleRad,
                        grid = state.grid,
                        columns = state.level.columns,
                        extendedGuide = state.activeBooster != ActiveBooster.NONE
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(state.status, boardScale, boardOffsetX, progress.vibrationEnabled) {
                            detectDragGestures(
                                onDragStart = { pos ->
                                    val bx = (pos.x - boardOffsetX) / boardScale
                                    val by = pos.y / boardScale
                                    onUpdateAim(bx, by)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val bx = (change.position.x - boardOffsetX) / boardScale
                                    val by = change.position.y / boardScale
                                    onUpdateAim(bx, by)
                                },
                                onDragEnd = {
                                    if (progress.vibrationEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onFireShot()
                                },
                                onDragCancel = { onCancelAim() }
                            )
                        }
                        .pointerInput(state.status, boardScale, boardOffsetX, progress.vibrationEnabled) {
                            detectTapGestures { pos ->
                                val bx = (pos.x - boardOffsetX) / boardScale
                                val by = pos.y / boardScale
                                val distToCannon = hypot(bx - HexGridEngine.CANNON_X, by - HexGridEngine.CANNON_Y)
                                if (distToCannon <= 0.14f) {
                                    if (progress.vibrationEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSwapBubbles()
                                } else if (by < HexGridEngine.CANNON_Y - 0.04f) {
                                    onUpdateAim(bx, by)
                                    if (progress.vibrationEnabled) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onFireShot()
                                }
                            }
                        }
                        .testTag("game_playfield")
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        fun toScreen(bx: Float, by: Float): Offset =
                            Offset(boardOffsetX + bx * boardScale, by * boardScale)

                        val bubbleR = HexGridEngine.bubbleRadius(state.level.columns) * boardScale

                        // Game-over danger line
                        val dangerY = HexGridEngine.DANGER_LINE_Y * boardScale
                        drawLine(
                            color = if (isMeadow) Color(0x66C62828) else Color(0x55FF6E9C),
                            start = Offset(boardOffsetX + 12f, dangerY),
                            end = Offset(boardOffsetX + boardPixelW - 12f, dangerY),
                            strokeWidth = 2.6f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 14f))
                        )

                        // Smooth dotted trajectory line + wall bounce preview + landing ring
                        if (state.flyingBubble == null && state.status == GameStatus.PLAYING) {
                            val snapPreviewPos = trajectory.snapPreviewCoord?.let { coord ->
                                val (sx, sy) = HexGridEngine.cellCenter(coord, state.level.columns)
                                toScreen(sx, sy)
                            }
                            drawAimSight(
                                cannonOrigin = toScreen(HexGridEngine.CANNON_X, HexGridEngine.CANNON_Y),
                                aimAngleRad = state.aimAngleRad,
                                dots = trajectory.dots.map { toScreen(it.first, it.second) },
                                snapPreviewCenter = snapPreviewPos,
                                bubbleColor = state.currentBubble,
                                theme = effectiveTheme,
                                extendedGuide = state.activeBooster != ActiveBooster.NONE,
                                isActivelyAiming = state.isAiming,
                                bubbleR = bubbleR,
                                animTime = state.animTime
                            )
                        }

                        // Grid Bubbles with damped spring wobble & custom skins!
                        for (cell in state.grid.values) {
                            val (cx, cy) = HexGridEngine.cellCenter(cell.coord, state.level.columns)
                            val wobble = state.wobbles[cell.coord]
                            val wx = cx + (wobble?.ox ?: 0f)
                            val wy = cy + (wobble?.oy ?: 0f)
                            drawGameBubble(
                                center = toScreen(wx, wy),
                                radius = bubbleR * 0.99f,
                                color = cell.color,
                                theme = effectiveTheme,
                                special = cell.special,
                                hp = cell.hp,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                        }

                        // Staggered swell-and-flash chain-popping bubbles
                        for (pb in state.poppingBubbles) {
                            val screenPos = toScreen(pb.x, pb.y)
                            if (pb.delay > 0f) {
                                drawGameBubble(
                                    center = screenPos,
                                    radius = bubbleR * 0.99f,
                                    color = pb.color,
                                    theme = effectiveTheme,
                                    special = pb.special,
                                    animTime = state.animTime,
                                    skinOverride = effectiveSkin
                                )
                            } else {
                                val p = pb.progress.coerceIn(0f, 1f)
                                val scale = 1f + p * 0.36f
                                val alpha = (1f - p).coerceIn(0f, 1f)
                                drawGameBubble(
                                    center = screenPos,
                                    radius = bubbleR * scale,
                                    color = pb.color,
                                    theme = effectiveTheme,
                                    special = pb.special,
                                    alpha = alpha,
                                    animTime = state.animTime,
                                    skinOverride = effectiveSkin
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha * 0.9f),
                                    radius = bubbleR * (0.9f + p * 0.75f),
                                    center = screenPos,
                                    style = Stroke(width = (6f * alpha).coerceAtLeast(1.5f))
                                )
                            }
                        }

                        // Falling detached bubbles
                        for (fb in state.fallingBubbles) {
                            drawGameBubble(
                                center = toScreen(fb.x, fb.y),
                                radius = bubbleR * 0.96f,
                                color = fb.color,
                                theme = effectiveTheme,
                                special = fb.special,
                                alpha = fb.alpha,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                        }

                        // Flying projectile + comet trail
                        state.flyingBubble?.let { fly ->
                            fly.trail.forEachIndexed { idx, pt ->
                                val frac = (idx + 1).toFloat() / (fly.trail.size + 1)
                                val trailColor = when (fly.booster) {
                                    ActiveBooster.FIREBALL -> GoldBright
                                    ActiveBooster.BOMB -> Color(0xFFFF5252)
                                    ActiveBooster.LIGHTNING -> Color(0xFF38E8FF)
                                    ActiveBooster.RAINBOW -> Color(0xFFFF66E5)
                                    ActiveBooster.NONE -> fly.color.colorTriplet().first
                                }
                                drawCircle(
                                    color = trailColor.copy(alpha = frac * 0.55f),
                                    radius = bubbleR * (0.24f + 0.50f * frac),
                                    center = toScreen(pt.first, pt.second)
                                )
                            }
                            drawGameBubble(
                                center = toScreen(fly.x, fly.y),
                                radius = bubbleR * 0.98f,
                                color = fly.color,
                                theme = effectiveTheme,
                                boosterOverride = fly.booster,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                        }

                        // Explosion / Sun shockwave rings
                        for (ring in state.shockwaves) {
                            val ringColor = if (ring.isSun) GoldBright else Color(0xFF7CF4FF)
                            drawCircle(ringColor.copy(alpha = ring.life * 0.30f), ring.radius * boardScale, toScreen(ring.x, ring.y))
                            drawCircle(ringColor.copy(alpha = ring.life * 0.92f), ring.radius * boardScale, toScreen(ring.x, ring.y), style = Stroke(width = (9f * ring.life).coerceAtLeast(2f)))
                        }

                        // Crackling horizontal Lightning Row Arcs!
                        for (bolt in state.lightningBolts) {
                            drawLightningRowArc(
                                leftX = boardOffsetX + 8f,
                                rightX = boardOffsetX + boardPixelW - 8f,
                                rowY = bolt.rowY * boardScale,
                                life = bolt.life,
                                animTime = state.animTime
                            )
                        }

                        // Sparkling particles & droplets
                        for (p in state.particles) {
                            val pt = toScreen(p.x, p.y)
                            val a = p.life.coerceIn(0f, 1f)
                            val col = if (p.isFire) GoldBright else p.color.colorTriplet().first
                            val pr = p.radius * boardScale * (0.5f + a * 0.8f)
                            if (p.isStar) {
                                val ray = pr * 1.9f
                                drawLine(Color.White.copy(alpha = a), Offset(pt.x - ray, pt.y), Offset(pt.x + ray, pt.y), 2.5f, StrokeCap.Round)
                                drawLine(Color.White.copy(alpha = a), Offset(pt.x, pt.y - ray), Offset(pt.x, pt.y + ray), 2.5f, StrokeCap.Round)
                                drawCircle(col.copy(alpha = a), pr * 0.7f, pt)
                            } else {
                                drawCircle(col.copy(alpha = a), pr, pt)
                            }
                        }

                        // Sculpted Equipped Cannon
                        val cannonPos = toScreen(HexGridEngine.CANNON_X, HexGridEngine.CANNON_Y)
                        when (effectiveCannon) {
                            CannonStyle.WINGED_WOOD -> drawMeadowWingedCannon(
                                baseCenter = cannonPos,
                                scaleRadius = bubbleR * 1.15f,
                                aimAngleRad = state.aimAngleRad,
                                recoil = state.cannonRecoil,
                                currentBubble = state.currentBubble,
                                activeBooster = state.activeBooster,
                                showLoadedBubble = state.flyingBubble == null,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                            CannonStyle.CYBER_CRYSTAL -> drawCyberCrystalCannon(
                                baseCenter = cannonPos,
                                scaleRadius = bubbleR * 1.08f,
                                aimAngleRad = state.aimAngleRad,
                                recoil = state.cannonRecoil,
                                currentBubble = state.currentBubble,
                                nextBubble = state.nextBubble,
                                activeBooster = state.activeBooster,
                                showLoadedBubble = state.flyingBubble == null,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                            CannonStyle.COSMIC_GOLD -> drawCosmicCannon(
                                baseCenter = cannonPos,
                                scaleRadius = bubbleR * 1.05f,
                                aimAngleRad = state.aimAngleRad,
                                recoil = state.cannonRecoil,
                                currentBubble = state.currentBubble,
                                nextBubble = state.nextBubble,
                                activeBooster = state.activeBooster,
                                showLoadedBubble = state.flyingBubble == null,
                                animTime = state.animTime,
                                skinOverride = effectiveSkin
                            )
                        }
                    }

                    // Floating stroked score popups
                    state.floatingScores.forEach { fs ->
                        val pxX = (boardOffsetX + fs.x * boardScale).roundToInt()
                        val pxY = (fs.y * boardScale).roundToInt()
                        val alpha = fs.life.coerceIn(0f, 1f)
                        val fontSize = if (fs.isCombo) 24.sp else 19.sp
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .offset { IntOffset(pxX - 58, pxY - 24) }
                        ) {
                            Text(
                                text = fs.text,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = fontSize,
                                    color = Color(0xFF1A0B40).copy(alpha = alpha),
                                    drawStyle = Stroke(width = 7f, join = StrokeJoin.Round)
                                )
                            )
                            Text(
                                text = fs.text,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = fontSize,
                                    color = (if (fs.isCombo) GoldBright else Color.White).copy(alpha = alpha)
                                )
                            )
                        }
                    }

                    // Combo Callouts ("GREAT!", "AWESOME!", "MEGA BLAST!", "ZAP STORM!", "PET SAVED!")
                    state.comboCallout?.let { callout ->
                        val popScale = 0.85f + 0.35f * sin(callout.life.coerceIn(0f, 1f) * Math.PI).toFloat()
                        val alpha = (callout.life * 1.4f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = (-40).dp)
                                .scale(popScale),
                            contentAlignment = Alignment.Center
                        ) {
                            val style = MaterialTheme.typography.headlineLarge.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 36.sp,
                                letterSpacing = 1.4.sp
                            )
                            Text(
                                text = callout.text,
                                style = style.copy(
                                    color = Color(0xFF5A0A8C).copy(alpha = alpha),
                                    drawStyle = Stroke(width = 14f, join = StrokeJoin.Round)
                                )
                            )
                            Text(
                                text = callout.text,
                                style = style.copy(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFFFFFFA8).copy(alpha = alpha), GoldBright.copy(alpha = alpha), Color(0xFFFF7A00).copy(alpha = alpha))
                                    )
                                )
                            )
                        }
                    }

                    // Guided 3-Step First-Time Interactive Tutorial Overlay
                    if (state.tutorialStep in 1..3 && state.status == GameStatus.PLAYING) {
                        val tipText = when (state.tutorialStep) {
                            1 -> strings.tutorialStep1
                            2 -> strings.tutorialStep2
                            else -> strings.tutorialStep3
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = 66.dp)
                                .padding(horizontal = 24.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color(0xDD111D63))
                                .border(2.dp, GoldBright, RoundedCornerShape(22.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("tutorial_overlay"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "STEP ${state.tutorialStep} / 3",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = GoldBright
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tipText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GoldBright)
                                    .clickable(onClick = onDismissTutorial)
                                    .padding(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = strings.gotIt,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF1F1200)
                                    )
                                )
                            }
                        }
                    } else if (state.showDragHint && state.status == GameStatus.PLAYING) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = 88.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xAA060E3B))
                                .border(1.5.dp, Color(0x6684C4FF), RoundedCornerShape(20.dp))
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.hint_drag_to_aim),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FredokaFontFamily,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 4. Upgraded Bottom Power-Ups & Utility Dock (Bomb, Rainbow, Swap, Fireball, Lightning, Undo, Pause)
            BottomControlsDock(
                theme = effectiveTheme,
                skinOverride = effectiveSkin,
                activeBooster = state.activeBooster,
                nextBubble = state.nextBubble,
                bombCount = progress.bombCount,
                rainbowCount = progress.rainbowCount,
                fireballCount = progress.fireballCount,
                lightningCount = progress.lightningCount,
                undoCount = progress.undoCount,
                canUndo = state.undoStack.isNotEmpty(),
                isPausedOrModal = state.status != GameStatus.PLAYING,
                onToggleBooster = onToggleBooster,
                onSwapBubbles = onSwapBubbles,
                onUndoMove = onUndoMove,
                onPauseClick = {
                    if (state.status == GameStatus.PLAYING) onPause() else onResume()
                },
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }

        // 5. Victory / Defeat Crest Modals with Confetti & Revive!
        AnimatedVisibility(
            visible = state.status == GameStatus.WON || state.status == GameStatus.LOST,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val hasNext = !state.isDailyChallenge && state.level.levelNumber < LevelCatalog.allLevels.size
            GameResultCrestModal(
                isWin = state.status == GameStatus.WON,
                score = state.score,
                levelNumber = state.level.levelNumber,
                shotsLeft = state.shotsRemaining,
                starsEarned = state.earnedStars,
                rewardCoins = state.rewardCoinsEarned,
                rewardGems = state.rewardGemsEarned,
                hasNextLevel = hasNext,
                onRevive = onBuyExtraMoves,
                onHome = onReturnHome,
                onPrimaryAction = {
                    if (state.status == GameStatus.WON && hasNext) {
                        onNextLevel()
                    } else if (state.status == GameStatus.WON) {
                        onReturnLevels()
                    } else {
                        onRestart()
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = state.status == GameStatus.PAUSED,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            PauseCrestModal(
                levelNumber = state.level.levelNumber,
                soundEnabled = progress.soundEnabled,
                musicEnabled = progress.musicEnabled,
                vibrationEnabled = progress.vibrationEnabled,
                onResume = onResume,
                onRestart = onRestart,
                onToggleSound = onToggleSound,
                onToggleMusic = onToggleMusic,
                onToggleVibration = onToggleVibration,
                onLevels = onReturnLevels,
                onHome = onReturnHome
            )
        }
    }
}

@Composable
private fun ArcadeGlassTopHud(
    progressFraction: Float,
    shotsRemaining: Int,
    targetsCleared: Int,
    targetsTotal: Int,
    objectiveType: LevelObjectiveType,
    score: Int
) {
    Row(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Star progress bar pill
        Box(
            modifier = Modifier
                .width(136.dp)
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Brush.verticalGradient(listOf(Color(0xCC1E2C6E), Color(0xDD0A1238))))
                .border(1.5.dp, Color(0x8899BCFF), RoundedCornerShape(17.dp))
                .padding(4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction.coerceIn(0.20f, 1f))
                    .height(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFF275), GoldMid, GoldDeep)))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    drawGlossyStar(Offset(size.width * 0.5f, size.height * 0.5f), size.minDimension * 0.48f, filled = true)
                }
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = Color.White
                    )
                )
            }
        }

        // Center: Shots remaining pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(17.dp))
                .background(Brush.verticalGradient(listOf(Color(0xCC1E2C6E), Color(0xDD0A1238))))
                .border(1.5.dp, Color(0x6699BCFF), RoundedCornerShape(17.dp))
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text(
                text = stringResource(R.string.label_shots_format, shotsRemaining),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (shotsRemaining <= 5) Color(0xFFFF7A7A) else Color(0xFFE6F0FF)
                )
            )
        }

        // Right: Objective counter pill
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Brush.verticalGradient(listOf(Color(0xCC1E2C6E), Color(0xDD0A1238))))
                .border(1.5.dp, Color(0x8899BCFF), RoundedCornerShape(17.dp))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (objectiveType == LevelObjectiveType.RESCUE_PETS) {
                Icon(Icons.Filled.Pets, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
            } else if (objectiveType == LevelObjectiveType.CLEAR_TARGETS) {
                Icon(Icons.Filled.Whatshot, contentDescription = null, tint = Color(0xFF5CE6FF), modifier = Modifier.size(16.dp))
            }
            Text(
                text = if (objectiveType == LevelObjectiveType.SCORE_TARGET) "$targetsTotal" else "$targetsCleared/$targetsTotal",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
        }
    }
}

@Composable
private fun SunnyMeadowTopHud(
    starsEarned: Int,
    score: Int,
    shotsRemaining: Int,
    targetsCleared: Int,
    targetsTotal: Int,
    objectiveType: LevelObjectiveType
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFFCF7E40), WoodPlankBase, WoodPlankDark))),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val grainColor = Color(0x304D1F08)
            drawLine(grainColor, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.35f), 2.5f)
            drawLine(grainColor, Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.72f), 2.5f)
            drawLine(Color(0x553D1705), Offset(0f, size.height - 2f), Offset(size.width, size.height - 2f), 4f)
        }

        Row(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.statusBars)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(WoodPlankDark)
                    .border(2.dp, WoodPlankLight, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                val leftText = when (objectiveType) {
                    LevelObjectiveType.CLEAR_TARGETS, LevelObjectiveType.RESCUE_PETS -> "$shotsRemaining • $targetsCleared/$targetsTotal"
                    else -> stringResource(R.string.label_shots_format, shotsRemaining)
                }
                Text(
                    text = leftText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (shotsRemaining <= 5) Color(0xFFFF9E80) else Color(0xFFFFF3D6)
                    )
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF693011))
                    .border(2.2.dp, Color(0xFFE09555), RoundedCornerShape(18.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..3) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        drawGlossyStar(Offset(size.width * 0.5f, size.height * 0.5f), size.minDimension * 0.48f, filled = i <= starsEarned)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(WoodPlankDark)
                    .border(2.2.dp, Color(0xFFE09555), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = score.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawAimSight(
    cannonOrigin: Offset,
    aimAngleRad: Float,
    dots: List<Offset>,
    snapPreviewCenter: Offset?,
    bubbleColor: BubbleColor,
    theme: WorldTheme,
    extendedGuide: Boolean,
    isActivelyAiming: Boolean,
    bubbleR: Float,
    animTime: Float
) {
    if (theme != WorldTheme.SUNNY_MEADOW) {
        val beamLen = if (extendedGuide) size.height * 0.72f else size.height * 0.56f
        val halfSpread = 0.14f
        val tipLeft = Offset(cannonOrigin.x + cos(aimAngleRad - halfSpread) * beamLen, cannonOrigin.y + sin(aimAngleRad - halfSpread) * beamLen)
        val tipRight = Offset(cannonOrigin.x + cos(aimAngleRad + halfSpread) * beamLen, cannonOrigin.y + sin(aimAngleRad + halfSpread) * beamLen)
        val cone = Path().apply {
            moveTo(cannonOrigin.x, cannonOrigin.y - bubbleR * 1.4f)
            lineTo(tipLeft.x, tipLeft.y)
            lineTo(tipRight.x, tipRight.y)
            close()
        }
        drawPath(
            path = cone,
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3FA8D2FF), Color(0x146EA8FF), Color.Transparent),
                center = Offset(cannonOrigin.x, cannonOrigin.y - bubbleR),
                radius = beamLen
            )
        )
    }

    val bubbleMain = bubbleColor.colorTriplet().second
    val marchPulse = (animTime * 5f) % 1f

    dots.forEachIndexed { idx, pt ->
        val fade = 1f - (idx.toFloat() / (dots.size + 6)).coerceIn(0f, 0.52f)
        val wave = 0.86f + 0.22f * sin((idx * 0.55f) - (animTime * 8f))
        if (theme == WorldTheme.SUNNY_MEADOW) {
            val dotR = (if (extendedGuide) 7.5f else 6.5f) * wave
            drawCircle(Color(0xFF1A2914).copy(alpha = fade), dotR + 2.3f, pt)
            drawCircle(bubbleMain.copy(alpha = fade), dotR, pt)
        } else {
            val dotR = (if (extendedGuide) 6.6f else 5.6f) * wave
            drawCircle(Color(0x7094E2FF).copy(alpha = fade), dotR * 2.1f, pt)
            drawCircle(Color.White.copy(alpha = fade), dotR, pt)
        }
    }

    if ((isActivelyAiming || extendedGuide) && snapPreviewCenter != null) {
        val ringScale = 0.86f + 0.08f * sin(marchPulse * 2f * Math.PI).toFloat()
        drawCircle(bubbleMain.copy(alpha = 0.20f), bubbleR * ringScale, snapPreviewCenter)
        drawCircle(
            color = (if (extendedGuide) GoldBright else Color.White).copy(alpha = 0.85f),
            radius = bubbleR * ringScale,
            center = snapPreviewCenter,
            style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f)))
        )
    }
}

@Composable
private fun BottomControlsDock(
    theme: WorldTheme,
    skinOverride: BubbleSkin?,
    activeBooster: ActiveBooster,
    nextBubble: BubbleColor,
    bombCount: Int,
    rainbowCount: Int,
    fireballCount: Int,
    lightningCount: Int,
    undoCount: Int,
    canUndo: Boolean,
    isPausedOrModal: Boolean,
    onToggleBooster: (ActiveBooster) -> Unit,
    onSwapBubbles: () -> Unit,
    onUndoMove: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMeadow = theme == WorldTheme.SUNNY_MEADOW

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BoosterIconButton(
            icon = Icons.Filled.Whatshot,
            accent = Color(0xFFFF5252),
            count = bombCount,
            selected = activeBooster == ActiveBooster.BOMB,
            cd = "Bomb Booster",
            onClick = { onToggleBooster(ActiveBooster.BOMB) },
            modifier = Modifier.testTag("booster_bomb")
        )
        BoosterIconButton(
            icon = Icons.Filled.AutoAwesome,
            accent = Color(0xFFE040FB),
            count = rainbowCount,
            selected = activeBooster == ActiveBooster.RAINBOW,
            cd = "Rainbow Booster",
            onClick = { onToggleBooster(ActiveBooster.RAINBOW) },
            modifier = Modifier.testTag("booster_rainbow")
        )

        // Swap / Next Bubble Disc
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (isMeadow) Brush.verticalGradient(listOf(Color(0xFFA8F272), MeadowGrassBottom))
                    else Brush.verticalGradient(listOf(Color(0xFF4C44BD), Color(0xFF21186B)))
                )
                .border(2.2.dp, if (isMeadow) Color(0xFFE0FFC7) else Color(0xFF9AC4FF), CircleShape)
                .clickable(onClick = onSwapBubbles)
                .testTag("swap_bubble_button"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(34.dp)) {
                drawGameBubble(
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = size.minDimension * 0.45f,
                    color = nextBubble,
                    theme = theme,
                    skinOverride = skinOverride
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, Color(0xFF1A2966), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = stringResource(R.string.cd_swap_bubble), tint = Color(0xFF1A2966), modifier = Modifier.size(13.dp))
            }
        }

        BoosterIconButton(
            icon = Icons.Filled.LocalFireDepartment,
            accent = Color(0xFFFF9100),
            count = fireballCount,
            selected = activeBooster == ActiveBooster.FIREBALL,
            cd = "Fireball Booster",
            onClick = { onToggleBooster(ActiveBooster.FIREBALL) },
            modifier = Modifier.testTag("booster_fireball")
        )
        BoosterIconButton(
            icon = Icons.Filled.Bolt,
            accent = Color(0xFF29B6F6),
            count = lightningCount,
            selected = activeBooster == ActiveBooster.LIGHTNING,
            cd = "Lightning Booster",
            onClick = { onToggleBooster(ActiveBooster.LIGHTNING) },
            modifier = Modifier.testTag("booster_lightning")
        )
        BoosterIconButton(
            icon = Icons.AutoMirrored.Filled.Undo,
            accent = Color(0xFF66BB6A),
            count = undoCount,
            selected = false,
            dimmed = !canUndo,
            cd = "Undo Move",
            onClick = onUndoMove,
            modifier = Modifier.testTag("booster_undo")
        )

        CoralRoundActionButton(
            icon = if (isPausedOrModal) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescription = stringResource(R.string.cd_pause_game),
            onClick = onPauseClick,
            sizeDp = 48,
            modifier = Modifier.testTag("pause_button")
        )
    }
}

@Composable
private fun BoosterIconButton(
    icon: ImageVector,
    accent: Color,
    count: Int,
    selected: Boolean,
    dimmed: Boolean = false,
    cd: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (selected) Brush.verticalGradient(listOf(GoldBright, GoldMid))
                    else Brush.verticalGradient(listOf(Color(0xCC27368C), Color(0xDD0F184F)))
                )
                .border(
                    width = if (selected) 2.5.dp else 1.8.dp,
                    color = if (selected) Color.White else accent.copy(alpha = if (dimmed) 0.4f else 0.9f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = cd,
                tint = if (selected) Color(0xFF1F1200) else accent.copy(alpha = if (dimmed) 0.45f else 1f),
                modifier = Modifier.size(23.dp)
            )
        }
        // Count or "+" shop shortcut badge
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(19.dp)
                .clip(CircleShape)
                .background(if (count > 0) Color(0xFF0E1747) else Color(0xFF28C75A))
                .border(1.2.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (count > 0) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 10.sp
                    )
                )
            } else {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
    }
}
