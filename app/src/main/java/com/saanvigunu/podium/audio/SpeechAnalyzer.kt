package com.saanvigunu.podium.audio

/** Computes honest, ASR-free speaking metrics from per-100ms RMS frames. */
object SpeechAnalyzer {
    data class Metrics(
        val speakingSec: Double,
        val pauseCount: Int,
        val avgRms: Double,
        val energyVariability: Double
    )

    fun analyze(frames: List<Double>): Metrics {
        if (frames.isEmpty()) return Metrics(0.0, 0, 0.0, 0.0)
        val sorted = frames.sorted()
        // noise floor: 20th percentile; speech threshold: 2.5x floor, min 500
        val floor = sorted[(sorted.size * 0.2).toInt()].coerceAtLeast(1.0)
        val thr = (floor * 2.5).coerceAtLeast(500.0)
        val voiced = frames.map { it > thr }
        val speakFrames = voiced.count { it }
        var pauses = 0
        var run = 0
        for (v in voiced) {
            if (!v) { run++; if (run == 5) pauses++ } else run = 0  // 500ms+ silence = a pause
        }
        val speechRms = frames.filter { it > thr }
        val avg = if (speechRms.isEmpty()) 0.0 else speechRms.average()
        val variability = if (speechRms.size < 2) 0.0 else {
            val m = speechRms.average()
            kotlin.math.sqrt(speechRms.map { (it - m) * (it - m) }.average()) / m
        }
        return Metrics(speakFrames / 10.0, pauses, avg, variability)
    }
}
