package com.bubbleshooter.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import com.bubbleshooter.game.ActiveBooster
import com.bubbleshooter.game.BubbleColor
import com.bubbleshooter.game.BubbleSkin
import com.bubbleshooter.game.SpecialBubbleType
import com.bubbleshooter.game.WorldTheme
import com.bubbleshooter.ui.theme.BubbleBlueDark
import com.bubbleshooter.ui.theme.BubbleBlueLight
import com.bubbleshooter.ui.theme.BubbleBlueMain
import com.bubbleshooter.ui.theme.BubbleGreenDark
import com.bubbleshooter.ui.theme.BubbleGreenLight
import com.bubbleshooter.ui.theme.BubbleGreenMain
import com.bubbleshooter.ui.theme.BubbleLimeDark
import com.bubbleshooter.ui.theme.BubbleLimeLight
import com.bubbleshooter.ui.theme.BubbleLimeMain
import com.bubbleshooter.ui.theme.BubbleOrangeDark
import com.bubbleshooter.ui.theme.BubbleOrangeLight
import com.bubbleshooter.ui.theme.BubbleOrangeMain
import com.bubbleshooter.ui.theme.BubblePinkDark
import com.bubbleshooter.ui.theme.BubblePinkLight
import com.bubbleshooter.ui.theme.BubblePinkMain
import com.bubbleshooter.ui.theme.BubblePurpleDark
import com.bubbleshooter.ui.theme.BubblePurpleLight
import com.bubbleshooter.ui.theme.BubblePurpleMain
import com.bubbleshooter.ui.theme.BubbleRedDark
import com.bubbleshooter.ui.theme.BubbleRedLight
import com.bubbleshooter.ui.theme.BubbleRedMain
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldDeep
import com.bubbleshooter.ui.theme.GoldMid
import com.bubbleshooter.ui.theme.WoodPlankBase
import com.bubbleshooter.ui.theme.WoodPlankDark
import com.bubbleshooter.ui.theme.WoodPlankLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun BubbleColor.colorTriplet(): Triple<Color, Color, Color> = when (this) {
    BubbleColor.GREEN -> Triple(BubbleGreenLight, BubbleGreenMain, BubbleGreenDark)
    BubbleColor.ORANGE -> Triple(BubbleOrangeLight, BubbleOrangeMain, BubbleOrangeDark)
    BubbleColor.PINK -> Triple(BubblePinkLight, BubblePinkMain, BubblePinkDark)
    BubbleColor.BLUE -> Triple(BubbleBlueLight, BubbleBlueMain, BubbleBlueDark)
    BubbleColor.PURPLE -> Triple(BubblePurpleLight, BubblePurpleMain, BubblePurpleDark)
    BubbleColor.RED -> Triple(BubbleRedLight, BubbleRedMain, BubbleRedDark)
    BubbleColor.LIME -> Triple(BubbleLimeLight, BubbleLimeMain, BubbleLimeDark)
}

/**
 * Multi-pass AAA 2D arcade bubble renderer featuring:
 * - Soft contact drop shadow + subtle ambient glow
 * - 4-stop 3D sphere shading with Fresnel caustic bounce light
 * - Liquid marbled planet ribbons for Cosmic Night (Pages 3, 7, 8)
 * - Glossy glassy jewel refraction for Sunny Meadow (Page 4)
 * - Animated special bubbles (Skull Bomb fuse spark, pulsing Blazing Sun, sloshing Water, glowing Magma)
 */
