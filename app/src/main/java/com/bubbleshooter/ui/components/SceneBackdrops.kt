package com.bubbleshooter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.bubbleshooter.ui.theme.CosmicFloorBottom
import com.bubbleshooter.ui.theme.CosmicFloorGridLine
import com.bubbleshooter.ui.theme.CosmicFloorTop
import com.bubbleshooter.ui.theme.CosmicOceanDeep
import com.bubbleshooter.ui.theme.CosmicSkyHorizon
import com.bubbleshooter.ui.theme.CosmicSkyMid
import com.bubbleshooter.ui.theme.CosmicSkyTop
import com.bubbleshooter.ui.theme.MeadowBushDark
import com.bubbleshooter.ui.theme.MeadowBushLight
import com.bubbleshooter.ui.theme.MeadowGrassBottom
import com.bubbleshooter.ui.theme.MeadowGrassTop
import com.bubbleshooter.ui.theme.MeadowSkyBottom
import com.bubbleshooter.ui.theme.MeadowSkyTop
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusPx: Float,
    val phase: Float,
    val isSparkle: Boolean = false
)

private val cosmicStars = listOf(
    StarSpec(0.06f, 0.05f, 2.2f, 0.0f),
    StarSpec(0.15f, 0.11f, 1.8f, 1.1f),
    StarSpec(0.24f, 0.04f, 3.0f, 2.3f, isSparkle = true),
    StarSpec(0.35f, 0.09f, 2.4f, 0.7f),
    StarSpec(0.47f, 0.03f, 2.0f, 3.5f),
    StarSpec(0.58f, 0.12f, 2.2f, 1.9f),
    StarSpec(0.72f, 0.04f, 3.6f, 4.2f, isSparkle = true),
    StarSpec(0.83f, 0.08f, 2.1f, 2.0f),
    StarSpec(0.93f, 0.14f, 2.8f, 5.0f, isSparkle = true),
    StarSpec(0.11f, 0.22f, 1.9f, 3.1f),
    StarSpec(0.29f, 0.25f, 1.6f, 1.7f),
    StarSpec(0.44f, 0.20f, 2.3f, 4.0f),
    StarSpec(0.66f, 0.23f, 2.5f, 1.5f),
    StarSpec(0.88f, 0.26f, 1.9f, 0.4f),
    StarSpec(0.05f, 0.34f, 2.1f, 2.9f),
    StarSpec(0.52f, 0.30f, 1.7f, 5.4f),
    StarSpec(0.77f, 0.34f, 1.8f, 3.8f),
    StarSpec(0.21f, 0.38f, 1.6f, 0.9f)
)

/**
 * High-craft starry midnight ocean & glossy violet perspective tiled deck matching Pages 1, 2, 3, 5, 6.
 * Features atmospheric horizon bloom, stylized layered night clouds, warm moonlight reflection,
 * rippled deep cobalt sea, and specular-lit perspective floor tiles.
 */
