package com.bubbleshooter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.R
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.theme.CoralButtonBright
import com.bubbleshooter.ui.theme.CoralButtonMid
import com.bubbleshooter.ui.theme.CoralButtonRim
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldMid
import com.bubbleshooter.ui.theme.RibbonGreenBright
import com.bubbleshooter.ui.theme.RibbonGreenDark
import com.bubbleshooter.ui.theme.RibbonGreenMid
import com.bubbleshooter.ui.theme.RibbonRedBright
import com.bubbleshooter.ui.theme.RibbonRedDark
import com.bubbleshooter.ui.theme.RibbonRedMid
import com.bubbleshooter.ui.theme.ShieldPillDark
import com.bubbleshooter.ui.theme.ShieldPurpleBottom
import com.bubbleshooter.ui.theme.ShieldPurpleMid
import com.bubbleshooter.ui.theme.ShieldPurpleTop
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

enum class CrestBannerStyle {
    VICTORY,
    DEFEAT,
    PAUSED
}

@Composable
fun GameResultCrestModal(
    isWin: Boolean,
    score: Int,
    levelNumber: Int,
    shotsLeft: Int,
    starsEarned: Int,
    rewardCoins: Int,
    rewardGems: Int,
    hasNextLevel: Boolean,
    onRevive: () -> Unit,
    onHome: () -> Unit,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var revealed by remember { mutableStateOf(false) }
    var star1Visible by remember { mutableStateOf(false) }
    var star2Visible by remember { mutableStateOf(false) }
    var star3Visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
        delay(150)
        star1Visible = true
        delay(140)
        star2Visible = true
        delay(140)
        star3Visible = true
    }

    val cardScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "crest_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xB803061C)),
        contentAlignment = Alignment.Center
    ) {
        // Colorful falling Confetti Celebration on Win!
        if (isWin) {
            WinConfettiOverlay(modifier = Modifier.fillMaxSize())
        }

        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 365.dp)
                .fillMaxWidth()
                .scale(cardScale),
            contentAlignment = Alignment.TopCenter
        ) {
            if (isWin) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                        .offset(y = (-64).dp)
                ) {
                    val cx = size.width * 0.5f
                    val baseY = size.height
                    for (i in -2..2) {
                        val spread = i * size.width * 0.16f
                        val ray = Path().apply {
                            moveTo(cx + spread * 0.35f, baseY)
                            lineTo(cx + spread - 22f, 0f)
                            lineTo(cx + spread + 22f, 0f)
                            close()
                        }
                        drawPath(
                            ray,
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0x44FFF59D)),
                                startY = 0f,
                                endY = baseY
                            )
                        )
                    }
                    drawGlossyStar(Offset(cx - 86f, baseY * 0.45f), 20f, filled = true, rotationDeg = -18f)
                    drawGlossyStar(Offset(cx + 26f, baseY * 0.32f), 14f, filled = true, rotationDeg = 14f)
                    drawGlossyStar(Offset(cx + 92f, baseY * 0.52f), 12f, filled = true, rotationDeg = 22f)
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .height(446.dp)
            ) {
                PurpleCrestShieldCanvas(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 26.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(40.dp))

                    // Three large arched 3D stars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val s1 by animateFloatAsState(if (star1Visible) 1f else 0.2f, spring(Spring.DampingRatioMediumBouncy), label = "s1")
                        val s2 by animateFloatAsState(if (star2Visible) 1f else 0.2f, spring(Spring.DampingRatioMediumBouncy), label = "s2")
                        val s3 by animateFloatAsState(if (star3Visible) 1f else 0.2f, spring(Spring.DampingRatioMediumBouncy), label = "s3")

                        AnimatedCrestStar(isWin && starsEarned >= 1, s1, Modifier.size(56.dp).offset(y = 6.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        AnimatedCrestStar(isWin && starsEarned >= 2, s2, Modifier.size(64.dp).offset(y = (-6).dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        AnimatedCrestStar(isWin && starsEarned >= 3, s3, Modifier.size(56.dp).offset(y = 6.dp))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = strings.yourScore,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            color = Color(0xFFE5DCFF)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    CrestStatPill(value = score.toString())

                    Spacer(modifier = Modifier.height(10.dp))

                    if (isWin) {
                        val rewardText = if (rewardGems > 0) {
                            "+$rewardCoins Coins  •  +$rewardGems Gems"
                        } else {
                            "+$rewardCoins Coins"
                        }
                        CrestStatPill(value = rewardText, accentText = GoldBright)
                    } else {
                        // Revive +5 Shots button for 100 Coins!
                        Row(
                            modifier = Modifier
                                .fillMaxWidth(0.90f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFF42E87E), Color(0xFF158A3A))))
                                .border(2.dp, Color(0xFFD6FFE3), RoundedCornerShape(23.dp))
                                .clickable(onClick = onRevive)
                                .testTag("modal_revive_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.AddCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.revive,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(34.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CoralRoundActionButton(
                            icon = Icons.Filled.Home,
                            contentDescription = stringResource(R.string.cd_home_button),
                            onClick = onHome,
                            modifier = Modifier.testTag("modal_home_button")
                        )
                        CoralRoundActionButton(
                            icon = if (isWin && hasNextLevel) Icons.AutoMirrored.Filled.ArrowForward else Icons.Filled.Refresh,
                            contentDescription = if (isWin && hasNextLevel) {
                                stringResource(R.string.cd_next_level_button)
                            } else {
                                stringResource(R.string.cd_retry_level_button)
                            },
                            onClick = onPrimaryAction,
                            modifier = Modifier.testTag(if (isWin && hasNextLevel) "modal_next_button" else "modal_retry_button")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            FoldedRibbonBanner(
                text = if (isWin) strings.youWin else strings.youLose,
                style = if (isWin) CrestBannerStyle.VICTORY else CrestBannerStyle.DEFEAT,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
            )
        }
    }
}

@Composable
private fun WinConfettiOverlay(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "win_confetti")
    val fallProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )
    val palette = remember {
        listOf(
            Color(0xFFFFD54F),
            Color(0xFFFF4D8D),
            Color(0xFF42E87E),
            Color(0xFF38D8FF),
            Color(0xFFB388FF),
            Color(0xFFFF9100)
        )
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (i in 0 until 36) {
            val baseX = ((i * 73 % 100) / 100f) * w
            val speed = 0.7f + (i % 5) * 0.16f
            val y = (((i * 29 % 100) / 100f + fallProgress * speed) % 1f) * h
            val sway = sin((fallProgress * 2f * PI + i).toDouble()).toFloat() * 18f
            val rot = (fallProgress * 360f * (if (i % 2 == 0) 1 else -1) + i * 25f) % 360f
            val col = palette[i % palette.size]
            rotate(degrees = rot, pivot = Offset(baseX + sway, y)) {
                drawRect(
                    color = col.copy(alpha = 0.90f),
                    topLeft = Offset(baseX + sway - 7f, y - 4f),
                    size = Size(14f, 8f)
                )
            }
        }
    }
}

