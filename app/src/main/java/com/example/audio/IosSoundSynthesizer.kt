package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Synthesizes authentic iOS-style musical chimes and alert tones in real time using Android AudioTrack.
 */
object IosSoundSynthesizer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var currentJob: Job? = null
    private const val SAMPLE_RATE = 44100

    private data class Note(val freqHz: Double, val startSec: Double, val durationSec: Double, val amp: Double = 0.6)

    private val tonePatterns: Map<String, List<Note>> = mapOf(
        "Reflection" to listOf(
            Note(587.33, 0.00, 0.22, 0.55),
            Note(783.99, 0.14, 0.22, 0.55),
            Note(880.00, 0.28, 0.22, 0.60),
            Note(1174.66, 0.42, 0.45, 0.50)
        ),
        "Radial" to listOf(
            Note(523.25, 0.00, 0.18, 0.50),
            Note(659.25, 0.13, 0.18, 0.55),
            Note(783.99, 0.26, 0.20, 0.60),
            Note(1046.50, 0.40, 0.40, 0.55)
        ),
        "Opening" to listOf(
            Note(440.00, 0.00, 0.14, 0.55),
            Note(554.37, 0.12, 0.14, 0.55),
            Note(659.25, 0.24, 0.14, 0.60),
            Note(880.00, 0.36, 0.36, 0.60)
        ),
        "Beacon" to listOf(
            Note(698.46, 0.00, 0.26, 0.55),
            Note(1046.50, 0.24, 0.34, 0.55)
        ),
        "Chimes" to listOf(
            Note(1046.50, 0.00, 0.24, 0.45),
            Note(1318.51, 0.12, 0.26, 0.50),
            Note(1567.98, 0.24, 0.36, 0.45)
        ),
        "Apex" to listOf(
            Note(659.25, 0.00, 0.15, 0.55),
            Note(659.25, 0.18, 0.15, 0.55),
            Note(987.77, 0.36, 0.32, 0.60)
        ),
        "Silk" to listOf(
            Note(493.88, 0.00, 0.25, 0.48),
            Note(659.25, 0.16, 0.28, 0.52),
            Note(739.99, 0.32, 0.40, 0.48)
        ),
        "Note" to listOf(
            Note(880.00, 0.00, 0.12, 0.55),
            Note(1174.66, 0.09, 0.28, 0.60)
        ),
        "Tri-tone" to listOf(
            Note(783.99, 0.00, 0.13, 0.55),
            Note(987.77, 0.11, 0.13, 0.55),
            Note(1174.66, 0.22, 0.26, 0.60)
        ),
        "Aurora" to listOf(
            Note(587.33, 0.00, 0.28, 0.50),
            Note(880.00, 0.10, 0.35, 0.50),
            Note(1318.51, 0.22, 0.42, 0.45)
        ),
        "Bamboo" to listOf(
            Note(740.00, 0.00, 0.11, 0.55),
            Note(587.33, 0.12, 0.18, 0.55)
        ),
        "Chord" to listOf(
            Note(523.25, 0.00, 0.42, 0.40),
            Note(659.25, 0.02, 0.42, 0.40),
            Note(783.99, 0.04, 0.42, 0.40)
        ),
        "Pop" to listOf(
            Note(620.00, 0.00, 0.07, 0.55),
            Note(940.00, 0.06, 0.14, 0.55)
        ),
        "Click" to listOf(
            Note(1200.0, 0.00, 0.03, 0.35)
        )
    )

    fun playTone(toneName: String, volume: Float = 0.7f) {
        currentJob?.cancel()
        currentJob = scope.launch {
            val notes = tonePatterns[toneName] ?: tonePatterns["Reflection"]!!
            val totalDurationSec = (notes.maxOfOrNull { it.startSec + it.durationSec } ?: 0.5) + 0.08
            val numSamples = (totalDurationSec * SAMPLE_RATE).toInt()
            val pcm = ShortArray(numSamples)
            val safeVolume = volume.coerceIn(0.05f, 1.0f).toDouble()

            for (i in 0 until numSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                var sample = 0.0
                for (note in notes) {
                    val localT = t - note.startSec
                    if (localT >= 0.0 && localT <= note.durationSec) {
                        val attack = (localT / 0.008).coerceAtMost(1.0)
                        val decay = exp(-localT * 5.2 / note.durationSec.coerceAtLeast(0.08))
                        val fundamental = sin(2.0 * PI * note.freqHz * localT)
                        val harmonic2 = 0.30 * sin(2.0 * PI * note.freqHz * 2.0 * localT)
                        val harmonic3 = 0.12 * sin(2.0 * PI * note.freqHz * 3.0 * localT)
                        sample += (fundamental + harmonic2 + harmonic3) * attack * decay * note.amp
                    }
                }
                val scaled = (sample * safeVolume * Short.MAX_VALUE * 0.65)
                    .coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble())
                pcm[i] = scaled.toInt().toShort()
            }

            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferBytes = maxOf(minBuf, pcm.size * 2)
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = (totalDurationSec * 1000).toLong() + 40L
                kotlinx.coroutines.delay(sleepMs)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Gracefully ignore audio errors on headless/muted environments
            }
        }
    }
}