@Composable
fun CosmicNightBackdrop(
    modifier: Modifier = Modifier,
    centerFloorGlowColor: Color = Color(0x5547C8FF)
) {
    val infinite = rememberInfiniteTransition(label = "cosmic_sky")
    val animPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cosmic_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.695f
        val deckTopY = h * 0.842f

        // 1. Rich multi-stop midnight cosmic sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF020624),
                    0.22f to CosmicSkyTop,
                    0.50f to CosmicSkyMid,
                    0.76f to Color(0xFF14369E),
                    1.0f to CosmicSkyHorizon
                ),
                startY = 0f,
                endY = horizonY
            ),
            size = Size(w, horizonY + 4f)
        )

        // Luminous atmospheric dome glow above horizon
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x664D88FF), Color(0x28275CE0), Color.Transparent),
                center = Offset(w * 0.50f, horizonY - h * 0.02f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.50f, horizonY - h * 0.02f)
        )

        // Subtle diagonal shooting star streaks (like Page 1 & 2 sky!)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x389EC5FF), Color.Transparent),
                start = Offset(w * 0.30f, h * 0.08f),
                end = Offset(w * 0.68f, h * 0.16f)
            ),
            start = Offset(w * 0.30f, h * 0.08f),
            end = Offset(w * 0.68f, h * 0.16f),
            strokeWidth = 2.5f,
            cap = StrokeCap.Round
        )
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0x2E9EC5FF), Color.Transparent),
                start = Offset(w * 0.55f, h * 0.05f),
                end = Offset(w * 0.92f, h * 0.14f)
            ),
            start = Offset(w * 0.55f, h * 0.05f),
            end = Offset(w * 0.92f, h * 0.14f),
            strokeWidth = 2f,
            cap = StrokeCap.Round
        )

        // 2. Stylized hand-drawn wispy night clouds (matching Pages 1-2 silhouettes)
        val cloudDrift = sin(animPhase) * w * 0.012f
        drawStyledNightCloud(w * 0.18f + cloudDrift, h * 0.155f, w * 0.42f, h * 0.028f)
        drawStyledNightCloud(w * 0.80f - cloudDrift, h * 0.132f, w * 0.48f, h * 0.032f)
        drawStyledNightCloud(w * 0.52f + cloudDrift * 0.6f, h * 0.185f, w * 0.32f, h * 0.022f)

        // 3. Twinkling stars & 4-point cosmic diamond sparkles
        cosmicStars.forEach { star ->
            val pulse = (sin(animPhase * 1.5f + star.phase) + 1f) * 0.5f
            val alpha = 0.40f + 0.60f * pulse
            val center = Offset(w * star.xFrac, h * star.yFrac)
            drawCircle(
                color = Color(0xFFFFF4CC).copy(alpha = alpha * 0.28f),
                radius = star.radiusPx * 3.8f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = alpha),
                radius = star.radiusPx,
                center = center
            )
            if (star.isSparkle) {
                val ray = star.radiusPx * (3.2f + pulse * 2.2f)
                drawLine(Color.White.copy(alpha = alpha * 0.85f), Offset(center.x - ray, center.y), Offset(center.x + ray, center.y), 1.8f, StrokeCap.Round)
                drawLine(Color.White.copy(alpha = alpha * 0.85f), Offset(center.x, center.y - ray), Offset(center.x, center.y + ray), 1.8f, StrokeCap.Round)
            }
        }

        // 4. Layered distant mountain silhouettes with moonlight rim highlight
        val leftBackMtn = Path().apply {
            moveTo(0f, horizonY)
            lineTo(0f, horizonY - h * 0.028f)
            lineTo(w * 0.07f, horizonY - h * 0.044f)
            lineTo(w * 0.15f, horizonY - h * 0.025f)
            lineTo(w * 0.24f, horizonY - h * 0.034f)
            lineTo(w * 0.35f, horizonY)
            close()
        }
        drawPath(
            leftBackMtn,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1D4D7A), Color(0xFF0A2159)),
                startY = horizonY - h * 0.045f,
                endY = horizonY
            )
        )

        val rightBackMtn = Path().apply {
            moveTo(w * 0.69f, horizonY)
            lineTo(w * 0.78f, horizonY - h * 0.020f)
            lineTo(w * 0.85f, horizonY - h * 0.034f)
            lineTo(w * 0.91f, horizonY - h * 0.024f)
            lineTo(w * 0.96f, horizonY - h * 0.032f)
            lineTo(w, horizonY - h * 0.025f)
            lineTo(w, horizonY)
            close()
        }
        drawPath(
            rightBackMtn,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1A4673), Color(0xFF081D52)),
                startY = horizonY - h * 0.038f,
                endY = horizonY
            )
        )

        // 5. Shimmering deep cobalt ocean water band
        val oceanH = deckTopY - horizonY
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF0A1D78),
                    0.32f to CosmicOceanDeep,
                    0.75f to Color(0xFF040F52),
                    1.0f to Color(0xFF08165C)
                ),
                startY = horizonY,
                endY = deckTopY
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, oceanH + 2f)
        )

        // Horizon water bright line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0x5584B8FF), Color(0x885499FF), Color(0x443B73E0))
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 2.5f
        )

        // Warm subtle golden-amber moonlight reflection on the far left water (just like Page 1-3!)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55FFCA7A), Color(0x20FF9E5E), Color.Transparent),
                center = Offset(w * 0.06f, horizonY + oceanH * 0.42f),
                radius = w * 0.24f
            ),
            topLeft = Offset(-w * 0.14f, horizonY + oceanH * 0.08f),
            size = Size(w * 0.44f, oceanH * 0.70f)
        )

        // Central luminous blue shimmer reflection on ocean
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x664DA6FF), Color(0x252B66E0), Color.Transparent),
                center = Offset(w * 0.50f, horizonY + oceanH * 0.46f),
                radius = w * 0.42f
            ),
            topLeft = Offset(w * 0.12f, horizonY + oceanH * 0.05f),
            size = Size(w * 0.76f, oceanH * 0.85f)
        )

        // Stylized animated horizontal ocean ripple ovals
        val waveShift = sin(animPhase) * w * 0.018f
        val rippleSpecs = listOf(
            Triple(0.05f, 0.20f, 0.34f),
            Triple(0.56f, 0.28f, 0.32f),
            Triple(0.18f, 0.48f, 0.38f),
            Triple(0.64f, 0.55f, 0.28f),
            Triple(0.08f, 0.74f, 0.32f),
            Triple(0.46f, 0.78f, 0.36f)
        )
        rippleSpecs.forEachIndexed { idx, (xf, yf, wf) ->
            val dir = if (idx % 2 == 0) 1f else -1f
            drawOval(
                color = Color(0x382864E6),
                topLeft = Offset(w * xf + waveShift * dir, horizonY + oceanH * yf),
                size = Size(w * wf, oceanH * 0.075f)
            )
            drawOval(
                color = Color(0x22020933),
                topLeft = Offset(w * xf + w * 0.04f - waveShift * dir, horizonY + oceanH * (yf + 0.06f)),
                size = Size(w * wf * 0.75f, oceanH * 0.055f)
            )
        }

        // 6. Glossy Violet-Indigo Perspective Tiled Deck Floor
        val deckH = h - deckTopY
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF5D5CE0),
                    0.35f to CosmicFloorTop,
                    0.78f to CosmicFloorBottom,
                    1.0f to Color(0xFFB374F5)
                ),
                startY = deckTopY,
                endY = h
            ),
            topLeft = Offset(0f, deckTopY),
            size = Size(w, deckH)
        )

        // Glossy specular sheen pools on the tiles (left highlight + center orb/cannon glow!)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x55D4CEFF), Color.Transparent),
                center = Offset(w * 0.14f, deckTopY + deckH * 0.28f),
                radius = w * 0.32f
            ),
            topLeft = Offset(-w * 0.12f, deckTopY),
            size = Size(w * 0.55f, deckH * 0.65f)
        )
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(centerFloorGlowColor, Color.Transparent),
                center = Offset(w * 0.50f, deckTopY + deckH * 0.38f),
                radius = w * 0.38f
            ),
            topLeft = Offset(w * 0.14f, deckTopY),
            size = Size(w * 0.72f, deckH * 0.85f)
        )

        // Perspective tile grid lines with crisp highlight bevels
        val vanishX = w * 0.5f
        val vanishY = deckTopY - h * 0.22f
        val cols = 8
        for (i in -2..cols + 2) {
            val topX = w * (i.toFloat() / cols)
            val dx = topX - vanishX
            val dy = deckTopY - vanishY
            val scale = (h - vanishY) / dy
            val bottomX = vanishX + dx * scale
            // Subtle bright grout highlight beside dark groove
            drawLine(
                color = Color(0x38D5D0FF),
                start = Offset(topX + 2f, deckTopY),
                end = Offset(bottomX + 3f, h),
                strokeWidth = 2f
            )
            drawLine(
                color = CosmicFloorGridLine.copy(alpha = 0.62f),
                start = Offset(topX, deckTopY),
                end = Offset(bottomX, h),
                strokeWidth = 2.4f
            )
        }

        val rowFracs = listOf(0.14f, 0.32f, 0.54f, 0.79f)
        rowFracs.forEach { frac ->
            val y = deckTopY + deckH * frac
            drawLine(
                color = Color(0x38DDD8FF),
                start = Offset(0f, y + 2f),
                end = Offset(w, y + 2f),
                strokeWidth = 2f
            )
            drawLine(
                color = CosmicFloorGridLine.copy(alpha = 0.58f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 2.4f
            )
        }

        // Crisp glowing top edge of the tiled platform
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xAA9C9EFF), Color(0xDDE0E4FF), Color(0xAA9C9EFF))
            ),
            start = Offset(0f, deckTopY),
            end = Offset(w, deckTopY),
            strokeWidth = 3.5f
        )

        // Subtle reflective sparkle droplets on tiles (Page 1 & 2 floor details!)
        val droplets = listOf(
            Triple(0.08f, 0.88f, 7f),
            Triple(0.28f, 0.93f, 5f),
            Triple(0.70f, 0.90f, 6f),
            Triple(0.86f, 0.87f, 8f),
            Triple(0.92f, 0.94f, 5f)
        )
        droplets.forEach { (xf, yf, rx) ->
            drawOval(
                color = Color(0x44FFFFFF),
                topLeft = Offset(w * xf, h * yf),
                size = Size(rx * 2.4f, rx * 0.85f)
            )
        }
    }
}

