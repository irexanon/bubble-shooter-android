package com.bubbleshooter.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.R
import com.bubbleshooter.data.MAX_LIVES
import com.bubbleshooter.data.PlayerProgressSnapshot
import com.bubbleshooter.game.BubbleColor
import com.bubbleshooter.game.WorldTheme
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.components.drawGameBubble
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldDeep
import com.bubbleshooter.ui.theme.GoldMid
import com.bubbleshooter.ui.theme.PacificoFontFamily
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TitleScreen(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onQuickPlayClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onShopClick: () -> Unit,
    onDailyRewardClick: () -> Unit,
    onLuckySpinClick: () -> Unit,
    onMissionsClick: () -> Unit,
    onDailyChallengeClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val infinite = rememberInfiniteTransition(label = "home_ambient")

    val playPulse by infinite.animateFloat(
        initialValue = 0.985f,
        targetValue = 1.022f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "play_pulse"
    )
    val logoFloat by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_float"
    )
    val sparklePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_phase"
    )
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(2900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )

    val effectiveLives = progress.effectiveLives(nowMs)
    val unlimited = progress.isUnlimitedLivesActive(nowMs)
    val lifeCountdown = progress.nextLifeCountdownSec(nowMs)

    val worldName = when {
        progress.highestUnlockedLevel <= 30 -> strings.worldCosmic
        progress.highestUnlockedLevel <= 60 -> strings.worldMeadow
        progress.highestUnlockedLevel <= 90 -> strings.worldGlacier
        else -> strings.worldVolcano
    }

    Box(modifier = modifier.fillMaxSize()) {
        // 1. Studio-painted 9:16 cosmic bubble key art backdrop
        Image(
            painter = painterResource(id = R.drawable.img_home_backdrop_1796987806032),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric top & bottom vignette scrim for crystal-clear UI contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xA8040928),
                            0.18f to Color(0x36060D38),
                            0.52f to Color(0x1807103C),
                            0.78f to Color(0x52060B2E),
                            1.0f to Color(0xC2050826)
                        )
                    )
                )
        )

        // Delicate ambient floating stardust & twinkling sparkles over the painted sky
        AmbientStardustLayer(phase = sparklePhase, modifier = Modifier.fillMaxSize())

        // 2. Main Foreground Layout (Safe insets top & bottom)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TOP ECONOMY HUD BAR
            Row(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val lifeLabel = if (unlimited) {
                    "∞ ${formatMinSec(lifeCountdown)}"
                } else if (effectiveLives < MAX_LIVES && lifeCountdown > 0) {
                    "$effectiveLives • ${formatMinSec(lifeCountdown)}"
                } else {
                    "$effectiveLives/$MAX_LIVES"
                }

                EconomyPill(
                    icon = Icons.Filled.Favorite,
                    iconTint = Color(0xFFFF4D7E),
                    valueText = lifeLabel,
                    onClick = onShopClick,
                    modifier = Modifier
                        .weight(1.08f)
                        .testTag("title_lives_pill")
                )

                EconomyPill(
                    icon = Icons.Filled.MonetizationOn,
                    iconTint = GoldBright,
                    valueText = "${progress.coins}",
                    showPlus = true,
                    onClick = onShopClick,
                    modifier = Modifier
                        .weight(1.02f)
                        .testTag("title_coins_pill")
                )

                EconomyPill(
                    icon = Icons.Filled.Diamond,
                    iconTint = Color(0xFF42E8FF),
                    valueText = "${progress.gems}",
                    onClick = onShopClick,
                    modifier = Modifier
                        .weight(0.84f)
                        .testTag("title_gems_pill")
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, CircleShape)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(listOf(Color(0xD81B3185), Color(0xE80A154A)))
                        )
                        .border(1.6.dp, Color(0x9984C5FF), CircleShape)
                        .clickable(onClick = onSettingsClick)
                        .testTag("title_settings_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = strings.settings,
                        tint = Color.White,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            // MIDDLE HERO STAGE: Floating Side Event Medallions + Centered Emblem & World Progress
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
            ) {
                // Left Floating Event Medallions (Daily Reward + Lucky Spin)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(top = 56.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SideEventMedallion(
                        icon = Icons.Filled.CalendarToday,
                        label = strings.dailyReward,
                        gradient = listOf(Color(0xFFFFCA28), Color(0xFFE65100)),
                        rimColor = Color(0xFFFFF59D),
                        badgeDot = progress.canClaimDailyReward(nowMs),
                        onClick = onDailyRewardClick,
                        modifier = Modifier.testTag("hub_daily_reward")
                    )
                    SideEventMedallion(
                        icon = Icons.Filled.Casino,
                        label = strings.luckySpin,
                        gradient = listOf(Color(0xFFE056FD), Color(0xFF6A1B9A)),
                        rimColor = Color(0xFFF3B8FF),
                        badgeDot = progress.canFreeSpinToday(nowMs),
                        onClick = onLuckySpinClick,
                        modifier = Modifier.testTag("hub_lucky_spin")
                    )
                }

                // Right Floating Event Medallions (Missions + Daily Quest)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(top = 56.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SideEventMedallion(
                        icon = Icons.Filled.Flag,
                        label = strings.missions,
                        gradient = listOf(Color(0xFF42E87E), Color(0xFF137C36)),
                        rimColor = Color(0xFFB8FFD0),
                        badgeCount = progress.unclaimedMissionsCount,
                        onClick = onMissionsClick,
                        modifier = Modifier.testTag("hub_missions")
                    )
                    SideEventMedallion(
                        icon = Icons.Filled.EmojiEvents,
                        label = strings.dailyChallenge,
                        gradient = listOf(Color(0xFF38D8FF), Color(0xFF155CC0)),
                        rimColor = Color(0xFFB8F2FF),
                        badgeDot = !progress.isDailyChallengeCompletedToday(nowMs),
                        onClick = onDailyChallengeClick,
                        modifier = Modifier.testTag("hub_daily_challenge")
                    )
                }

                // Centerpiece Hero Logo + World Progress Card + Primary 3D Play CTA
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 62.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.weight(0.35f))

                    BubbleShooterHeroCrest(
                        sparkleScale = 0.85f + 0.35f * ((sin(sparklePhase * 2f) + 1f) * 0.5f),
                        modifier = Modifier
                            .offset(y = logoFloat.dp)
                            .widthIn(max = 310.dp)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Sleek World & Star Progress Card
                    WorldProgressGlassBadge(
                        worldName = worldName,
                        level = progress.highestUnlockedLevel,
                        totalStars = progress.totalStars,
                        modifier = Modifier
                            .widthIn(max = 248.dp)
                            .fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.weight(0.55f))

                    // AAA Glossy 3D Primary PLAY Button (Instant Continue!)
                    ArcadePrimaryPlayButton(
                        playLabel = strings.play,
                        levelLabel = "${strings.level} ${progress.highestUnlockedLevel}",
                        pulseScale = playPulse,
                        shimmerProgress = shimmerSweep,
                        onClick = onQuickPlayClick,
                        modifier = Modifier
                            .widthIn(max = 244.dp)
                            .fillMaxWidth()
                            .testTag("play_button")
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }
            }

            // SLEEK FLOATING GLASS BOTTOM NAVIGATION DOCK
            HomeBottomGlassDock(
                shopLabel = strings.shop,
                levelsLabel = strings.levels,
                ranksLabel = strings.leaderboard,
                onShopClick = onShopClick,
                onLevelsClick = onLevelsClick,
                onLeaderboardClick = onLeaderboardClick,
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun AmbientStardustLayer(
    phase: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val sparkles = listOf(
            Triple(0.18f, 0.24f, 0.0f),
            Triple(0.82f, 0.22f, 1.3f),
            Triple(0.30f, 0.44f, 2.4f),
            Triple(0.74f, 0.48f, 3.8f),
            Triple(0.22f, 0.68f, 4.9f),
            Triple(0.79f, 0.66f, 0.8f),
            Triple(0.50f, 0.16f, 2.9f)
        )
        sparkles.forEachIndexed { idx, (xf, yf, offset) ->
            val twinkle = ((sin(phase * 1.5f + offset) + 1f) * 0.5f)
            val driftY = sin(phase + offset) * 8f
            val cx = w * xf
            val cy = h * yf + driftY
            val ray = (7f + 8f * twinkle) * if (idx % 2 == 0) 1.15f else 0.85f
            val alpha = 0.25f + 0.65f * twinkle
            drawCircle(
                color = Color(0xFFFFF5C0).copy(alpha = alpha * 0.35f),
                radius = ray * 0.65f,
                center = Offset(cx, cy)
            )
            drawLine(
                color = Color.White.copy(alpha = alpha),
                start = Offset(cx - ray, cy),
                end = Offset(cx + ray, cy),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White.copy(alpha = alpha),
                start = Offset(cx, cy - ray),
                end = Offset(cx, cy + ray),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun EconomyPill(
    icon: ImageVector,
    iconTint: Color,
    valueText: String,
    showPlus: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .shadow(5.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xD8152770), Color(0xEB081142)))
            )
            .border(1.5.dp, Color(0x8884C5FF), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (showPlus) {
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(19.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF4BFF88), Color(0xFF159A43))))
                    .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun SideEventMedallion(
    icon: ImageVector,
    label: String,
    gradient: List<Color>,
    rimColor: Color,
    badgeDot: Boolean = false,
    badgeCount: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(62.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(gradient))
                    .border(2.2.dp, rimColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Top glossy dome reflection
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp)
                        .size(width = 30.dp, height = 12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.32f))
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 2.dp, y = (-2).dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF2B55))
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$badgeCount",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    )
                }
            } else if (badgeDot) {
                Box(
                    modifier = Modifier
                        .offset(x = 1.dp, y = (-1).dp)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF2B55))
                        .border(1.8.dp, Color.White, CircleShape)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0x99060D33))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun BubbleShooterHeroCrest(
    sparkleScale: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(156.dp),
        contentAlignment = Alignment.Center
    ) {
        // Warm golden halo + twin cosmic diamond sparkles behind title
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x52FFB300), Color(0x1E38D8FF), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.48f),
                    radius = w * 0.52f
                ),
                topLeft = Offset(0f, h * 0.04f),
                size = Size(w, h * 0.88f)
            )
            // Upper right title sparkle
            val sx = w * 0.84f
            val sy = h * 0.22f
            val ray = 18f * sparkleScale
            drawCircle(Color(0x70FFF59D), 10f * sparkleScale, Offset(sx, sy))
            drawLine(Color.White, Offset(sx - ray, sy), Offset(sx + ray, sy), 3f, StrokeCap.Round)
            drawLine(Color.White, Offset(sx, sy - ray), Offset(sx, sy + ray), 3f, StrokeCap.Round)

            // Lower left accent sparkle
            val sx2 = w * 0.14f
            val sy2 = h * 0.68f
            val ray2 = 13f * (1.8f - sparkleScale).coerceIn(0.6f, 1.3f)
            drawLine(Color(0xFFE0F7FF), Offset(sx2 - ray2, sy2), Offset(sx2 + ray2, sy2), 2.4f, StrokeCap.Round)
            drawLine(Color(0xFFE0F7FF), Offset(sx2, sy2 - ray2), Offset(sx2, sy2 + ray2), 2.4f, StrokeCap.Round)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                val baseTitle = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 56.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = stringResource(R.string.title_bubble),
                    style = baseTitle.copy(
                        color = Color(0xFF9C2C00),
                        drawStyle = Stroke(width = 17f, join = StrokeJoin.Round)
                    ),
                    modifier = Modifier.offset(x = 0.dp, y = 6.dp)
                )
                Text(
                    text = stringResource(R.string.title_bubble),
                    style = baseTitle.copy(
                        color = GoldDeep,
                        drawStyle = Stroke(width = 11f, join = StrokeJoin.Round)
                    )
                )
                Text(
                    text = stringResource(R.string.title_bubble),
                    style = baseTitle.copy(
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xFFFFFFC8),
                                0.30f to GoldBright,
                                0.72f to GoldMid,
                                1.0f to Color(0xFFFF7A00)
                            )
                        )
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.offset(y = (-14).dp)
            ) {
                StrokedScriptText(text = "Sh")
                Canvas(
                    modifier = Modifier
                        .size(width = 66.dp, height = 40.dp)
                        .offset(y = 3.dp)
                ) {
                    val r = size.height * 0.42f
                    val centers = listOf(
                        Offset(size.width * 0.27f, size.height * 0.54f),
                        Offset(size.width * 0.73f, size.height * 0.54f)
                    )
                    centers.forEach { c ->
                        drawCircle(Color(0xAA0A2D8C), r + 5.5f, Offset(c.x, c.y + 4.5f))
                        drawCircle(Color.White, r + 4.5f, c)
                        drawGameBubble(
                            center = c,
                            radius = r,
                            color = BubbleColor.BLUE,
                            theme = WorldTheme.COSMIC_NIGHT
                        )
                    }
                }
                StrokedScriptText(text = "ter")
            }
        }
    }
}

