package com.akroo.play.ui.screens.settings

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.player.AudioEffectManager
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.MetallicSilver
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.RoyalPurpleGlow
import com.akroo.play.ui.theme.SoftGrey
import com.akroo.play.ui.theme.StatusSuccess
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioStudioSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val volPercent = ((currentVol.toFloat() / maxVol.toFloat()) * 100).roundToInt()

    val isVolumeBoostEnabled by prefs.volumeBoostEnabledFlow.collectAsState()
    val volumeBoostGainMb by prefs.volumeBoostGainMbFlow.collectAsState()

    val isEqualizerEnabled by prefs.isEqualizerEnabledFlow.collectAsState()
    val equalizerPreset by prefs.equalizerPresetFlow.collectAsState()
    val bassBoostStrength by prefs.bassBoostStrengthFlow.collectAsState()
    val virtualizerStrength by prefs.virtualizerStrengthFlow.collectAsState()

    val effectManager = remember { AudioEffectManager(context) }
    val presets = remember { effectManager.getPresets() }
    val bands = remember { effectManager.getBands() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Audio Studio",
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
            // Status Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardDarkElevated)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(StatusSuccess)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "System Volume: $volPercent% • Hardware LoudnessEnhancer Active",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = LavenderHighlight,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                )
            }

            // Section 1: Volume Amplification
            Text(
                text = "VOLUME AMPLIFICATION (0–200%)",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Hardware Volume Booster",
                    subtitle = "LoudnessEnhancer DSP effect to amplify quiet audio up to 200%",
                    checked = isVolumeBoostEnabled,
                    onCheckedChange = { prefs.isVolumeBoostEnabled = it }
                )

                if (isVolumeBoostEnabled) {
                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    val boostPercent = 100 + ((volumeBoostGainMb.toFloat() / 1500f) * 100).roundToInt()
                    SettingsSliderItem(
                        icon = Icons.Rounded.Bolt,
                        title = "Amplification Gain",
                        subtitle = "Boost quiet dialogue without digital distortion",
                        value = volumeBoostGainMb.toFloat(),
                        valueRange = 0f..1500f,
                        valueLabel = "${boostPercent}% (+${volumeBoostGainMb / 100} dB)",
                        onValueChange = {
                            prefs.volumeBoostGainMb = it.roundToInt()
                        }
                    )
                }
            }

            // Section 2: Equalizer
            Text(
                text = "5-BAND EQUALIZER",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.Equalizer,
                    title = "Equalizer Audio Processing",
                    subtitle = "Tune frequency balance for speech, movies, and music",
                    checked = isEqualizerEnabled,
                    onCheckedChange = {
                        prefs.setEqualizerEnabled(it)
                        effectManager.setEqualizerEnabled(it)
                    }
                )

                if (isEqualizerEnabled) {
                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    // Presets Row
                    Column(modifier = Modifier.padding(vertical = 10.dp)) {
                        Text(
                            text = "Audio Presets",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(presets) { index, presetName ->
                                val isSelected = equalizerPreset == index
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSelected) RoyalPurple else CardDarkElevated)
                                        .clickable {
                                            prefs.setEqualizerPreset(index)
                                            effectManager.usePreset(index.toShort())
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = presetName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = if (isSelected) Color.White else SoftGrey,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    // Bands
                    bands.forEach { band ->
                        var currentLevel by remember(band.bandIndex) { mutableFloatStateOf(band.currentLevelMb.toFloat()) }
                        val freqLabel = if (band.centerFreqHz >= 1000) "${band.centerFreqHz / 1000} kHz" else "${band.centerFreqHz} Hz"
                        val dbVal = (currentLevel / 100f).roundToInt()
                        val dbLabel = if (dbVal > 0) "+$dbVal dB" else "$dbVal dB"

                        SettingsSliderItem(
                            title = freqLabel,
                            value = currentLevel,
                            valueRange = band.minLevelMb.toFloat()..band.maxLevelMb.toFloat(),
                            valueLabel = dbLabel,
                            onValueChange = { newVal ->
                                currentLevel = newVal
                                effectManager.setBandLevel(band.bandIndex, newVal.toInt().toShort())
                            }
                        )
                    }
                }
            }

            // Section 3: Audio Effects
            Text(
                text = "CINEMATIC ENHANCEMENTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSliderItem(
                    icon = Icons.Rounded.Headphones,
                    title = "Bass Boost",
                    subtitle = "Enhance low-end frequency rumble for action sequences",
                    value = bassBoostStrength.toFloat(),
                    valueRange = 0f..1000f,
                    valueLabel = "${(bassBoostStrength / 10)}%",
                    onValueChange = {
                        val intVal = it.roundToInt()
                        prefs.setBassBoostStrength(intVal)
                        effectManager.setBassBoost(intVal)
                    }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSliderItem(
                    icon = Icons.Rounded.SurroundSound,
                    title = "Virtualizer (3D Surround)",
                    subtitle = "Spatial audio widening for headphone listening",
                    value = virtualizerStrength.toFloat(),
                    valueRange = 0f..1000f,
                    valueLabel = "${(virtualizerStrength / 10)}%",
                    onValueChange = {
                        val intVal = it.roundToInt()
                        prefs.setVirtualizerStrength(intVal)
                        effectManager.setVirtualizer(intVal)
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