private fun DrawScope.drawStyledNightCloud(cx: Float, cy: Float, width: Float, height: Float) {
    val body = Path().apply {
        moveTo(cx - width * 0.50f, cy + height * 0.35f)
        cubicTo(
            cx - width * 0.42f, cy - height * 0.45f,
            cx - width * 0.16f, cy - height * 0.30f,
            cx - width * 0.04f, cy - height * 0.85f
        )
        cubicTo(
            cx + width * 0.12f, cy - height * 1.15f,
            cx + width * 0.32f, cy - height * 0.40f,
            cx + width * 0.50f, cy + height * 0.20f
        )
        quadraticTo(cx, cy + height * 0.65f, cx - width * 0.50f, cy + height * 0.35f)
        close()
    }
    drawPath(
        path = body,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x4C284CB5), Color(0x2210246E)),
            startY = cy - height,
            endY = cy + height * 0.6f
        )
    )
}

/**
 * High-craft Sunny Meadow backdrop (Page 4) with drifting storybook clouds, sunlit floating pollen,
 * layered emerald hedgerow bushes with highlights, and rolling sunlit grass foreground.
 */
@Composable
fun SunnyMeadowBackdrop(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "meadow_sky")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meadow_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val grassTopY = h * 0.865f

        // 1. Luminous daytime sky gradient
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF4CC6FF),
                    0.35f to MeadowSkyTop,
                    0.72f to MeadowSkyBottom,
                    1.0f to Color(0xFFEFFFFF)
                ),
                startY = 0f,
                endY = grassTopY
            ),
            size = Size(w, h)
        )

        // Subtle high fluffy background clouds
        val cShift = sin(drift) * w * 0.02f
        drawCircle(Color(0x55FFFFFF), w * 0.14f, Offset(w * 0.15f + cShift, h * 0.36f))
        drawCircle(Color(0x55FFFFFF), w * 0.10f, Offset(w * 0.25f + cShift, h * 0.38f))
        drawCircle(Color(0x55FFFFFF), w * 0.15f, Offset(w * 0.84f - cShift, h * 0.32f))

        // 2. Crisp layered white horizon cloud bank (Page 4)
        val cloudBaseY = h * 0.765f
        val puffs = listOf(
            Triple(0.05f, cloudBaseY - h * 0.015f, w * 0.20f),
            Triple(0.24f, cloudBaseY - h * 0.050f, w * 0.23f),
            Triple(0.46f, cloudBaseY - h * 0.028f, w * 0.20f),
            Triple(0.68f, cloudBaseY - h * 0.056f, w * 0.26f),
            Triple(0.92f, cloudBaseY - h * 0.022f, w * 0.23f)
        )
        puffs.forEach { (xf, cy, r) ->
            drawCircle(color = Color(0xF5FFFFFF), radius = r, center = Offset(w * xf + cShift * 0.35f, cy))
        }
        drawRect(
            color = Color(0xF5FFFFFF),
            topLeft = Offset(0f, cloudBaseY - h * 0.015f),
            size = Size(w, grassTopY - cloudBaseY + h * 0.05f)
        )

        // 3. Drifting sunlit golden pollen sparkles (Page 4!)
        val pollen = listOf(
            Triple(0.14f, 0.70f, 0.0f),
            Triple(0.19f, 0.73f, 1.4f),
            Triple(0.29f, 0.76f, 2.7f),
            Triple(0.64f, 0.71f, 3.8f),
            Triple(0.76f, 0.74f, 5.1f),
            Triple(0.86f, 0.72f, 0.8f)
        )
        pollen.forEachIndexed { idx, (xf, yf, ph) ->
            val bobY = sin(drift + ph) * 10f
            val alpha = 0.45f + 0.45f * ((cos(drift + ph) + 1f) * 0.5f)
            drawCircle(
                color = Color(0xFFFFE566).copy(alpha = alpha),
                radius = if (idx % 2 == 0) 7f else 4.5f,
                center = Offset(w * xf, h * yf + bobY)
            )
        }

        // 4. Layered deep-emerald & sunlit-green scalloped bushes (Page 4!)
        val bushCount = 12
        for (i in 0..bushCount) {
            val bx = w * (i.toFloat() / bushCount)
            val br = w * (0.072f + (i % 3) * 0.018f)
            val by = grassTopY - br * 0.38f + (if (i % 2 == 0) 0f else br * 0.16f)
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(MeadowBushLight, MeadowBushDark),
                    startY = by - br,
                    endY = by + br
                ),
                radius = br,
                center = Offset(bx, by)
            )
            // Tiny sunlit leaf berries/sparkles on bushes
            if (i % 2 == 0) {
                drawCircle(Color(0x99A5FF8A), 4f, Offset(bx - br * 0.25f, by - br * 0.35f))
                drawCircle(Color(0xAAFFFFFF), 3f, Offset(bx + br * 0.22f, by - br * 0.15f))
            }
        }

        // 5. Rolling sunlit grassy foreground hill
        val hillPath = Path().apply {
            moveTo(0f, grassTopY + h * 0.008f)
            quadraticTo(w * 0.5f, grassTopY - h * 0.032f, w, grassTopY + h * 0.008f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = hillPath,
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFFA8F06E),
                    0.22f to MeadowGrassTop,
                    0.75f to MeadowGrassBottom,
                    1.0f to Color(0xFF369128)
                ),
                startY = grassTopY - h * 0.03f,
                endY = h
            )
        )

        // Cute grass blades & tiny white meadow flower (Page 4!)
        val tx = w * 0.35f
        val ty = h * 0.945f
        drawLine(Color(0xFF338C25), Offset(tx, ty), Offset(tx - 12f, ty - 26f), 5.5f, StrokeCap.Round)
        drawLine(Color(0xFF42A832), Offset(tx, ty), Offset(tx + 3f, ty - 30f), 5.5f, StrokeCap.Round)
        drawLine(Color(0xFF338C25), Offset(tx, ty), Offset(tx + 16f, ty - 22f), 5.5f, StrokeCap.Round)

        val fx = w * 0.46f
        val fy = h * 0.965f
        for (p in 0 until 5) {
            val a = p * (2.0 * PI / 5.0)
            drawCircle(Color.White, 4.5f, Offset(fx + (cos(a) * 6f).toFloat(), fy + (sin(a) * 6f).toFloat()))
        }
        drawCircle(Color(0xFFFFD54F), 3.8f, Offset(fx, fy))
    }
}

