package com.catqueens.cat_queens.core.storage

import com.catqueens.cat_queens.core.audio.SoundService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsState(
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val catVoiceEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val patternMode: Boolean = true,
) {
    fun toJson(): String = MiniJson.encodeObject(
        mapOf(
            "musicEnabled" to musicEnabled,
            "sfxEnabled" to sfxEnabled,
            "catVoiceEnabled" to catVoiceEnabled,
            "hapticEnabled" to hapticEnabled,
            "patternMode" to patternMode,
        )
    )

    companion object {
        fun fromJson(raw: String): SettingsState {
            val map = MiniJson.parseObject(raw)
            return SettingsState(
                musicEnabled = map["musicEnabled"] as? Boolean ?: true,
                sfxEnabled = map["sfxEnabled"] as? Boolean ?: true,
                catVoiceEnabled = map["catVoiceEnabled"] as? Boolean ?: true,
                hapticEnabled = map["hapticEnabled"] as? Boolean ?: true,
                patternMode = map["patternMode"] as? Boolean ?: true,
            )
        }
    }
}

class SettingsRepository(
    private val storage: StorageService,
) {
    private val _settingsFlow = MutableStateFlow(loadSettings())
    val settingsFlow: StateFlow<SettingsState> = _settingsFlow.asStateFlow()

    init {
        applyAudioFlags(_settingsFlow.value)
    }

    fun loadSettings(): SettingsState {
        val raw = storage.getString(BOX_NAME, KEY)
        if (raw != null) {
            try {
                return SettingsState.fromJson(raw)
            } catch (_: Exception) {
            }
        }
        return SettingsState()
    }

    private fun save(state: SettingsState) {
        storage.putString(BOX_NAME, KEY, state.toJson())
        _settingsFlow.value = state
        applyAudioFlags(state)
    }

    private fun applyAudioFlags(state: SettingsState) {
        SoundService.setMusicEnabled(state.musicEnabled)
        SoundService.setMuted(!state.sfxEnabled)
        SoundService.setCatVoiceEnabled(state.catVoiceEnabled)
        SoundService.setHapticEnabled(state.hapticEnabled)
    }

    fun setMusicEnabled(enabled: Boolean) = save(_settingsFlow.value.copy(musicEnabled = enabled))
    fun setSfxEnabled(enabled: Boolean) = save(_settingsFlow.value.copy(sfxEnabled = enabled))
    fun setCatVoiceEnabled(enabled: Boolean) = save(_settingsFlow.value.copy(catVoiceEnabled = enabled))
    fun setHapticEnabled(enabled: Boolean) = save(_settingsFlow.value.copy(hapticEnabled = enabled))
    fun setPatternMode(enabled: Boolean) = save(_settingsFlow.value.copy(patternMode = enabled))

    companion object {
        private const val BOX_NAME = "settings_box"
        private const val KEY = "settings_data"
    }
}
