package com.catqueens.cat_queens.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.catqueens.cat_queens.R

/**
 * Native Android audio & haptic feedback service using SoundPool + MediaPlayer.
 */
object SoundService {
    private var soundPool: SoundPool? = null
    private val soundMap = mutableMapOf<String, Int>()
    private var bgmPlayer: MediaPlayer? = null
    private var appContext: Context? = null

    @Volatile
    var isMuted: Boolean = false
        private set

    @Volatile
    var isMusicEnabled: Boolean = true
        private set

    @Volatile
    var isCatVoiceEnabled: Boolean = true
        private set

    @Volatile
    var isHapticEnabled: Boolean = true
        private set

    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        initSoundPool(ctx)
        initBgm(ctx)
    }

    private fun initSoundPool(ctx: Context) {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(8)
            .setAudioAttributes(attributes)
            .build()

        loadSound(ctx, "tap", R.raw.sfx_tap)
        loadSound(ctx, "queen", R.raw.sfx_queen)
        loadSound(ctx, "meow", R.raw.sfx_meow)
        loadSound(ctx, "error", R.raw.sfx_error)
        loadSound(ctx, "win", R.raw.sfx_win)
        loadSound(ctx, "click", R.raw.sfx_click)
    }

    private fun loadSound(ctx: Context, key: String, resId: Int) {
        soundPool?.let { pool ->
            try {
                soundMap[key] = pool.load(ctx, resId, 1)
            } catch (_: Exception) {
            }
        }
    }

    private fun initBgm(ctx: Context) {
        try {
            if (bgmPlayer == null) {
                bgmPlayer = MediaPlayer.create(ctx, R.raw.bgm_cozy)?.apply {
                    isLooping = true
                    setVolume(0.45f, 0.45f)
                }
            }
            if (isMusicEnabled && bgmPlayer?.isPlaying == false) {
                bgmPlayer?.start()
            }
        } catch (_: Exception) {
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun setMusicEnabled(enabled: Boolean) {
        isMusicEnabled = enabled
        if (enabled) {
            startBgm()
        } else {
            pauseBgm()
        }
    }

    fun setCatVoiceEnabled(enabled: Boolean) {
        isCatVoiceEnabled = enabled
    }

    fun setHapticEnabled(enabled: Boolean) {
        isHapticEnabled = enabled
    }

    fun startBgm() {
        if (!isMusicEnabled) return
        val ctx = appContext ?: return
        try {
            if (bgmPlayer == null) {
                initBgm(ctx)
            } else if (bgmPlayer?.isPlaying == false) {
                bgmPlayer?.start()
            }
        } catch (_: Exception) {
        }
    }

    fun pauseBgm() {
        try {
            if (bgmPlayer?.isPlaying == true) {
                bgmPlayer?.pause()
            }
        } catch (_: Exception) {
        }
    }

    fun stopBgm() {
        try {
            bgmPlayer?.stop()
            bgmPlayer?.release()
            bgmPlayer = null
        } catch (_: Exception) {
        }
    }

    fun release() {
        try {
            soundPool?.release()
            soundPool = null
            soundMap.clear()
            stopBgm()
        } catch (_: Exception) {
        }
        appContext = null
    }

    fun playTap() = play("tap")
    fun playQueen() = play("queen")
    fun playMeow() {
        if (isCatVoiceEnabled) play("meow")
    }
    fun playError() = play("error")
    fun playWin() = play("win")
    fun playClick() = play("click")

    fun heavyHaptic() {
        if (!isHapticEnabled) return
        val ctx = appContext ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator?.vibrate(
                    VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                val vibrator = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(
                        VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE)
                    )
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(45L)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun play(key: String) {
        if (isMuted) return
        val soundId = soundMap[key] ?: return
        try {
            soundPool?.play(soundId, 1.0f, 1.0f, 1, 0, 1.0f)
        } catch (_: Exception) {
        }
    }
}
