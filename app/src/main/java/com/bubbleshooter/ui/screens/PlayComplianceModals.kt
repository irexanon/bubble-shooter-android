package com.bubbleshooter.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bubbleshooter.BuildConfig
import com.bubbleshooter.i18n.LocalAppStrings
import com.bubbleshooter.ui.theme.FredokaFontFamily
import com.bubbleshooter.ui.theme.GoldBright
import com.bubbleshooter.ui.theme.GoldMid

enum class LegalDocType {
    PRIVACY_POLICY,
    TERMS_OF_SERVICE,
    ABOUT_APP
}

@Composable
fun FirstLaunchPrivacyConsentModal(
    onReadPrivacyPolicy: () -> Unit,
    onReadTerms: () -> Unit,
    onAccept: () -> Unit
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD6040824)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1D2F8A), Color(0xFF0D174E))))
                .border(2.5.dp, GoldBright, RoundedCornerShape(28.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF28C75A).copy(alpha = 0.22f))
                    .border(2.dp, Color(0xFF42E87E), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = strings.privacyPolicy,
                    tint = Color(0xFF42E87E),
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.welcomePrivacyTitle,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = GoldBright
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x7709113D))
                    .border(1.2.dp, Color(0x5584B8FF), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = strings.welcomePrivacySummary,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FredokaFontFamily,
                        color = Color(0xFFE3F2FD),
                        lineHeight = 20.sp
                    ),
                    textAlign = TextAlign.Start
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LegalLinkPill(
                    label = strings.privacyPolicy,
                    icon = Icons.Filled.PrivacyTip,
                    onClick = onReadPrivacyPolicy,
                    modifier = Modifier.weight(1f).testTag("consent_read_privacy_btn")
                )
                LegalLinkPill(
                    label = strings.termsOfService,
                    icon = Icons.Filled.Description,
                    onClick = onReadTerms,
                    modifier = Modifier.weight(1f).testTag("consent_read_terms_btn")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF42E87E), Color(0xFF158A3A))))
                    .border(2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(18.dp))
                    .clickable(onClick = onAccept)
                    .testTag("privacy_consent_accept_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.acceptAndPlay,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strings.offlineZeroDataBadge,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = FredokaFontFamily,
                    color = Color(0xFF9AC9FF)
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun LegalLinkPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x6612246E))
            .border(1.2.dp, Color(0x8884B8FF), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(5.dp))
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
fun LegalDocumentModal(
    docType: LegalDocType,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current
    val title = when (docType) {
        LegalDocType.PRIVACY_POLICY -> strings.privacyPolicy
        LegalDocType.TERMS_OF_SERVICE -> strings.termsOfService
        LegalDocType.ABOUT_APP -> strings.aboutApp
    }
    val sections = when (docType) {
        LegalDocType.PRIVACY_POLICY -> privacyPolicySections()
        LegalDocType.TERMS_OF_SERVICE -> termsOfServiceSections()
        LegalDocType.ABOUT_APP -> aboutAppSections()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC8040824))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF1C2D82), Color(0xFF0E1854))))
                .border(2.5.dp, GoldBright, RoundedCornerShape(28.dp))
                .clickable(enabled = false, onClick = {})
                .padding(18.dp)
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
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x55FFFFFF))
                        .clickable(onClick = onDismiss)
                        .testTag("legal_doc_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = strings.back, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0x77080F38))
                    .border(1.dp, Color(0x4484B8FF), RoundedCornerShape(18.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                sections.forEach { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFF59D)
                            )
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = FredokaFontFamily,
                                color = Color(0xFFE3F2FD),
                                lineHeight = 19.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(GoldBright, GoldMid)))
                    .clickable(onClick = onDismiss)
                    .testTag("legal_doc_ok_btn"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = strings.back,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1F1200)
                    )
                )
            }
        }
    }
}

