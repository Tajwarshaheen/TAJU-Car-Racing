package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.BundledMusicTrack
import com.example.model.GameSettings
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

class RaceAudioManager(context: Context) {
    private val appContext = context.applicationContext

    @Volatile
    private var isRunning = false

    @Volatile
    private var isPaused = true

    @Volatile
    private var isRaceActive = false

    @Volatile
    private var isMusicPreviewActive = false

    @Volatile
    private var settings = GameSettings()

    @Volatile
    private var rpmNorm = 0.2f

    @Volatile
    private var speedKmh = 50

    @Volatile
    private var isAccelerating = false

    @Volatile
    private var isBraking = false

    @Volatile
    private var isNitroActive = false

    @Volatile
    private var pendingBeepFreq = 0f

    @Volatile
    private var pendingBeepSamples = 0

    @Volatile
    private var pendingCoinSamples = 0

    @Volatile
    private var pendingNearMissSamples = 0

    @Volatile
    private var pendingCrashSamples = 0

    @Volatile
    private var pendingVictorySamples = 0

    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    private var customMediaPlayer: MediaPlayer? = null
    private var loadedCustomUri: String? = null
    private var customPlayerPrepared = false
    private var smoothedCustomMediaVol = 0f

    @Synchronized
    fun updateSettings(newSettings: GameSettings) {
        val prevUri = settings.customMusicUri
        settings = newSettings
        if (prevUri != newSettings.customMusicUri) {
            loadedCustomUri = null
            releaseCustomMediaPlayer()
        }
        syncPlaybackState()
    }

    fun updateTelemetry(
        rpm: Float,
        speed: Int,
        accelerating: Boolean,
        braking: Boolean,
        nitro: Boolean
    ) {
        rpmNorm = rpm.coerceIn(0f, 1f)
        speedKmh = speed.coerceAtLeast(0)
        isAccelerating = accelerating
        isBraking = braking
        isNitroActive = nitro
    }

    @Synchronized
    fun startRaceAudio() {
        isRaceActive = true
        isPaused = false
        syncPlaybackState()
    }

    @Synchronized
    fun pauseAudio() {
        isRaceActive = false
        if (!isMusicPreviewActive) {
            isPaused = true
            pauseCustomMediaPlayer()
        } else {
            syncPlaybackState()
        }
    }

    @Synchronized
    fun pauseAllAudio() {
        isRaceActive = false
        isMusicPreviewActive = false
        isPaused = true
        pauseCustomMediaPlayer()
    }

    @Synchronized
    fun startMusicPreview() {
        isMusicPreviewActive = true
        isPaused = false
        syncPlaybackState()
    }

    @Synchronized
    fun stopMusicPreview() {
        isMusicPreviewActive = false
        if (!isRaceActive) {
            isPaused = true
            pauseCustomMediaPlayer()
        } else {
            syncPlaybackState()
        }
    }

    fun isPreviewActive(): Boolean = isMusicPreviewActive

    fun playCountdownBeep(isGo: Boolean) {
        val gains = AudioMixCalculator.computeGains(settings, isRaceActive = true, isMusicPreviewActive = isMusicPreviewActive)
        if (gains.sfxGain <= 0.005f) return
        ensureAudioThread()
        pendingBeepFreq = if (isGo) 880f else 520f
        pendingBeepSamples = (SAMPLE_RATE * (if (isGo) 0.24f else 0.13f)).toInt()
    }

    fun playCoinPickup() {
        val gains = AudioMixCalculator.computeGains(settings, isRaceActive = isRaceActive, isMusicPreviewActive = isMusicPreviewActive)
        if (gains.sfxGain <= 0.005f) return
        pendingCoinSamples = (SAMPLE_RATE * 0.14f).toInt()
    }

    fun playNearMiss() {
        val gains = AudioMixCalculator.computeGains(settings, isRaceActive = isRaceActive, isMusicPreviewActive = isMusicPreviewActive)
        if (gains.sfxGain > 0.005f) {
            pendingNearMissSamples = (SAMPLE_RATE * 0.22f).toInt()
        }
        vibrate(25L)
    }

