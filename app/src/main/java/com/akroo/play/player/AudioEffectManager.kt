package com.akroo.play.player

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.util.Log

@Suppress("DEPRECATION")
data class EqualizerBandInfo(
    val bandIndex: Short,
    val centerFreqHz: Int,
    val minLevelMb: Short,
    val maxLevelMb: Short,
    var currentLevelMb: Short
)

@Suppress("DEPRECATION")
class AudioEffectManager(private val context: Context) {

    companion object {
        private const val TAG = "AudioEffectManager"
    }

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null

    var isSupported: Boolean = false
        private set

    var currentSessionId: Int = 0
        private set

    fun attachToSession(sessionId: Int, enabled: Boolean, bassStrength: Int, virtStrength: Int) {
        if (sessionId == 0 || sessionId == currentSessionId && equalizer != null) {
            return
        }
        release()
        currentSessionId = sessionId
        try {
            equalizer = Equalizer(0, sessionId).apply {
                this.enabled = enabled
            }
            isSupported = true
        } catch (e: Exception) {
            Log.w(TAG, "Equalizer not supported on session $sessionId: ${e.message}")
            isSupported = false
            equalizer = null
        }

        try {
            bassBoost = BassBoost(0, sessionId).apply {
                this.enabled = bassStrength > 0
                if (strengthSupported) {
                    setStrength(bassStrength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "BassBoost not supported: ${e.message}")
            bassBoost = null
        }

        try {
            virtualizer = Virtualizer(0, sessionId).apply {
                this.enabled = virtStrength > 0
                if (strengthSupported) {
                    setStrength(virtStrength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Virtualizer not supported: ${e.message}")
            virtualizer = null
        }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        try {
            equalizer?.enabled = enabled
        } catch (e: Exception) {
            Log.w(TAG, "Error toggling equalizer: ${e.message}")
        }
    }

    fun getBands(): List<EqualizerBandInfo> {
        val eq = equalizer ?: return getDefaultBands()
        return try {
            val numBands = eq.numberOfBands
            val range = eq.bandLevelRange // [minMb, maxMb]
            val min = range.getOrNull(0) ?: -1000
            val max = range.getOrNull(1) ?: 1000
            (0 until numBands).map { band ->
                val b = band.toShort()
                val freqMilliHz = eq.getCenterFreq(b)
                val freqHz = freqMilliHz / 1000
                val current = eq.getBandLevel(b)
                EqualizerBandInfo(
                    bandIndex = b,
                    centerFreqHz = freqHz,
                    minLevelMb = min,
                    maxLevelMb = max,
                    currentLevelMb = current
                )
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error querying bands: ${e.message}")
            getDefaultBands()
        }
    }

    fun getPresets(): List<String> {
        val eq = equalizer ?: return listOf("Flat", "Classical", "Club", "Dance", "Full Bass", "Full Treble", "Headphones", "Pop", "Rock")
        return try {
            val numPresets = eq.numberOfPresets
            (0 until numPresets).map { eq.getPresetName(it.toShort()) }
        } catch (e: Exception) {
            Log.w(TAG, "Error getting presets: ${e.message}")
            listOf("Flat", "Classical", "Club", "Dance", "Full Bass", "Full Treble", "Headphones", "Pop", "Rock")
        }
    }

    fun usePreset(presetIndex: Short) {
        try {
            equalizer?.usePreset(presetIndex)
        } catch (e: Exception) {
            Log.w(TAG, "Error setting preset $presetIndex: ${e.message}")
        }
    }

    fun setBandLevel(band: Short, levelMb: Short) {
        try {
            equalizer?.setBandLevel(band, levelMb)
        } catch (e: Exception) {
            Log.w(TAG, "Error setting band $band level: ${e.message}")
        }
    }

    fun setBassBoost(strength: Int) {
        try {
            bassBoost?.let {
                it.enabled = strength > 0
                if (it.strengthSupported) {
                    it.setStrength(strength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error setting bass boost: ${e.message}")
        }
    }

    fun setVirtualizer(strength: Int) {
        try {
            virtualizer?.let {
                it.enabled = strength > 0
                if (it.strengthSupported) {
                    it.setStrength(strength.coerceIn(0, 1000).toShort())
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error setting virtualizer: ${e.message}")
        }
    }

    fun release() {
        try {
            equalizer?.enabled = false
            equalizer?.release()
        } catch (_: Exception) {}
        equalizer = null

        try {
            bassBoost?.enabled = false
            bassBoost?.release()
        } catch (_: Exception) {}
        bassBoost = null

        try {
            virtualizer?.enabled = false
            virtualizer?.release()
        } catch (_: Exception) {}
        virtualizer = null

        currentSessionId = 0
    }

    private fun getDefaultBands(): List<EqualizerBandInfo> {
        val freqs = listOf(60, 230, 910, 3600, 14000)
        return freqs.mapIndexed { index, freq ->
            EqualizerBandInfo(
                bandIndex = index.toShort(),
                centerFreqHz = freq,
                minLevelMb = -1000,
                maxLevelMb = 1000,
                currentLevelMb = 0
            )
        }
    }
}
