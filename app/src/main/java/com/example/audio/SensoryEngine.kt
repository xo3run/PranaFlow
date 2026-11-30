package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.example.data.local.SensorySettings
import com.example.data.model.BreathPhase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class VoiceOption(
    val id: String,
    val displayName: String,
    val localeLabel: String,
    val qualityLabel: String,
    val isNetworkRequired: Boolean,
    val qualityScore: Int,
)

class SensoryEngine(context: Context) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var activeToneJob: Job? = null

    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    private var rawVoicesById: Map<String, Voice> = emptyMap()

    private val _availableVoices = MutableStateFlow<List<VoiceOption>>(emptyList())
    val availableVoices: StateFlow<List<VoiceOption>> = _availableVoices.asStateFlow()

    @Volatile
    private var currentSettings: SensorySettings = SensorySettings()

    init {
        tts = runCatching {
            TextToSpeech(context.applicationContext, this)
        }.getOrNull()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            engine.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            val localeResult = engine.setLanguage(Locale.US)
            if (localeResult != TextToSpeech.LANG_MISSING_DATA &&
                localeResult != TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                ttsReady = true
                refreshAvailableVoices(engine)
                applyVoiceSettings(currentSettings)
            }
        }
    }

    private fun refreshAvailableVoices(engine: TextToSpeech) {
        val allVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
        val defaultLang = Locale.getDefault().language
        val filtered = allVoices
            .filter { voice ->
                voice.locale.language == "en" || voice.locale.language == defaultLang
            }
            .ifEmpty { allVoices }

        val ranked = filtered.sortedWith(
            compareByDescending<Voice> { scoreVoice(it) }
                .thenBy { it.isNetworkConnectionRequired }
                .thenBy { it.locale.displayCountry }
                .thenBy { it.name }
        )

        rawVoicesById = ranked.associateBy { it.name }
        val countsByLocale = mutableMapOf<String, Int>()
        _availableVoices.value = ranked.map { voice ->
            val localeTitle = buildLocaleLabel(voice.locale)
            val index = (countsByLocale[localeTitle] ?: 0) + 1
            countsByLocale[localeTitle] = index

            val qualityLabel = when {
                voice.quality >= Voice.QUALITY_VERY_HIGH -> "Studio"
                voice.quality >= Voice.QUALITY_HIGH -> "High Quality"
                voice.quality >= Voice.QUALITY_NORMAL -> "Standard"
                else -> "Basic"
            }
            val modeTag = if (voice.isNetworkConnectionRequired) "Online" else "Offline"
            VoiceOption(
                id = voice.name,
                displayName = "$localeTitle · Voice $index",
                localeLabel = "$qualityLabel · $modeTag",
                qualityLabel = qualityLabel,
                isNetworkRequired = voice.isNetworkConnectionRequired,
                qualityScore = scoreVoice(voice),
            )
        }
    }

    private fun scoreVoice(voice: Voice): Int {
        var score = voice.quality
        if (!voice.isNetworkConnectionRequired) score += 80
        if (voice.locale == Locale.US || voice.locale == Locale.UK) score += 20
        val lower = voice.name.lowercase(Locale.ROOT)
        // Prefer Google neural/local voice identifiers over legacy robotic ones when available
        if ("-x-" in lower) score += 40
        return score
    }

    private fun buildLocaleLabel(locale: Locale): String {
        val lang = locale.getDisplayLanguage(Locale.ENGLISH).ifBlank { locale.language }
        val country = locale.country
        return if (country.isNotBlank()) "$lang ($country)" else lang
    }

    fun applyVoiceSettings(settings: SensorySettings) {
        currentSettings = settings
        val engine = tts ?: return
        if (!ttsReady) return

        runCatching {
            engine.setSpeechRate(settings.voiceSpeechRate.coerceIn(0.50f, 1.05f))
            engine.setPitch(settings.voicePitch.coerceIn(0.75f, 1.15f))

            val chosenVoice = settings.selectedVoiceId?.let { rawVoicesById[it] }
                ?: _availableVoices.value.firstOrNull()?.id?.let { rawVoicesById[it] }

            if (chosenVoice != null) {
                engine.voice = chosenVoice
            }
        }
    }

    fun playPhaseCue(
        phase: BreathPhase,
        settings: SensorySettings,
    ) {
        currentSettings = settings
        if (settings.chimesEnabled) {
            playChimeForPhase(phase)
        }
        if (settings.voiceEnabled) {
            speakPhase(phase, settings)
        }
    }

    fun playCompletionChime(settings: SensorySettings) {
        currentSettings = settings
        if (settings.chimesEnabled) {
            activeToneJob?.cancel()
            activeToneJob = scope.launch {
                playSynthesizedBell(396.0, durationSec = 0.75, amplitude = 0.20)
                playSynthesizedBell(528.0, durationSec = 0.85, amplitude = 0.22)
                playSynthesizedBell(660.0, durationSec = 1.4, amplitude = 0.24)
            }
        }
        if (settings.voiceEnabled && ttsReady) {
            applyVoiceSettings(settings)
            val engine = tts ?: return
            if (settings.chimesEnabled) {
                engine.playSilentUtterance(420L, TextToSpeech.QUEUE_FLUSH, "silence_complete")
                speakWithSoftVolume(
                    engine,
                    "Practice complete... rest in stillness.",
                    TextToSpeech.QUEUE_ADD,
                    "pranaflow_complete",
                )
            } else {
                speakWithSoftVolume(
                    engine,
                    "Practice complete... rest in stillness.",
                    TextToSpeech.QUEUE_FLUSH,
                    "pranaflow_complete",
                )
            }
        }
    }

    fun speakGuidedPrompt(prompt: String, settings: SensorySettings) {
        currentSettings = settings
        if (!settings.voiceEnabled || !ttsReady) return
        val engine = tts ?: return
        applyVoiceSettings(settings)
        engine.playSilentUtterance(450L, TextToSpeech.QUEUE_ADD, "guided_pause_${prompt.hashCode()}")
        speakWithSoftVolume(
            engine,
            prompt,
            TextToSpeech.QUEUE_ADD,
            "pranaflow_guided_${prompt.hashCode()}",
        )
    }

    fun previewVoice(
        voiceId: String?,
        speechRate: Float,
        pitch: Float,
        soothingCadence: Boolean,
    ) {
        if (!ttsReady) return
        val engine = tts ?: return
        runCatching {
            engine.setSpeechRate(speechRate.coerceIn(0.50f, 1.05f))
            engine.setPitch(pitch.coerceIn(0.75f, 1.15f))
            val chosenVoice = voiceId?.let { rawVoicesById[it] }
                ?: _availableVoices.value.firstOrNull()?.id?.let { rawVoicesById[it] }
            if (chosenVoice != null) {
                engine.voice = chosenVoice
            }
            val sampleText = if (soothingCadence) {
                "Gently inhale... left. Rest... and hold. Slowly exhale... right."
            } else {
                "Inhale... left. Hold. Exhale... right."
            }
            speakWithSoftVolume(engine, sampleText, TextToSpeech.QUEUE_FLUSH, "voice_preview")
        }
    }

    fun stopSpeech() {
        runCatching { tts?.stop() }
        activeToneJob?.cancel()
    }

    private fun speakPhase(phase: BreathPhase, settings: SensorySettings) {
        if (!ttsReady) return
        val engine = tts ?: return
        applyVoiceSettings(settings)

        val phrase = if (settings.voiceSoothingCadence) {
            when (phase) {
                BreathPhase.PREPARE -> "Settle in... soften your shoulders."
                BreathPhase.INHALE_LEFT -> "Gently inhale... left."
                BreathPhase.HOLD_INTERNAL_LEFT,
                BreathPhase.HOLD_INTERNAL_RIGHT -> "Rest... and hold."
                BreathPhase.EXHALE_RIGHT -> "Slowly exhale... right."
                BreathPhase.HOLD_EXTERNAL_RIGHT,
                BreathPhase.HOLD_EXTERNAL_LEFT -> "Pause... softly."
                BreathPhase.INHALE_RIGHT -> "Gently inhale... right."
                BreathPhase.EXHALE_LEFT -> "Slowly exhale... left."
                BreathPhase.READY -> return
            }
        } else {
            when (phase) {
                BreathPhase.PREPARE -> "Settle in."
                BreathPhase.INHALE_LEFT -> "Inhale... left."
                BreathPhase.HOLD_INTERNAL_LEFT,
                BreathPhase.HOLD_INTERNAL_RIGHT,
                BreathPhase.HOLD_EXTERNAL_RIGHT,
                BreathPhase.HOLD_EXTERNAL_LEFT -> "Hold."
                BreathPhase.EXHALE_RIGHT -> "Exhale... right."
                BreathPhase.INHALE_RIGHT -> "Inhale... right."
                BreathPhase.EXHALE_LEFT -> "Exhale... left."
                BreathPhase.READY -> return
            }
        }

        // Let the singing bowl chime ring cleanly before the calm voice enters
        if (settings.chimesEnabled) {
            engine.playSilentUtterance(280L, TextToSpeech.QUEUE_FLUSH, "silence_${phase.name}")
            speakWithSoftVolume(engine, phrase, TextToSpeech.QUEUE_ADD, "phase_${phase.name}")
        } else {
            speakWithSoftVolume(engine, phrase, TextToSpeech.QUEUE_FLUSH, "phase_${phase.name}")
        }
    }

    private fun speakWithSoftVolume(
        engine: TextToSpeech,
        text: String,
        queueMode: Int,
        utteranceId: String,
    ) {
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 0.85f)
        }
        engine.speak(text, queueMode, params, utteranceId)
    }

    private fun playChimeForPhase(phase: BreathPhase) {
        val (freqHz, durationSec) = when (phase) {
            BreathPhase.PREPARE -> 432.0 to 0.9
            BreathPhase.INHALE_LEFT -> 396.0 to 1.05
            BreathPhase.HOLD_INTERNAL_LEFT,
            BreathPhase.HOLD_INTERNAL_RIGHT -> 528.0 to 0.85
            BreathPhase.EXHALE_RIGHT,
            BreathPhase.EXHALE_LEFT -> 330.0 to 1.1
            BreathPhase.INHALE_RIGHT -> 440.0 to 1.05
            BreathPhase.HOLD_EXTERNAL_RIGHT,
            BreathPhase.HOLD_EXTERNAL_LEFT -> 495.0 to 0.8
            BreathPhase.READY -> return
        }
        activeToneJob?.cancel()
        activeToneJob = scope.launch {
            playSynthesizedBell(freqHz, durationSec = durationSec, amplitude = 0.25)
        }
    }

    private fun playSynthesizedBell(
        fundamentalHz: Double,
        durationSec: Double,
        amplitude: Double,
    ) {
        val sampleRate = 44100
        val sampleCount = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        val pcm = ShortArray(sampleCount)
        val attackSamples = (sampleRate * 0.025).toInt().coerceAtLeast(1)

        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val decay = exp(-3.4 * t / durationSec)
            val fundamental = sin(2.0 * PI * fundamentalHz * t)
            val overtone = 0.24 * sin(2.0 * PI * (fundamentalHz * 1.5) * t) * exp(-5.0 * t / durationSec)
            val shimmer = 0.10 * sin(2.0 * PI * (fundamentalHz * 2.0) * t) * exp(-7.0 * t / durationSec)
            val sample = (fundamental + overtone + shimmer) * attack * decay * amplitude
            pcm[i] = (sample.coerceIn(-0.95, 0.95) * Short.MAX_VALUE).toInt().toShort()
        }

        val bufferBytes = pcm.size * 2
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferBytes)
                .build()
        }.getOrNull() ?: return

        try {
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationSec * 1000).toLong() + 60L)
        } catch (_: InterruptedException) {
            // Cancelled gracefully when next tone triggers
        } catch (_: Throwable) {
            // Safe fallback on restricted audio devices
        } finally {
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
        }
    }

    fun release() {
        stopSpeech()
        runCatching { tts?.shutdown() }
        tts = null
        scope.cancel()
    }
}