fun DrawScope.drawGameBubble(
    center: Offset,
    radius: Float,
    color: BubbleColor,
    theme: WorldTheme,
    special: SpecialBubbleType = SpecialBubbleType.NONE,
    hp: Int = 1,
    alpha: Float = 1f,
    boosterOverride: ActiveBooster = ActiveBooster.NONE,
    animTime: Float = 0f,
    skinOverride: BubbleSkin? = null
) {
    if (radius <= 0.5f) return

    when {
        boosterOverride == ActiveBooster.BOMB -> {
            drawDynamiteOrb(center, radius, alpha, animTime)
            return
        }
        boosterOverride == ActiveBooster.RAINBOW -> {
            drawRainbowOrb(center, radius, alpha, animTime)
            return
        }
        boosterOverride == ActiveBooster.FIREBALL -> {
            drawBlazingSunBubble(center, radius, alpha, animTime)
            return
        }
        boosterOverride == ActiveBooster.LIGHTNING -> {
            drawLightningOrb(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.SKULL_BOMB -> {
            drawSkullBombBubble(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.BLAZING_SUN -> {
            drawBlazingSunBubble(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.WATER_WILDCARD -> {
            drawWaterWildcardBubble(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.MAGMA_ROCK -> {
            drawMagmaRockBubble(center, radius, hp, alpha, animTime)
            return
        }
        special == SpecialBubbleType.RAINBOW -> {
            drawRainbowOrb(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.LIGHTNING -> {
            drawLightningOrb(center, radius, alpha, animTime)
            return
        }
        special == SpecialBubbleType.RESCUE_PET -> {
            drawRescuePetBubble(center, radius, alpha, animTime)
            return
        }
    }

    val (light, main, dark) = color.colorTriplet()
    val clipCircle = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }

    // 1. Soft colored drop shadow for 3D depth separation
    drawCircle(
        color = Color.Black.copy(alpha = 0.28f * alpha),
        radius = radius * 0.98f,
        center = Offset(center.x, center.y + radius * 0.14f)
    )

    // 2. Multi-stop 3D volumetric sphere gradient
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.82f * alpha),
                0.18f to light.copy(alpha = alpha),
                0.56f to main.copy(alpha = alpha),
                0.88f to dark.copy(alpha = alpha),
                1.0f to dark.copy(alpha = alpha)
            ),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.34f),
            radius = radius * 1.38f
        ),
        radius = radius,
        center = center
    )

    val effectiveSkin = skinOverride ?: if (theme == WorldTheme.SUNNY_MEADOW) BubbleSkin.JEWEL else BubbleSkin.MARBLED

    if (effectiveSkin == BubbleSkin.MARBLED) {
        // 3A. Liquid marbled planet ribbons (exact Pages 3, 7, 8 signature look!)
        clipPath(clipCircle) {
            val topRibbon = Path().apply {
                moveTo(center.x - radius * 1.15f, center.y - radius * 0.42f)
                cubicTo(
                    center.x - radius * 0.35f, center.y - radius * 0.72f,
                    center.x + radius * 0.30f, center.y - radius * 0.08f,
                    center.x + radius * 1.15f, center.y - radius * 0.40f
                )
                lineTo(center.x + radius * 1.15f, center.y - radius * 0.16f)
                cubicTo(
                    center.x + radius * 0.30f, center.y + radius * 0.16f,
                    center.x - radius * 0.35f, center.y - radius * 0.46f,
                    center.x - radius * 1.15f, center.y - radius * 0.18f
                )
                close()
            }
            drawPath(topRibbon, color = light.copy(alpha = 0.72f * alpha))

            val silkLine = Path().apply {
                moveTo(center.x - radius * 1.05f, center.y - radius * 0.33f)
                cubicTo(
                    center.x - radius * 0.35f, center.y - radius * 0.60f,
                    center.x + radius * 0.30f, center.y + radius * 0.02f,
                    center.x + radius * 1.05f, center.y - radius * 0.29f
                )
            }
            drawPath(
                silkLine,
                color = Color.White.copy(alpha = 0.48f * alpha),
                style = Stroke(width = radius * 0.09f, cap = StrokeCap.Round)
            )

            val midShade = Path().apply {
                moveTo(center.x - radius * 1.15f, center.y - radius * 0.02f)
                cubicTo(
                    center.x - radius * 0.30f, center.y - radius * 0.24f,
                    center.x + radius * 0.35f, center.y + radius * 0.30f,
                    center.x + radius * 1.15f, center.y + radius * 0.04f
                )
                lineTo(center.x + radius * 1.15f, center.y + radius * 0.24f)
                cubicTo(
                    center.x + radius * 0.35f, center.y + radius * 0.48f,
                    center.x - radius * 0.30f, center.y - radius * 0.04f,
                    center.x - radius * 1.15f, center.y + radius * 0.18f
                )
                close()
            }
            drawPath(midShade, color = dark.copy(alpha = 0.36f * alpha))

            val lowerWave = Path().apply {
                moveTo(center.x - radius * 1.15f, center.y + radius * 0.26f)
                cubicTo(
                    center.x - radius * 0.25f, center.y + radius * 0.05f,
                    center.x + radius * 0.35f, center.y + radius * 0.56f,
                    center.x + radius * 1.15f, center.y + radius * 0.28f
                )
                lineTo(center.x + radius * 1.15f, center.y + radius * 0.50f)
                cubicTo(
                    center.x + radius * 0.35f, center.y + radius * 0.78f,
                    center.x - radius * 0.25f, center.y + radius * 0.28f,
                    center.x - radius * 1.15f, center.y + radius * 0.48f
                )
                close()
            }
            drawPath(lowerWave, color = light.copy(alpha = 0.44f * alpha))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.Transparent, dark.copy(alpha = 0.55f * alpha)),
                    center = Offset(center.x - radius * 0.18f, center.y - radius * 0.22f),
                    radius = radius * 1.12f
                ),
                radius = radius,
                center = center
            )
        }
    } else if (effectiveSkin == BubbleSkin.NEON) {
        // 3C. Electric Neon Glow Core skin!
        drawCircle(
            color = light.copy(alpha = 0.42f * alpha),
            radius = radius * 0.72f,
            center = center,
            style = Stroke(width = radius * 0.12f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * alpha),
            radius = radius * 0.90f,
            center = center,
            style = Stroke(width = radius * 0.08f)
        )
    } else {
        // 3B. Translucent jewel refraction (Page 4!)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(light.copy(alpha = 0.78f * alpha), Color.Transparent),
                center = Offset(center.x + radius * 0.18f, center.y + radius * 0.54f),
                radius = radius * 0.55f
            ),
            radius = radius * 0.55f,
            center = Offset(center.x + radius * 0.18f, center.y + radius * 0.54f)
        )
    }

    // 4. Luminous Fresnel lower-right bounce rim highlight (makes bubbles look glassy & premium!)
    drawArc(
        color = light.copy(alpha = 0.70f * alpha),
        startAngle = 22f,
        sweepAngle = 118f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 0.85f),
        size = Size(radius * 1.70f, radius * 1.70f),
        style = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)
    )

    // 5. Crisp curved upper-left glossy glass specular arc + pinpoint dot
    drawArc(
        color = Color.White.copy(alpha = 0.86f * alpha),
        startAngle = 208f,
        sweepAngle = 62f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.76f, center.y - radius * 0.76f),
        size = Size(radius * 1.52f, radius * 1.52f),
        style = Stroke(width = radius * 0.17f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.78f * alpha),
        radius = radius * 0.11f,
        center = Offset(center.x - radius * 0.52f, center.y - radius * 0.12f)
    )

    // 6. Clean inner glass bezel ring so adjacent bubbles stay ultra-crisp
    drawCircle(
        color = Color.White.copy(alpha = 0.24f * alpha),
        radius = radius - 1.4f,
        center = center,
        style = Stroke(width = 1.6f)
    )
    drawCircle(
        color = dark.copy(alpha = 0.52f * alpha),
        radius = radius - 0.5f,
        center = center,
        style = Stroke(width = 1.2f)
    )
}

/**
 * Animated Page 3 & 8 Skull-Bomb enclosed inside a luminous crystal glass bubble!
 */
