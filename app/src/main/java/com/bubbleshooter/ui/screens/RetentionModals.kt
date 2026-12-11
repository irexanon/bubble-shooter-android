package com.bubbleshooter.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarRate
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import com.bubbleshooter.BuildConfig
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.data.BoosterInventoryType
import com.bubbleshooter.data.MissionProgress
import com.bubbleshooter.data.PlayerProgressSnapshot
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldMid
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
private fun ArcadeModalShell(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8040824))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF1C2D82), Color(0xFF0E1854)))
                )
                .border(2.5.dp, GoldBright, RoundedCornerShape(28.dp))
                .clickable(enabled = false, onClick = {})
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = GoldBright
                    )
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x55FFFFFF))
                        .clickable(onClick = onDismiss)
                        .testTag("modal_close_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun DailyRewardModal(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onClaim: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val canClaim = progress.canClaimDailyReward(nowMs)
    val rewards = listOf(
        "Day 1" to "100 Coins",
        "Day 2" to "150 C + 2 G",
        "Day 3" to "200 C + Bomb",
        "Day 4" to "250 C + 5 G",
        "Day 5" to "300 C + Orb",
        "Day 6" to "400 C + 8 G",
        "Day 7" to "500 C + 15 G + 4x Boost!"
    )

    ArcadeModalShell(title = strings.dailyReward, onDismiss = onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0..1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0..2) {
                        val idx = row * 3 + col
                        val dayNum = idx + 1
                        val claimed = progress.streakDay >= dayNum
                        val active = canClaim && (progress.streakDay % 7) + 1 == dayNum
                        DayStreakTile(
                            dayLabel = rewards[idx].first,
                            rewardLabel = rewards[idx].second,
                            claimed = claimed,
                            highlighted = active,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            // Day 7 Jackpot banner
            val day7Claimed = progress.streakDay >= 7
            val day7Active = canClaim && (progress.streakDay % 7) + 1 == 7
            DayStreakTile(
                dayLabel = "DAY 7 JACKPOT",
                rewardLabel = rewards[6].second,
                claimed = day7Claimed,
                highlighted = day7Active,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            ModalPrimaryButton(
                label = if (canClaim) strings.claim else strings.claimed,
                enabled = canClaim,
                onClick = onClaim,
                modifier = Modifier.testTag("claim_daily_reward_btn")
            )
        }
    }
}

@Composable
private fun DayStreakTile(
    dayLabel: String,
    rewardLabel: String,
    claimed: Boolean,
    highlighted: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                when {
                    highlighted -> Brush.verticalGradient(listOf(Color(0xFFFFCA28), Color(0xFFE66A00)))
                    claimed -> Brush.verticalGradient(listOf(Color(0xFF28A745), Color(0xFF146628)))
                    else -> Brush.verticalGradient(listOf(Color(0xFF23358F), Color(0xFF152266)))
                }
            )
            .border(
                width = if (highlighted) 2.5.dp else 1.2.dp,
                color = if (highlighted) Color.White else Color(0x6684B8FF),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = dayLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFFFF59D)
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (claimed) "✓ $rewardLabel" else rewardLabel,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 11.sp
            ),
            textAlign = TextAlign.Center
        )
    }
}

private data class WheelSlice(
    val label: String,
    val color: Color,
    val coins: Int = 0,
    val gems: Int = 0,
    val booster: BoosterInventoryType? = null,
    val unlimitedMin: Int = 0
)

private val luckySlices = listOf(
    WheelSlice("100 C", Color(0xFFFF5252), coins = 100),
    WheelSlice("5 Gems", Color(0xFF29B6F6), gems = 5),
    WheelSlice("1x Bomb", Color(0xFFFF9100), booster = BoosterInventoryType.BOMB),
    WheelSlice("250 C", Color(0xFF66BB6A), coins = 250),
    WheelSlice("Rainbow", Color(0xFFAB47BC), booster = BoosterInventoryType.RAINBOW),
    WheelSlice("15m ∞", Color(0xFFEC407A), unlimitedMin = 15),
    WheelSlice("Lightning", Color(0xFF26C6DA), booster = BoosterInventoryType.LIGHTNING),
    WheelSlice("500 C!", Color(0xFFFFCA28), coins = 500)
)

