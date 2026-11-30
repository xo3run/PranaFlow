package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SensoryEngine
import com.example.audio.VoiceOption
import com.example.data.catalog.GuidedJourneysCatalog
import com.example.data.local.PranaDatabase
import com.example.data.local.SensorySettings
import com.example.data.local.SettingsStore
import com.example.data.model.BreathPhase
import com.example.data.model.BreathingPreset
import com.example.data.model.GuidedJourney
import com.example.data.model.MoodTag
import com.example.data.model.PracticeSession
import com.example.data.model.SessionMode
import com.example.data.model.VisualizationCue
import com.example.data.repository.PranayamaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil

sealed interface SessionStatus {
    data object Idle : SessionStatus
    data object Preparing : SessionStatus
    data object Running : SessionStatus
    data object Paused : SessionStatus
    data class Completed(val summary: CompletedSessionSummary) : SessionStatus
}

data class CompletedSessionSummary(
    val title: String,
    val mode: SessionMode,
    val ratioSummary: String,
    val roundsCompleted: Int,
    val durationSec: Int,
)

private data class EngineState(
    val status: SessionStatus = SessionStatus.Idle,
    val activeJourney: GuidedJourney? = null,
    val activePhase: BreathPhase = BreathPhase.READY,
    val phaseIndex: Int = 0,
    val phaseProgress: Float = 0f,
    val phaseDurationSec: Int = 0,
    val phaseRemainingSec: Int = 0,
    val currentRound: Int = 1,
    val totalRounds: Int = 9,
    val elapsedInPhaseMs: Long = 0L,
    val totalSessionElapsedMs: Long = 0L,
    val hapticPulseToken: Long = 0L,
)

data class PranayamaUiState(
    val presets: List<BreathingPreset> = emptyList(),
    val selectedPreset: BreathingPreset? = null,
    val selectedRounds: Int = 9,
    val activeJourney: GuidedJourney? = null,
    val status: SessionStatus = SessionStatus.Idle,
    val activePhase: BreathPhase = BreathPhase.READY,
    val phaseProgress: Float = 0f,
    val phaseRemainingSec: Int = 0,
    val currentRound: Int = 1,
    val totalRounds: Int = 9,
    val currentVisualization: VisualizationCue? = null,
    val settings: SensorySettings = SensorySettings(),
    val availableVoices: List<VoiceOption> = emptyList(),
    val hapticPulseToken: Long = 0L,
    val sessions: List<PracticeSession> = emptyList(),
    val streakDays: Int = 0,
    val totalMinutes: Int = 0,
    val totalRoundsCompleted: Int = 0,
    val journeys: List<GuidedJourney> = GuidedJourneysCatalog.journeys,
)

class PranayamaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = PranaDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val repository = PranayamaRepository(database.pranayamaDao(), settingsStore)
    private val sensoryEngine = SensoryEngine(application)

    private val engineState = MutableStateFlow(EngineState())
    private var tickerJob: Job? = null
    private var lastSpokenStageNumber: Int = -1

    val uiState: StateFlow<PranayamaUiState> = combine(
        repository.presets,
        repository.sessions,
        repository.settings,
        sensoryEngine.availableVoices,
        engineState,
    ) { presets, sessions, settings, voices, engine ->
        sensoryEngine.applyVoiceSettings(settings)

        val selectedPreset = presets.firstOrNull { it.id == settings.selectedPresetId }
            ?: presets.firstOrNull()

        val activePreset = engine.activeJourney?.preset ?: selectedPreset
        val currentViz = engine.activeJourney?.let { journey ->
            journey.stages.firstOrNull { cue ->
                engine.currentRound in cue.fromRound..cue.toRound
            } ?: journey.stages.lastOrNull()
        }

        val totalSeconds = sessions.sumOf { it.durationSec }
        val totalRoundsAll = sessions.sumOf { it.roundsCompleted }
        val streak = PranayamaRepository.computeCurrentStreakDays(sessions)

        PranayamaUiState(
            presets = presets,
            selectedPreset = activePreset,
            selectedRounds = if (engine.activeJourney != null) engine.activeJourney.rounds else settings.selectedRounds,
            activeJourney = engine.activeJourney,
            status = engine.status,
            activePhase = engine.activePhase,
            phaseProgress = engine.phaseProgress,
            phaseRemainingSec = engine.phaseRemainingSec,
            currentRound = engine.currentRound,
            totalRounds = if (engine.status == SessionStatus.Idle) {
                engine.activeJourney?.rounds ?: settings.selectedRounds
            } else {
                engine.totalRounds
            },
            currentVisualization = currentViz,
            settings = settings,
            availableVoices = voices,
            hapticPulseToken = engine.hapticPulseToken,
            sessions = sessions,
            streakDays = streak,
            totalMinutes = (totalSeconds / 60).coerceAtLeast(if (totalSeconds > 0) 1 else 0),
            totalRoundsCompleted = totalRoundsAll,
            journeys = GuidedJourneysCatalog.journeys,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PranayamaUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectPreset(preset: BreathingPreset) {
        if (engineState.value.status != SessionStatus.Idle) return
        viewModelScope.launch {
            repository.setSelectedPreset(preset.id, preset.defaultRounds)
        }
    }

    fun selectRounds(rounds: Int) {
        if (engineState.value.status != SessionStatus.Idle) return
        viewModelScope.launch {
            repository.setSelectedRounds(rounds.coerceIn(1, 60))
        }
    }

    fun toggleChimes() {
        val current = uiState.value.settings.chimesEnabled
        viewModelScope.launch { repository.setChimesEnabled(!current) }
    }

    fun toggleVoice() {
        val next = !uiState.value.settings.voiceEnabled
        if (!next) sensoryEngine.stopSpeech()
        viewModelScope.launch { repository.setVoiceEnabled(next) }
    }

    fun toggleHaptics() {
        val current = uiState.value.settings.hapticsEnabled
        viewModelScope.launch { repository.setHapticsEnabled(!current) }
    }

    fun setSelectedVoice(voiceId: String?) {
        viewModelScope.launch {
            repository.setSelectedVoiceId(voiceId)
            val s = uiState.value.settings
            sensoryEngine.previewVoice(
                voiceId = voiceId,
                speechRate = s.voiceSpeechRate,
                pitch = s.voicePitch,
                soothingCadence = s.voiceSoothingCadence,
            )
        }
    }

    fun setVoiceSpeechRate(rate: Float) {
        viewModelScope.launch {
            repository.setVoiceSpeechRate(rate)
        }
    }

    fun setVoicePitch(pitch: Float) {
        viewModelScope.launch {
            repository.setVoicePitch(pitch)
        }
    }

    fun setVoiceSoothingCadence(soothing: Boolean) {
        viewModelScope.launch {
            repository.setVoiceSoothingCadence(soothing)
        }
    }

    fun previewCurrentVoice(voiceId: String? = uiState.value.settings.selectedVoiceId) {
        val s = uiState.value.settings
        sensoryEngine.previewVoice(
            voiceId = voiceId,
            speechRate = s.voiceSpeechRate,
            pitch = s.voicePitch,
            soothingCadence = s.voiceSoothingCadence,
        )
    }

    fun saveCustomPreset(
        name: String,
        inhaleSec: Int,
        holdInternalSec: Int,
        exhaleSec: Int,
        holdExternalSec: Int,
        rounds: Int,
    ) {
        val trimmed = name.trim().ifEmpty { "Custom Rhythm" }
        val subtitle = buildString {
            append("Custom · $inhaleSec-$holdInternalSec-$exhaleSec")
            if (holdExternalSec > 0) append("-$holdExternalSec")
        }
        val preset = BreathingPreset(
            name = trimmed,
            subtitle = subtitle,
            inhaleSec = inhaleSec.coerceIn(2, 20),
            holdInternalSec = holdInternalSec.coerceIn(0, 40),
            exhaleSec = exhaleSec.coerceIn(2, 30),
            holdExternalSec = holdExternalSec.coerceIn(0, 20),
            defaultRounds = rounds.coerceIn(1, 60),
            isBuiltIn = false,
        )
        viewModelScope.launch {
            val newId = repository.saveCustomPreset(preset)
            repository.setSelectedPreset(newId, preset.defaultRounds)
        }
    }

    fun deleteCustomPreset(preset: BreathingPreset) {
        if (preset.isBuiltIn) return
        viewModelScope.launch {
            repository.deleteCustomPreset(preset.id)
        }
    }

    fun startTimerPractice() {
        val preset = uiState.value.selectedPreset ?: return
        val rounds = uiState.value.selectedRounds.coerceAtLeast(1)
        startSessionInternal(preset = preset, rounds = rounds, journey = null)
    }

    fun startGuidedJourney(journey: GuidedJourney) {
        startSessionInternal(preset = journey.preset, rounds = journey.rounds, journey = journey)
    }

    private fun startSessionInternal(
        preset: BreathingPreset,
        rounds: Int,
        journey: GuidedJourney?,
    ) {
        tickerJob?.cancel()
        lastSpokenStageNumber = -1
        val prepareDuration = 3
        engineState.update {
            EngineState(
                status = SessionStatus.Preparing,
                activeJourney = journey,
                activePhase = BreathPhase.PREPARE,
                phaseIndex = 0,
                phaseProgress = 0f,
                phaseDurationSec = prepareDuration,
                phaseRemainingSec = prepareDuration,
                currentRound = 1,
                totalRounds = rounds,
                elapsedInPhaseMs = 0L,
                totalSessionElapsedMs = 0L,
                hapticPulseToken = it.hapticPulseToken + if (uiState.value.settings.hapticsEnabled) 1 else 0,
            )
        }
        sensoryEngine.playPhaseCue(BreathPhase.PREPARE, uiState.value.settings)
        launchTicker(preset)
    }

    fun pauseSession() {
        val current = engineState.value
        if (current.status != SessionStatus.Running && current.status != SessionStatus.Preparing) return
        tickerJob?.cancel()
        sensoryEngine.stopSpeech()
        engineState.update { it.copy(status = SessionStatus.Paused) }
    }

    fun resumeSession() {
        val current = engineState.value
        if (current.status != SessionStatus.Paused) return
        val preset = current.activeJourney?.preset ?: uiState.value.selectedPreset ?: return
        val resumedStatus = if (current.activePhase == BreathPhase.PREPARE) {
            SessionStatus.Preparing
        } else {
            SessionStatus.Running
        }
        engineState.update { it.copy(status = resumedStatus) }
        launchTicker(preset)
    }

    fun endSessionEarly() {
        tickerJob?.cancel()
        sensoryEngine.stopSpeech()
        val current = engineState.value
        val preset = current.activeJourney?.preset ?: uiState.value.selectedPreset
        val completedRounds = if (current.status == SessionStatus.Preparing) {
            0
        } else {
            (current.currentRound - 1).coerceAtLeast(0)
        }
        val elapsedSec = (current.totalSessionElapsedMs / 1000L).toInt()

        if (completedRounds >= 1 && preset != null) {
            val journey = current.activeJourney
            engineState.update {
                it.copy(
                    status = SessionStatus.Completed(
                        CompletedSessionSummary(
                            title = journey?.title ?: preset.name,
                            mode = if (journey != null) SessionMode.GUIDED else SessionMode.TIMER,
                            ratioSummary = preset.ratioLabel,
                            roundsCompleted = completedRounds,
                            durationSec = elapsedSec.coerceAtLeast(10),
                        )
                    )
                )
            }
        } else {
            resetToIdle()
        }
    }

    fun saveCompletedSession(moodTag: MoodTag?) {
        val status = engineState.value.status
        if (status !is SessionStatus.Completed) {
            resetToIdle()
            return
        }
        val summary = status.summary
        viewModelScope.launch {
            repository.recordSession(
                PracticeSession(
                    completedAtEpochMs = System.currentTimeMillis(),
                    title = summary.title,
                    mode = summary.mode,
                    ratioSummary = summary.ratioSummary,
                    roundsCompleted = summary.roundsCompleted,
                    durationSec = summary.durationSec,
                    moodTag = moodTag,
                )
            )
            resetToIdle()
        }
    }

    fun dismissCompletedSession() {
        resetToIdle()
    }

    fun resetToIdle() {
        tickerJob?.cancel()
        sensoryEngine.stopSpeech()
        lastSpokenStageNumber = -1
        engineState.value = EngineState()
    }

    fun deleteSession(session: PracticeSession) {
        viewModelScope.launch {
            repository.deleteSession(session.id)
        }
    }

    fun findJourneyForSession(session: PracticeSession): GuidedJourney? {
        if (session.mode != SessionMode.GUIDED) return null
        return GuidedJourneysCatalog.journeys.firstOrNull { it.title == session.title }
    }

    fun applyPresetFromSession(session: PracticeSession) {
        if (engineState.value.status != SessionStatus.Idle) return
        val match = uiState.value.presets.firstOrNull {
            it.name == session.title || it.ratioLabel == session.ratioSummary
        }
        viewModelScope.launch {
            if (match != null) {
                repository.setSelectedPreset(match.id, session.roundsCompleted.coerceIn(1, 60))
            } else {
                repository.setSelectedRounds(session.roundsCompleted.coerceIn(1, 60))
            }
        }
    }

    private fun launchTicker(preset: BreathingPreset) {
        val phases = preset.activePhases()
        if (phases.isEmpty()) {
            resetToIdle()
            return
        }

        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            var lastTickMs = SystemClock.elapsedRealtime()
            while (isActive) {
                delay(40L)
                val nowMs = SystemClock.elapsedRealtime()
                val deltaMs = (nowMs - lastTickMs).coerceIn(0L, 250L)
                lastTickMs = nowMs

                val state = engineState.value
                if (state.status != SessionStatus.Running && state.status != SessionStatus.Preparing) {
                    break
                }

                val durationMs = (state.phaseDurationSec * 1000L).coerceAtLeast(1000L)
                val newElapsedMs = state.elapsedInPhaseMs + deltaMs
                val newTotalElapsedMs = if (state.status == SessionStatus.Running) {
                    state.totalSessionElapsedMs + deltaMs
                } else {
                    state.totalSessionElapsedMs
                }

                if (newElapsedMs < durationMs) {
                    val progress = (newElapsedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    val remainingSec = ceil((durationMs - newElapsedMs) / 1000.0).toInt().coerceAtLeast(1)
                    engineState.update {
                        it.copy(
                            phaseProgress = progress,
                            phaseRemainingSec = remainingSec,
                            elapsedInPhaseMs = newElapsedMs,
                            totalSessionElapsedMs = newTotalElapsedMs,
                        )
                    }
                } else {
                    advanceToNextStep(state, phases, newTotalElapsedMs, preset)
                }
            }
        }
    }

    private fun advanceToNextStep(
        state: EngineState,
        phases: List<Pair<BreathPhase, Int>>,
        totalElapsedMs: Long,
        preset: BreathingPreset,
    ) {
        val settings = uiState.value.settings

        if (state.status == SessionStatus.Preparing) {
            val (firstPhase, firstDuration) = phases.first()
            engineState.update {
                it.copy(
                    status = SessionStatus.Running,
                    activePhase = firstPhase,
                    phaseIndex = 0,
                    phaseProgress = 0f,
                    phaseDurationSec = firstDuration,
                    phaseRemainingSec = firstDuration,
                    currentRound = 1,
                    elapsedInPhaseMs = 0L,
                    totalSessionElapsedMs = 0L,
                    hapticPulseToken = it.hapticPulseToken + if (settings.hapticsEnabled) 1 else 0,
                )
            }
            sensoryEngine.playPhaseCue(firstPhase, settings)
            maybeSpeakGuidedStage(state.activeJourney, round = 1, settings = settings)
            return
        }

        val nextPhaseIndex = state.phaseIndex + 1
        if (nextPhaseIndex < phases.size) {
            val (nextPhase, nextDuration) = phases[nextPhaseIndex]
            engineState.update {
                it.copy(
                    activePhase = nextPhase,
                    phaseIndex = nextPhaseIndex,
                    phaseProgress = 0f,
                    phaseDurationSec = nextDuration,
                    phaseRemainingSec = nextDuration,
                    elapsedInPhaseMs = 0L,
                    totalSessionElapsedMs = totalElapsedMs,
                    hapticPulseToken = it.hapticPulseToken + if (settings.hapticsEnabled) 1 else 0,
                )
            }
            sensoryEngine.playPhaseCue(nextPhase, settings)
            return
        }

        val nextRound = state.currentRound + 1
        if (nextRound <= state.totalRounds) {
            val (firstPhase, firstDuration) = phases.first()
            engineState.update {
                it.copy(
                    activePhase = firstPhase,
                    phaseIndex = 0,
                    phaseProgress = 0f,
                    phaseDurationSec = firstDuration,
                    phaseRemainingSec = firstDuration,
                    currentRound = nextRound,
                    elapsedInPhaseMs = 0L,
                    totalSessionElapsedMs = totalElapsedMs,
                    hapticPulseToken = it.hapticPulseToken + if (settings.hapticsEnabled) 1 else 0,
                )
            }
            sensoryEngine.playPhaseCue(firstPhase, settings)
            maybeSpeakGuidedStage(state.activeJourney, round = nextRound, settings = settings)
        } else {
            tickerJob?.cancel()
            val journey = state.activeJourney
            val completedDurationSec = (totalElapsedMs / 1000L).toInt()
                .coerceAtLeast(preset.roundDurationSec * state.totalRounds)

            engineState.update {
                it.copy(
                    status = SessionStatus.Completed(
                        CompletedSessionSummary(
                            title = journey?.title ?: preset.name,
                            mode = if (journey != null) SessionMode.GUIDED else SessionMode.TIMER,
                            ratioSummary = preset.ratioLabel,
                            roundsCompleted = state.totalRounds,
                            durationSec = completedDurationSec,
                        )
                    ),
                    phaseProgress = 1f,
                    phaseRemainingSec = 0,
                    hapticPulseToken = it.hapticPulseToken + if (settings.hapticsEnabled) 1 else 0,
                )
            }
            sensoryEngine.playCompletionChime(settings)
        }
    }

    private fun maybeSpeakGuidedStage(
        journey: GuidedJourney?,
        round: Int,
        settings: SensorySettings,
    ) {
        if (journey == null) return
        val stage = journey.stages.firstOrNull { round in it.fromRound..it.toRound } ?: return
        if (stage.stageNumber != lastSpokenStageNumber) {
            lastSpokenStageNumber = stage.stageNumber
            sensoryEngine.speakGuidedPrompt(stage.prompt, settings)
        }
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        sensoryEngine.release()
    }
}
