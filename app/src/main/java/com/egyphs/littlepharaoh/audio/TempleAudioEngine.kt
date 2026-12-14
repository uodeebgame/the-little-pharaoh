package com.egyphs.littlepharaoh.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Pure Kotlin limiter and gain staging exposed for deterministic JVM unit verification.
 */
object PcmLimiter {
    const val MAX_SFX_VOICES = 6
    const val MUSIC_GAIN = 0.28f
    const val SFX_GAIN = 0.70f
    const val MASTER_GAIN = 0.90f

    fun softLimit(sample: Float): Float = tanh(sample.toDouble()).toFloat()

    fun mixAndQuantize(musicSample: Float, sfxSum: Float): Short {
        val mixed = (musicSample * MUSIC_GAIN + sfxSum * SFX_GAIN) * MASTER_GAIN
        val limited = softLimit(mixed).coerceIn(-0.999f, 0.999f)
        return (limited * Short.MAX_VALUE).toInt().toShort()
    }
}

/**
 * Hardened native procedural AudioTrack PCM synthesizer (44.1 kHz, 16-bit mono):
 * - 6-voice polyphonic SFX cap with oldest-voice stealing
 * - Hijaz Egyptian ambient drone & plucked harp texture
 * - Smooth 20ms fade-out before AudioTrack pause/flush on lifecycle pause
 * - Clean shutdown and release on destroy
 */
class TempleAudioEngine : DefaultLifecycleObserver {

    companion object {
        const val SAMPLE_RATE = 44100
        private const val CHUNK_SAMPLES = 512
        private const val FADE_RATE_PER_SAMPLE = 1f / (SAMPLE_RATE * 0.025f) // 25ms fade
    }