@Composable
fun LuckySpinModal(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onTickSound: () -> Unit,
    onSpinComplete: (Boolean, Int, Int, BoosterInventoryType?, Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val rotation = remember { Animatable(0f) }
    var spinning by remember { mutableStateOf(false) }
    var lastPrizeText by remember { mutableStateOf<String?>(null) }

    val canFree = progress.canFreeSpinToday(nowMs)
    val canGemSpin = progress.gems >= 5

    ArcadeModalShell(title = strings.luckySpin, onDismiss = { if (!spinning) onDismiss() }) {
        Box(
            modifier = Modifier.size(240.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 14.dp)
            ) {
                val r = size.minDimension * 0.46f
                val center = Offset(size.width * 0.5f, size.height * 0.5f)
                val sweep = 360f / luckySlices.size

                rotate(degrees = rotation.value, pivot = center) {
                    luckySlices.forEachIndexed { idx, slice ->
                        val startAngle = idx * sweep - 90f
                        drawArc(
                            color = slice.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f)
                        )
                        drawArc(
                            color = Color.White.copy(alpha = 0.7f),
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = true,
                            topLeft = Offset(center.x - r, center.y - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
                // Outer golden wheel rim + center cap
                drawCircle(GoldBright, r, center, style = Stroke(width = 10f))
                drawCircle(GoldBright, r * 0.22f, center)
                drawCircle(Color.White, r * 0.12f, center)

                // Top golden pointer triangle
                val pointer = Path().apply {
                    moveTo(center.x - 16f, 0f)
                    lineTo(center.x + 16f, 0f)
                    lineTo(center.x, 28f)
                    close()
                }
                drawPath(pointer, color = Color(0xFFFFF59D))
                drawPath(pointer, color = Color(0xFFB34700), style = Stroke(width = 3f))
            }
        }

        // Compact legend row showing the 8 prizes
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = lastPrizeText ?: "Prizes: 100–500 Coins • 5 Gems • Bomb • Rainbow • Lightning • 15m ∞ Lives",
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (lastPrizeText != null) GoldBright else Color(0xFFCDE5FF)
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        ModalPrimaryButton(
            label = when {
                spinning -> "..."
                canFree -> strings.freeSpin
                else -> strings.spinForGems
            },
            enabled = !spinning && (canFree || canGemSpin),
            onClick = {
                spinning = true
                lastPrizeText = null
                val chosenIndex = Random.nextInt(luckySlices.size)
                val sliceAngle = 360f / luckySlices.size
                val targetAngleMod = (360f - (chosenIndex * sliceAngle + sliceAngle * 0.5f)) % 360f
                val spins = 5 * 360f
                val base = rotation.value - (rotation.value % 360f)
                val target = base + spins + targetAngleMod
                scope.launch {
                    onTickSound()
                    rotation.animateTo(
                        targetValue = target,
                        animationSpec = tween(
                            durationMillis = 2800,
                            easing = CubicBezierEasing(0.12f, 0.85f, 0.18f, 1f)
                        )
                    )
                    val won = luckySlices[chosenIndex]
                    lastPrizeText = "Won: ${won.label}!"
                    onSpinComplete(canFree, won.coins, won.gems, won.booster, won.unlimitedMin, won.label)
                    spinning = false
                }
            },
            modifier = Modifier.testTag("lucky_spin_button")
        )
    }
}

@Composable
fun DailyMissionsModal(
    missions: List<MissionProgress>,
    languageCode: String,
    onClaimMission: (MissionProgress) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    ArcadeModalShell(title = strings.missions, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            missions.forEach { mission ->
                val title = if (languageCode == "ur") mission.titleUr else mission.titleEn
                val frac = (mission.current.toFloat() / mission.target.coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x7709113D))
                        .border(1.5.dp, Color(0x5584B8FF), RoundedCornerShape(16.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "${mission.current.coerceAtMost(mission.target)}/${mission.target}  •  +${mission.rewardCoins} C, +${mission.rewardGems} G",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    color = Color(0xFFFFF59D)
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        mission.claimed -> Color(0xFF455A64)
                                        mission.completed -> Color(0xFF28C75A)
                                        else -> Color(0xFF2B3B78)
                                    }
                                )
                                .clickable(enabled = mission.completed && !mission.claimed) {
                                    onClaimMission(mission)
                                }
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    mission.claimed -> strings.claimed
                                    mission.completed -> strings.claim
                                    else -> "${(frac * 100).toInt()}%"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0x55000000))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(frac)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF42E87E))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardModal(
    progress: PlayerProgressSnapshot,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val playerEntry = Triple("You (Star Master)", progress.totalStars, progress.totalScore)
    val leagueEntries = remember(progress.totalStars, progress.totalScore) {
        val rivals = listOf(
            Triple("NovaPop", 142, 185400),
            Triple("Zainab_99", 96, 124200),
            Triple("StarBlaster", 64, 82900),
            Triple("Ali_Gamer", 38, 46500),
            Triple("LunaSpark", 18, 21400),
            Triple("BubblePro", 6, 7800)
        )
        (rivals + playerEntry).sortedByDescending { it.third }
    }

    ArcadeModalShell(title = strings.leaderboard, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            leagueEntries.forEachIndexed { idx, (name, stars, score) ->
                val isPlayer = name.startsWith("You")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isPlayer) Color(0xAA255CE6) else Color(0x6609113D))
                        .border(
                            width = if (isPlayer) 2.dp else 1.dp,
                            color = if (isPlayer) GoldBright else Color(0x4484B8FF),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (idx < 3) GoldBright else Color(0xFFA8D4FF)
                            ),
                            modifier = Modifier.width(34.dp)
                        )
                        Column {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = GoldBright, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "$stars",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FredokaFontFamily,
                                        color = Color(0xFFFFF59D)
                                    )
                                )
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (idx == 0) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = "$score",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsModal(
    progress: PlayerProgressSnapshot,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleVibration: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenAbout: () -> Unit,
    onRateApp: () -> Unit,
    onShareApp: () -> Unit,
    onContactSupport: () -> Unit,
    onDeleteAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    ArcadeModalShell(title = strings.settings, onDismiss = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.76f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingToggleRow(
                icon = Icons.Filled.VolumeUp,
                label = strings.soundFx,
                checked = progress.soundEnabled,
                onToggle = onToggleSound
            )
            SettingToggleRow(
                icon = Icons.Filled.MusicNote,
                label = strings.music,
                checked = progress.musicEnabled,
                onToggle = onToggleMusic
            )
            SettingToggleRow(
                icon = Icons.Filled.Vibration,
                label = strings.vibration,
                checked = progress.vibrationEnabled,
                onToggle = onToggleVibration
            )

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = strings.language,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LanguageChoiceChip(
                    label = "English",
                    selected = progress.languageCode == "en",
                    onClick = { onSelectLanguage("en") },
                    modifier = Modifier.weight(1f).testTag("lang_en_btn")
                )
                LanguageChoiceChip(
                    label = "اردو (Urdu)",
                    selected = progress.languageCode == "ur",
                    onClick = { onSelectLanguage("ur") },
                    modifier = Modifier.weight(1f).testTag("lang_ur_btn")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = strings.legalAndPrivacy,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = GoldBright
                )
            )

            // Rate & Share quick actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsCompactActionChip(
                    icon = Icons.Filled.StarRate,
                    iconTint = GoldBright,
                    label = strings.rateApp,
                    onClick = onRateApp,
                    modifier = Modifier.weight(1f).testTag("settings_rate_app_btn")
                )
                SettingsCompactActionChip(
                    icon = Icons.Filled.Share,
                    iconTint = Color(0xFF42E87E),
                    label = strings.shareApp,
                    onClick = onShareApp,
                    modifier = Modifier.weight(1f).testTag("settings_share_app_btn")
                )
            }

            SettingsActionRow(
                icon = Icons.Filled.PrivacyTip,
                iconTint = Color(0xFF60D8FF),
                label = strings.privacyPolicy,
                onClick = onOpenPrivacyPolicy,
                modifier = Modifier.testTag("settings_privacy_btn")
            )
            SettingsActionRow(
                icon = Icons.Filled.Description,
                iconTint = Color(0xFFA8D4FF),
                label = strings.termsOfService,
                onClick = onOpenTerms,
                modifier = Modifier.testTag("settings_terms_btn")
            )
            SettingsActionRow(
                icon = Icons.Filled.Email,
                iconTint = Color(0xFFFFD54F),
                label = strings.contactSupport,
                onClick = onContactSupport,
                modifier = Modifier.testTag("settings_support_btn")
            )
            SettingsActionRow(
                icon = Icons.Filled.Info,
                iconTint = Color(0xFFCE93D8),
                label = strings.aboutApp,
                onClick = onOpenAbout,
                modifier = Modifier.testTag("settings_about_btn")
            )
            SettingsActionRow(
                icon = Icons.Filled.DeleteForever,
                iconTint = Color(0xFFFF6B6B),
                label = strings.deleteAllData,
                isDestructive = true,
                onClick = onDeleteAllData,
                modifier = Modifier.testTag("settings_delete_data_btn")
            )

            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0x44060B2A))
                    .padding(vertical = 8.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Bubble Shooter v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFCDE5FF)
                    )
                )
                Text(
                    text = strings.offlineZeroDataBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FredokaFontFamily,
                        color = Color(0xFF81C784)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SettingsCompactActionChip(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x6609113D))
            .border(1.2.dp, Color(0x5584B8FF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 11.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isDestructive) Color(0x44B71C1C) else Color(0x6609113D))
            .border(
                width = 1.dp,
                color = if (isDestructive) Color(0x88FF5252) else Color(0x4484B8FF),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (isDestructive) Color(0xFFFFCDD2) else Color.White
            )
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x6609113D))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color(0xFF60D8FF), modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF28C75A)
            )
        )
    }
}

