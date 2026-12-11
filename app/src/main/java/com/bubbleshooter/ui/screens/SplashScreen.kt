package com.bubbleshooter.ui.screens

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.R
import com.bubbleshooter.game.BubbleColor
import com.bubbleshooter.game.SpecialBubbleType
import com.bubbleshooter.game.WorldTheme
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.components.drawGameBubble
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldDeep
import com.bubbleshooter.ui.theme.GoldMid
import com.bubbleshooter.ui.theme.PacificoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1550, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val infinite = rememberInfiniteTransition(label = "splash_orbit")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_angle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_home_backdrop_1796987806032),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66040928))
        )

        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Orbiting glossy marbled bubbles around a Rainbow centerpiece
            Canvas(modifier = Modifier.size(168.dp)) {
                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                val orbitR = size.minDimension * 0.36f
                val colors = listOf(
                    BubbleColor.BLUE,
                    BubbleColor.PINK,
                    BubbleColor.ORANGE,
                    BubbleColor.GREEN,
                    BubbleColor.PURPLE
                )
                colors.forEachIndexed { idx, col ->
                    val a = orbitAngle + idx * (2f * PI.toFloat() / colors.size)
                    val bx = c.x + cos(a) * orbitR
                    val by = c.y + sin(a) * orbitR
                    drawGameBubble(
                        center = Offset(bx, by),
                        radius = size.minDimension * 0.115f,
                        color = col,
                        theme = WorldTheme.COSMIC_NIGHT,
                        animTime = orbitAngle
                    )
                }
                drawGameBubble(
                    center = c,
                    radius = size.minDimension * 0.19f,
                    color = BubbleColor.BLUE,
                    theme = WorldTheme.COSMIC_NIGHT,
                    special = SpecialBubbleType.RAINBOW,
                    animTime = orbitAngle
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Iconic BUBBLE Shooter title
            Box(contentAlignment = Alignment.Center) {
                val base = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 52.sp
                )
                Text(
                    text = "BUBBLE",
                    style = base.copy(color = Color(0xFFB33800), drawStyle = Stroke(width = 14f, join = StrokeJoin.Round)),
                    modifier = Modifier.offset(y = 5.dp)
                )
                Text(
                    text = "BUBBLE",
                    style = base.copy(color = GoldDeep, drawStyle = Stroke(width = 10f, join = StrokeJoin.Round))
                )
                Text(
                    text = "BUBBLE",
                    style = base.copy(
                        brush = Brush.verticalGradient(listOf(Color(0xFFFFFFB5), GoldBright, GoldMid))
                    )
                )
            }
            Text(
                text = "Shooter",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PacificoFontFamily,
                    color = Color.White,
                    fontSize = 36.sp
                ),
                modifier = Modifier.offset(y = (-12).dp)
            )

            Spacer(modifier = Modifier.height(26.dp))

            // Glossy Arcade Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x990A144D))
                    .border(2.dp, Color(0x8860D8FF), RoundedCornerShape(10.dp))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.value.coerceIn(0.06f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2EDBFF), GoldBright, Color(0xFFFF9100))
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.loading,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = FredokaFontFamily,
                    color = Color(0xFFD6EEFF),
                    fontWeight = FontWeight.SemiBold
                )
            )
        }
    }
}