/**
 * World 3: Twilight Glacier — Aurora Borealis ribbons, icy alpine peaks, falling snow sparkles, and frosted ice deck.
 */
@Composable
fun TwilightGlacierBackdrop(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "glacier_sky")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glacier_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.72f
        val deckY = h * 0.855f

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF04142E),
                    0.35f to Color(0xFF0A2E5C),
                    0.70f to Color(0xFF14598A),
                    1.0f to Color(0xFF39A3C4)
                ),
                startY = 0f,
                endY = horizonY
            ),
            size = Size(w, horizonY + 4f)
        )

        // Shimmering Aurora Borealis ribbons
        val wave = sin(phase) * w * 0.04f
        val aurora1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.24f)
            cubicTo(w * 0.25f + wave, h * 0.10f, w * 0.65f - wave, h * 0.34f, w * 1.1f, h * 0.16f)
            lineTo(w * 1.1f, h * 0.30f)
            cubicTo(w * 0.65f - wave, h * 0.46f, w * 0.25f + wave, h * 0.24f, -w * 0.1f, h * 0.38f)
            close()
        }
        drawPath(
            aurora1,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0x0024F0B5), Color(0x5524F0B5), Color(0x5547C8FF), Color(0x44A970FF), Color(0x00A970FF))
            )
        )

        // Snow-capped crystal glacier peaks
        val peaks = Path().apply {
            moveTo(0f, horizonY)
            lineTo(0f, horizonY - h * 0.07f)
            lineTo(w * 0.16f, horizonY - h * 0.16f)
            lineTo(w * 0.33f, horizonY - h * 0.06f)
            lineTo(w * 0.54f, horizonY - h * 0.19f)
            lineTo(w * 0.72f, horizonY - h * 0.08f)
            lineTo(w * 0.89f, horizonY - h * 0.15f)
            lineTo(w, horizonY - h * 0.08f)
            lineTo(w, horizonY)
            close()
        }
        drawPath(
            peaks,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFDFF7FF), Color(0xFF4CA5D4), Color(0xFF144B7A)),
                startY = horizonY - h * 0.19f,
                endY = horizonY
            )
        )

        // Frozen mirror lake
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1D6A9E), Color(0xFF0E3E69)),
                startY = horizonY,
                endY = deckY
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, deckY - horizonY + 2f)
        )

        // Frosted crystalline ice floor
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF7AD8F5), Color(0xFF3FA3D6), Color(0xFF2777B3)),
                startY = deckY,
                endY = h
            ),
            topLeft = Offset(0f, deckY),
            size = Size(w, h - deckY)
        )
        drawLine(Color(0xEEFFFFFF), Offset(0f, deckY), Offset(w, deckY), strokeWidth = 3.5f)

        // Falling snow sparkles
        for (i in 0 until 18) {
            val sx = ((i * 67 % 100) / 100f) * w + sin(phase + i) * 8f
            val sy = (((i * 43 % 100) / 100f + phase / (2f * PI.toFloat())) % 1f) * horizonY
            drawCircle(Color.White.copy(alpha = 0.65f), radius = if (i % 3 == 0) 3.4f else 2f, center = Offset(sx, sy))
        }
    }
}

