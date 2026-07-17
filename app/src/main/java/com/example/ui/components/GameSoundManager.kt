package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class GameSoundManager(private val soundOn: () -> Boolean) {
    private val scope = CoroutineScope(Dispatchers.Default)
    private val sampleRate = 22050

    fun playMerge(tier: Int) {
        if (!soundOn()) return
        scope.launch {
            // Frequency upward sweep
            val baseFreq = 200.0 + (tier * 15.0)
            val endFreq = baseFreq * 1.8
            val durationMs = 150
            val buffer = generateSweep(baseFreq, endFreq, durationMs)
            playBuffer(buffer)
        }
    }

    fun playCombo(comboCount: Int) {
        if (!soundOn()) return
        scope.launch {
            // Multi-note arpeggio based on combo
            val root = 261.63 // C4
            val step = 1.059463 // Semitone multiplier
            val noteFreq = root * Math.pow(step, (comboCount * 2).toDouble())
            val buffer = generateArpeggio(listOf(noteFreq, noteFreq * 1.25, noteFreq * 1.5), 100)
            playBuffer(buffer)
        }
    }

    fun playLegendaryUnlock() {
        if (!soundOn()) return
        scope.launch {
            // Majestic celebratory chime (C major chord sweep)
            val chords = listOf(261.63, 329.63, 392.00, 523.25, 659.25, 783.99)
            val buffer = generateArpeggio(chords, 120)
            playBuffer(buffer)
        }
    }

    fun playDrop() {
        if (!soundOn()) return
        scope.launch {
            // Short downward click sweep
            val buffer = generateSweep(400.0, 150.0, 50)
            playBuffer(buffer)
        }
    }

    fun playPowerUp() {
        if (!soundOn()) return
        scope.launch {
            // Future power-up synth sound
            val chords = listOf(300.0, 450.0, 675.0, 1012.0)
            val buffer = generateArpeggio(chords, 80)
            playBuffer(buffer)
        }
    }

    fun playLevelUp() {
        if (!soundOn()) return
        scope.launch {
            // Double ascending run
            val notes = listOf(261.63, 293.66, 329.63, 349.23, 392.00, 440.00, 493.88, 523.25)
            val buffer = generateArpeggio(notes, 70)
            playBuffer(buffer)
        }
    }

    private fun generateSweep(startFreq: Double, endFreq: Double, durationMs: Int): ShortArray {
        val numSamples = (sampleRate * (durationMs / 1000.0)).toInt()
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val t = i.toDouble() / numSamples
            val currentFreq = startFreq + (endFreq - startFreq) * t
            val angle = 2.0 * Math.PI * currentFreq * (i.toDouble() / sampleRate)
            // Fade-out envelope
            val env = 1.0 - t
            buffer[i] = (sin(angle) * 32767.0 * env * 0.4).toInt().toShort()
        }
        return buffer
    }

    private fun generateArpeggio(frequencies: List<Double>, noteDurationMs: Int): ShortArray {
        val noteSamples = (sampleRate * (noteDurationMs / 1000.0)).toInt()
        val numSamples = noteSamples * frequencies.size
        val buffer = ShortArray(numSamples)

        for (n in frequencies.indices) {
            val freq = frequencies[n]
            for (i in 0 until noteSamples) {
                val idx = n * noteSamples + i
                val t = i.toDouble() / noteSamples
                val angle = 2.0 * Math.PI * freq * (idx.toDouble() / sampleRate)
                // Decay envelope per note
                val env = Math.exp(-4.0 * t)
                buffer[idx] = (sin(angle) * 32767.0 * env * 0.4).toInt().toShort()
            }
        }
        return buffer
    }

    private fun playBuffer(buffer: ShortArray) {
        try {
            val minBufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val actualBufferSize = Math.max(minBufferSize, buffer.size * 2)

            val audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .build()
                )
                .setBufferSizeInBytes(actualBufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            
            // Auto release after play completes
            scope.launch(Dispatchers.IO) {
                val durationMs = (buffer.size.toDouble() / sampleRate * 1000.0).toLong()
                kotlinx.coroutines.delay(durationMs + 100)
                audioTrack.stop()
                audioTrack.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