    private data class Voice(
        val startFreq: Float,
        val endFreq: Float,
        val durationSec: Float,
        val amplitude: Float,
        val harmonic: Float,
        val noiseMix: Float,
        var ageSamples: Int = 0
    ) {
        val totalSamples: Int = (durationSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        var phase: Double = 0.0
    }

    @Volatile var soundEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true

    @Volatile private var running = false
    @Volatile private var lifecyclePaused = false
    @Volatile private var targetMasterFade = 1f
    private var currentMasterFade = 0f

    private val voiceLock = Any()
    private val activeVoices = ArrayDeque<Voice>(PcmLimiter.MAX_SFX_VOICES)

    private var mixerThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    // Ambient Hijaz oscillator state (D Hijaz: D, Eb, F#, G, A, Bb, C#)
    private var dronePhaseA = 0.0
    private var dronePhaseB = 0.0
    private var harpPhase = 0.0
    private var harpEnv = 0f
    private var harpFreq = 293.66f // D4
    private var harpSampleCounter = 0
    private val hijazScaleHz = floatArrayOf(293.66f, 311.13f, 369.99f, 392.00f, 440.00f, 466.16f, 554.37f)
    private var hijazIndex = 0
    private var lcgSeed = 1337L

    fun startIfNeeded() {
        if (running) return
        running = true
        targetMasterFade = if (lifecyclePaused) 0f else 1f
        mixerThread = thread(start = true, isDaemon = true, name = "PharaohAudioMixer") {
            runAudioLoop()
        }
    }

    private fun runAudioLoop() {
        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(CHUNK_SAMPLES * 4)

        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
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
                .setBufferSizeInBytes(minBufBytes * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull() ?: run {
            running = false
            return
        }

        audioTrack = track
        runCatching { track.play() }

        val buffer = ShortArray(CHUNK_SAMPLES)
        while (running) {
            if (lifecyclePaused && currentMasterFade <= 0.001f) {
                try {
                    Thread.sleep(24)
                } catch (_: InterruptedException) {
                    break
                }
                continue
            }

            renderChunk(buffer)
            if (running && track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                val written = track.write(buffer, 0, buffer.size)
                if (written < 0) break
            }
        }

        runCatching {
            track.pause()
            track.flush()
            track.release()
        }
        if (audioTrack === track) {
            audioTrack = null
        }
    }

    private fun renderChunk(out: ShortArray) {
        for (i in out.indices) {
            // Smooth fade toward targetMasterFade (20-25ms clickless ramp)
            if (currentMasterFade < targetMasterFade) {
                currentMasterFade = (currentMasterFade + FADE_RATE_PER_SAMPLE).coerceAtMost(targetMasterFade)
            } else if (currentMasterFade > targetMasterFade) {
                currentMasterFade = (currentMasterFade - FADE_RATE_PER_SAMPLE).coerceAtLeast(targetMasterFade)
            }

            val musicSample = if (musicEnabled) nextHijazAmbientSample() else 0f
            val sfxSample = if (soundEnabled) nextSfxMixSample() else 0f

            val rawShort = PcmLimiter.mixAndQuantize(
                musicSample = musicSample * currentMasterFade,
                sfxSum = sfxSample * currentMasterFade
            )
            out[i] = rawShort
        }
    }

    private fun nextHijazAmbientSample(): Float {
        // Warm D2/A2 temple drone
        dronePhaseA += 2.0 * PI * 73.42 / SAMPLE_RATE
        dronePhaseB += 2.0 * PI * 110.00 / SAMPLE_RATE
        if (dronePhaseA > 2.0 * PI) dronePhaseA -= 2.0 * PI
        if (dronePhaseB > 2.0 * PI) dronePhaseB -= 2.0 * PI

        val drone = (sin(dronePhaseA) * 0.45 + sin(dronePhaseB) * 0.25).toFloat()

        // Gentle Hijaz temple harp pluck every ~1.45s
        harpSampleCounter++
        if (harpSampleCounter >= (SAMPLE_RATE * 1.45f).toInt()) {
            harpSampleCounter = 0
            hijazIndex = (hijazIndex + 2) % hijazScaleHz.size
            harpFreq = hijazScaleHz[hijazIndex]
            harpEnv = 0.55f
        }
        harpPhase += 2.0 * PI * harpFreq / SAMPLE_RATE
        if (harpPhase > 2.0 * PI) harpPhase -= 2.0 * PI
        val pluck = (sin(harpPhase) + 0.35 * sin(harpPhase * 2.0)).toFloat() * harpEnv
        harpEnv *= 0.99972f

        return (drone + pluck) * 0.65f
    }

    private fun nextSfxMixSample(): Float {
        var sum = 0f
        synchronized(voiceLock) {
            val iter = activeVoices.iterator()
            while (iter.hasNext()) {
                val v = iter.next()
                val progress = v.ageSamples.toFloat() / v.totalSamples.toFloat()
                val freq = v.startFreq + (v.endFreq - v.startFreq) * progress
                v.phase += 2.0 * PI * freq / SAMPLE_RATE
                if (v.phase > 2.0 * PI) v.phase -= 2.0 * PI

                val attack = (v.ageSamples / (SAMPLE_RATE * 0.006f)).coerceAtMost(1f)
                val decay = exp((-4.5f * progress).toDouble()).toFloat()
                val tone = sin(v.phase).toFloat() + v.harmonic * sin(v.phase * 2.03).toFloat()

                lcgSeed = (lcgSeed * 1664525L + 1013904223L) and 0xFFFFFFFFL
                val whiteNoise = ((lcgSeed and 0xFFFFL) / 32768f) - 1f

                sum += (tone * (1f - v.noiseMix) + whiteNoise * v.noiseMix) * v.amplitude * attack * decay
                v.ageSamples++
                if (v.ageSamples >= v.totalSamples) {
                    iter.remove()
                }
            }
        }
        return sum
    }

    private fun triggerVoice(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        amplitude: Float,
        harmonic: Float = 0.25f,
        noiseMix: Float = 0f
    ) {
        if (!soundEnabled) return
        startIfNeeded()
        synchronized(voiceLock) {
            if (activeVoices.size >= PcmLimiter.MAX_SFX_VOICES) {
                activeVoices.removeFirst() // Oldest-voice stealing
            }
            activeVoices.addLast(
                Voice(startFreq, endFreq, durationSec, amplitude, harmonic, noiseMix)
            )
        }
    }

    fun playCircleDrop(index: Int) {
        val base = hijazScaleHz[index % hijazScaleHz.size]
        triggerVoice(base, base * 1.02f, 0.16f, 0.36f, harmonic = 0.2f)
    }

    fun playVeilDrop() {
        triggerVoice(240f, 95f, 0.24f, 0.42f, harmonic = 0.1f, noiseMix = 0.38f)
    }

    fun playGemLift() {
        triggerVoice(520f, 640f, 0.09f, 0.26f, harmonic = 0.35f)
    }

    fun playGemLock(streak: Int) {
        val pitch = 440f * (1f + (streak.coerceAtMost(6) * 0.08f))
        triggerVoice(pitch, pitch * 1.25f, 0.22f, 0.45f, harmonic = 0.42f)
    }

    fun playWrongMove() {
        triggerVoice(165f, 118f, 0.24f, 0.44f, harmonic = 0.18f, noiseMix = 0.24f)
    }

    fun playLetterMatch() {
        triggerVoice(587.33f, 739.99f, 0.18f, 0.38f, harmonic = 0.32f)
    }

    fun playWordEarned() {
        triggerVoice(440f, 554.37f, 0.24f, 0.40f, harmonic = 0.30f)
        triggerVoice(554.37f, 659.25f, 0.34f, 0.42f, harmonic = 0.38f)
    }

    fun playLampOut() {
        triggerVoice(220f, 130f, 0.26f, 0.38f, harmonic = 0.15f, noiseMix = 0.32f)
    }

    fun playGateOpen() {
        triggerVoice(293.66f, 440f, 0.45f, 0.45f, harmonic = 0.35f)
        triggerVoice(587.33f, 880f, 0.55f, 0.40f, harmonic = 0.42f)
    }

    fun playQueenAppear() {
        triggerVoice(523.25f, 659.25f, 0.32f, 0.30f, harmonic = 0.22f)
    }

    fun playRingLight(step: Int) {
        val freq = hijazScaleHz[step.coerceIn(0, hijazScaleHz.lastIndex)] * 1.5f
        triggerVoice(freq, freq * 1.12f, 0.28f, 0.40f, harmonic = 0.40f)
    }

    fun playRingClosed() {
        triggerVoice(293.66f, 587.33f, 0.70f, 0.46f, harmonic = 0.45f)
        triggerVoice(440f, 880f, 0.75f, 0.42f, harmonic = 0.38f)
    }

    override fun onResume(owner: LifecycleOwner) {
        lifecyclePaused = false
        targetMasterFade = 1f
        audioTrack?.let {
            if (it.playState != AudioTrack.PLAYSTATE_PLAYING) {
                runCatching { it.play() }
            }
        }
        startIfNeeded()
    }

    override fun onPause(owner: LifecycleOwner) {
        targetMasterFade = 0f
        lifecyclePaused = true
        // Wait briefly (~22ms) for clickless linear fade-out before pausing/flushing AudioTrack
        try {
            Thread.sleep(24)
        } catch (_: InterruptedException) {
        }
        synchronized(voiceLock) {
            activeVoices.clear()
        }
        audioTrack?.let {
            runCatching {
                it.pause()
                it.flush()
            }
        }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        shutdown()
    }

    fun shutdown() {
        running = false
        lifecyclePaused = true
        synchronized(voiceLock) {
            activeVoices.clear()
        }
        mixerThread?.interrupt()
        mixerThread = null
    }
}