private fun DrawScope.drawSkullBombBubble(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val pulse = 0.5f + 0.5f * sin(animTime * 6f)

    // Subtle pulsing cyan aura so players immediately spot target objectives
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x555CE6FF).copy(alpha = (0.5f + 0.5f * pulse) * alpha), Color.Transparent),
            center = center,
            radius = radius * 1.32f
        ),
        radius = radius * 1.32f,
        center = center
    )

    // Translucent cyan glass sphere
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0x44FFFFFF).copy(alpha = alpha),
                0.65f to Color(0x667CE4FF).copy(alpha = alpha),
                0.92f to Color(0xCC2196F3).copy(alpha = alpha),
                1.0f to Color(0xEE8CF4FF).copy(alpha = alpha)
            ),
            center = Offset(center.x - radius * 0.18f, center.y - radius * 0.22f),
            radius = radius * 1.05f
        ),
        radius = radius,
        center = center
    )

    // Glossy navy cartoon bomb sphere inside
    val bombCenter = Offset(center.x, center.y + radius * 0.15f)
    val bombR = radius * 0.53f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF566EB8), Color(0xFF1F2B63), Color(0xFF0A0F2E)),
            center = Offset(bombCenter.x - bombR * 0.30f, bombCenter.y - bombR * 0.32f),
            radius = bombR * 1.32f
        ),
        radius = bombR,
        center = bombCenter,
        alpha = alpha
    )

    // Metallic fuse cap & curved wick
    drawRoundRect(
        color = Color(0xFF7B8ECC).copy(alpha = alpha),
        topLeft = Offset(bombCenter.x - bombR * 0.26f, bombCenter.y - bombR * 1.18f),
        size = Size(bombR * 0.52f, bombR * 0.32f),
        cornerRadius = CornerRadius(4f)
    )
    val fusePath = Path().apply {
        moveTo(bombCenter.x, bombCenter.y - bombR * 1.16f)
        quadraticTo(
            bombCenter.x + bombR * 0.12f, bombCenter.y - bombR * 1.55f,
            bombCenter.x + bombR * 0.38f, bombCenter.y - bombR * 1.56f
        )
    }
    drawPath(
        fusePath,
        color = Color(0xFFE6AC63).copy(alpha = alpha),
        style = Stroke(width = radius * 0.11f, cap = StrokeCap.Round)
    )

    // Animated sizzling golden-orange fuse spark!
    val sparkCenter = Offset(bombCenter.x + bombR * 0.40f, bombCenter.y - bombR * 1.56f)
    val sparkR = radius * (0.14f + 0.07f * pulse)
    drawCircle(Color(0x88FF9100).copy(alpha = alpha), sparkR * 1.9f, sparkCenter)
    drawCircle(GoldBright.copy(alpha = alpha), sparkR, sparkCenter)
    drawCircle(Color.White.copy(alpha = alpha), sparkR * 0.5f, sparkCenter)

    // Bold high-contrast cyan-white skull emblem on bomb
    drawCircle(
        color = Color(0xFFA6F4FF).copy(alpha = alpha),
        radius = bombR * 0.38f,
        center = Offset(bombCenter.x, bombCenter.y - bombR * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFFA6F4FF).copy(alpha = alpha),
        topLeft = Offset(bombCenter.x - bombR * 0.22f, bombCenter.y + bombR * 0.16f),
        size = Size(bombR * 0.44f, bombR * 0.26f),
        cornerRadius = CornerRadius(4f)
    )
    drawCircle(Color(0xFF0E1538).copy(alpha = alpha), bombR * 0.12f, Offset(bombCenter.x - bombR * 0.15f, bombCenter.y - bombR * 0.04f))
    drawCircle(Color(0xFF0E1538).copy(alpha = alpha), bombR * 0.12f, Offset(bombCenter.x + bombR * 0.15f, bombCenter.y - bombR * 0.04f))

    // Outer glass Fresnel rim + curved window specular streaks
    drawCircle(
        color = Color(0xE0A8F6FF).copy(alpha = alpha),
        radius = radius - 1.5f,
        center = center,
        style = Stroke(width = 2.6f)
    )
    drawArc(
        color = Color.White.copy(alpha = 0.90f * alpha),
        startAngle = 205f,
        sweepAngle = 68f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.80f, center.y - radius * 0.80f),
        size = Size(radius * 1.60f, radius * 1.60f),
        style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round)
    )
    drawArc(
        color = Color(0xBB7CEBFF).copy(alpha = alpha),
        startAngle = 28f,
        sweepAngle = 95f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.82f, center.y - radius * 0.82f),
        size = Size(radius * 1.64f, radius * 1.64f),
        style = Stroke(width = radius * 0.10f, cap = StrokeCap.Round)
    )
}

/**
 * Animated glowing Blazing Sun / Lava Fireball orb (Pages 3 & 4)!
 */
private fun DrawScope.drawBlazingSunBubble(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val pulse = 0.5f + 0.5f * sin(animTime * 5f)

    // Radiant golden corona glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xBBFFAE00).copy(alpha = alpha),
                Color(0x55FF6D00).copy(alpha = alpha),
                Color.Transparent
            ),
            center = center,
            radius = radius * (1.42f + 0.16f * pulse)
        ),
        radius = radius * (1.42f + 0.16f * pulse),
        center = center
    )

    // Incandescent solar core
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFFFFFFD6).copy(alpha = alpha),
                0.28f to Color(0xFFFFEA59).copy(alpha = alpha),
                0.62f to Color(0xFFFF8F00).copy(alpha = alpha),
                0.90f to Color(0xFFD63200).copy(alpha = alpha),
                1.0f to Color(0xFF941200).copy(alpha = alpha)
            ),
            center = Offset(center.x - radius * 0.10f, center.y - radius * 0.10f),
            radius = radius * 1.04f
        ),
        radius = radius,
        center = center
    )

    // Rotating molten plasma turbulence arcs
    val spinDeg = animTime * 28f
    rotate(degrees = spinDeg, pivot = center) {
        val flareColor = Color(0xFFFFF69E).copy(alpha = 0.78f * alpha)
        for (i in 0 until 6) {
            val angle = i * (PI / 3.0)
            val sx = center.x + (cos(angle) * radius * 0.22f).toFloat()
            val sy = center.y + (sin(angle) * radius * 0.22f).toFloat()
            val ex = center.x + (cos(angle + 0.45) * radius * 0.80f).toFloat()
            val ey = center.y + (sin(angle + 0.45) * radius * 0.80f).toFloat()
            drawLine(flareColor, Offset(sx, sy), Offset(ex, ey), radius * 0.11f, StrokeCap.Round)
        }
    }

    drawCircle(
        color = Color(0xFFFFEB8A).copy(alpha = 0.85f * alpha),
        radius = radius - 1f,
        center = center,
        style = Stroke(width = 2.4f)
    )
}

/**
 * Animated crystal Water Wildcard Bubble (Page 3) with sloshing aqua wave & rising bubbles!
 */
