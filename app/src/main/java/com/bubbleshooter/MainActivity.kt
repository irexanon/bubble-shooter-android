package com.bubbleshooter

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bubbleshooter.data.BubbleShooterDatabase
import com.bubbleshooter.data.GameProgressRepository
import com.bubbleshooter.game.ActiveModal
import com.bubbleshooter.game.AppScreen
import com.bubbleshooter.game.GameViewModel
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.i18n.stringsFor
import com.bubbleshooter.ui.screens.DailyMissionsModal
import com.bubbleshooter.ui.screens.DailyRewardModal
import com.bubbleshooter.ui.screens.DeleteDataConfirmModal
import com.bubbleshooter.ui.screens.FirstLaunchPrivacyConsentModal
import com.bubbleshooter.ui.screens.GameplayScreen
import com.bubbleshooter.ui.screens.LeaderboardModal
import com.bubbleshooter.ui.screens.LegalDocType
import com.bubbleshooter.ui.screens.LegalDocumentModal
import com.bubbleshooter.ui.screens.LevelsScreen
import com.bubbleshooter.ui.screens.LuckySpinModal
import com.bubbleshooter.ui.screens.OutOfLivesModal
import com.bubbleshooter.ui.screens.SettingsModal
import com.bubbleshooter.ui.screens.ShopScreen
import com.bubbleshooter.ui.screens.SplashScreen
import com.bubbleshooter.ui.screens.TitleScreen
import com.bubbleshooter.ui.theme.BubbleShooterTheme
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright

class MainActivity : ComponentActivity() {

    private var activeViewModel: GameViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val database = BubbleShooterDatabase.getInstance(applicationContext)
        val repository = GameProgressRepository(database.gameProgressDao())
        val viewModelFactory = GameViewModel.Factory(repository)