@Composable
private fun LanguageChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF28C75A) else Color(0x6609113D))
            .border(
                width = if (selected) 2.dp else 1.2.dp,
                color = if (selected) Color.White else Color(0x5584B8FF),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )
        )
    }
}

@Composable
fun OutOfLivesModal(
    progress: PlayerProgressSnapshot,
    nowMs: Long,
    onRefillLives: () -> Unit,
    onBuyUnlimited30m: () -> Unit,
    onOpenShop: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val nextSec = progress.nextLifeCountdownSec(nowMs)
    ArcadeModalShell(title = strings.outOfLives, onDismiss = onDismiss) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = Color(0xFFFF4D7E),
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${strings.nextLifeIn} ${formatMinSec(nextSec)}",
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
        Spacer(modifier = Modifier.height(14.dp))
        ModalPrimaryButton(
            label = "${strings.refillLives} • 150 Coins",
            enabled = true,
            onClick = onRefillLives
        )
        Spacer(modifier = Modifier.height(8.dp))
        ModalPrimaryButton(
            label = "Unlimited 30m • 12 Gems",
            enabled = true,
            onClick = onBuyUnlimited30m
        )
        Spacer(modifier = Modifier.height(8.dp))
        ModalPrimaryButton(
            label = strings.shop,
            enabled = true,
            onClick = onOpenShop
        )
    }
}

@Composable
private fun ModalPrimaryButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (enabled) Brush.verticalGradient(listOf(GoldBright, GoldMid))
                else Brush.verticalGradient(listOf(Color(0xFF535D7A), Color(0xFF394159)))
            )
            .border(2.dp, Color.White.copy(alpha = if (enabled) 0.85f else 0.35f), RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.ExtraBold,
                color = if (enabled) Color(0xFF1F1200) else Color(0xFFB4C0E0)
            )
        )
    }
}