@Composable
private fun StrokedScriptText(text: String) {
    val base = MaterialTheme.typography.displayMedium.copy(
        fontFamily = PacificoFontFamily,
        fontSize = 42.sp
    )
    Box(contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = base.copy(
                color = Color(0xFF0A2E8A),
                drawStyle = Stroke(width = 13f, join = StrokeJoin.Round)
            ),
            modifier = Modifier.offset(y = 4.dp)
        )
        Text(
            text = text,
            style = base.copy(
                color = Color(0xFF1A52C4),
                drawStyle = Stroke(width = 8f, join = StrokeJoin.Round)
            )
        )
        Text(
            text = text,
            style = base.copy(
                brush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE0F4FF))),
                shadow = Shadow(
                    color = Color(0x99082C8A),
                    offset = Offset(0f, 4f),
                    blurRadius = 8f
                )
            )
        )
    }
}

@Composable
private fun WorldProgressGlassBadge(
    worldName: String,
    level: Int,
    totalStars: Int,
    modifier: Modifier = Modifier
) {
    val progressFrac = (level.toFloat() / 120f).coerceIn(0.05f, 1f)
    Column(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xC815246E), Color(0xDC0A1244)))
            )
            .border(1.5.dp, Color(0x88FFD54F), RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = worldName,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFA8F0FF)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$totalStars/360",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = GoldBright
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0x88030824))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFrac)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(5.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xFF38D8FF), GoldBright))
                    )
            )
        }
    }
}

