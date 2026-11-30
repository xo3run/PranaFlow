package com.example

import com.example.data.model.BreathPhase
import com.example.data.model.BreathingPreset
import com.example.data.model.MoodTag
import com.example.data.model.PracticeSession
import com.example.data.model.SessionMode
import com.example.data.repository.PranayamaRepository
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.concurrent.TimeUnit

class PranayamaLogicTest {

    @Test
    fun `activePhases skips zero holds and alternates nostrils properly`() {
        val noHoldPreset = BreathingPreset(
            name = "Gentle",
            subtitle = "",
            inhaleSec = 4,
            holdInternalSec = 0,
            exhaleSec = 6,
            holdExternalSec = 0,
        )
        val phases = noHoldPreset.activePhases()
        assertEquals(
            listOf(
                BreathPhase.INHALE_LEFT to 4,
                BreathPhase.EXHALE_RIGHT to 6,
                BreathPhase.INHALE_RIGHT to 4,
                BreathPhase.EXHALE_LEFT to 6,
            ),
            phases,
        )
        assertEquals(20, noHoldPreset.roundDurationSec)
    }

    @Test
    fun `activePhases includes internal and external Kumbhaka when non-zero`() {
        val fullPreset = BreathingPreset(
            name = "Full",
            subtitle = "",
            inhaleSec = 4,
            holdInternalSec = 8,
            exhaleSec = 8,
            holdExternalSec = 2,
        )
        val phases = fullPreset.activePhases()
        assertEquals(8, phases.size)
        assertEquals(BreathPhase.HOLD_INTERNAL_LEFT, phases[1].first)
        assertEquals(BreathPhase.HOLD_EXTERNAL_RIGHT, phases[3].first)
        assertEquals(BreathPhase.HOLD_INTERNAL_RIGHT, phases[5].first)
        assertEquals(BreathPhase.HOLD_EXTERNAL_LEFT, phases[7].first)
        assertEquals(44, fullPreset.roundDurationSec)
    }

    @Test
    fun `computeCurrentStreakDays counts consecutive days accurately`() {
        val now = 1_796_058_000_000L
        val oneDayMs = TimeUnit.DAYS.toMillis(1)
        val sessions = listOf(
            PracticeSession(
                id = 1,
                completedAtEpochMs = now,
                title = "Dawn Balance",
                mode = SessionMode.GUIDED,
                ratioSummary = "4-4-6",
                roundsCompleted = 8,
                durationSec = 224,
                moodTag = MoodTag.GROUNDED,
            ),
            PracticeSession(
                id = 2,
                completedAtEpochMs = now - oneDayMs,
                title = "Gentle Balance",
                mode = SessionMode.TIMER,
                ratioSummary = "4-0-4",
                roundsCompleted = 9,
                durationSec = 144,
                moodTag = MoodTag.CLEAR,
            ),
            PracticeSession(
                id = 3,
                completedAtEpochMs = now - 3 * oneDayMs,
                title = "Older",
                mode = SessionMode.TIMER,
                ratioSummary = "4-0-4",
                roundsCompleted = 6,
                durationSec = 96,
                moodTag = null,
            ),
        )
        assertEquals(2, PranayamaRepository.computeCurrentStreakDays(sessions, nowMs = now))
    }
}