private fun DrawScope.drawWaterWildcardBubble(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val clipCircle = Path().apply {
        addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
    }
    val waveTilt = sin(animTime * 3.5f) * radius * 0.14f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0x99F0FDFF).copy(alpha = alpha),
                Color(0xBB80E8FF).copy(alpha = alpha),
                Color(0xDD1FA2ED).copy(alpha = alpha)
            ),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.30f),
            radius = radius * 1.22f
        ),
        radius = radius,
        center = center
    )

    clipPath(clipCircle) {
        val wave = Path().apply {
            moveTo(center.x - radius, center.y + radius * 0.06f + waveTilt)
            cubicTo(
                center.x - radius * 0.35f, center.y - radius * 0.18f - waveTilt,
                center.x + radius * 0.35f, center.y + radius * 0.26f + waveTilt,
                center.x + radius, center.y + radius * 0.04f - waveTilt
            )
            lineTo(center.x + radius, center.y + radius)
            lineTo(center.x - radius, center.y + radius)
            close()
        }
        drawPath(
            wave,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xCC42D4FF).copy(alpha = alpha), Color(0xDD0078D4).copy(alpha = alpha)),
                startY = center.y,
                endY = center.y + radius
            )
        )
        // Bright aqua meniscus line
        drawLine(
            color = Color.White.copy(alpha = 0.72f * alpha),
            start = Offset(center.x - radius * 0.7f, center.y + radius * 0.08f),
            end = Offset(center.x + radius * 0.7f, center.y + radius * 0.08f),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.White.copy(alpha = 0.80f * alpha), radius * 0.12f, Offset(center.x - radius * 0.26f, center.y + radius * 0.44f))
        drawCircle(Color.White.copy(alpha = 0.65f * alpha), radius * 0.08f, Offset(center.x + radius * 0.24f, center.y + radius * 0.32f))
    }

    drawArc(
        color = Color.White.copy(alpha = 0.90f * alpha),
        startAngle = 210f,
        sweepAngle = 68f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.76f, center.y - radius * 0.76f),
        size = Size(radius * 1.52f, radius * 1.52f),
        style = Stroke(width = radius * 0.16f, cap = StrokeCap.Round)
    )
    drawCircle(
        color = Color(0xEEF2FFFF).copy(alpha = alpha),
        radius = radius - 1.2f,
        center = center,
        style = Stroke(width = 2.6f)
    )
}

/**
 * Animated Volcanic Magma Meteor Rock (Page 3) with glowing pulsing lava cracks!
 */
private fun DrawScope.drawMagmaRockBubble(center: Offset, radius: Float, hp: Int, alpha: Float, animTime: Float) {
    val lavaPulse = 0.6f + 0.4f * sin(animTime * 5.5f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF176), Color(0xFFFF6D00), Color(0xFFB71C1C)),
            center = center,
            radius = radius * 1.10f
        ),
        radius = radius * 0.98f,
        center = center,
        alpha = alpha
    )

    val crustColor = if (hp <= 1) Color(0xFF4F172A) else Color(0xFF331538)
    val crustScale = if (hp <= 1) 0.72f else 0.94f
    val rockPath = Path().apply {
        val pts = 8
        for (i in 0 until pts) {
            val a = (2.0 * PI * i / pts) - 0.35
            val r = radius * (if (i % 2 == 0) crustScale else crustScale * 0.74f)
            val px = center.x + (cos(a) * r).toFloat()
            val py = center.y + (sin(a) * r).toFloat()
            if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(rockPath, color = crustColor.copy(alpha = 0.94f * alpha))

    val crackColor = Color(0xFFFFD54F).copy(alpha = lavaPulse * alpha)
    drawLine(crackColor, Offset(center.x - radius * 0.52f, center.y - radius * 0.38f), Offset(center.x + radius * 0.08f, center.y + radius * 0.08f), radius * 0.16f, StrokeCap.Round)
    drawLine(crackColor, Offset(center.x + radius * 0.08f, center.y + radius * 0.08f), Offset(center.x + radius * 0.56f, center.y - radius * 0.24f), radius * 0.13f, StrokeCap.Round)
    drawLine(crackColor, Offset(center.x + radius * 0.08f, center.y + radius * 0.08f), Offset(center.x - radius * 0.20f, center.y + radius * 0.62f), radius * 0.14f, StrokeCap.Round)
}

private fun DrawScope.drawDynamiteOrb(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val pulse = 0.5f + 0.5f * sin(animTime * 9f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xAAFF5252), Color.Transparent),
            center = center,
            radius = radius * (1.35f + 0.18f * pulse)
        ),
        radius = radius * (1.35f + 0.18f * pulse),
        center = center,
        alpha = alpha
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF7A66), Color(0xFFD61A1A), Color(0xFF700606)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.2f
        ),
        radius = radius,
        center = center,
        alpha = alpha
    )
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), GoldMid)),
        topLeft = Offset(center.x - radius * 0.72f, center.y - radius * 0.18f),
        size = Size(radius * 1.44f, radius * 0.36f)
    )
    drawCircle(
        color = Color(0xFFFFFFB3).copy(alpha = alpha),
        radius = radius * (0.20f + 0.06f * pulse),
        center = Offset(center.x, center.y - radius * 0.78f)
    )
}

/**
 * Swirling Prismatic Rainbow Wildcard Bubble — matches ANY adjacent color cluster!
 */
private fun DrawScope.drawRainbowOrb(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val spinDeg = animTime * 75f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FFFFFF).copy(alpha = alpha), Color(0x44FF5CD1).copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius * 1.38f
        ),
        radius = radius * 1.38f,
        center = center
    )
    rotate(degrees = spinDeg, pivot = center) {
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF4D6D),
                    Color(0xFFFFBE0B),
                    Color(0xFF4CE870),
                    Color(0xFF33B5FF),
                    Color(0xFFA855F7),
                    Color(0xFFFF4D6D)
                ),
                center = center
            ),
            radius = radius,
            center = center,
            alpha = alpha
        )
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.85f * alpha), Color.Transparent),
            center = Offset(center.x - radius * 0.28f, center.y - radius * 0.30f),
            radius = radius * 0.9f
        ),
        radius = radius,
        center = center
    )
    // Center white 4-point star emblem
    val starR = radius * 0.44f
    val starPath = Path().apply {
        moveTo(center.x, center.y - starR)
        quadraticTo(center.x, center.y, center.x + starR, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + starR)
        quadraticTo(center.x, center.y, center.x - starR, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - starR)
        close()
    }
    drawPath(starPath, color = Color.White.copy(alpha = 0.92f * alpha))
    drawCircle(Color.White.copy(alpha = 0.9f * alpha), radius - 1.2f, center, style = Stroke(width = 2.4f))
}

/**
 * Electric Cyan Lightning Orb — blasts an entire horizontal row on impact!
 */
