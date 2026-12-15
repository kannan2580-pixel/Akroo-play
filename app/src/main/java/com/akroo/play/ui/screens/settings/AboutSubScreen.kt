package com.akroo.play.ui.screens.settings

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.akroo.play.R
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.MetallicSilver
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.RoyalPurpleGlow
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val versionName = remember {
        try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            "${pInfo.versionName} (Release 2.0)"
        } catch (_: Exception) {
            "2.0.0 (Native Release)"
        }
    }

    var showPrivacyPolicyDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "About AKROO PLAY",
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
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brand Logo & Glow Card
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                RoyalPurple.copy(alpha = 0.28f),
                                AmoledBlack
                            )
                        )
                    )
                    .border(1.5.dp, RoyalPurple.copy(alpha = 0.75f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.akroo_logo),
                    contentDescription = "AKROO PLAY Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(66.dp)
                )
            }

            Text(
                text = "AKROO PLAY",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            )

            Text(
                text = "Your Entertainment. Your Experience.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = LavenderHighlight,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            )

            Text(
                text = "Version $versionName",
                style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tech Architecture Card
            Text(
                text = "ARCHITECTURE & PLATFORM",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.PlayCircle,
                    title = "ExoPlayer Media3 Engine",
                    subtitle = "Hardware-accelerated 10-bit HEVC, VP9, AV1 & AVC",
                    valueText = "v1.5",
                    onClick = {}
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Code,
                    title = "Jetpack Compose & Material 3",
                    subtitle = "100% Kotlin declarative UI architecture",
                    valueText = "Active",
                    onClick = {}
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Security,
                    title = "Offline Security Sandbox",
                    subtitle = "Zero telemetry, zero ads, zero data tracking",
                    valueText = "Secure",
                    onClick = {}
                )
            }

            // Legal & Open Source
            Text(
                text = "LEGAL & LICENSES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                modifier = Modifier.align(Alignment.Start)
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Policy,
                    title = "Privacy Policy",
                    subtitle = "100% offline commitment and data ownership",
                    onClick = { showPrivacyPolicyDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Info,
                    title = "Open Source Libraries",
                    subtitle = "Third-party components and software licenses",
                    onClick = { showLicensesDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPrivacyPolicyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicyDialog = false },
            containerColor = CardDark,
            title = {
                Text(
                    text = "Privacy Policy",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "1. Completely Offline Operation\nAKROO PLAY is engineered to operate 100% locally on your device. The application does not require user accounts, logins, or remote servers.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 18.sp)
                    )
                    Text(
                        text = "2. Zero Tracking & Telemetry\nWe do not collect usage metrics, video names, playback positions, or device identifiers. No data ever leaves your device.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 18.sp)
                    )
                    Text(
                        text = "3. Storage Access\nStorage access permissions are used strictly to index and display your video files and render local thumbnails.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 18.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyPolicyDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = CardDark,
            title = {
                Text(
                    text = "Open Source Licenses",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "• AndroidX Media3 ExoPlayer\nLicensed under Apache License 2.0\nCopyright (C) The Android Open Source Project",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 16.sp)
                    )
                    Text(
                        text = "• Jetpack Compose & Material 3\nLicensed under Apache License 2.0\nCopyright (C) The Android Open Source Project",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 16.sp)
                    )
                    Text(
                        text = "• Kotlinx Coroutines\nLicensed under Apache License 2.0\nCopyright (C) JetBrains s.r.o.",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary, lineHeight = 16.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showLicensesDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple)
                ) {
                    Text("Close", color = Color.White)
                }
            }
        )
    }
}
