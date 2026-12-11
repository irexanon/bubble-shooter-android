package com.bubbleshooter.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.data.BoosterInventoryType
import com.bubbleshooter.data.MAX_FREE_COINS_PER_DAY
import com.bubbleshooter.data.MAX_LIVES
import com.bubbleshooter.data.PlayerProgressSnapshot
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.components.CosmicNightBackdrop
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldMid
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class PendingPurchase(
    val title: String,
    val description: String,
    val priceLabel: String,
    val onConfirm: () -> Unit
)

@Composable
fun ShopScreen(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onBuyBooster: (BoosterInventoryType, Int, Int, String) -> Boolean,
    onRefillLives: (Int) -> Boolean,
    onBuyUnlimitedLives: (Int, Int) -> Boolean,
    onPurchaseStarterPack: () -> Unit,
    onPurchaseFlashOffer: (Int) -> Boolean,
    onExchangeGemsForCoins: (Int, Int, String) -> Boolean,
    onPurchaseRemoveAds: (Int) -> Boolean,
    onClaimFreeCoins: () -> Unit,
    onOpenDailyReward: () -> Unit,
    onOpenLuckySpin: () -> Unit,
    onUnlockOrEquipCosmetic: (String, String, Int, String) -> Boolean,
    onNotEnoughCoinsFeedback: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var pendingPurchase by remember { mutableStateOf<PendingPurchase?>(null) }
    var freeChestCountdown by remember { mutableIntStateOf(0) }

    LaunchedEffect(freeChestCountdown) {
        if (freeChestCountdown > 0) {
            delay(1000L)
            freeChestCountdown -= 1
            if (freeChestCountdown == 0) {
                onClaimFreeCoins()
            }
        }
    }

    val flashRemSec = ((progress.flashOfferEndsMs - nowMs) / 1000L).coerceAtLeast(0L)
    val flashH = flashRemSec / 3600L
    val flashM = (flashRemSec % 3600L) / 60L
    val flashS = flashRemSec % 60L
    val flashTimerText = "%02d:%02d:%02d".format(flashH, flashM, flashS)

    val effectiveLives = progress.effectiveLives(nowMs)
    val unlimited = progress.isUnlimitedLivesActive(nowMs)
    val freeUsed = progress.freeCoinsUsedToday(nowMs)

    Box(modifier = modifier.fillMaxSize()) {
        CosmicNightBackdrop(modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Color(0x88060B2A)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sticky Top Economy Header (always visible while browsing Shop!)
            Row(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xAA0A1657))
                        .border(1.8.dp, Color(0x8884B8FF), CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("shop_back_button"),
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
                    onClick = {},
                    modifier = Modifier.weight(0.9f)
                )
                EconomyPill(
                    icon = Icons.Filled.MonetizationOn,
                    iconTint = GoldBright,
                    valueText = "${progress.coins}",
                    onClick = {},
                    modifier = Modifier.weight(1f)
                )
                EconomyPill(
                    icon = Icons.Filled.Diamond,
                    iconTint = Color(0xFF42E8FF),
                    valueText = "${progress.gems}",
                    onClick = {},
                    modifier = Modifier.weight(0.85f)
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("shop_scroll_list"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Play Policy Transparent Virtual Currency Notice
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0x66102A66))
                            .border(1.dp, Color(0x6642E87E), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.virtualCurrencyNotice,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA5F3C0)
                            )
                        )
                    }
                }

                // 1. LIMITED-TIME FLASH OFFER WITH LIVE 2H COUNTDOWN
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF8E14C9), Color(0xFFFF2F7A), Color(0xFFFF8F00)))
                            )
                            .border(2.5.dp, Color(0xFFFFF59D), RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.flashOffer,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0x88000000))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Timer, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = flashTimerText,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFFF59D)
                                        )
                                    )
                                }
                            }
                            Text(
                                text = "1,200 Coins + 3x Bomb + 3x Rainbow + 3x Lightning",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FredokaFontFamily,
                                    color = Color(0xFFFFF8E1),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                ShopPriceButton(
                                    label = "15 Gems",
                                    accent = listOf(Color(0xFF42E87E), Color(0xFF158A3A)),
                                    onClick = {
                                        if (progress.gems < 15) {
                                            onNotEnoughCoinsFeedback(strings.notEnoughGems)
                                        } else {
                                            pendingPurchase = PendingPurchase(
                                                title = strings.flashOffer,
                                                description = "Unlock 1,200 Coins, 3x Bomb, 3x Rainbow & 3x Lightning using your earned Gems.",
                                                priceLabel = "15 Gems",
                                                onConfirm = { onPurchaseFlashOffer(15) }
                                            )
                                        }
                                    },
                                    modifier = Modifier.testTag("shop_flash_offer_btn")
                                )
                            }
                        }
                    }
                }

                // 2. ONE-TIME STARTER PACK
                if (!progress.starterPackClaimed) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF1B5EF0), Color(0xFF00B4D8)))
                                )
                                .border(2.5.dp, Color(0xFFA8F8FF), RoundedCornerShape(24.dp))
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    TagBadge(text = "ONE-TIME WELCOME GIFT", bg = Color(0xFFFF3D71))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.starterPack,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = FredokaFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    )
                                    Text(
                                        text = "1,000 Coins • 25 Gems • 10 Power-Ups • 1h Unlimited Lives",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = FredokaFontFamily,
                                            color = Color(0xFFE0F7FF)
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                ShopPriceButton(
                                    label = strings.freeWelcomeGift,
                                    accent = listOf(Color(0xFFFFD54F), Color(0xFFE66A00)),
                                    onClick = {
                                        pendingPurchase = PendingPurchase(
                                            title = strings.starterPack,
                                            description = "Claim your one-time player welcome gift: 1,000 Coins, 25 Gems, 10 Power-Ups & 1 Hour Unlimited Lives!",
                                            priceLabel = strings.freeWelcomeGift,
                                            onConfirm = onPurchaseStarterPack
                                        )
                                    },
                                    modifier = Modifier.testTag("shop_starter_pack_btn")
                                )
                            }
                        }
                    }
                }

                // 3. FREE COINS SECTION (Rewarded Chest + Daily Reward + Spin Shortcuts)
                item {
                    ShopSectionHeader(title = strings.freeCoins)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShopCardRow(
                            icon = Icons.Filled.PlayCircle,
                            iconBg = Color(0xFF1EB980),
                            title = if (freeChestCountdown > 0) "Opening Chest... ${freeChestCountdown}s" else "${strings.watchAdCoins} ($freeUsed/$MAX_FREE_COINS_PER_DAY)",
                            subtitle = "Bonus Chest • Daily limit $MAX_FREE_COINS_PER_DAY/day",
                            buttonLabel = if (freeUsed >= MAX_FREE_COINS_PER_DAY) "DONE" else if (freeChestCountdown > 0) "${freeChestCountdown}s" else "+50",
                            enabled = freeUsed < MAX_FREE_COINS_PER_DAY && freeChestCountdown == 0,
                            onClick = { freeChestCountdown = 3 },
                            modifier = Modifier.testTag("shop_free_coins_btn")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QuickShortcutCard(
                                icon = Icons.Filled.CalendarToday,
                                title = strings.dailyReward,
                                gradient = listOf(Color(0xFFFFB74D), Color(0xFFE65100)),
                                onClick = onOpenDailyReward,
                                modifier = Modifier.weight(1f)
                            )
                            QuickShortcutCard(
                                icon = Icons.Filled.Casino,
                                title = strings.luckySpin,
                                gradient = listOf(Color(0xFFE066FF), Color(0xFF6A1B9A)),
                                onClick = onOpenLuckySpin,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 4. POWER-UPS (SINGLE + DISCOUNTED 3-PACK BUNDLES WITH COINS)
                item {
                    ShopSectionHeader(title = strings.powerUps)
                    Spacer(modifier = Modifier.height(8.dp))
                    val boosters = listOf(
                        Triple(BoosterInventoryType.BOMB, "Bomb Blast", Triple(Icons.Filled.Whatshot, Color(0xFFFF5252), 80)),
                        Triple(BoosterInventoryType.RAINBOW, "Rainbow Orb", Triple(Icons.Filled.AutoAwesome, Color(0xFFE040FB), 90)),
                        Triple(BoosterInventoryType.FIREBALL, "Fireball", Triple(Icons.Filled.LocalFireDepartment, Color(0xFFFF9100), 100)),
                        Triple(BoosterInventoryType.LIGHTNING, "Lightning Row", Triple(Icons.Filled.Bolt, Color(0xFF29B6F6), 110)),
                        Triple(BoosterInventoryType.UNDO, "Undo Move", Triple(Icons.AutoMirrored.Filled.Undo, Color(0xFF66BB6A), 60))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        boosters.forEach { (type, title, meta) ->
                            val (icon, tint, unitCost) = meta
                            val bundleCost = (unitCost * 3 * 0.8f).toInt()
                            val owned = when (type) {
                                BoosterInventoryType.BOMB -> progress.bombCount
                                BoosterInventoryType.RAINBOW -> progress.rainbowCount
                                BoosterInventoryType.FIREBALL -> progress.fireballCount
                                BoosterInventoryType.LIGHTNING -> progress.lightningCount
                                BoosterInventoryType.UNDO -> progress.undoCount
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xAA101B5C))
                                    .border(1.5.dp, Color(0x5584B8FF), RoundedCornerShape(20.dp))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.25f))
                                            .border(2.dp, tint, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(24.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = FredokaFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = "Owned: x$owned",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = FredokaFontFamily,
                                                color = Color(0xFFA8D4FF)
                                            )
                                        )
                                    }
                                    // Buy x1
                                    ShopPriceButton(
                                        label = "x1 • $unitCost",
                                        accent = listOf(Color(0xFFFFD54F), Color(0xFFE67E00)),
                                        onClick = {
                                            if (progress.coins < unitCost) {
                                                onNotEnoughCoinsFeedback(strings.notEnoughCoins)
                                                scope.launch { listState.animateScrollToItem(5) }
                                            } else {
                                                pendingPurchase = PendingPurchase(
                                                    title = "1x $title",
                                                    description = "Add 1 $title to your inventory.",
                                                    priceLabel = "$unitCost Coins",
                                                    onConfirm = { onBuyBooster(type, 1, unitCost, title) }
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("buy_${type.name.lowercase()}_1")
                                    )
                                    // Buy x3 Bundle (20% OFF!)
                                    ShopPriceButton(
                                        label = "x3 • $bundleCost",
                                        accent = listOf(Color(0xFF42E87E), Color(0xFF158A3A)),
                                        onClick = {
                                            if (progress.coins < bundleCost) {
                                                onNotEnoughCoinsFeedback(strings.notEnoughCoins)
                                                scope.launch { listState.animateScrollToItem(5) }
                                            } else {
                                                pendingPurchase = PendingPurchase(
                                                    title = "3x $title (Save 20%)",
                                                    description = "Discounted 3-Pack Bundle!",
                                                    priceLabel = "$bundleCost Coins",
                                                    onConfirm = { onBuyBooster(type, 3, bundleCost, title) }
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("buy_${type.name.lowercase()}_3")
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. LIVES REFILL & UNLIMITED LIVES
                item {
                    ShopSectionHeader(title = strings.livesSection)
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        ShopCardRow(
                            icon = Icons.Filled.Favorite,
                            iconBg = Color(0xFFFF4081),
                            title = strings.refillLives,
                            subtitle = "Instantly restore 5/5 Lives",
                            buttonLabel = "150 Coins",
                            enabled = !unlimited && effectiveLives < MAX_LIVES,
                            onClick = {
                                if (progress.coins < 150) {
                                    onNotEnoughCoinsFeedback(strings.notEnoughCoins)
                                } else {
                                    pendingPurchase = PendingPurchase(
                                        title = strings.refillLives,
                                        description = "Restore all 5 Lives immediately.",
                                        priceLabel = "150 Coins",
                                        onConfirm = { onRefillLives(150) }
                                    )
                                }
                            },
                            modifier = Modifier.testTag("shop_refill_lives_btn")
                        )
                        ShopCardRow(
                            icon = Icons.Filled.AllInclusive,
                            iconBg = Color(0xFF00BCD4),
                            title = "Unlimited Lives (30 min)",
                            subtitle = "Play non-stop for 30 minutes",
                            buttonLabel = "12 Gems",
                            onClick = {
                                if (progress.gems < 12) {
                                    onNotEnoughCoinsFeedback("Not enough Gems!")
                                } else {
                                    pendingPurchase = PendingPurchase(
                                        title = "Unlimited Lives (30m)",
                                        description = "30 minutes of unlimited plays!",
                                        priceLabel = "12 Gems",
                                        onConfirm = { onBuyUnlimitedLives(30, 12) }
                                    )
                                }
                            },
                            modifier = Modifier.testTag("shop_unlimited_30m_btn")
                        )
                        ShopCardRow(
                            icon = Icons.Filled.AllInclusive,
                            iconBg = Color(0xFF7C4DFF),
                            title = "Unlimited Lives (1 Hour)",
                            subtitle = "Best for marathon sessions!",
                            buttonLabel = "20 Gems",
                            onClick = {
                                if (progress.gems < 20) {
                                    onNotEnoughCoinsFeedback("Not enough Gems!")
                                } else {
                                    pendingPurchase = PendingPurchase(
                                        title = "Unlimited Lives (1 Hour)",
                                        description = "60 minutes of unlimited plays!",
                                        priceLabel = "20 Gems",
                                        onConfirm = { onBuyUnlimitedLives(60, 20) }
                                    )
                                }
                            },
                            modifier = Modifier.testTag("shop_unlimited_1h_btn")
                        )
                    }
                }

                // 6. COINS TREASURY (GEM-TO-COIN EXCHANGE) & VIP FOCUS PASS
                item {
                    ShopSectionHeader(title = strings.coinPacks)
                    Spacer(modifier = Modifier.height(8.dp))
                    val packs = listOf(
                        Triple("Small Pouch", "500 Virtual Coins", Triple(500, 5, null as String?)),
                        Triple("Medium Chest", "1,500 Virtual Coins", Triple(1500, 12, "MOST POPULAR")),
                        Triple("Large Vault", "3,800 Virtual Coins", Triple(3800, 25, "+25% BONUS")),
                        Triple("Mega Treasury", "9,000 Virtual Coins", Triple(9000, 50, "BEST VALUE"))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        packs.forEach { (title, desc, meta) ->
                            val (coins, gemCost, badge) = meta
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xAA101B5C))
                                    .border(
                                        width = if (badge != null) 2.dp else 1.5.dp,
                                        color = if (badge == "BEST VALUE") GoldBright else if (badge == "MOST POPULAR") Color(0xFFFF4D8D) else Color(0x5584B8FF),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        if (badge != null) {
                                            TagBadge(
                                                text = badge,
                                                bg = if (badge == "BEST VALUE") Color(0xFFE68A00) else Color(0xFFE91E63)
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                        }
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = FredokaFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        )
                                        Text(
                                            text = desc,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FredokaFontFamily,
                                                color = Color(0xFFFFF59D)
                                            )
                                        )
                                    }
                                    ShopPriceButton(
                                        label = "$gemCost Gems",
                                        accent = listOf(Color(0xFF42E87E), Color(0xFF158A3A)),
                                        onClick = {
                                            if (progress.gems < gemCost) {
                                                onNotEnoughCoinsFeedback(strings.notEnoughGems)
                                            } else {
                                                pendingPurchase = PendingPurchase(
                                                    title = title,
                                                    description = "Exchange $gemCost Gems for $desc.",
                                                    priceLabel = "$gemCost Gems",
                                                    onConfirm = { onExchangeGemsForCoins(gemCost, coins, title) }
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        // VIP Ad-Free Focus Badge (Virtual Gems Unlock)
                        ShopCardRow(
                            icon = Icons.Filled.Block,
                            iconBg = Color(0xFFE53935),
                            title = strings.removeAds,
                            subtitle = if (progress.adsRemoved) "Active — VIP Focus Mode unlocked!" else "Unlock VIP Focus Mode + 300 Bonus Coins using earned Gems",
                            buttonLabel = if (progress.adsRemoved) strings.owned else "20 Gems",
                            enabled = !progress.adsRemoved,
                            onClick = {
                                if (progress.gems < 20) {
                                    onNotEnoughCoinsFeedback(strings.notEnoughGems)
                                } else {
                                    pendingPurchase = PendingPurchase(
                                        title = strings.removeAds,
                                        description = "Unlock VIP Focus Mode + 300 Bonus Coins using 20 Gems.",
                                        priceLabel = "20 Gems",
                                        onConfirm = { onPurchaseRemoveAds(20) }
                                    )
                                }
                            },
                            modifier = Modifier.testTag("shop_remove_ads_btn")
                        )
                    }
                }

                // 7. COSMETICS (BUBBLE SKINS, CANNONS & ARENA THEMES)
                item {
                    ShopSectionHeader(title = strings.cosmetics)
                    Spacer(modifier = Modifier.height(8.dp))
                    val cosmetics = listOf(
                        CosmeticItem("SKIN", "MARBLED", "Cosmic Marbled Bubbles", 0),
                        CosmeticItem("SKIN", "JEWEL", "Crystal Jewel Bubbles", 0),
                        CosmeticItem("SKIN", "NEON", "Neon Pulse Bubbles", 350),
                        CosmeticItem("CANNON", "COSMIC_GOLD", "Royal Gold Cannon", 0),
                        CosmeticItem("CANNON", "WINGED_WOOD", "Meadow Winged Cannon", 0),
                        CosmeticItem("CANNON", "CYBER_CRYSTAL", "Cyber Crystal Cannon", 450),
                        CosmeticItem("THEME", "AUTO", "Auto World Theme", 0),
                        CosmeticItem("THEME", "TWILIGHT_GLACIER", "Aurora Glacier Theme", 300),
                        CosmeticItem("THEME", "MAGMA_VOLCANO", "Magma Volcano Theme", 300)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        cosmetics.forEach { item ->
                            val owned = item.id in progress.unlockedCosmetics || item.cost == 0
                            val equipped = when (item.category) {
                                "SKIN" -> progress.selectedBubbleSkinId == item.id
                                "CANNON" -> progress.selectedCannonId == item.id
                                "THEME" -> progress.selectedThemeId == item.id
                                else -> false
                            }
                            ShopCardRow(
                                icon = if (equipped) Icons.Filled.CheckCircle else Icons.Filled.Palette,
                                iconBg = if (equipped) Color(0xFF2ED964) else Color(0xFF7C4DFF),
                                title = item.label,
                                subtitle = item.category,
                                buttonLabel = when {
                                    equipped -> strings.equipped
                                    owned -> strings.equip
                                    else -> "${item.cost} Coins"
                                },
                                enabled = !equipped,
                                onClick = {
                                    if (!owned && progress.coins < item.cost) {
                                        onNotEnoughCoinsFeedback(strings.notEnoughCoins)
                                    } else if (!owned) {
                                        pendingPurchase = PendingPurchase(
                                            title = item.label,
                                            description = "Unlock and equip ${item.label}.",
                                            priceLabel = "${item.cost} Coins",
                                            onConfirm = { onUnlockOrEquipCosmetic(item.category, item.id, item.cost, item.label) }
                                        )
                                    } else {
                                        onUnlockOrEquipCosmetic(item.category, item.id, 0, item.label)
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        // Purchase Confirmation Popup
        pendingPurchase?.let { purchase ->
            AlertDialog(
                onDismissRequest = { pendingPurchase = null },
                containerColor = Color(0xFF14215E),
                titleContentColor = Color.White,
                textContentColor = Color(0xFFD6EEFF),
                title = {
                    Text(
                        text = "${strings.confirmPurchase}: ${purchase.title}",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = purchase.description, fontFamily = FredokaFontFamily)
                        Text(
                            text = "Price: ${purchase.priceLabel}",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = GoldBright
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            purchase.onConfirm()
                            pendingPurchase = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF28C75A))
                    ) {
                        Text(strings.confirm, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingPurchase = null }) {
                        Text(strings.cancel, color = Color(0xFFA8D4FF), fontFamily = FredokaFontFamily)
                    }
                }
            )
        }
    }
}

private data class CosmeticItem(val category: String, val id: String, val label: String, val cost: Int)

@Composable
private fun ShopSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.titleMedium.copy(
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.ExtraBold,
            color = GoldBright,
            letterSpacing = 1.2.sp
        )
    )
}

@Composable
private fun TagBadge(text: String, bg: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontSize = 10.sp
            )
        )
    }
}

@Composable
private fun ShopPriceButton(
    label: String,
    accent: List<Color>,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled) Brush.verticalGradient(accent)
                else Brush.verticalGradient(listOf(Color(0xFF535D7A), Color(0xFF394159)))
            )
            .border(1.5.dp, Color.White.copy(alpha = if (enabled) 0.78f else 0.3f), RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun ShopCardRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    buttonLabel: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xAA101B5C))
            .border(1.5.dp, Color(0x5584B8FF), RoundedCornerShape(20.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBg.copy(alpha = 0.25f))
                    .border(2.dp, iconBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconBg, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FredokaFontFamily,
                        color = Color(0xFFA8D4FF)
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ShopPriceButton(
                label = buttonLabel,
                accent = listOf(GoldBright, GoldMid),
                enabled = enabled,
                onClick = onClick
            )
        }
    }
}

@Composable
private fun QuickShortcutCard(
    icon: ImageVector,
    title: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(gradient))
            .border(1.8.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
