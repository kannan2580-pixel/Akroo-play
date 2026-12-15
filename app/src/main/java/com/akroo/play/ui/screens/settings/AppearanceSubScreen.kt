package com.akroo.play.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DensityMedium
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.AppTheme
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.SoftGrey
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val currentTheme by prefs.appThemeFlow.collectAsState()
    val isAnimationsEnabled by prefs.isAnimationsEnabledFlow.collectAsState()
    val isCompactLayout by prefs.isCompactLayoutFlow.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Appearance",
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
            Text(
                text = "CINEMATIC THEMES",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            // Theme Cards
            AppTheme.values().forEach { theme ->
                val isSelected = currentTheme == theme
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { prefs.setAppTheme(theme) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    border = CardDefaults.outlinedCardBorder().copy(
                        brush = androidx.compose.ui.graphics.SolidColor(
                            if (isSelected) RoyalPurple else CardDarkBorder.copy(alpha = 0.5f)
                        )
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Visual Color Preview Dots
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(theme.backgroundColorHex))
                                .border(1.dp, CardDarkBorder, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(theme.primaryColorHex))
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = theme.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = theme.description,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextSecondary,
                                    fontSize = 12.sp
                                )
                            )
                        }

                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active Theme",
                                tint = RoyalPurple,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Section 2: Interface & Layout Preferences
            Text(
                text = "INTERFACE & MOTION",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.Animation,
                    title = "Smooth UI Animations",
                    subtitle = "Card scale springs, page crossfades, and bottom sheet physics",
                    checked = isAnimationsEnabled,
                    onCheckedChange = { prefs.setAnimationsEnabled(it) }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSwitchItem(
                    icon = Icons.Rounded.DensityMedium,
                    title = "Compact Video Density",
                    subtitle = "Display more video items on screen simultaneously",
                    checked = isCompactLayout,
                    onCheckedChange = { prefs.setCompactLayout(it) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
