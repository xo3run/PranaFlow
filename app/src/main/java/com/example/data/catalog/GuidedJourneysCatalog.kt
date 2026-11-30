package com.example.data.catalog

import com.example.data.model.BreathingPreset
import com.example.data.model.GuidedJourney
import com.example.data.model.JourneyMoodPalette
import com.example.data.model.VisualizationCue

object GuidedJourneysCatalog {

    val journeys: List<GuidedJourney> = listOf(
        GuidedJourney(
            id = "dawn_balance",
            title = "Dawn Balance",
            sanskritSubtitle = "Nadi Shodhana · Ida & Pingala",
            intention = "Harmonize lunar coolness and solar warmth as morning light rises.",
            preset = BreathingPreset(
                name = "Dawn Balance",
                subtitle = "Gentle retention · 4-4-6",
                inhaleSec = 4,
                holdInternalSec = 4,
                exhaleSec = 6,
                holdExternalSec = 0,
                defaultRounds = 8,
            ),
            rounds = 8,
            palette = JourneyMoodPalette.DAWN_SAGE,
            stages = listOf(
                VisualizationCue(
                    stageNumber = 1,
                    stageTitle = "Arriving at the Spine",
                    prompt = "Picture a tall silver thread rising gently from the base of your spine to the crown. Let your shoulders soften.",
                    fromRound = 1,
                    toRound = 2,
                ),
                VisualizationCue(
                    stageNumber = 2,
                    stageTitle = "Lunar & Solar Streams",
                    prompt = "See cool sage moonlight enter your left nostril and warm amber dawn light flow out through the right.",
                    fromRound = 3,
                    toRound = 5,
                ),
                VisualizationCue(
                    stageNumber = 3,
                    stageTitle = "Meeting at the Brow",
                    prompt = "During each brief hold, watch both streams meet as a quiet golden sphere behind the center of your eyebrows.",
                    fromRound = 6,
                    toRound = 8,
                ),
            ),
        ),
        GuidedJourney(
            id = "lunar_cooling",
            title = "Lunar Cooling",
            sanskritSubtitle = "Chandra Bhedana Rhythm",
            intention = "Quiet mental chatter with silver mist imagery and unhurried exhales.",
            preset = BreathingPreset(
                name = "Lunar Cooling",
                subtitle = "Extended exhale · 4-2-8",
                inhaleSec = 4,
                holdInternalSec = 2,
                exhaleSec = 8,
                holdExternalSec = 0,
                defaultRounds = 9,
            ),
            rounds = 9,
            palette = JourneyMoodPalette.LUNAR_MIST,
            stages = listOf(
                VisualizationCue(
                    stageNumber = 1,
                    stageTitle = "Still Lake Surface",
                    prompt = "Imagine sitting beside a windless mountain lake at twilight. Each breath leaves the water smoother than before.",
                    fromRound = 1,
                    toRound = 3,
                ),
                VisualizationCue(
                    stageNumber = 2,
                    stageTitle = "Silver Cooling Mist",
                    prompt = "Draw in cool, pale-blue moonlight on every inhale. Sense heat and restlessness dissolving across your chest.",
                    fromRound = 4,
                    toRound = 6,
                ),
                VisualizationCue(
                    stageNumber = 3,
                    stageTitle = "Long Unhurried Release",
                    prompt = "On the eight-second exhale, let thoughts drift away like mist lifting off calm water into open night air.",
                    fromRound = 7,
                    toRound = 9,
                ),
            ),
        ),
        GuidedJourney(
            id = "solar_clarity",
            title = "Solar Clarity",
            sanskritSubtitle = "Surya Awakening · 4-4-4-2",
            intention = "Cultivate steady focus and clear energy before deep work or study.",
            preset = BreathingPreset(
                name = "Solar Clarity",
                subtitle = "Four-part rhythm · 4-4-4-2",
                inhaleSec = 4,
                holdInternalSec = 4,
                exhaleSec = 4,
                holdExternalSec = 2,
                defaultRounds = 9,
            ),
            rounds = 9,
            palette = JourneyMoodPalette.SOLAR_AMBER,
            stages = listOf(
                VisualizationCue(
                    stageNumber = 1,
                    stageTitle = "Warm Horizon Ember",
                    prompt = "Visualize a soft amber sun resting just above the horizon, casting gentle warmth across your face and palms.",
                    fromRound = 1,
                    toRound = 3,
                ),
                VisualizationCue(
                    stageNumber = 2,
                    stageTitle = "Luminous Breath Arc",
                    prompt = "Trace a golden arc up one side of the nose, pause at the peak, and release smoothly down the opposite side.",
                    fromRound = 4,
                    toRound = 6,
                ),
                VisualizationCue(
                    stageNumber = 3,
                    stageTitle = "Quiet Pause in Empty Space",
                    prompt = "Notice the two-second pause after exhaling—a crisp, alert silence where clarity gathers effortlessly.",
                    fromRound = 7,
                    toRound = 9,
                ),
            ),
        ),
        GuidedJourney(
            id = "third_eye_stillness",
            title = "Third-Eye Stillness",
            sanskritSubtitle = "Classic 1:4:2 · Antar Kumbhaka",
            intention = "Enter traditional pranayama retention with anchored Ajna visualization.",
            preset = BreathingPreset(
                name = "Classic 1:4:2",
                subtitle = "Traditional Kumbhaka · 3-12-6",
                inhaleSec = 3,
                holdInternalSec = 12,
                exhaleSec = 6,
                holdExternalSec = 0,
                defaultRounds = 6,
            ),
            rounds = 6,
            palette = JourneyMoodPalette.BROW_GOLD,
            stages = listOf(
                VisualizationCue(
                    stageNumber = 1,
                    stageTitle = "Gathering Prana",
                    prompt = "Inhale lightly without strain. Feel breath gathering upward into a quiet point behind the eyebrow center.",
                    fromRound = 1,
                    toRound = 2,
                ),
                VisualizationCue(
                    stageNumber = 2,
                    stageTitle = "Resting in Kumbhaka",
                    prompt = "Inside the twelve-second hold, soften your jaw and eyelids. Imagine a steady flame untouched by any wind.",
                    fromRound = 3,
                    toRound = 4,
                ),
                VisualizationCue(
                    stageNumber = 3,
                    stageTitle = "Effortless Dissolution",
                    prompt = "Exhale twice as slowly as you inhaled, radiating stillness outward through your ribs, hands, and floor.",
                    fromRound = 5,
                    toRound = 6,
                ),
            ),
        ),
        GuidedJourney(
            id = "twilight_unwind",
            title = "Twilight Unwind",
            sanskritSubtitle = "Zero-Hold Deep Rest · 4-0-8",
            intention = "Release the day completely with continuous, unstrained alternate breathing.",
            preset = BreathingPreset(
                name = "Twilight Unwind",
                subtitle = "No retention · 4-0-8",
                inhaleSec = 4,
                holdInternalSec = 0,
                exhaleSec = 8,
                holdExternalSec = 0,
                defaultRounds = 12,
            ),
            rounds = 12,
            palette = JourneyMoodPalette.TWILIGHT_EARTH,
            stages = listOf(
                VisualizationCue(
                    stageNumber = 1,
                    stageTitle = "Weight Into the Earth",
                    prompt = "With no holds required, allow every breath to swing like a slow pendulum. Feel gravity cradling your posture.",
                    fromRound = 1,
                    toRound = 4,
                ),
                VisualizationCue(
                    stageNumber = 2,
                    stageTitle = "Golden Dusk Horizon",
                    prompt = "Picture warm sand fading into deep forest twilight. Every eight-second exhale dims the noise of the day.",
                    fromRound = 5,
                    toRound = 8,
                ),
                VisualizationCue(
                    stageNumber = 3,
                    stageTitle = "Softening Into Rest",
                    prompt = "Let the breath become finer and quieter, leaving a lingering sense of spaciousness across your entire body.",
                    fromRound = 9,
                    toRound = 12,
                ),
            ),
        ),
    )

    fun findById(id: String): GuidedJourney? = journeys.firstOrNull { it.id == id }
}