private fun DrawScope.drawLightningOrb(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val pulse = 0.5f + 0.5f * sin(animTime * 11f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x9938E8FF).copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius * (1.35f + 0.2f * pulse)
        ),
        radius = radius * (1.35f + 0.2f * pulse),
        center = center
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFD6FFFF), Color(0xFF1CC5FF), Color(0xFF0A43A8)),
            center = Offset(center.x - radius * 0.22f, center.y - radius * 0.25f),
            radius = radius * 1.25f
        ),
        radius = radius,
        center = center,
        alpha = alpha
    )
    // Zig-zag electric bolt emblem
    val bolt = Path().apply {
        moveTo(center.x + radius * 0.14f, center.y - radius * 0.58f)
        lineTo(center.x - radius * 0.30f, center.y + radius * 0.05f)
        lineTo(center.x + radius * 0.04f, center.y + radius * 0.05f)
        lineTo(center.x - radius * 0.16f, center.y + radius * 0.60f)
        lineTo(center.x + radius * 0.34f, center.y - radius * 0.06f)
        lineTo(center.x - radius * 0.02f, center.y - radius * 0.06f)
        close()
    }
    drawPath(bolt, color = Color(0xFFFFF176).copy(alpha = alpha))
    drawPath(bolt, color = Color.White.copy(alpha = 0.9f * alpha), style = Stroke(width = 1.8f, join = StrokeJoin.Round))
    drawCircle(Color(0xFFA8F8FF).copy(alpha = alpha), radius - 1.2f, center, style = Stroke(width = 2.4f))
}

/**
 * Adorable glowing Golden Star-Pet trapped inside a crystal rescue bubble!
 */
private fun DrawScope.drawRescuePetBubble(center: Offset, radius: Float, alpha: Float, animTime: Float) {
    val bob = sin(animTime * 4.2f) * radius * 0.08f
    val petC = Offset(center.x, center.y + bob)

    // Warm golden halo so rescue targets pop instantly on any background
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x88FFE66D).copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = radius * 1.38f
        ),
        radius = radius * 1.38f,
        center = center
    )

    // Outer translucent pastel crystal bubble
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0x40FFFFFF).copy(alpha = alpha),
                0.70f to Color(0x66FF9EEB).copy(alpha = alpha),
                0.95f to Color(0xCCFFE066).copy(alpha = alpha),
                1.0f to Color(0xEEFFFFFF).copy(alpha = alpha)
            ),
            center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
            radius = radius * 1.05f
        ),
        radius = radius,
        center = center
    )

    // Cute Star-Kitten mascot ears & round golden face
    val earL = Path().apply {
        moveTo(petC.x - radius * 0.42f, petC.y - radius * 0.14f)
        lineTo(petC.x - radius * 0.34f, petC.y - radius * 0.56f)
        lineTo(petC.x - radius * 0.08f, petC.y - radius * 0.32f)
        close()
    }
    val earR = Path().apply {
        moveTo(petC.x + radius * 0.42f, petC.y - radius * 0.14f)
        lineTo(petC.x + radius * 0.34f, petC.y - radius * 0.56f)
        lineTo(petC.x + radius * 0.08f, petC.y - radius * 0.32f)
        close()
    }
    drawPath(earL, color = Color(0xFFFFCA28).copy(alpha = alpha))
    drawPath(earR, color = Color(0xFFFFCA28).copy(alpha = alpha))

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFFF8F00)),
            center = Offset(petC.x - radius * 0.12f, petC.y - radius * 0.12f),
            radius = radius * 0.65f
        ),
        radius = radius * 0.48f,
        center = Offset(petC.x, petC.y + radius * 0.06f),
        alpha = alpha
    )
    // Sparkling dark eyes + white catchlights + rosy cheeks
    drawCircle(Color(0xFF231942).copy(alpha = alpha), radius * 0.09f, Offset(petC.x - radius * 0.17f, petC.y + radius * 0.02f))
    drawCircle(Color(0xFF231942).copy(alpha = alpha), radius * 0.09f, Offset(petC.x + radius * 0.17f, petC.y + radius * 0.02f))
    drawCircle(Color.White.copy(alpha = alpha), radius * 0.038f, Offset(petC.x - radius * 0.19f, petC.y - radius * 0.01f))
    drawCircle(Color.White.copy(alpha = alpha), radius * 0.038f, Offset(petC.x + radius * 0.15f, petC.y - radius * 0.01f))
    drawCircle(Color(0xFFFF70A6).copy(alpha = 0.72f * alpha), radius * 0.08f, Offset(petC.x - radius * 0.28f, petC.y + radius * 0.14f))
    drawCircle(Color(0xFFFF70A6).copy(alpha = 0.72f * alpha), radius * 0.08f, Offset(petC.x + radius * 0.28f, petC.y + radius * 0.14f))

    // Outer glass sheen
    drawCircle(Color(0xEEFFF59D).copy(alpha = alpha), radius - 1.4f, center, style = Stroke(width = 2.6f))
    drawArc(
        color = Color.White.copy(alpha = 0.90f * alpha),
        startAngle = 210f,
        sweepAngle = 64f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.78f, center.y - radius * 0.78f),
        size = Size(radius * 1.56f, radius * 1.56f),
        style = Stroke(width = radius * 0.14f, cap = StrokeCap.Round)
    )
}

/**
 * Crackling full-width horizontal Lightning Arc VFX when a Lightning row-clear triggers!
 */
