package com.saanvigunu.podium.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.io.File
import kotlin.concurrent.thread

/** Records 16kHz mono PCM from the mic while a practice session runs. */
class PracticeRecorder(private val outFile: File) {
    private val sampleRate = 16000
    private val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
    ).coerceAtLeast(4096)

    @Volatile private var recording = false
    private var rec: AudioRecord? = null
    private var t: Thread? = null

    /** RMS energy per 100ms frame, filled while recording. */
    val frameRms = mutableListOf<Double>()

    @SuppressLint("MissingPermission")
    fun start() {
        val r = AudioRecord(
            MediaRecorder.AudioSource.MIC, sampleRate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufferSize
        )
        rec = r
        recording = true
        frameRms.clear()
        r.startRecording()
        t = thread {
            val buf = ShortArray(bufferSize / 2)
            outFile.outputStream().buffered().use { out ->
                while (recording) {
                    val n = r.read(buf, 0, buf.size)
                    if (n > 0) {
                        var sum = 0.0
                        for (i in 0 until n) { sum += buf[i].toDouble() * buf[i] }
                        // 100ms worth of samples per RMS frame
                        frameRms.add(kotlin.math.sqrt(sum / n))
                        val bytes = ByteArray(n * 2)
                        for (i in 0 until n) {
                            bytes[i * 2] = (buf[i].toInt() and 0xff).toByte()
                            bytes[i * 2 + 1] = (buf[i].toInt() shr 8).toByte()
                        }
                        out.write(bytes)
                    }
                }
            }
        }
    }

    fun stop() {
        recording = false
        t?.join(2000)
        rec?.apply { try { stop() } catch (_: Exception) {}; release() }
        rec = null
    }
}