/**
 * World 4: Magma Volcano — Ember-lit obsidian sky, glowing caldera ridges, lava river, and volcanic basalt floor.
 */
@Composable
fun MagmaVolcanoBackdrop(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "volcano_sky")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "volcano_phase"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.72f
        val deckY = h * 0.855f
        val pulse = 0.6f + 0.4f * sin(phase)

        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF14051A),
                    0.40f to Color(0xFF330C24),
                    0.75f to Color(0xFF6B181A),
                    1.0f to Color(0xFFB83814)
                ),
                startY = 0f,
                endY = horizonY
            ),
            size = Size(w, horizonY + 4f)
        )

        // Glowing caldera furnace bloom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x99FF8F00).copy(alpha = 0.65f * pulse), Color.Transparent),
                center = Offset(w * 0.5f, horizonY),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.5f, horizonY)
        )

        // Volcanic jagged silhouette ridges
        val volcano = Path().apply {
            moveTo(0f, horizonY)
            lineTo(0f, horizonY - h * 0.08f)
            lineTo(w * 0.22f, horizonY - h * 0.14f)
            lineTo(w * 0.40f, horizonY - h * 0.06f)
            lineTo(w * 0.47f, horizonY - h * 0.16f)
            lineTo(w * 0.54f, horizonY - h * 0.16f)
            lineTo(w * 0.64f, horizonY - h * 0.06f)
            lineTo(w * 0.84f, horizonY - h * 0.13f)
            lineTo(w, horizonY - h * 0.07f)
            lineTo(w, horizonY)
            close()
        }
        drawPath(volcano, color = Color(0xFF240914))

        // Molten lava sea band
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF6D00), Color(0xFFD52A00), Color(0xFF520C0A)),
                startY = horizonY,
                endY = deckY
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, deckY - horizonY + 2f)
        )

        // Obsidian basalt deck floor
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF3E1928), Color(0xFF240E1A), Color(0xFF140710)),
                startY = deckY,
                endY = h
            ),
            topLeft = Offset(0f, deckY),
            size = Size(w, h - deckY)
        )
        drawLine(Color(0xFFFF9100), Offset(0f, deckY), Offset(w, deckY), strokeWidth = 3.5f)

        // Rising glowing fire embers
        for (i in 0 until 16) {
            val ex = ((i * 59 % 100) / 100f) * w + cos(phase + i) * 10f
            val ey = horizonY - ((((i * 37 % 100) / 100f) + phase / (2f * PI.toFloat())) % 1f) * (horizonY * 0.85f)
            drawCircle(Color(0xFFFFD54F).copy(alpha = 0.72f), radius = if (i % 2 == 0) 3.2f else 2f, center = Offset(ex, ey))
        }
    }
}

@Composable
fun WorldBackdrop(
    theme: com.bubbleshooter.game.WorldTheme,
    modifier: Modifier = Modifier
) {
    when (theme) {
        com.bubbleshooter.game.WorldTheme.COSMIC_NIGHT -> CosmicNightBackdrop(modifier = modifier)
        com.bubbleshooter.game.WorldTheme.SUNNY_MEADOW -> SunnyMeadowBackdrop(modifier = modifier)
        com.bubbleshooter.game.WorldTheme.TWILIGHT_GLACIER -> TwilightGlacierBackdrop(modifier = modifier)
        com.bubbleshooter.game.WorldTheme.MAGMA_VOLCANO -> MagmaVolcanoBackdrop(modifier = modifier)
    }
}

