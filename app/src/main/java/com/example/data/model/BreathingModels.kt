package com.example.data.model

enum class NostrilSide {
    LEFT,
    RIGHT,
    BOTH,
    NONE,
}

enum class BreathPhase(
    val activeNostril: NostrilSide,
    val isInhale: Boolean,
    val isHold: Boolean,
    val isExhale: Boolean,
) {
    READY(NostrilSide.NONE, isInhale = false, isHold = false, isExhale = false),
    PREPARE(NostrilSide.NONE, isInhale = false, isHold = false, isExhale = false),
    INHALE_LEFT(NostrilSide.LEFT, isInhale = true, isHold = false, isExhale = false),
    HOLD_INTERNAL_LEFT(NostrilSide.BOTH, isInhale = false, isHold = true, isExhale = false),
    EXHALE_RIGHT(NostrilSide.RIGHT, isInhale = false, isHold = false, isExhale = true),
    HOLD_EXTERNAL_RIGHT(NostrilSide.BOTH, isInhale = false, isHold = true, isExhale = false),
    INHALE_RIGHT(NostrilSide.RIGHT, isInhale = true, isHold = false, isExhale = false),
    HOLD_INTERNAL_RIGHT(NostrilSide.BOTH, isInhale = false, isHold = true, isExhale = false),
    EXHALE_LEFT(NostrilSide.LEFT, isInhale = false, isHold = false, isExhale = true),
    HOLD_EXTERNAL_LEFT(NostrilSide.BOTH, isInhale = false, isHold = true, isExhale = false),
}

enum class SessionMode {
    TIMER,
    GUIDED,
}

enum class MoodTag(val displayName: String) {
    GROUNDED("Grounded"),
    CLEAR("Clear"),
    PEACEFUL("Peaceful"),
    ENERGIZED("Energized"),
    RESTED("Rested"),
}

data class BreathingPreset(
    val id: Long = 0L,
    val name: String,
    val subtitle: String,
    val inhaleSec: Int,
    val holdInternalSec: Int,
    val exhaleSec: Int,
    val holdExternalSec: Int = 0,
    val defaultRounds: Int = 9,
    val isBuiltIn: Boolean = false,
) {
    val ratioLabel: String
        get() = if (holdExternalSec > 0) {
            "$inhaleSec-$holdInternalSec-$exhaleSec-$holdExternalSec"
        } else {
            "$inhaleSec-$holdInternalSec-$exhaleSec"
        }

    /** Duration of one complete Anuloma Viloma round (Left-to-Right + Right-to-Left). */
    val roundDurationSec: Int
        get() = 2 * (inhaleSec + holdInternalSec + exhaleSec + holdExternalSec)

    fun activePhases(): List<Pair<BreathPhase, Int>> = buildList {
        add(BreathPhase.INHALE_LEFT to inhaleSec)
        if (holdInternalSec > 0) add(BreathPhase.HOLD_INTERNAL_LEFT to holdInternalSec)
        add(BreathPhase.EXHALE_RIGHT to exhaleSec)
        if (holdExternalSec > 0) add(BreathPhase.HOLD_EXTERNAL_RIGHT to holdExternalSec)
        add(BreathPhase.INHALE_RIGHT to inhaleSec)
        if (holdInternalSec > 0) add(BreathPhase.HOLD_INTERNAL_RIGHT to holdInternalSec)
        add(BreathPhase.EXHALE_LEFT to exhaleSec)
        if (holdExternalSec > 0) add(BreathPhase.HOLD_EXTERNAL_LEFT to holdExternalSec)
    }
}

data class PracticeSession(
    val id: Long = 0L,
    val completedAtEpochMs: Long,
    val title: String,
    val mode: SessionMode,
    val ratioSummary: String,
    val roundsCompleted: Int,
    val durationSec: Int,
    val moodTag: MoodTag?,
)

data class VisualizationCue(
    val stageNumber: Int,
    val stageTitle: String,
    val prompt: String,
    val fromRound: Int,
    val toRound: Int,
)

enum class JourneyMoodPalette {
    DAWN_SAGE,
    LUNAR_MIST,
    SOLAR_AMBER,
    BROW_GOLD,
    TWILIGHT_EARTH,
}

data class GuidedJourney(
    val id: String,
    val title: String,
    val sanskritSubtitle: String,
    val intention: String,
    val preset: BreathingPreset,
    val rounds: Int,
    val palette: JourneyMoodPalette,
    val stages: List<VisualizationCue>,
) {
    val estimatedMinutes: Int
        get() = ((preset.roundDurationSec * rounds) / 60f).coerceAtLeast(1f).toInt()
}
