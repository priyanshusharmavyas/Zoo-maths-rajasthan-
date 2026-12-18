package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var isEnabled: Boolean = true

    fun playTap() {
        if (!isEnabled) return
        playNotes(listOf(NoteSpec(660.0, 55, 0.25f)))
    }

    fun playHop() {
        if (!isEnabled) return
        playNotes(
            listOf(
                NoteSpec(523.25, 65, 0.30f),
                NoteSpec(783.99, 95, 0.35f)
            )
        )
    }

    fun playCorrect(streak: Int = 1) {
        if (!isEnabled) return
        val semitoneShift = (streak.coerceIn(1, 6) - 1) * 0.5
        val ratio = Math.pow(2.0, semitoneShift / 12.0)
        playNotes(
            listOf(
                NoteSpec(523.25 * ratio, 90, 0.38f),
                NoteSpec(659.25 * ratio, 100, 0.40f),
                NoteSpec(783.99 * ratio, 140, 0.42f)
            )
        )
    }

    fun playWrong() {
        if (!isEnabled) return
        playNotes(
            listOf(
                NoteSpec(311.13, 110, 0.30f),
                NoteSpec(246.94, 150, 0.26f)
            )
        )
    }

    fun playLevelWin() {
        if (!isEnabled) return
        playNotes(
            listOf(
                NoteSpec(523.25, 100, 0.38f),
                NoteSpec(659.25, 100, 0.40f),
                NoteSpec(783.99, 110, 0.42f),
                NoteSpec(1046.50, 240, 0.48f)
            )
        )
    }

    fun playTreasure() {
        if (!isEnabled) return
        playNotes(
            listOf(
                NoteSpec(587.33, 80, 0.35f),
                NoteSpec(739.99, 80, 0.38f),
                NoteSpec(880.00, 80, 0.40f),
                NoteSpec(1174.66, 220, 0.46f)
            )
        )
    }

    private data class NoteSpec(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Float
    )

    private fun playNotes(notes: List<NoteSpec>) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
                if (totalSamples <= 0) return@launch
                val pcm = ShortArray(totalSamples)
                var offset = 0

                for (note in notes) {
                    val count = (sampleRate * note.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count.coerceAtLeast(1)
                        val attack = (i / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-4.2 * progress)
                        // Warm marimba-like blend: fundamental + gentle 2nd harmonic
                        val wave = sin(2.0 * PI * note.freqHz * t) * 0.78 +
                            sin(2.0 * PI * note.freqHz * 2.0 * t) * 0.22
                        val sample = (wave * attack * decay * note.volume * Short.MAX_VALUE).toInt()
                        if (offset + i < pcm.size) {
                            pcm[offset + i] = sample.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        }
                    }
                    offset += count
                }

                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(pcm.size * 2)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.durationMs }.toLong() + 120L
                kotlinx.coroutines.delay(totalMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Safe no-op on environments without audio device
            }
        }
    }
}