    fun playCollision() {
        val gains = AudioMixCalculator.computeGains(settings, isRaceActive = isRaceActive, isMusicPreviewActive = isMusicPreviewActive)
        if (gains.sfxGain > 0.005f) {
            pendingCrashSamples = (SAMPLE_RATE * 0.36f).toInt()
        }
        vibrate(95L)
    }

    fun playVictory() {
        val gains = AudioMixCalculator.computeGains(settings, isRaceActive = true, isMusicPreviewActive = isMusicPreviewActive)
        if (gains.sfxGain > 0.005f) {
            ensureAudioThread()
            pendingVictorySamples = (SAMPLE_RATE * 0.42f).toInt()
        }
        vibrate(45L)
    }

    fun vibrate(durationMs: Long) {
        if (!settings.vibrationEnabled || durationMs <= 0L) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        }
    }

    @Synchronized
    fun release() {
        isRunning = false
        isPaused = true
        isRaceActive = false
        isMusicPreviewActive = false
        val threadToJoin = audioThread
        audioThread = null
        runCatching { threadToJoin?.interrupt() }
        runCatching { threadToJoin?.join(250L) }
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        }
        audioTrack = null
        releaseCustomMediaPlayer()
    }

    @Synchronized
    private fun syncPlaybackState() {
        val active = isRaceActive || isMusicPreviewActive
        if (!active || isPaused) {
            pauseCustomMediaPlayer()
            return
        }

        val gains = AudioMixCalculator.computeGains(settings, isRaceActive, isMusicPreviewActive)
        val wantsPcm = gains.engineGain > 0.002f ||
            gains.sfxGain > 0.002f ||
            (gains.musicGain > 0.002f && settings.customMusicUri.isNullOrBlank())

        if (wantsPcm) {
            ensureAudioThread()
        }

        val customUri = settings.customMusicUri
        if (!customUri.isNullOrBlank() && gains.musicGain > 0.002f) {
            ensureAndPlayCustomMediaPlayer(customUri, gains.musicGain)
        } else {
            pauseCustomMediaPlayer()
        }
    }

    @Synchronized
    private fun ensureAndPlayCustomMediaPlayer(uriString: String, targetVolume: Float) {
        if (customMediaPlayer != null && loadedCustomUri == uriString) {
            if (customPlayerPrepared) {
                smoothedCustomMediaVol = if (isRunning) {
                    AudioMixCalculator.smoothStep(smoothedCustomMediaVol, targetVolume, 0.35f)
                } else {
                    targetVolume
                }
                runCatching {
                    customMediaPlayer?.setVolume(smoothedCustomMediaVol, smoothedCustomMediaVol)
                    if (customMediaPlayer?.isPlaying == false) {
                        customMediaPlayer?.start()
                    }
                }
            }
            return
        }

        releaseCustomMediaPlayer()
        loadedCustomUri = uriString
        customPlayerPrepared = false
        smoothedCustomMediaVol = targetVolume

        runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(appContext, Uri.parse(uriString))
                isLooping = true
                setOnPreparedListener { mp ->
                    synchronized(this@RaceAudioManager) {
                        if (customMediaPlayer !== mp) return@synchronized
                        customPlayerPrepared = true
                        val latestGains = AudioMixCalculator.computeGains(settings, isRaceActive, isMusicPreviewActive)
                        smoothedCustomMediaVol = latestGains.musicGain
                        mp.setVolume(smoothedCustomMediaVol, smoothedCustomMediaVol)
                        if ((isRaceActive || isMusicPreviewActive) && !isPaused && latestGains.musicGain > 0.002f) {
                            mp.start()
                        }
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    synchronized(this@RaceAudioManager) {
                        if (customMediaPlayer === mp) {
                            releaseCustomMediaPlayer()
                            settings = settings.copy(customMusicUri = null, customMusicTitle = null)
                            ensureAudioThread()
                        }
                    }
                    true
                }
                prepareAsync()
            }
            customMediaPlayer = player
        }.onFailure {
            releaseCustomMediaPlayer()
        }
    }

    @Synchronized
    private fun pauseCustomMediaPlayer() {
        runCatching {
            if (customMediaPlayer?.isPlaying == true) {
                customMediaPlayer?.pause()
            }
        }
    }

    @Synchronized
    private fun releaseCustomMediaPlayer() {
        customPlayerPrepared = false
        smoothedCustomMediaVol = 0f
        val old = customMediaPlayer
        customMediaPlayer = null
        runCatching {
            if (old?.isPlaying == true) old.stop()
            old?.reset()
            old?.release()
        }
    }

    @Synchronized
    private fun ensureAudioThread() {
        if (isRunning) return
        val createdTrack = runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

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
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(minBuf)
                .build()
        }.getOrNull() ?: return

        audioTrack = createdTrack
        runCatching { createdTrack.play() }.onFailure {
            runCatching { createdTrack.release() }
            audioTrack = null
            return
        }

        isRunning = true
        audioThread = thread(start = true, isDaemon = true, name = "TajuRaceAudio") {
            val chunkSamples = 512
            val buffer = ShortArray(chunkSamples)
            var enginePhase = 0.0
            var musicPhase = 0.0
            var leadPhase = 0.0
            var sfxPhase = 0.0
            var stepCounter = 0L
            val noiseRng = Random(42)

            var smoothedMusicGain = 0f
            var smoothedEngineGain = 0f
            var smoothedSfxGain = 0f

            while (isRunning) {
                if (isPaused) {
                    smoothedMusicGain = 0f
                    smoothedEngineGain = 0f
                    smoothedSfxGain = 0f
                    runCatching { Thread.sleep(30L) }
                    continue
                }

                val currentSettings = settings
                val targets = AudioMixCalculator.computeGains(
                    settings = currentSettings,
                    isRaceActive = isRaceActive,
                    isMusicPreviewActive = isMusicPreviewActive
                )
                val usingCustomFile = !currentSettings.customMusicUri.isNullOrBlank() && customMediaPlayer != null
                val targetSynthMusic = if (usingCustomFile) 0f else targets.musicGain

                // Smooth custom MediaPlayer volume transitions outside callback contention
                if (usingCustomFile && customPlayerPrepared) {
                    val nextMediaVol = AudioMixCalculator.smoothStep(smoothedCustomMediaVol, targets.musicGain, 0.25f)
                    if (kotlin.math.abs(nextMediaVol - smoothedCustomMediaVol) > 0.002f) {
                        smoothedCustomMediaVol = nextMediaVol
                        runCatching { customMediaPlayer?.setVolume(nextMediaVol, nextMediaVol) }
                    }
                }

                val hasAnyActivePcm = targetSynthMusic > 0.002f ||
                    targets.engineGain > 0.002f ||
                    targets.sfxGain > 0.002f ||
                    smoothedMusicGain > 0.002f ||
                    smoothedEngineGain > 0.002f ||
                    smoothedSfxGain > 0.002f

                if (!hasAnyActivePcm) {
                    runCatching { Thread.sleep(30L) }
                    continue
                }

                val trackMeta = BundledMusicTrack.getById(currentSettings.selectedMusicTrackId)
                val samplesPerBeatStep = ((SAMPLE_RATE * 60.0) / (trackMeta.bpm * 2.0)).toLong().coerceAtLeast(2048L)
                val bassNotes = trackMeta.bassNotes
                val baseEngineFreq = 50.0 + rpmNorm * 148.0 + if (isAccelerating) 16.0 else 0.0

                for (i in 0 until chunkSamples) {
                    smoothedMusicGain = AudioMixCalculator.smoothStep(smoothedMusicGain, targetSynthMusic, 0.008f)
                    smoothedEngineGain = AudioMixCalculator.smoothStep(smoothedEngineGain, targets.engineGain, 0.01f)
                    smoothedSfxGain = AudioMixCalculator.smoothStep(smoothedSfxGain, targets.sfxGain, 0.02f)

                    var mix = 0.0

                    // 1. Engine RPM-synchronized harmonic stream
                    if (smoothedEngineGain > 0.001f) {
                        enginePhase += (2.0 * PI * baseEngineFreq) / SAMPLE_RATE
                        if (enginePhase > 2.0 * PI) enginePhase -= 2.0 * PI
                        val fundamental = sin(enginePhase)
                        val harmonic2 = sin(enginePhase * 2.0) * 0.44
                        val harmonic3 = sin(enginePhase * 3.0) * 0.22
                        val loadGain = if (isAccelerating) 0.22 else 0.12
                        mix += (fundamental + harmonic2 + harmonic3) * loadGain * smoothedEngineGain
                    }

                    // 2. Bundled driving background music stream (bass + synth lead)
                    if (smoothedMusicGain > 0.001f) {
                        val noteIdx = ((stepCounter / samplesPerBeatStep) % bassNotes.size).toInt()
                        val bassFreq = bassNotes[noteIdx]
                        val leadFreq = bassFreq * 4.0
                        musicPhase += (2.0 * PI * bassFreq) / SAMPLE_RATE
                        leadPhase += (2.0 * PI * leadFreq) / SAMPLE_RATE
                        if (musicPhase > 2.0 * PI) musicPhase -= 2.0 * PI
                        if (leadPhase > 2.0 * PI) leadPhase -= 2.0 * PI
                        val stepFrac = (stepCounter % samplesPerBeatStep).toDouble() / samplesPerBeatStep
                        val bassEnv = 1.0 - stepFrac * 0.55
                        val leadEnv = if (noteIdx % 2 == 0) (1.0 - stepFrac) * 0.35 else 0.14
                        val bassWave = (sin(musicPhase) + 0.35 * sin(musicPhase * 2.0)) * bassEnv
                        val leadWave = sin(leadPhase) * leadEnv
                        mix += (bassWave * 0.20 + leadWave * 0.12) * smoothedMusicGain
                    }

                    // 3. Independent Sound Effects stream
                    if (smoothedSfxGain > 0.001f) {
                        if (isBraking && speedKmh > 38) {
                            mix += sin(stepCounter * 0.28) * 0.08 * smoothedSfxGain
                        }
                        if (isNitroActive) {
                            val noise = (noiseRng.nextFloat() * 2f - 1f) * 0.15 * smoothedSfxGain
                            val turbine = sin(stepCounter * 0.19) * 0.09 * smoothedSfxGain
                            mix += noise + turbine
                        }
                        if (pendingBeepSamples > 0) {
                            sfxPhase += (2.0 * PI * pendingBeepFreq) / SAMPLE_RATE
                            mix += sin(sfxPhase) * 0.28 * smoothedSfxGain
                            pendingBeepSamples--
                        }
                        if (pendingCoinSamples > 0) {
                            val freq = if (pendingCoinSamples > 1500) 987.7 else 1318.5
                            sfxPhase += (2.0 * PI * freq) / SAMPLE_RATE
                            mix += sin(sfxPhase) * 0.24 * smoothedSfxGain
                            pendingCoinSamples--
                        }
                        if (pendingNearMissSamples > 0) {
                            mix += (noiseRng.nextFloat() * 2f - 1f) * 0.20 * smoothedSfxGain
                            pendingNearMissSamples--
                        }
                        if (pendingCrashSamples > 0) {
                            val decay = pendingCrashSamples / (SAMPLE_RATE * 0.36)
                            val thud = sin(stepCounter * 0.032) * 0.34 + (noiseRng.nextFloat() * 2f - 1f) * 0.38
                            mix += thud * decay * smoothedSfxGain
                            pendingCrashSamples--
                        }
                        if (pendingVictorySamples > 0) {
                            val freq = when {
                                pendingVictorySamples > 6000 -> 523.25
                                pendingVictorySamples > 3000 -> 659.25
                                else -> 783.99
                            }
                            sfxPhase += (2.0 * PI * freq) / SAMPLE_RATE
                            mix += sin(sfxPhase) * 0.24 * smoothedSfxGain
                            pendingVictorySamples--
                        }
                    }

                    val limited = AudioMixCalculator.softLimit(mix)
                    buffer[i] = (limited.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
                    stepCounter++
                }

                val track = audioTrack ?: break
                val written = runCatching { track.write(buffer, 0, chunkSamples) }.getOrDefault(-1)
                if (written < 0) break
            }
        }
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