fun DrawScope.drawLightningRowArc(
    leftX: Float,
    rightX: Float,
    rowY: Float,
    life: Float,
    animTime: Float
) {
    val segments = 14
    val stepX = (rightX - leftX) / segments
    val jitterAmp = 18f * life
    val path = Path().apply {
        moveTo(leftX, rowY)
        for (i in 1 until segments) {
            val px = leftX + i * stepX
            val py = rowY + sin(animTime * 48f + i * 2.3f) * jitterAmp * (if (i % 2 == 0) 1f else -1f)
            lineTo(px, py)
        }
        lineTo(rightX, rowY)
    }
    drawPath(path, color = Color(0xFF38E8FF).copy(alpha = 0.48f * life), style = Stroke(width = 22f * life, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color = Color(0xFFFFF59D).copy(alpha = 0.85f * life), style = Stroke(width = 9f * life, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, color = Color.White.copy(alpha = life), style = Stroke(width = 4f * life, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/**
 * Unlockable Cyber Crystal Cannon cosmetic skin!
 */
fun DrawScope.drawCyberCrystalCannon(
    baseCenter: Offset,
    scaleRadius: Float,
    aimAngleRad: Float,
    recoil: Float,
    currentBubble: BubbleColor,
    nextBubble: BubbleColor,
    activeBooster: ActiveBooster,
    showLoadedBubble: Boolean,
    animTime: Float = 0f,
    skinOverride: BubbleSkin? = null
) {
    val rotationDeg = Math.toDegrees(aimAngleRad.toDouble()).toFloat() + 90f
    val recoilPx = recoil * scaleRadius * 0.40f
    val pulse = 0.55f + 0.45f * sin(animTime * 6f)

    // Glowing holographic base ring
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x9938E8FF), Color(0x3338E8FF), Color.Transparent),
            center = Offset(baseCenter.x, baseCenter.y + scaleRadius * 2.1f),
            radius = scaleRadius * 2.2f
        ),
        topLeft = Offset(baseCenter.x - scaleRadius * 2.0f, baseCenter.y + scaleRadius * 1.55f),
        size = Size(scaleRadius * 4.0f, scaleRadius * 1.1f)
    )

    rotate(degrees = rotationDeg, pivot = baseCenter) {
        val cy = baseCenter.y + recoilPx
        val crystalPath = Path().apply {
            moveTo(baseCenter.x - scaleRadius * 1.15f, cy - scaleRadius * 1.45f)
            lineTo(baseCenter.x + scaleRadius * 1.15f, cy - scaleRadius * 1.45f)
            lineTo(baseCenter.x + scaleRadius * 1.68f, cy + scaleRadius * 0.35f)
            lineTo(baseCenter.x + scaleRadius * 1.10f, cy + scaleRadius * 1.65f)
            lineTo(baseCenter.x - scaleRadius * 1.10f, cy + scaleRadius * 1.65f)
            lineTo(baseCenter.x - scaleRadius * 1.68f, cy + scaleRadius * 0.35f)
            close()
        }
        drawPath(
            crystalPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF0A2463), Color(0xFF1F7AE0), Color(0xFF5AE8FF), Color(0xFF1F7AE0), Color(0xFF0A2463)),
                startX = baseCenter.x - scaleRadius * 1.7f,
                endX = baseCenter.x + scaleRadius * 1.7f
            )
        )
        drawPath(
            crystalPath,
            color = Color(0xFFA8F8FF).copy(alpha = 0.7f + 0.3f * pulse),
            style = Stroke(width = 3.2f, join = StrokeJoin.Round)
        )

        val windowCenter = Offset(baseCenter.x, cy + scaleRadius * 0.50f)
        drawCircle(Color(0xFF071B44), scaleRadius * 0.96f, windowCenter)
        drawCircle(Color(0xFF5AE8FF), scaleRadius * 0.98f, windowCenter, style = Stroke(width = 3f))
        drawGameBubble(
            center = windowCenter,
            radius = scaleRadius * 0.84f,
            color = nextBubble,
            theme = WorldTheme.TWILIGHT_GLACIER,
            animTime = animTime,
            skinOverride = skinOverride
        )

        if (showLoadedBubble) {
            val muzzleCenter = Offset(baseCenter.x, cy - scaleRadius * 1.65f)
            drawGameBubble(
                center = muzzleCenter,
                radius = scaleRadius * 0.98f,
                color = currentBubble,
                theme = WorldTheme.TWILIGHT_GLACIER,
                boosterOverride = activeBooster,
                animTime = animTime,
                skinOverride = skinOverride
            )
        }
    }
}

/**
 * Sculpted metallic-and-gold Cosmic Night Cannon (Page 3) with floor shadow, golden bevels,
 * recessed muzzle cavity, specular highlight pills, and glass-domed next-bubble belly window!
 */
