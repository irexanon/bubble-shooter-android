package com.bubbleshooter.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural PCM arcade SFX + soothing cosmic chiptune Background Music loop!
 */
class SoundEffectsPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            if (field == value) return
            field = value
            if (value) startBackgroundMusic() else stopBackgroundMusic()
        }

    fun startBackgroundMusic() {
        if (!musicEnabled) return
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val loopSamples = buildAmbientMusicLoop(sampleRate)
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf * 2, 16384))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()
                try {
                    val chunk = 4096
                    var pos = 0
                    while (isActive && musicEnabled) {
                        val toWrite = minOf(chunk, loopSamples.size - pos)
                        track.write(loopSamples, pos, toWrite)
                        pos = (pos + toWrite) % loopSamples.size
                    }
                } finally {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                }
            }
        }
    }

    fun stopBackgroundMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playShoot() = playAsync {
        generateSweep(startHz = 210.0, endHz = 530.0, durationMs = 90, volume = 0.28)
    }

    fun playBounce() = playAsync {
        generateTone(freqHz = 700.0, durationMs = 42, volume = 0.16)
    }

    fun playSnap() = playAsync {
        generateSweep(startHz = 320.0, endHz = 220.0, durationMs = 55, volume = 0.20)
    }

    fun playPop(comboStep: Int = 0) = playAsync {
        val baseFreq = 460.0 + (comboStep.coerceAtMost(9) * 62.0)
        generateSweep(startHz = baseFreq, endHz = baseFreq * 1.50, durationMs = 105, volume = 0.26)
    }

    fun playLightning() = playAsync {
        val sampleRate = 22050
        val count = (sampleRate * 0.22).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 11.0)
            val buzz = sin(2.0 * PI * (1200.0 - 700.0 * t) * t)
            val crackle = (Random.nextDouble() * 2.0 - 1.0) * 0.55
            val s = (buzz * 0.55 + crackle) * env * 0.34
            pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        pcm
    }

    fun playExplosion() = playAsync {
        val sampleRate = 22050
        val count = (sampleRate * 0.28).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 9.5)
            val lowBoom = sin(2.0 * PI * (120.0 - 80.0 * t) * t)
            val noise = (Random.nextDouble() * 2.0 - 1.0)
            val sample = (0.55 * lowBoom + 0.45 * noise) * env * 0.42
            pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        pcm
    }

    fun playSwap() = playAsync {
        generateSweep(startHz = 380.0, endHz = 620.0, durationMs = 65, volume = 0.18)
    }

    fun playCoin() = playAsync {
        concatTones(doubleArrayOf(987.77, 1318.51), noteDurationMs = 75, volume = 0.22)
    }

    fun playReward() = playAsync {
        concatTones(doubleArrayOf(587.33, 739.99, 880.0, 1174.66), noteDurationMs = 95, volume = 0.24)
    }

    fun playWheelTick() = playAsync {
        generateTone(freqHz = 920.0, durationMs = 26, volume = 0.14)
    }

    fun playWin() = playAsync {
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.50)
        concatTones(notes, noteDurationMs = 115, volume = 0.26)
    }

    fun playLose() = playAsync {
        val notes = doubleArrayOf(415.30, 369.99, 311.13, 246.94)
        concatTones(notes, noteDurationMs = 140, volume = 0.24)
    }

    fun playClick() = playAsync {
        generateTone(freqHz = 760.0, durationMs = 36, volume = 0.14)
    }

    fun release() {
        stopBackgroundMusic()
        scope.cancel()
    }

    private fun buildAmbientMusicLoop(sampleRate: Int): ShortArray {
        // Gentle dreamy 8-bar cosmic arpeggio loop (~6.4 seconds)
        val melody = doubleArrayOf(
            261.63, 329.63, 392.00, 523.25,
            293.66, 349.23, 440.00, 587.33,
            246.94, 293.66, 392.00, 493.88,
            261.63, 329.63, 392.00, 659.25
        )
        val noteSec = 0.36
        val samplesPerNote = (sampleRate * noteSec).toInt()
        val pcm = ShortArray(samplesPerNote * melody.size)
        melody.forEachIndexed { idx, hz ->
            val offset = idx * samplesPerNote
            val bassHz = hz * 0.5
            for (i in 0 until samplesPerNote) {
                val t = i.toDouble() / sampleRate
                val env = (1.0 - exp(-t * 32.0)) * exp(-t * 3.8)
                val pad = sin(2.0 * PI * bassHz * t) * 0.35
                val bell = (sin(2.0 * PI * hz * t) + 0.25 * sin(4.0 * PI * hz * t)) * 0.65
                val sample = (pad + bell) * env * 0.085
                pcm[offset + i] = (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return pcm
    }

    private fun playAsync(builder: () -> ShortArray) {
        if (!enabled) return
        scope.launch {
            runCatching {
                val samples = builder()
                val sampleRate = 22050
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufSize = maxOf(minBuf, samples.size * 2)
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
                    .setBufferSizeInBytes(bufSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                val waitMs = ((samples.size.toDouble() / sampleRate) * 1000.0).toLong() + 40L
                delay(waitMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun generateTone(freqHz: Double, durationMs: Int, volume: Double): ShortArray {
        val sampleRate = 22050
        val count = (sampleRate * (durationMs / 1000.0)).toInt()
        val pcm = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 16.0)
            val s = sin(2.0 * PI * freqHz * t) * env * volume
            pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun generateSweep(startHz: Double, endHz: Double, durationMs: Int, volume: Double): ShortArray {
        val sampleRate = 22050
        val durationSec = durationMs / 1000.0
        val count = (sampleRate * durationSec).toInt()
        val pcm = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val progress = i.toDouble() / count.coerceAtLeast(1)
            val freq = startHz + (endHz - startHz) * progress
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - progress) * (1.0 - exp(-progress * 35.0))
            val s = sin(phase) * env * volume
            pcm[i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return pcm
    }

    private fun concatTones(freqs: DoubleArray, noteDurationMs: Int, volume: Double): ShortArray {
        val sampleRate = 22050
        val perNote = (sampleRate * (noteDurationMs / 1000.0)).toInt()
        val total = ShortArray(perNote * freqs.size)
        freqs.forEachIndexed { idx, hz ->
            val offset = idx * perNote
            for (i in 0 until perNote) {
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 7.5)
                val s = (sin(2.0 * PI * hz * t) + 0.3 * sin(4.0 * PI * hz * t)) * env * volume
                total[offset + i] = (s * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
        }
        return total
    }
}
