package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pranaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pranaflow_settings"
)

data class SensorySettings(
    val chimesEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val selectedPresetId: Long = 0L,
    val selectedRounds: Int = 9,
    val selectedVoiceId: String? = null,
    val voiceSpeechRate: Float = 0.68f,
    val voicePitch: Float = 0.90f,
    val voiceSoothingCadence: Boolean = true,
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val CHIMES_ENABLED = booleanPreferencesKey("chimes_enabled")
        val VOICE_ENABLED = booleanPreferencesKey("voice_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SELECTED_PRESET_ID = longPreferencesKey("selected_preset_id")
        val SELECTED_ROUNDS = intPreferencesKey("selected_rounds")
        val SELECTED_VOICE_ID = stringPreferencesKey("selected_voice_id")
        val VOICE_SPEECH_RATE = floatPreferencesKey("voice_speech_rate")
        val VOICE_PITCH = floatPreferencesKey("voice_pitch")
        val VOICE_SOOTHING_CADENCE = booleanPreferencesKey("voice_soothing_cadence")
    }

    val settingsFlow: Flow<SensorySettings> = context.pranaDataStore.data.map { prefs ->
        SensorySettings(
            chimesEnabled = prefs[Keys.CHIMES_ENABLED] ?: true,
            voiceEnabled = prefs[Keys.VOICE_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            selectedPresetId = prefs[Keys.SELECTED_PRESET_ID] ?: 0L,
            selectedRounds = prefs[Keys.SELECTED_ROUNDS] ?: 9,
            selectedVoiceId = prefs[Keys.SELECTED_VOICE_ID]?.takeIf { it.isNotBlank() },
            voiceSpeechRate = (prefs[Keys.VOICE_SPEECH_RATE] ?: 0.68f).coerceIn(0.50f, 1.05f),
            voicePitch = (prefs[Keys.VOICE_PITCH] ?: 0.90f).coerceIn(0.75f, 1.15f),
            voiceSoothingCadence = prefs[Keys.VOICE_SOOTHING_CADENCE] ?: true,
        )
    }

    suspend fun setChimesEnabled(enabled: Boolean) {
        context.pranaDataStore.edit { it[Keys.CHIMES_ENABLED] = enabled }
    }

    suspend fun setVoiceEnabled(enabled: Boolean) {
        context.pranaDataStore.edit { it[Keys.VOICE_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.pranaDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSelectedPreset(presetId: Long, rounds: Int? = null) {
        context.pranaDataStore.edit { prefs ->
            prefs[Keys.SELECTED_PRESET_ID] = presetId
            if (rounds != null) {
                prefs[Keys.SELECTED_ROUNDS] = rounds
            }
        }
    }

    suspend fun setSelectedRounds(rounds: Int) {
        context.pranaDataStore.edit { it[Keys.SELECTED_ROUNDS] = rounds }
    }

    suspend fun setSelectedVoiceId(voiceId: String?) {
        context.pranaDataStore.edit { prefs ->
            if (voiceId.isNullOrBlank()) {
                prefs.remove(Keys.SELECTED_VOICE_ID)
            } else {
                prefs[Keys.SELECTED_VOICE_ID] = voiceId
            }
        }
    }

    suspend fun setVoiceSpeechRate(rate: Float) {
        context.pranaDataStore.edit { it[Keys.VOICE_SPEECH_RATE] = rate.coerceIn(0.50f, 1.05f) }
    }

    suspend fun setVoicePitch(pitch: Float) {
        context.pranaDataStore.edit { it[Keys.VOICE_PITCH] = pitch.coerceIn(0.75f, 1.15f) }
    }

    suspend fun setVoiceSoothingCadence(soothing: Boolean) {
        context.pranaDataStore.edit { it[Keys.VOICE_SOOTHING_CADENCE] = soothing }
    }
}