fun DrawScope.drawCosmicCannon(
    baseCenter: Offset,
    scaleRadius: Float,
    aimAngleRad: Float,
    recoil: Float,
    currentBubble: BubbleColor,
    nextBubble: BubbleColor,
    activeBooster: ActiveBooster,
    showLoadedBubble: Boolean,
    animTime: Float = 0f,
    skinOverride: BubbleSkin? = null
) {
    val pedestalTopY = baseCenter.y + scaleRadius * 2.10f

    // 0. Soft contact shadow on the violet tiled deck
    drawOval(
        color = Color(0x66160B4A),
        topLeft = Offset(baseCenter.x - scaleRadius * 1.85f, pedestalTopY + scaleRadius * 0.56f),
        size = Size(scaleRadius * 3.70f, scaleRadius * 0.52f)
    )

    // 1. Sculpted 3-tier golden bronze pedestal stand
    val pedestal = Path().apply {
        moveTo(baseCenter.x - scaleRadius * 0.92f, pedestalTopY)
        lineTo(baseCenter.x + scaleRadius * 0.92f, pedestalTopY)
        lineTo(baseCenter.x + scaleRadius * 1.62f, pedestalTopY + scaleRadius * 0.80f)
        lineTo(baseCenter.x - scaleRadius * 1.62f, pedestalTopY + scaleRadius * 0.80f)
        close()
    }
    drawPath(
        path = pedestal,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFA84C14), GoldMid, GoldBright, GoldMid, Color(0xFF8C3B0C)),
            startX = baseCenter.x - scaleRadius * 1.62f,
            endX = baseCenter.x + scaleRadius * 1.62f
        )
    )
    // Crisp dark bronze underside edge
    drawRect(
        color = Color(0xFF85370C),
        topLeft = Offset(baseCenter.x - scaleRadius * 1.62f, pedestalTopY + scaleRadius * 0.68f),
        size = Size(scaleRadius * 3.24f, scaleRadius * 0.14f)
    )
    // Specular sparkle on pedestal shoulder
    drawCircle(Color.White.copy(alpha = 0.85f), scaleRadius * 0.10f, Offset(baseCenter.x + scaleRadius * 0.88f, pedestalTopY + scaleRadius * 0.14f))

    // Golden pedestal neck
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(GoldDeep, GoldBright, Color(0xFFFFF59D), GoldDeep),
            startX = baseCenter.x - scaleRadius * 0.36f,
            endX = baseCenter.x + scaleRadius * 0.36f
        ),
        topLeft = Offset(baseCenter.x - scaleRadius * 0.36f, baseCenter.y + scaleRadius * 1.52f),
        size = Size(scaleRadius * 0.72f, scaleRadius * 0.62f)
    )

    // 2. Rotating pot-bellied cannon barrel with spring recoil
    val rotationDeg = Math.toDegrees(aimAngleRad.toDouble()).toFloat() + 90f
    val recoilPx = recoil * scaleRadius * 0.42f

    rotate(degrees = rotationDeg, pivot = baseCenter) {
        val cy = baseCenter.y + recoilPx

        val bodyPath = Path().apply {
            moveTo(baseCenter.x - scaleRadius * 1.24f, cy - scaleRadius * 1.24f)
            lineTo(baseCenter.x + scaleRadius * 1.24f, cy - scaleRadius * 1.24f)
            cubicTo(
                baseCenter.x + scaleRadius * 1.32f, cy - scaleRadius * 0.44f,
                baseCenter.x + scaleRadius * 1.88f, cy + scaleRadius * 0.14f,
                baseCenter.x + scaleRadius * 1.68f, cy + scaleRadius * 0.96f
            )
            cubicTo(
                baseCenter.x + scaleRadius * 1.38f, cy + scaleRadius * 1.82f,
                baseCenter.x - scaleRadius * 1.38f, cy + scaleRadius * 1.82f,
                baseCenter.x - scaleRadius * 1.68f, cy + scaleRadius * 0.96f
            )
            cubicTo(
                baseCenter.x - scaleRadius * 1.88f, cy + scaleRadius * 0.14f,
                baseCenter.x - scaleRadius * 1.32f, cy - scaleRadius * 0.44f,
                baseCenter.x - scaleRadius * 1.24f, cy - scaleRadius * 1.24f
            )
            close()
        }
        drawPath(
            path = bodyPath,
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF14111C),
                    0.26f to Color(0xFF2E273B),
                    0.52f to Color(0xFF4B425E),
                    0.78f to Color(0xFF262033),
                    1.0f to Color(0xFF120F1A)
                ),
                startX = baseCenter.x - scaleRadius * 1.75f,
                endX = baseCenter.x + scaleRadius * 1.75f
            )
        )
        drawPath(bodyPath, color = Color(0xFF0A0810), style = Stroke(width = 3.6f))

        // Sculpted golden waist sash with top sheen
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFF394), GoldBright, GoldMid, GoldDeep),
                startY = cy + scaleRadius * 0.34f,
                endY = cy + scaleRadius * 0.96f
            ),
            topLeft = Offset(baseCenter.x - scaleRadius * 1.65f, cy + scaleRadius * 0.36f),
            size = Size(scaleRadius * 3.30f, scaleRadius * 0.58f),
            cornerRadius = CornerRadius(scaleRadius * 0.28f)
        )

        // Metallic brushed-steel rim collar at muzzle
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF2D2838), Color(0xFF8C82A3), Color(0xFF5A526E), Color(0xFF262230)),
                startX = baseCenter.x - scaleRadius * 1.54f,
                endX = baseCenter.x + scaleRadius * 1.54f
            ),
            topLeft = Offset(baseCenter.x - scaleRadius * 1.54f, cy - scaleRadius * 1.66f),
            size = Size(scaleRadius * 3.08f, scaleRadius * 0.64f),
            cornerRadius = CornerRadius(scaleRadius * 0.30f)
        )
        drawRoundRect(
            color = Color(0xFF120E1A),
            topLeft = Offset(baseCenter.x - scaleRadius * 1.54f, cy - scaleRadius * 1.66f),
            size = Size(scaleRadius * 3.08f, scaleRadius * 0.64f),
            cornerRadius = CornerRadius(scaleRadius * 0.30f),
            style = Stroke(width = 3f)
        )
        // Recessed pitch-black muzzle cavity
        drawOval(
            color = Color(0xFF08060D),
            topLeft = Offset(baseCenter.x - scaleRadius * 1.18f, cy - scaleRadius * 1.56f),
            size = Size(scaleRadius * 2.36f, scaleRadius * 0.38f)
        )

        // Signature glossy white cheek specular dots (Pages 3 & 8!)
        drawOval(
            color = Color.White.copy(alpha = 0.88f),
            topLeft = Offset(baseCenter.x + scaleRadius * 1.04f, cy - scaleRadius * 0.38f),
            size = Size(scaleRadius * 0.24f, scaleRadius * 0.36f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.72f),
            radius = scaleRadius * 0.085f,
            center = Offset(baseCenter.x + scaleRadius * 1.24f, cy + scaleRadius * 0.06f)
        )

        // Ornate gold-rimmed circular belly window displaying Next/Reserve bubble
        val windowCenter = Offset(baseCenter.x, cy + scaleRadius * 0.58f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFF59D), GoldBright, GoldMid, GoldDeep),
                center = windowCenter,
                radius = scaleRadius * 1.10f
            ),
            radius = scaleRadius * 1.10f,
            center = windowCenter
        )
        drawCircle(Color(0xFF1B1330), scaleRadius * 0.93f, windowCenter)
        drawGameBubble(
            center = windowCenter,
            radius = scaleRadius * 0.88f,
            color = nextBubble,
            theme = WorldTheme.COSMIC_NIGHT,
            animTime = animTime,
            skinOverride = skinOverride
        )
        // Curved glass dome reflection over the belly window
        drawArc(
            color = Color.White.copy(alpha = 0.55f),
            startAngle = 210f,
            sweepAngle = 72f,
            useCenter = false,
            topLeft = Offset(windowCenter.x - scaleRadius * 0.82f, windowCenter.y - scaleRadius * 0.82f),
            size = Size(scaleRadius * 1.64f, scaleRadius * 1.64f),
            style = Stroke(width = scaleRadius * 0.12f, cap = StrokeCap.Round)
        )

        // Active bubble glowing & poised right at the cannon mouth!
        if (showLoadedBubble) {
            val muzzleCenter = Offset(baseCenter.x, cy - scaleRadius * 1.72f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(currentBubble.colorTriplet().first.copy(alpha = 0.45f), Color.Transparent),
                    center = muzzleCenter,
                    radius = scaleRadius * 1.45f
                ),
                radius = scaleRadius * 1.45f,
                center = muzzleCenter
            )
            drawGameBubble(
                center = muzzleCenter,
                radius = scaleRadius * 0.98f,
                color = currentBubble,
                theme = WorldTheme.COSMIC_NIGHT,
                boosterOverride = activeBooster,
                animTime = animTime,
                skinOverride = skinOverride
            )
        }
    }
}

/**
 * Cheerful carved Winged Wooden Cannon matching Page 4 (Sunny Meadow) with wood grain & wing feathers!
 */