        setContent {
            BubbleShooterTheme {
                val gameViewModel: GameViewModel = viewModel(factory = viewModelFactory)
                activeViewModel = gameViewModel
                BubbleShooterApp(viewModel = gameViewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activeViewModel?.onAppResumed()
    }

    override fun onPause() {
        super.onPause()
        activeViewModel?.onAppPaused()
    }
}

@Composable
fun BubbleShooterApp(viewModel: GameViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val gameState by viewModel.gameState.collectAsStateWithLifecycle()
    val activeModal by viewModel.activeModal.collectAsStateWithLifecycle()
    val nowMs by viewModel.nowMs.collectAsStateWithLifecycle()
    val celebrationBanner by viewModel.celebrationBanner.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val appStrings = stringsFor(progress.languageCode)

    // Show First-Launch Privacy & Terms consent gate once after Splash finishes
    LaunchedEffect(currentScreen, progress.isLoaded, progress.privacyAccepted) {
        if (currentScreen == AppScreen.TITLE && progress.isLoaded && !progress.privacyAccepted && activeModal == ActiveModal.NONE) {
            viewModel.openModal(ActiveModal.PRIVACY_CONSENT)
        }
    }

    CompositionLocalProvider(LocalAppStrings provides appStrings) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = currentScreen,
                animationSpec = tween(durationMillis = 240),
                label = "screen_crossfade",
                modifier = Modifier.fillMaxSize()
            ) { screen ->
                when (screen) {
                    AppScreen.SPLASH -> SplashScreen(
                        onFinished = viewModel::finishSplash
                    )

                    AppScreen.TITLE -> TitleScreen(
                        progress = progress,
                        nowMs = nowMs,
                        onQuickPlayClick = { viewModel.startLevel(progress.highestUnlockedLevel) },
                        onLevelsClick = viewModel::openLevelsScreen,
                        onShopClick = { viewModel.openShop(AppScreen.TITLE) },
                        onDailyRewardClick = { viewModel.openModal(ActiveModal.DAILY_REWARD) },
                        onLuckySpinClick = { viewModel.openModal(ActiveModal.LUCKY_SPIN) },
                        onMissionsClick = { viewModel.openModal(ActiveModal.MISSIONS) },
                        onDailyChallengeClick = viewModel::startDailyChallenge,
                        onLeaderboardClick = { viewModel.openModal(ActiveModal.LEADERBOARD) },
                        onSettingsClick = { viewModel.openModal(ActiveModal.SETTINGS) }
                    )

                    AppScreen.LEVELS -> LevelsScreen(
                        progress = progress,
                        nowMs = nowMs,
                        onSelectLevel = viewModel::startLevel,
                        onOpenShop = { viewModel.openShop(AppScreen.LEVELS) },
                        onBack = viewModel::returnToTitle
                    )

                    AppScreen.SHOP -> ShopScreen(
                        progress = progress,
                        nowMs = nowMs,
                        onBuyBooster = viewModel::buyBooster,
                        onRefillLives = viewModel::refillLivesWithCoins,
                        onBuyUnlimitedLives = viewModel::buyUnlimitedLivesWithGems,
                        onPurchaseStarterPack = viewModel::purchaseStarterPack,
                        onPurchaseFlashOffer = viewModel::purchaseFlashOffer,
                        onExchangeGemsForCoins = viewModel::exchangeGemsForCoins,
                        onPurchaseRemoveAds = viewModel::purchaseRemoveAds,
                        onClaimFreeCoins = viewModel::claimFreeRewardedCoins,
                        onOpenDailyReward = { viewModel.openModal(ActiveModal.DAILY_REWARD) },
                        onOpenLuckySpin = { viewModel.openModal(ActiveModal.LUCKY_SPIN) },
                        onUnlockOrEquipCosmetic = viewModel::unlockOrEquipCosmetic,
                        onNotEnoughCoinsFeedback = viewModel::showCelebration,
                        onBack = viewModel::closeShop
                    )

                    AppScreen.GAMEPLAY -> GameplayScreen(
                        state = gameState,
                        progress = progress,
                        onFrameTick = viewModel::advanceFrame,
                        onUpdateAim = viewModel::updateAim,
                        onCancelAim = viewModel::cancelAim,
                        onFireShot = viewModel::fireShot,
                        onSwapBubbles = viewModel::swapBubbles,
                        onUndoMove = viewModel::undoLastMove,
                        onToggleBooster = viewModel::toggleBooster,
                        onBuyExtraMoves = viewModel::buyExtraMovesInGame,
                        onDismissTutorial = { viewModel.advanceOrDismissTutorial(completed = true) },
                        onPause = viewModel::pauseGame,
                        onResume = viewModel::resumeGame,
                        onRestart = viewModel::restartCurrentLevel,
                        onNextLevel = viewModel::startNextLevel,
                        onToggleSound = viewModel::toggleSound,
                        onToggleMusic = viewModel::toggleMusic,
                        onToggleVibration = viewModel::toggleVibration,
                        onReturnHome = viewModel::returnToTitle,
                        onReturnLevels = viewModel::returnToLevels
                    )
                }
            }

            // Global Retention & Utility Modals
            when (activeModal) {
                ActiveModal.DAILY_REWARD -> DailyRewardModal(
                    progress = progress,
                    nowMs = nowMs,
                    onClaim = viewModel::claimDailyLoginReward,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.LUCKY_SPIN -> LuckySpinModal(
                    progress = progress,
                    nowMs = nowMs,
                    onTickSound = viewModel::playWheelTick,
                    onSpinComplete = viewModel::recordWheelSpin,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.MISSIONS -> DailyMissionsModal(
                    missions = progress.dailyMissions,
                    languageCode = progress.languageCode,
                    onClaimMission = viewModel::claimMissionReward,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.LEADERBOARD -> LeaderboardModal(
                    progress = progress,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.SETTINGS -> SettingsModal(
                    progress = progress,
                    onToggleSound = viewModel::toggleSound,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleVibration = viewModel::toggleVibration,
                    onSelectLanguage = viewModel::setLanguage,
                    onOpenPrivacyPolicy = { viewModel.openModal(ActiveModal.PRIVACY_POLICY) },
                    onOpenTerms = { viewModel.openModal(ActiveModal.TERMS_OF_SERVICE) },
                    onOpenAbout = { viewModel.openModal(ActiveModal.ABOUT_APP) },
                    onRateApp = { openPlayStoreRating(context) },
                    onShareApp = { shareGameApp(context) },
                    onContactSupport = {
                        if (!openSupportEmail(context)) {
                            viewModel.showCelebration("Support: irexanon.dev@gmail.com")
                        }
                    },
                    onDeleteAllData = { viewModel.openModal(ActiveModal.DELETE_DATA_CONFIRM) },
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.PRIVACY_CONSENT -> FirstLaunchPrivacyConsentModal(
                    onReadPrivacyPolicy = { viewModel.openModal(ActiveModal.PRIVACY_POLICY) },
                    onReadTerms = { viewModel.openModal(ActiveModal.TERMS_OF_SERVICE) },
                    onAccept = viewModel::acceptPrivacyPolicy
                )

                ActiveModal.PRIVACY_POLICY -> LegalDocumentModal(
                    docType = LegalDocType.PRIVACY_POLICY,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.TERMS_OF_SERVICE -> LegalDocumentModal(
                    docType = LegalDocType.TERMS_OF_SERVICE,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.ABOUT_APP -> LegalDocumentModal(
                    docType = LegalDocType.ABOUT_APP,
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.DELETE_DATA_CONFIRM -> DeleteDataConfirmModal(
                    onConfirmDelete = { viewModel.deleteAllUserData(appStrings.dataDeletedToast) },
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.OUT_OF_LIVES -> OutOfLivesModal(
                    progress = progress,
                    nowMs = nowMs,
                    onRefillLives = {
                        if (!viewModel.refillLivesWithCoins(150)) {
                            viewModel.openShop(currentScreen)
                        }
                    },
                    onBuyUnlimited30m = {
                        if (!viewModel.buyUnlimitedLivesWithGems(30, 12)) {
                            viewModel.openShop(currentScreen)
                        }
                    },
                    onOpenShop = { viewModel.openShop(currentScreen) },
                    onDismiss = viewModel::dismissModal
                )

                ActiveModal.NONE -> Unit
            }

            // Animated Purchase / Reward Success Celebration Toast
            AnimatedVisibility(
                visible = celebrationBanner != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 12.dp, start = 20.dp, end = 20.dp)
            ) {
                celebrationBanner?.let { msg ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF28C75A), Color(0xFF158A3A))))
                            .border(2.dp, GoldBright, RoundedCornerShape(22.dp))
                            .clickable(onClick = viewModel::dismissCelebration)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = msg,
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

private fun openPlayStoreRating(context: Context) {
    val pkg = context.packageName
    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: ActivityNotFoundException) {
            // Ignore gracefully if no browser is installed
        }
    }
}

private fun shareGameApp(context: Context) {
    val pkg = context.packageName
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Bubble Shooter")
        putExtra(
            Intent.EXTRA_TEXT,
            "Play Bubble Shooter — 120 cosmic levels, power-ups & daily challenges! https://play.google.com/store/apps/details?id=$pkg"
        )
    }
    try {
        context.startActivity(
            Intent.createChooser(shareIntent, "Share Bubble Shooter")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    } catch (_: ActivityNotFoundException) {
        // Ignore gracefully
    }
}

private fun openSupportEmail(context: Context): Boolean {
    val subject = Uri.encode("Bubble Shooter Support v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})")
    val body = Uri.encode(
        "Hello Bubble Shooter Support,\n\n" +
            "App Version: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n" +
            "Android Version: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})\n" +
            "Device: ${Build.MANUFACTURER} ${Build.MODEL}\n\n" +
            "My message:\n"
    )
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = Uri.parse("mailto:irexanon.dev@gmail.com?subject=$subject&body=$body")
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    }
}