@Composable
fun DeleteDataConfirmModal(
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val strings = LocalAppStrings.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC040824))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .fillMaxWidth(0.90f)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF2B1338), Color(0xFF140A24))))
                .border(2.5.dp, Color(0xFFFF5252), RoundedCornerShape(26.dp))
                .clickable(enabled = false, onClick = {})
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Filled.DeleteForever,
                contentDescription = strings.deleteAllData,
                tint = Color(0xFFFF5252),
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.deleteAllData,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.deleteDataWarning,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FredokaFontFamily,
                    color = Color(0xFFFFCDD2),
                    lineHeight = 20.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2B3B78))
                        .clickable(onClick = onDismiss)
                        .testTag("delete_data_cancel_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.cancel,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFD32F2F))
                        .border(1.5.dp, Color(0xFFFF8A80), RoundedCornerShape(16.dp))
                        .clickable(onClick = onConfirmDelete)
                        .testTag("delete_data_confirm_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = strings.deleteConfirmBtn,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

private fun privacyPolicySections(): List<Pair<String, String>> = listOf(
    "Effective Date & Overview" to
        "Bubble Shooter (v${BuildConfig.VERSION_NAME}, Package: ${BuildConfig.APPLICATION_ID}) respects your privacy. This Privacy Policy explains how information is handled when you play Bubble Shooter on Android.",
    "1. No Personal Data Collection" to
        "Bubble Shooter operates 100% offline. We do not collect, store, transmit, sell, or share any personal information, device identifiers, advertising IDs, precise location, contacts, or account credentials.",
    "2. Local Device Storage Only" to
        "Your game progress (unlocked levels, star ratings, high scores, virtual coins, gems, power-ups, audio toggles, and language preference) is stored exclusively on your device in a private local SQLite/Room database. If Android Auto Backup is enabled on your device, Android may back up this local save file to your personal Google Drive backup.",
    "3. Zero Third-Party Ads or Analytics SDKs" to
        "This release contains no third-party advertising SDKs, no behavioral tracking, and no third-party analytics libraries. All in-game Shop items use virtual in-game Coins and Gems earned through gameplay — no real-money charges occur.",
    "4. Children's Privacy (Families Policy)" to
        "Because Bubble Shooter collects zero personal data and requires no sign-in or network permissions, it is safe for players of all ages.",
    "5. Your Data Deletion Rights" to
        "You can permanently erase all locally stored progress at any time via Settings -> Delete All Progress & Data, or by clearing app storage / uninstalling the app from Android Settings.",
    "6. Contact Us" to
        "For privacy questions or support requests, email: irexanon.dev@gmail.com or open Settings -> Contact Support."
)

private fun termsOfServiceSections(): List<Pair<String, String>> = listOf(
    "1. Acceptance of Terms" to
        "By installing or playing Bubble Shooter, you agree to these Terms of Service. If you do not agree, please uninstall the application.",
    "2. License to Play" to
        "We grant you a personal, non-commercial, revocable, non-transferable license to play Bubble Shooter on compatible Android devices.",
    "3. Virtual Items & Currency" to
        "Coins, Gems, Lives, Power-Ups, and Cosmetic Skins are virtual in-game items earned and spent purely inside Bubble Shooter. Virtual items have no real-world monetary value and cannot be exchanged for real currency.",
    "4. Fair Play & Integrity" to
        "You agree not to reverse engineer, redistribute modified binaries, or misuse the application in violation of applicable laws or Google Play policies.",
    "5. Disclaimer & Updates" to
        "The game is provided \"as is\" without warranties of any kind. We may release updates to improve gameplay, levels, and compatibility."
)

private fun aboutAppSections(): List<Pair<String, String>> = listOf(
    "Bubble Shooter" to
        "Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})\nPackage: ${BuildConfig.APPLICATION_ID}",
    "Copyright & Ownership" to
        "© 2026 Bubble Shooter. All Rights Reserved.\n\nThis application and all its game design, artwork, audio, and source code are proprietary software. Unauthorized copying, redistribution, decompilation, or commercial reuse is strictly prohibited.",
    "Support" to
        "Need help or want to share feedback? Reach us via Settings -> Contact Support or email irexanon.dev@gmail.com."
)
