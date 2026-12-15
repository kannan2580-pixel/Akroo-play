package com.akroo.play.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerticalAlignBottom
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.RoyalPurpleGlow
import com.akroo.play.ui.theme.SoftGrey
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleStudioSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager

    val fontSizeSp by prefs.subtitleFontSizeSpFlow.collectAsState()
    val fontColorHex by prefs.subtitleFontColorFlow.collectAsState()
    val bgColorHex by prefs.subtitleBackgroundColorFlow.collectAsState()
    val bottomPaddingDp by prefs.subtitleBottomPaddingDpFlow.collectAsState()
    val defaultLanguage by prefs.defaultSubtitleLanguageFlow.collectAsState()

    var showLanguageDialog by remember { mutableStateOf(false) }

    val parsedFontColor = remember(fontColorHex) {
        try {
            Color(android.graphics.Color.parseColor(fontColorHex))
        } catch (_: Exception) {
            Color.White
        }
    }

    val parsedBgColor = remember(bgColorHex) {
        try {
            Color(android.graphics.Color.parseColor(bgColorHex))
        } catch (_: Exception) {
            Color.Black.copy(alpha = 0.5f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Subtitle Studio",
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
            // Live Preview Card
            Text(
                text = "LIVE CINEMATIC PREVIEW",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1E1035),
                                Color(0xFF0F0B18),
                                Color(0xFF050508)
                            )
                        )
                    )
                    .border(1.dp, CardDarkBorder.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                // Top Indicator Pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RoyalPurpleGlow)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "4K HDR Preview Frame",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = LavenderHighlight,
                            fontSize = 10.sp
                        )
                    )
                }

                // Rendered Subtitle Box
                Box(
                    modifier = Modifier
                        .padding(bottom = (bottomPaddingDp / 2).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(parsedBgColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "AKROO PLAY 2.0 — Your Entertainment. Your Experience.",
                        color = parsedFontColor,
                        fontSize = fontSizeSp.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = (fontSizeSp + 6).sp
                    )
                }
            }

            // Section 1: Typography & Size
            Text(
                text = "TEXT SIZE & TYPOGRAPHY",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatSize,
                            contentDescription = null,
                            tint = RoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Subtitle Font Size",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "${fontSizeSp}sp",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = LavenderHighlight,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val sizes = listOf(
                        14 to "Small",
                        18 to "Medium",
                        22 to "Large",
                        26 to "Extra Large"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sizes.forEach { (sp, label) ->
                            val isSelected = fontSizeSp == sp
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) RoyalPurple else CardDarkElevated)
                                    .clickable { prefs.setSubtitleFontSizeSp(sp) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) Color.White else SoftGrey,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Section 2: Colors & Background
            Text(
                text = "COLOR PALETTE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                // Font Color
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Text Color",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val colors = listOf(
                        "#FFFFFF" to "White",
                        "#FFEB3B" to "Yellow",
                        "#00E5FF" to "Cyan",
                        "#76FF03" to "Green"
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        colors.forEach { (hex, name) ->
                            val color = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = fontColorHex.equals(hex, ignoreCase = true)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { prefs.setSubtitleFontColor(hex) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isSelected) 2.5.dp else 1.dp,
                                            color = if (isSelected) RoyalPurple else CardDarkBorder,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) LavenderHighlight else SoftGrey,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                // Background Style
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Background Style",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val backgrounds = listOf(
                        "#00000000" to "None",
                        "#80000000" to "Translucent Black",
                        "#FF000000" to "Solid Black"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        backgrounds.forEach { (hex, label) ->
                            val isSelected = bgColorHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) RoyalPurple else CardDarkElevated)
                                    .clickable { prefs.setSubtitleBackgroundColor(hex) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (isSelected) Color.White else SoftGrey,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // Section 3: Position & Language
            Text(
                text = "LAYOUT & PREFERENCES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.VerticalAlignBottom,
                    title = "Vertical Position",
                    subtitle = "Adjust margin from bottom of player screen",
                    valueText = when (bottomPaddingDp) {
                        32 -> "Raised"
                        48 -> "Elevated"
                        else -> "Standard Bottom"
                    },
                    onClick = {
                        val next = when (bottomPaddingDp) {
                            16 -> 32
                            32 -> 48
                            else -> 16
                        }
                        prefs.setSubtitleBottomPaddingDp(next)
                    }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Language,
                    title = "Default Subtitle Language",
                    subtitle = "Preferred language when multiple tracks exist",
                    valueText = defaultLanguage,
                    onClick = { showLanguageDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Sync,
                    title = "External Subtitle Sync",
                    subtitle = "Supported formats: .SRT, .VTT, .SSA, .ASS with ±15s live sync",
                    valueText = "Ready",
                    onClick = {}
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showLanguageDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = CardDark,
            title = {
                Text(
                    text = "Default Subtitle Language",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val languages = listOf(
                        "All / System",
                        "English",
                        "Spanish",
                        "French",
                        "German",
                        "Japanese",
                        "Chinese",
                        "Hindi"
                    )
                    languages.forEach { lang ->
                        val isSelected = defaultLanguage == lang
                        SettingsActionRow(
                            title = lang,
                            valueText = if (isSelected) "Selected" else null,
                            onClick = {
                                prefs.setDefaultSubtitleLanguage(lang)
                                showLanguageDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}
