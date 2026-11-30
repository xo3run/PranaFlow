package com.example.data.repository

import com.example.data.local.BreathingPresetEntity
import com.example.data.local.PranayamaDao
import com.example.data.local.SensorySettings
import com.example.data.local.SettingsStore
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.BreathingPreset
import com.example.data.model.PracticeSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

class PranayamaRepository(
    private val dao: PranayamaDao,
    private val settingsStore: SettingsStore,
) {
    val presets: Flow<List<BreathingPreset>> = dao.observePresets().map { list ->
        list.map { it.toDomain() }
    }

    val sessions: Flow<List<PracticeSession>> = dao.observeSessions().map { list ->
        list.map { it.toDomain() }
    }

    val settings: Flow<SensorySettings> = settingsStore.settingsFlow

    suspend fun ensureSeeded() {
        if (dao.getPresetCount() == 0) {
            val defaults = listOf(
                BreathingPresetEntity(
                    name = "Gentle Balance",
                    subtitle = "No retention · ideal for settling",
                    inhaleSec = 4,
                    holdInternalSec = 0,
                    exhaleSec = 4,
                    holdExternalSec = 0,
                    defaultRounds = 9,
                    isBuiltIn = true,
                    createdAtEpochMs = 1L,
                ),
                BreathingPresetEntity(
                    name = "Classic Harmony",
                    subtitle = "Equal 1:1:1 · steady clarity",
                    inhaleSec = 4,
                    holdInternalSec = 4,
                    exhaleSec = 4,
                    holdExternalSec = 0,
                    defaultRounds = 9,
                    isBuiltIn = true,
                    createdAtEpochMs = 2L,
                ),
                BreathingPresetEntity(
                    name = "Deep Grounding",
                    subtitle = "Extended exhale · nervous system calm",
                    inhaleSec = 4,
                    holdInternalSec = 2,
                    exhaleSec = 8,
                    holdExternalSec = 0,
                    defaultRounds = 9,
                    isBuiltIn = true,
                    createdAtEpochMs = 3L,
                ),
                BreathingPresetEntity(
                    name = "Traditional 1:4:2",
                    subtitle = "Classic Kumbhaka retention",
                    inhaleSec = 4,
                    holdInternalSec = 16,
                    exhaleSec = 8,
                    holdExternalSec = 0,
                    defaultRounds = 6,
                    isBuiltIn = true,
                    createdAtEpochMs = 4L,
                ),
            )
            dao.insertPresets(defaults)
        }
    }

    suspend fun saveCustomPreset(preset: BreathingPreset): Long {
        return dao.insertPreset(preset.copy(isBuiltIn = false).toEntity())
    }

    suspend fun deleteCustomPreset(id: Long) {
        dao.deleteCustomPreset(id)
    }

    suspend fun recordSession(session: PracticeSession): Long {
        return dao.insertSession(session.toEntity())
    }

    suspend fun deleteSession(id: Long) {
        dao.deleteSession(id)
    }

    suspend fun setChimesEnabled(enabled: Boolean) = settingsStore.setChimesEnabled(enabled)
    suspend fun setVoiceEnabled(enabled: Boolean) = settingsStore.setVoiceEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = settingsStore.setHapticsEnabled(enabled)
    suspend fun setSelectedPreset(presetId: Long, rounds: Int? = null) =
        settingsStore.setSelectedPreset(presetId, rounds)

    suspend fun setSelectedRounds(rounds: Int) = settingsStore.setSelectedRounds(rounds)
    suspend fun setSelectedVoiceId(voiceId: String?) = settingsStore.setSelectedVoiceId(voiceId)
    suspend fun setVoiceSpeechRate(rate: Float) = settingsStore.setVoiceSpeechRate(rate)
    suspend fun setVoicePitch(pitch: Float) = settingsStore.setVoicePitch(pitch)
    suspend fun setVoiceSoothingCadence(soothing: Boolean) =
        settingsStore.setVoiceSoothingCadence(soothing)

    companion object {
        /** Computes consecutive practice days ending today or yesterday (API 24 compatible). */
        fun computeCurrentStreakDays(
            sessions: List<PracticeSession>,
            nowMs: Long = System.currentTimeMillis(),
        ): Int {
            if (sessions.isEmpty()) return 0
            val uniqueDays = sessions
                .map { epochToDayIndex(it.completedAtEpochMs) }
                .distinct()
                .sortedDescending()

            val todayIndex = epochToDayIndex(nowMs)
            val latestDay = uniqueDays.first()
            if (latestDay < todayIndex - 1) return 0

            var streak = 0
            var expectedDay = latestDay
            for (day in uniqueDays) {
                if (day == expectedDay) {
                    streak++
                    expectedDay--
                } else if (day < expectedDay) {
                    break
                }
            }
            return streak
        }

        private fun epochToDayIndex(epochMs: Long): Long {
            val cal = Calendar.getInstance().apply {
                timeInMillis = epochMs
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis)
        }
    }
}