@Composable
fun PauseCrestModal(
    levelNumber: Int,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    vibrationEnabled: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onLevels: () -> Unit,
    onHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xB803061C)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 355.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .height(418.dp)
            ) {
                PurpleCrestShieldCanvas(modifier = Modifier.fillMaxSize())

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 26.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Spacer(modifier = Modifier.height(34.dp))
                    Text(
                        text = if (levelNumber == 0) strings.dailyChallenge else "${strings.level} $levelNumber",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = GoldBright,
                            letterSpacing = 1.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    // Compact 3-Icon Audio/Music/Vibration Toggle Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PauseToggleCircle(
                            icon = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            active = soundEnabled,
                            cd = strings.soundFx,
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("pause_sound_button")
                        )
                        PauseToggleCircle(
                            icon = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            active = musicEnabled,
                            cd = strings.music,
                            onClick = onToggleMusic,
                            modifier = Modifier.testTag("pause_music_button")
                        )
                        PauseToggleCircle(
                            icon = Icons.Filled.Vibration,
                            active = vibrationEnabled,
                            cd = strings.vibration,
                            onClick = onToggleVibration,
                            modifier = Modifier.testTag("pause_vibration_button")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    CrestMenuPillButton(
                        label = strings.resume,
                        icon = Icons.Filled.PlayArrow,
                        highlighted = true,
                        onClick = onResume,
                        modifier = Modifier.testTag("pause_resume_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    CrestMenuPillButton(
                        label = strings.restart,
                        icon = Icons.Filled.Refresh,
                        highlighted = false,
                        onClick = onRestart,
                        modifier = Modifier.testTag("pause_restart_button")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(0.88f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CrestMenuPillButton(
                            label = strings.levels,
                            icon = Icons.Filled.GridView,
                            highlighted = false,
                            onClick = onLevels,
                            modifier = Modifier.weight(1f).testTag("pause_levels_button")
                        )
                        CrestMenuPillButton(
                            label = strings.home,
                            icon = Icons.Filled.Home,
                            highlighted = false,
                            onClick = onHome,
                            modifier = Modifier.weight(1f).testTag("pause_home_button")
                        )
                    }
                }
            }

            FoldedRibbonBanner(
                text = strings.paused,
                style = CrestBannerStyle.PAUSED,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
            )
        }
    }
}

