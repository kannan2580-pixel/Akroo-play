package com.akroo.play.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.StatusSuccess
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val isBgNotificationEnabled by prefs.isBackgroundNotificationEnabledFlow.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AmoledBlack)
            )
        },
        containerColor = AmoledBlack,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section 1: Active Playback Session
            Text(
                text = "MEDIA SESSION CONTROLS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.PlayCircle,
                    title = "Active Media Playback Notification",
                    subtitle = "Show transport controls (Play, Pause, Skip) in Android notification shade while playing in background or PiP",
                    checked = isBgNotificationEnabled,
                    onCheckedChange = { prefs.setBackgroundNotificationEnabled(it) }
                )
            }

            // Section 2: Smart Resume Status
            Text(
                text = "RESUME NOTIFICATIONS STATUS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Zero Resume Popups or Alerts",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Per your preference, Smart Resume notifications are permanently disabled. AKROO PLAY restores playback positions automatically and silently upon opening any video without confirmation popups or notification clutter.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
