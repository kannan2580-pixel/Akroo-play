package com.akroo.play.ui.screens

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.media.MediaRepository
import com.akroo.play.ui.screens.settings.AboutSubScreen
import com.akroo.play.ui.screens.settings.AppearanceSubScreen
import com.akroo.play.ui.screens.settings.AudioStudioSubScreen
import com.akroo.play.ui.screens.settings.GestureControlsSubScreen
import com.akroo.play.ui.screens.settings.NotificationsSubScreen
import com.akroo.play.ui.screens.settings.PlaybackSettingsSubScreen
import com.akroo.play.ui.screens.settings.PrivacySecuritySubScreen
import com.akroo.play.ui.screens.settings.SettingsCategoryCard
import com.akroo.play.ui.screens.settings.SettingsSectionHeader
import com.akroo.play.ui.screens.settings.StorageLibrarySubScreen
import com.akroo.play.ui.screens.settings.SubtitleStudioSubScreen
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

enum class SettingsSubScreen {
    HOME,
    PLAYBACK,
    AUDIO_STUDIO,
    SUBTITLE_STUDIO,
    APPEARANCE,
    GESTURES,
    PRIVACY,
    STORAGE,
    NOTIFICATIONS,
    ABOUT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    mediaRepository: MediaRepository? = null,
    modifier: Modifier = Modifier
) {
    var currentSubScreen by remember { mutableStateOf(SettingsSubScreen.HOME) }

    // Intercept back navigation when in sub-screen to return to Settings Home
    BackHandler(enabled = currentSubScreen != SettingsSubScreen.HOME) {
        currentSubScreen = SettingsSubScreen.HOME
    }

    AnimatedContent(
        targetState = currentSubScreen,
        transitionSpec = {
            if (targetState == SettingsSubScreen.HOME) {
                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            } else {
                (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
            }
        },
        label = "nexus_settings_navigation",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            SettingsSubScreen.HOME -> {
                SettingsHomeScreen(
                    onBackClick = onBackClick,
                    onNavigateTo = { sub -> currentSubScreen = sub }
                )
            }
            SettingsSubScreen.PLAYBACK -> {
                PlaybackSettingsSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.AUDIO_STUDIO -> {
                AudioStudioSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.SUBTITLE_STUDIO -> {
                SubtitleStudioSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.APPEARANCE -> {
                AppearanceSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.GESTURES -> {
                GestureControlsSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.PRIVACY -> {
                PrivacySecuritySubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.STORAGE -> {
                StorageLibrarySubScreen(
                    mediaRepository = mediaRepository,
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.NOTIFICATIONS -> {
                NotificationsSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
            SettingsSubScreen.ABOUT -> {
                AboutSubScreen(
                    onBackClick = { currentSubScreen = SettingsSubScreen.HOME }
                )
            }
        }
    }
}

/**
 * AKROO CONTROL CENTER
 * Redesigned Settings Home with brand header, actual app version badge,
 * organized visual hierarchy, and distinct section groupings.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsHomeScreen(
    onBackClick: () -> Unit,
    onNavigateTo: (SettingsSubScreen) -> Unit
) {
    val context = LocalContext.current
    val appVersion = remember(context) {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            "v${pInfo.versionName}"
        } catch (_: Exception) {
            "v2.0.0"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AKROO",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        color = NexusPrimaryText,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 18.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "CONTROL CENTER",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = NexusSoftLavender,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                            Text(
                                text = "Preferences & Media Engine",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NexusSecondaryText,
                                    fontSize = 11.sp
                                )
                            )
                        }

                        // App Version Badge
                        Box(
                            modifier = Modifier
                                .padding(end = 16.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(NexusElevatedSurface)
                                .border(1.dp, NexusBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = appVersion,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NexusSoftLavender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp
                                )
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NexusPrimaryText
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NexusAmoledBlack)
            )
        },
        containerColor = NexusAmoledBlack
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // ==========================================
            // GROUP 1: PLAYBACK & SOUND ENGINE
            // ==========================================
            SettingsSectionHeader(title = "Playback & Sound Engine")

            // 1. Playback Settings
            SettingsCategoryCard(
                icon = Icons.Rounded.PlayCircle,
                iconTint = NexusRoyalPurple,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.35f), NexusElevatedSurface),
                title = "Playback Settings",
                description = "Default speed, auto-resume, auto-play next, aspect ratio, auto-hide controls",
                onClick = { onNavigateTo(SettingsSubScreen.PLAYBACK) }
            )

            // 2. Audio Studio
            SettingsCategoryCard(
                icon = Icons.Rounded.GraphicEq,
                iconTint = NexusSoftLavender,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.3f), NexusElevatedSurface),
                title = "Audio Studio",
                description = "Volume amplification up to 200%, 5-band equalizer, bass boost & 3D virtualizer",
                badgeText = "200% Boost & EQ",
                onClick = { onNavigateTo(SettingsSubScreen.AUDIO_STUDIO) }
            )

            // 3. Subtitle Studio
            SettingsCategoryCard(
                icon = Icons.Rounded.ClosedCaption,
                iconTint = NexusSoftLavender,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.25f), NexusElevatedSurface),
                title = "Subtitle Studio",
                description = "Font size, custom colors, backgrounds, margin positioning & live 4K preview",
                badgeText = "Live 4K Preview",
                onClick = { onNavigateTo(SettingsSubScreen.SUBTITLE_STUDIO) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ==========================================
            // GROUP 2: LOOK & GESTURES
            // ==========================================
            SettingsSectionHeader(title = "Look & Gestures")

            // 4. Appearance
            SettingsCategoryCard(
                icon = Icons.Rounded.Palette,
                iconTint = NexusSoftLavender,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.3f), NexusElevatedSurface),
                title = "Appearance",
                description = "AMOLED Black, Dark Purple, Black & Silver themes, motion & layout density",
                onClick = { onNavigateTo(SettingsSubScreen.APPEARANCE) }
            )

            // 5. Gesture Controls
            SettingsCategoryCard(
                icon = Icons.Rounded.Gesture,
                iconTint = NexusMetallicSilver,
                iconGradient = listOf(NexusMetallicSilver.copy(alpha = 0.25f), NexusElevatedSurface),
                title = "Gesture Controls",
                description = "Horizontal swipe seek, vertical brightness & volume sliders, double-tap & 2x speed",
                onClick = { onNavigateTo(SettingsSubScreen.GESTURES) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            // ==========================================
            // GROUP 3: SYSTEM & DATA
            // ==========================================
            SettingsSectionHeader(title = "System & Data")

            // 6. Privacy & Security
            SettingsCategoryCard(
                icon = Icons.Rounded.Security,
                iconTint = NexusSoftLavender,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.25f), NexusElevatedSurface),
                title = "Privacy & Security",
                description = "Clear playback history, saved positions, bookmarked favorites & 100% offline security",
                onClick = { onNavigateTo(SettingsSubScreen.PRIVACY) }
            )

            // 7. Storage & Library
            SettingsCategoryCard(
                icon = Icons.Rounded.Storage,
                iconTint = NexusMetallicSilver,
                iconGradient = listOf(NexusMetallicSilver.copy(alpha = 0.25f), NexusElevatedSurface),
                title = "Storage & Library",
                description = "Thumbnail cache usage, cleaning tools, permission status & media rescan",
                onClick = { onNavigateTo(SettingsSubScreen.STORAGE) }
            )

            // 8. Notifications
            SettingsCategoryCard(
                icon = Icons.Rounded.Notifications,
                iconTint = NexusSoftLavender,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.25f), NexusElevatedSurface),
                title = "Notifications",
                description = "Active background playback transport controls & zero resume alert status",
                onClick = { onNavigateTo(SettingsSubScreen.NOTIFICATIONS) }
            )

            // 9. About AKROO PLAY
            SettingsCategoryCard(
                icon = Icons.Rounded.Info,
                iconTint = Color.White,
                iconGradient = listOf(NexusRoyalPurple.copy(alpha = 0.3f), NexusElevatedSurface),
                title = "About AKROO PLAY",
                description = "ExoPlayer Media3 architecture, privacy policy & open-source licenses",
                badgeText = appVersion,
                onClick = { onNavigateTo(SettingsSubScreen.ABOUT) }
            )

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