@Composable
private fun PauseToggleCircle(
    icon: ImageVector,
    active: Boolean,
    cd: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(if (active) Color(0xFF28C75A) else Color(0xFF453075))
            .border(2.dp, if (active) Color.White else Color(0x8899AACC), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = cd, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun PurpleCrestShieldCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 16f

        val shield = Path().apply {
            moveTo(pad + 18f, pad)
            lineTo(w - pad - 18f, pad)
            cubicTo(w - pad, pad, w - pad - 4f, h * 0.30f, w - pad - 14f, h * 0.56f)
            cubicTo(w - pad - 24f, h * 0.78f, w - pad + 4f, h * 0.90f, w * 0.74f, h - pad - 8f)
            quadraticTo(w * 0.5f, h - pad + 10f, w * 0.26f, h - pad - 8f)
            cubicTo(pad - 4f, h * 0.90f, pad + 24f, h * 0.78f, pad + 14f, h * 0.56f)
            cubicTo(pad + 4f, h * 0.30f, pad, pad, pad + 18f, pad)
            close()
        }

        drawPath(shield, color = GoldMid.copy(alpha = 0.28f), style = Stroke(width = 24f, join = StrokeJoin.Round))
        drawPath(shield, color = GoldBright.copy(alpha = 0.95f), style = Stroke(width = 11f, join = StrokeJoin.Round))
        drawPath(
            path = shield,
            brush = Brush.verticalGradient(listOf(ShieldPurpleTop, ShieldPurpleMid, ShieldPurpleBottom), pad, h - pad)
        )
        drawPath(shield, color = Color(0x55FFFFFF), style = Stroke(width = 3f, join = StrokeJoin.Round))
    }
}

@Composable
private fun FoldedRibbonBanner(
    text: String,
    style: CrestBannerStyle,
    modifier: Modifier = Modifier
) {
    val (bright, mid, dark, trimColor, textColor) = when (style) {
        CrestBannerStyle.VICTORY -> listOf(RibbonGreenBright, RibbonGreenMid, RibbonGreenDark, Color.White, Color.White)
        CrestBannerStyle.DEFEAT -> listOf(RibbonRedBright, RibbonRedMid, RibbonRedDark, GoldBright, GoldBright)
        CrestBannerStyle.PAUSED -> listOf(Color(0xFF28B8FF), Color(0xFF0E6CE6), Color(0xFF073A96), GoldBright, Color.White)
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val leftTail = Path().apply {
                moveTo(w * 0.02f, h * 0.44f)
                lineTo(w * 0.16f, h * 0.38f)
                lineTo(w * 0.19f, h * 0.90f)
                lineTo(w * 0.06f, h * 0.94f)
                close()
            }
            drawPath(leftTail, brush = Brush.horizontalGradient(listOf(dark, mid, bright)))

            val rightTail = Path().apply {
                moveTo(w * 0.98f, h * 0.44f)
                lineTo(w * 0.84f, h * 0.38f)
                lineTo(w * 0.81f, h * 0.90f)
                lineTo(w * 0.94f, h * 0.94f)
                close()
            }
            drawPath(rightTail, brush = Brush.horizontalGradient(listOf(bright, mid, dark)))

            val arch = Path().apply {
                moveTo(w * 0.08f, h * 0.22f)
                quadraticTo(w * 0.50f, h * 0.02f, w * 0.92f, h * 0.22f)
                lineTo(w * 0.87f, h * 0.78f)
                quadraticTo(w * 0.50f, h * 0.60f, w * 0.13f, h * 0.78f)
                close()
            }
            drawPath(arch, brush = Brush.verticalGradient(listOf(bright, mid, dark), 0f, h * 0.80f))

            val topTrim = Path().apply {
                moveTo(w * 0.10f, h * 0.27f)
                quadraticTo(w * 0.50f, h * 0.08f, w * 0.90f, h * 0.27f)
            }
            drawPath(topTrim, color = trimColor.copy(alpha = 0.85f), style = Stroke(width = 3f, cap = StrokeCap.Round))

            val bottomTrim = Path().apply {
                moveTo(w * 0.14f, h * 0.72f)
                quadraticTo(w * 0.50f, h * 0.55f, w * 0.86f, h * 0.72f)
            }
            drawPath(bottomTrim, color = trimColor.copy(alpha = 0.75f), style = Stroke(width = 3f, cap = StrokeCap.Round))
        }

        Text(
            text = text,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                color = textColor,
                letterSpacing = 1.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(y = (-6).dp)
        )
    }
}

@Composable
private fun AnimatedCrestStar(
    filled: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.scale(scale)) {
        drawGlossyStar(
            center = Offset(size.width * 0.5f, size.height * 0.5f),
            outerRadius = size.minDimension * 0.46f,
            filled = filled
        )
    }
}

@Composable
private fun CrestStatPill(value: String, accentText: Color = Color.White) {
    Box(
        modifier = Modifier
            .fillMaxWidth(0.86f)
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(ShieldPillDark),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = accentText
            )
        )
    }
}

@Composable
fun CoralRoundActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Int = 60
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(Color(0xFFFFD6EB), CoralButtonRim)))
            .clickable(onClick = onClick)
            .padding(4.dp)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(CoralButtonBright, CoralButtonMid, Color(0xFFE65322)))),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size((sizeDp * 0.50f).dp)
        )
    }
}

@Composable
private fun CrestMenuPillButton(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (highlighted) {
        Brush.verticalGradient(listOf(RibbonGreenBright, RibbonGreenMid))
    } else {
        Brush.verticalGradient(listOf(Color(0xFF3E189C), ShieldPillDark))
    }

    Row(
        modifier = modifier
            .fillMaxWidth(0.88f)
            .height(46.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(bgBrush)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (highlighted) Color.White else GoldBright,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White
            ),
            maxLines = 1
        )
    }
}
