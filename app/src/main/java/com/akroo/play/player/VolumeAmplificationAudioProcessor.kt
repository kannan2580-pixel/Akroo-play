package com.akroo.play.player

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer

/**
 * AndroidX Media3 AudioProcessor for clean volume amplification up to 200%.
 *
 * Above 100% (gain > 1.0f), PCM 16-bit audio samples are multiplied by the gain factor
 * with an asymptotic soft-limiting saturation curve applied near peak values to prevent
 * harsh digital clipping and distortion.
 *
 * At 100% or below (gain <= 1.0f), incoming PCM buffers pass through untouched with
 * zero CPU overhead and zero latency.
 */
@OptIn(UnstableApi::class)
class VolumeAmplificationAudioProcessor : BaseAudioProcessor() {

    @Volatile
    var gain: Float = 1.0f
        set(value) {
            field = value.coerceIn(1.0f, 2.0f)
        }

    override fun onConfigure(inputAudioFormat: AudioFormat): AudioFormat {
        return if (inputAudioFormat.encoding == C.ENCODING_PCM_16BIT) {
            inputAudioFormat
        } else {
            AudioFormat.NOT_SET
        }
    }

    override fun isActive(): Boolean {
        // Keep active when configured for PCM 16-bit so ExoPlayer's audio sink pipeline
        // is always connected, allowing instantaneous gain adjustment without re-buffering.
        return super.isActive() && inputAudioFormat.encoding == C.ENCODING_PCM_16BIT
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val count = inputBuffer.remaining()
        if (count == 0) return

        val currentGain = gain

        // Fast path: Normal playback volume (<= 100%), pass buffer directly through
        if (currentGain <= 1.0f) {
            val outputBuffer = replaceOutputBuffer(count)
            outputBuffer.put(inputBuffer)
            outputBuffer.flip()
            return
        }

        // Amplified path: Multiply samples with soft-saturation limiter
        val outputBuffer = replaceOutputBuffer(count)

        while (inputBuffer.hasRemaining()) {
            val sample = inputBuffer.short
            val amplified = sample * currentGain

            // Soft-clipping saturation curve for pleasant, distortion-free loudness:
            // Samples within normal headroom ([-24000, 24000]) are 100% linear.
            // Samples exceeding +/-24000 are smoothly compressed toward +/-32767.
            val outputSample = if (amplified > 24000f) {
                val excess = amplified - 24000f
                (24000f + 8767f * (excess / (excess + 10000f))).toInt().coerceAtMost(32767).toShort()
            } else if (amplified < -24000f) {
                val excess = -amplified - 24000f
                (-24000f - 8767f * (excess / (excess + 10000f))).toInt().coerceAtLeast(-32768).toShort()
            } else {
                amplified.toInt().toShort()
            }

            outputBuffer.putShort(outputSample)
        }

        outputBuffer.flip()
    }
}
