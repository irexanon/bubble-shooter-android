package com.bubbleshooter.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.data.MAX_LIVES
import com.bubbleshooter.data.PlayerProgressSnapshot
import com.bubbleshooter.game.LevelCatalog
import com.bubbleshooter.game.LevelDefinition
import com.bubbleshooter.game.LevelObjectiveType
import com.bubbleshooter.game.WorldTheme
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.components.WorldBackdrop
import com.bubbleshooter.ui.components.drawGlossyStar
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldDeep
import com.bubbleshooter.ui.theme.GoldMid
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

private sealed class MapRowItem {
    data class WorldBanner(val worldIndex: Int, val theme: WorldTheme, val title: String, val range: String) : MapRowItem()
    data class LevelNode(val level: LevelDefinition, val xFraction: Float, val nextXFraction: Float?) : MapRowItem()
}

/**
 * Candy Crush-style winding vertical S-curve Saga Map across all 120 levels & 4 Worlds!
 */
@Composable
fun LevelsScreen(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onSelectLevel: (Int) -> Unit,
    onOpenShop: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    // Build flat list of 4 World Banners + 120 winding S-curve Level Nodes
    val mapItems = remember(strings) {
        val list = mutableListOf<MapRowItem>()
        val levels = LevelCatalog.allLevels
        fun xForIndex(idx: Int): Float = 0.5f + sin(idx * (PI / 3.2)).toFloat() * 0.29f

        levels.forEachIndexed { idx, level ->
            when (level.levelNumber) {
                1 -> list += MapRowItem.WorldBanner(0, WorldTheme.COSMIC_NIGHT, strings.worldCosmic, "1 - 30")
                31 -> list += MapRowItem.WorldBanner(1, WorldTheme.SUNNY_MEADOW, strings.worldMeadow, "31 - 60")
                61 -> list += MapRowItem.WorldBanner(2, WorldTheme.TWILIGHT_GLACIER, strings.worldGlacier, "61 - 90")
                91 -> list += MapRowItem.WorldBanner(3, WorldTheme.MAGMA_VOLCANO, strings.worldVolcano, "91 - 120")
            }
            val nextLevel = levels.getOrNull(idx + 1)
            val sameWorld = nextLevel != null && nextLevel.theme == level.theme
            list += MapRowItem.LevelNode(
                level = level,
                xFraction = xForIndex(idx),
                nextXFraction = if (sameWorld) xForIndex(idx + 1) else null
            )
        }
        list
    }

    val listState = rememberLazyListState()

    // Auto-scroll smoothly near the player's current unlocked level
    LaunchedEffect(Unit) {
        val targetIndex = mapItems.indexOfFirst {
            it is MapRowItem.LevelNode && it.level.levelNumber == progress.highestUnlockedLevel
        }.coerceAtLeast(0)
        listState.scrollToItem((targetIndex - 2).coerceAtLeast(0))
    }

    // Dynamic ambient backdrop follows whichever World is currently scrolled on screen!
    val currentWorldTheme by remember {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex.coerceIn(0, mapItems.lastIndex)
            when (val item = mapItems[firstIdx]) {
                is MapRowItem.WorldBanner -> item.theme
                is MapRowItem.LevelNode -> item.level.theme
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "map_pulse")
    val activePulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "active_node_pulse"
    )

    val effectiveLives = progress.effectiveLives(nowMs)
    val unlimited = progress.isUnlimitedLivesActive(nowMs)

    Box(modifier = modifier.fillMaxSize()) {
        WorldBackdrop(theme = currentWorldTheme, modifier = Modifier.fillMaxSize())

        // Soft dark readability scrim so the winding path & star badges pop cleanly on bright worlds too
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x38050B2E))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Navigation & Economy Bar
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA08124A))
                        .border(1.8.dp, Color(0x8884B8FF), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("levels_back_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.back,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                EconomyPill(
                    icon = Icons.Filled.Favorite,
                    iconTint = Color(0xFFFF4D7E),
                    valueText = if (unlimited) "∞" else "$effectiveLives/$MAX_LIVES",
                    onClick = onOpenShop,
                    modifier = Modifier.weight(0.9f)
                )

                EconomyPill(
                    icon = Icons.Filled.MonetizationOn,
                    iconTint = GoldBright,
                    valueText = "${progress.coins}",
                    showPlus = true,
                    onClick = onOpenShop,
                    modifier = Modifier.weight(1.1f)
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFE66A00))))
                        .border(1.8.dp, Color(0xFFFFF59D), CircleShape)
                        .clickable(onClick = onOpenShop)
                        .testTag("levels_shop_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = strings.shop,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // World Quick-Jump Tabs (W1..W4)
            Row(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val tabs = listOf(
                    Triple(0, "W1 • 1-30", Color(0xFF2855C9)),
                    Triple(1, "W2 • 31-60", Color(0xFF2FA838)),
                    Triple(2, "W3 • 61-90", Color(0xFF1B8EC2)),
                    Triple(3, "W4 • 91-120", Color(0xFFD84315))
                )
                tabs.forEach { (worldIdx, label, accent) ->
                    val active = currentWorldTheme.ordinal == worldIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) accent else Color(0x8808124A))
                            .border(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) Color(0xFFFFF59D) else Color(0x5584B8FF),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable {
                                val target = mapItems.indexOfFirst {
                                    it is MapRowItem.WorldBanner && it.worldIndex == worldIdx
                                }.coerceAtLeast(0)
                                scope.launch { listState.animateScrollToItem(target) }
                            }
                            .testTag("world_tab_$worldIdx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Winding Vertical S-Curve Saga Path
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("levels_map_list"),
                contentPadding = PaddingValues(top = 8.dp, bottom = 36.dp)
            ) {
                itemsIndexed(mapItems, key = { idx, item ->
                    when (item) {
                        is MapRowItem.WorldBanner -> "world_${item.worldIndex}"
                        is MapRowItem.LevelNode -> "lvl_${item.level.levelNumber}_$idx"
                    }
                }) { _, item ->
                    when (item) {
                        is MapRowItem.WorldBanner -> WorldChapterBanner(item)
                        is MapRowItem.LevelNode -> {
                            val record = progress.levelRecords[item.level.levelNumber]
                            val unlocked = item.level.levelNumber <= progress.highestUnlockedLevel
                            val isCurrent = item.level.levelNumber == progress.highestUnlockedLevel
                            WindingLevelNodeRow(
                                node = item,
                                stars = record?.stars ?: 0,
                                unlocked = unlocked,
                                isCurrent = isCurrent,
                                activePulse = activePulse,
                                onSelect = { onSelectLevel(item.level.levelNumber) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorldChapterBanner(banner: MapRowItem.WorldBanner) {
    val grad = when (banner.theme) {
        WorldTheme.COSMIC_NIGHT -> listOf(Color(0xFF1F3CA6), Color(0xFF4F2B9E))
        WorldTheme.SUNNY_MEADOW -> listOf(Color(0xFF39B54A), Color(0xFF1A7D2E))
        WorldTheme.TWILIGHT_GLACIER -> listOf(Color(0xFF1AA7DB), Color(0xFF115293))
        WorldTheme.MAGMA_VOLCANO -> listOf(Color(0xFFFF6D00), Color(0xFFB71C1C))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.horizontalGradient(grad))
            .border(2.5.dp, GoldBright, RoundedCornerShape(22.dp))
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "WORLD ${banner.worldIndex + 1}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF59D),
                        letterSpacing = 1.2.sp
                    )
                )
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x55000000))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "LVL ${banner.range}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF59D)
                    )
                )
            }
        }
    }
}

