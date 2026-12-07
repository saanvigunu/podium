package com.saanvigunu.podium.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pico.spatial.core.ecs.Entity
import com.saanvigunu.podium.audio.PracticeRecorder
import com.saanvigunu.podium.audio.SpeechAnalyzer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class Feedback(
    val durationSec: Int = 0,
    val speakingSec: Double = 0.0,
    val pauseCount: Int = 0,
    val energyVariability: Double = 0.0,
    val summary: String = ""
)

class PodiumViewModel(app: Application) : AndroidViewModel(app) {
    val audienceRoot: Entity = Entity()

    private val _audienceSize = MutableStateFlow(6)
    val audienceSize: StateFlow<Int> = _audienceSize

    private val _practicing = MutableStateFlow(false)
    val practicing: StateFlow<Boolean> = _practicing

    private val _elapsedSec = MutableStateFlow(0)
    val elapsedSec: StateFlow<Int> = _elapsedSec

    private val _feedback = MutableStateFlow<Feedback?>(null)
    val feedback: StateFlow<Feedback?> = _feedback

    private val _stageVersion = MutableStateFlow(0)
    val stageVersion: StateFlow<Int> = _stageVersion

    private var timerJob: Job? = null
    private var recorder: PracticeRecorder? = null

    fun setAudienceSize(n: Int) {
        _audienceSize.value = n
        _stageVersion.value += 1
    }

    fun startPractice() {
        _feedback.value = null
        _elapsedSec.value = 0
        _practicing.value = true
        val out = File(getApplication<Application>().cacheDir, "practice.pcm")
        recorder = PracticeRecorder(out).also {
            try { it.start() } catch (_: Exception) {}
        }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _elapsedSec.value += 1
            }
        }
    }

    fun stopPractice() {
        timerJob?.cancel()
        _practicing.value = false
        val r = recorder
        recorder = null
        val dur = _elapsedSec.value
        viewModelScope.launch {
            val metrics = withContext(Dispatchers.Default) {
                r?.stop()
                r?.let { SpeechAnalyzer.analyze(it.frameRms) }
            }
            if (metrics != null && dur > 0) {
                val summary = buildString {
                    append("You spoke for %.0f of %d seconds.".format(metrics.speakingSec, dur))
                    if (metrics.pauseCount > 0) append(" ${metrics.pauseCount} pauses (500ms+).")
                    if (metrics.energyVariability < 0.25) append(" Your volume was very steady; vary it to hold attention.")
                    else if (metrics.energyVariability > 0.9) append(" Your volume swung a lot; steady it for key points.")
                    else append(" Nice vocal dynamics.")
                    append(" (Word count and filler detection need speech transcription, coming in a later version.)")
                }
                _feedback.value = Feedback(
                    durationSec = dur,
                    speakingSec = metrics.speakingSec,
                    pauseCount = metrics.pauseCount,
                    energyVariability = metrics.energyVariability,
                    summary = summary
                )
            } else if (dur > 0) {
                _feedback.value = Feedback(durationSec = dur, summary = "Session recorded ($dur s). Microphone metrics were unavailable on this device.")
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        recorder?.stop()
    }
}