@Composable
private fun ArcadePrimaryPlayButton(
    playLabel: String,
    levelLabel: String,
    pulseScale: Float,
    shimmerProgress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = modifier
            .scale(pulseScale)
            .height(74.dp)
            .shadow(16.dp, shape)
            .clip(shape)
            .background(Color(0xFF0A6628)) // Deep 3D bottom lip
            .clickable(onClick = onClick)
            .padding(bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFF7BFF9E),
                            0.18f to Color(0xFF36E86E),
                            0.65f to Color(0xFF17BD50),
                            1.0f to Color(0xFF0E8F3A)
                        )
                    )
                )
                .border(2.5.dp, Color(0xE6D8FFE4), shape),
            contentAlignment = Alignment.Center
        ) {
            // Glossy top glass highlight + animated shimmer sweep
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.28f),
                    topLeft = Offset(w * 0.08f, h * 0.09f),
                    size = Size(w * 0.84f, h * 0.34f),
                    cornerRadius = CornerRadius(h * 0.25f)
                )
                val sweepX = w * shimmerProgress
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.34f), Color.Transparent),
                        startX = sweepX - w * 0.22f,
                        endX = sweepX + w * 0.22f
                    ),
                    size = size
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = playLabel,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = playLabel,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 26.sp,
                            shadow = Shadow(
                                color = Color(0xAA074F1E),
                                offset = Offset(0f, 3f),
                                blurRadius = 4f
                            )
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = levelLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFF59D),
                            letterSpacing = 0.8.sp
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeBottomGlassDock(
    shopLabel: String,
    levelsLabel: String,
    ranksLabel: String,
    onShopClick: () -> Unit,
    onLevelsClick: () -> Unit,
    onLeaderboardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockShape = RoundedCornerShape(26.dp)
    Row(
        modifier = modifier
            .shadow(14.dp, dockShape)
            .clip(dockShape)
            .background(
                Brush.verticalGradient(listOf(Color(0xD6182975), Color(0xEC0A1345)))
            )
            .border(1.6.dp, Color(0x7784C5FF), dockShape)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockTabButton(
            icon = Icons.Filled.ShoppingBag,
            iconTint = GoldBright,
            label = shopLabel,
            onClick = onShopClick,
            modifier = Modifier
                .weight(1f)
                .testTag("hub_shop_button")
        )
        DockDivider()
        DockTabButton(
            icon = Icons.Filled.Map,
            iconTint = Color(0xFF42E8FF),
            label = levelsLabel,
            onClick = onLevelsClick,
            modifier = Modifier
                .weight(1f)
                .testTag("hub_levels_button")
        )
        DockDivider()
        DockTabButton(
            icon = Icons.Filled.Leaderboard,
            iconTint = Color(0xFFFF9E40),
            label = ranksLabel,
            onClick = onLeaderboardClick,
            modifier = Modifier
                .weight(1f)
                .testTag("hub_leaderboard")
        )
    }
}

@Composable
private fun DockDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(Color(0x3384C5FF))
    )
}

@Composable
private fun DockTabButton(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(25.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 11.sp
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

fun formatMinSec(totalSec: Long): String {
    val s = totalSec.coerceAtLeast(0L)
    val mins = s / 60L
    val secs = s % 60L
    return "%02d:%02d".format(mins, secs)
}