@Composable
private fun WindingLevelNodeRow(
    node: MapRowItem.LevelNode,
    stars: Int,
    unlocked: Boolean,
    isCurrent: Boolean,
    activePulse: Float,
    onSelect: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val shakeX = remember { Animatable(0f) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(106.dp)
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Smooth dotted winding trail connecting this node to the next node!
        if (node.nextXFraction != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startX = widthPx * node.xFraction
                val startY = heightPx * 0.50f
                val endX = widthPx * node.nextXFraction
                val endY = heightPx * 1.50f
                val path = Path().apply {
                    moveTo(startX, startY)
                    cubicTo(
                        startX, startY + heightPx * 0.45f,
                        endX, endY - heightPx * 0.45f,
                        endX, endY
                    )
                }
                drawPath(
                    path = path,
                    color = if (unlocked) Color(0x88FFE66D) else Color(0x559AB2DE),
                    style = Stroke(
                        width = 12f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 16f), 0f)
                    )
                )
            }
        }

        val nodeSize = 74.dp
        val xOffsetDp = maxWidth * node.xFraction - (nodeSize / 2)

        Column(
            modifier = Modifier
                .offset(x = xOffsetDp, y = 4.dp)
                .offset { IntOffset(shakeX.value.roundToInt(), 0) }
                .scale(if (isCurrent) activePulse else 1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 3-Star Arc above node
            Canvas(modifier = Modifier.size(width = 68.dp, height = 20.dp)) {
                val r = 9.5f
                drawGlossyStar(Offset(size.width * 0.22f, size.height * 0.68f), r, filled = stars >= 1, rotationDeg = -14f)
                drawGlossyStar(Offset(size.width * 0.50f, size.height * 0.36f), r * 1.15f, filled = stars >= 2)
                drawGlossyStar(Offset(size.width * 0.78f, size.height * 0.68f), r, filled = stars >= 3, rotationDeg = 14f)
            }

            // Glossy Circular Arcade Level Tile
            Box(
                modifier = Modifier
                    .size(nodeSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCurrent -> Brush.verticalGradient(listOf(Color(0xFF54F0FF), Color(0xFF157BFF)))
                            unlocked -> Brush.verticalGradient(listOf(Color(0xFFFFD54F), Color(0xFFE66A00)))
                            else -> Brush.verticalGradient(listOf(Color(0xFF59648A), Color(0xFF313957)))
                        }
                    )
                    .border(
                        width = if (isCurrent) 3.5.dp else 2.5.dp,
                        color = when {
                            isCurrent -> Color.White
                            unlocked -> Color(0xFFFFF59D)
                            else -> Color(0xFF8A94B8)
                        },
                        shape = CircleShape
                    )
                    .clickable {
                        if (unlocked) {
                            onSelect()
                        } else {
                            scope.launch {
                                listOf(-12f, 12f, -8f, 8f, 0f).forEach { target ->
                                    shakeX.animateTo(target, tween(45))
                                }
                            }
                        }
                    }
                    .testTag("level_tile_${node.level.levelNumber}"),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${node.level.levelNumber}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                fontSize = 24.sp
                            )
                        )
                        // Mini goal indicator icon
                        val goalIcon = when (node.level.objectiveType) {
                            LevelObjectiveType.RESCUE_PETS -> Icons.Filled.Pets
                            LevelObjectiveType.CLEAR_TARGETS -> Icons.Filled.Whatshot
                            LevelObjectiveType.SCORE_TARGET -> Icons.Filled.Star
                            LevelObjectiveType.CLEAR_ALL -> null
                        }
                        if (goalIcon != null) {
                            Icon(
                                imageVector = goalIcon,
                                contentDescription = null,
                                tint = Color(0xFFFFF59D),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked",
                            tint = Color(0xFFD6DFF5),
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "${node.level.levelNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB4C0E0),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