fun DrawScope.drawMeadowWingedCannon(
    baseCenter: Offset,
    scaleRadius: Float,
    aimAngleRad: Float,
    recoil: Float,
    currentBubble: BubbleColor,
    activeBooster: ActiveBooster,
    showLoadedBubble: Boolean,
    animTime: Float = 0f,
    skinOverride: BubbleSkin? = null
) {
    val rotationDeg = Math.toDegrees(aimAngleRad.toDouble()).toFloat() + 90f
    val recoilPx = recoil * scaleRadius * 0.35f
    val wingFlap = sin(animTime * 4f) * 3.5f

    // Grass contact shadow
    drawOval(
        color = Color(0x451D5E14),
        topLeft = Offset(baseCenter.x - scaleRadius * 1.9f, baseCenter.y + scaleRadius * 1.55f),
        size = Size(scaleRadius * 3.8f, scaleRadius * 0.55f)
    )

    rotate(degrees = rotationDeg * 0.55f, pivot = baseCenter) {
        val cy = baseCenter.y + recoilPx

        for (dir in listOf(-1f, 1f)) {
            rotate(degrees = dir * wingFlap, pivot = Offset(baseCenter.x + dir * scaleRadius * 1.2f, cy + scaleRadius * 0.3f)) {
                val wing = Path().apply {
                    moveTo(baseCenter.x + dir * scaleRadius * 1.22f, cy - scaleRadius * 0.16f)
                    cubicTo(
                        baseCenter.x + dir * scaleRadius * 2.58f, cy - scaleRadius * 0.78f,
                        baseCenter.x + dir * scaleRadius * 3.00f, cy + scaleRadius * 0.52f,
                        baseCenter.x + dir * scaleRadius * 2.18f, cy + scaleRadius * 1.38f
                    )
                    cubicTo(
                        baseCenter.x + dir * scaleRadius * 1.82f, cy + scaleRadius * 0.86f,
                        baseCenter.x + dir * scaleRadius * 1.56f, cy + scaleRadius * 1.16f,
                        baseCenter.x + dir * scaleRadius * 1.22f, cy + scaleRadius * 0.86f
                    )
                    close()
                }
                drawPath(
                    path = wing,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFDF9252), WoodPlankBase, WoodPlankDark),
                        startY = cy - scaleRadius * 0.6f,
                        endY = cy + scaleRadius * 1.4f
                    )
                )
                drawPath(wing, color = WoodPlankDark, style = Stroke(width = 3.4f, join = StrokeJoin.Round))
            }
        }

        val potPath = Path().apply {
            moveTo(baseCenter.x - scaleRadius * 0.90f, cy - scaleRadius * 1.56f)
            lineTo(baseCenter.x + scaleRadius * 0.90f, cy - scaleRadius * 1.56f)
            cubicTo(
                baseCenter.x + scaleRadius * 1.88f, cy - scaleRadius * 0.10f,
                baseCenter.x + scaleRadius * 1.98f, cy + scaleRadius * 1.66f,
                baseCenter.x, cy + scaleRadius * 1.80f
            )
            cubicTo(
                baseCenter.x - scaleRadius * 1.98f, cy + scaleRadius * 1.66f,
                baseCenter.x - scaleRadius * 1.88f, cy - scaleRadius * 0.10f,
                baseCenter.x - scaleRadius * 0.90f, cy - scaleRadius * 1.56f
            )
            close()
        }
        drawPath(
            path = potPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFDF9252), WoodPlankBase, WoodPlankDark),
                startY = cy - scaleRadius * 1.5f,
                endY = cy + scaleRadius * 1.8f
            )
        )
        drawPath(potPath, color = WoodPlankDark, style = Stroke(width = 3.8f))

        // Wood muzzle lip
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(GoldDeep, GoldBright, GoldMid, GoldDeep),
                startX = baseCenter.x - scaleRadius * 1.10f,
                endX = baseCenter.x + scaleRadius * 1.10f
            ),
            topLeft = Offset(baseCenter.x - scaleRadius * 1.10f, cy - scaleRadius * 1.82f),
            size = Size(scaleRadius * 2.20f, scaleRadius * 0.44f),
            cornerRadius = CornerRadius(scaleRadius * 0.22f)
        )

        val winCenter = Offset(baseCenter.x, cy + scaleRadius * 0.32f)
        drawCircle(color = Color.White, radius = scaleRadius * 1.18f, center = winCenter)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFEAF4FF), Color(0xFFBBD3E8)), center = winCenter, radius = scaleRadius * 1.04f),
            radius = scaleRadius * 1.04f,
            center = winCenter
        )
        if (showLoadedBubble) {
            drawGameBubble(
                center = winCenter,
                radius = scaleRadius * 0.90f,
                color = currentBubble,
                theme = WorldTheme.SUNNY_MEADOW,
                boosterOverride = activeBooster,
                animTime = animTime,
                skinOverride = skinOverride
            )
        }
    }
}

/**
 * Glossy 5-pointed arcade Star with inner specular facet & crisp stroke (Pages 3, 4, 5, 6).
 */
fun DrawScope.drawGlossyStar(
    center: Offset,
    outerRadius: Float,
    filled: Boolean,
    rotationDeg: Float = 0f
) {
    val innerRadius = outerRadius * 0.48f
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = Math.toRadians((i * 36.0) - 90.0 + rotationDeg)
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawPath(
        path = path,
        color = Color.Black.copy(alpha = 0.30f),
        style = Stroke(width = outerRadius * 0.16f, join = StrokeJoin.Round)
    )

    if (filled) {
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFFFFFAD),
                    0.35f to GoldBright,
                    0.75f to GoldMid,
                    1.0f to GoldDeep
                ),
                startY = center.y - outerRadius,
                endY = center.y + outerRadius
            )
        )
        drawPath(
            path = path,
            color = Color(0xFFFF8F00),
            style = Stroke(width = outerRadius * 0.09f, join = StrokeJoin.Round)
        )
    } else {
        drawPath(
            path = path,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFD0D8E8), Color(0xFF99A4BD), Color(0xFF6B748F)),
                startY = center.y - outerRadius,
                endY = center.y + outerRadius
            )
        )
        drawPath(
            path = path,
            color = Color(0xFF4F5770),
            style = Stroke(width = outerRadius * 0.08f, join = StrokeJoin.Round)
        )
    }
}
